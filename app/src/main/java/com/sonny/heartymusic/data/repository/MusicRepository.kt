package com.sonny.heartymusic.data.repository

import android.util.Log
import com.sonny.heartymusic.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.playlist.PlaylistInfo
import org.schabi.newpipe.extractor.services.youtube.linkHandler.YoutubeSearchQueryHandlerFactory
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import java.util.concurrent.ConcurrentHashMap

private const val STREAM_URL_TTL_MS = 30L * 60 * 1000

class MusicRepository {

    private val streamUrlCache = ConcurrentHashMap<String, Pair<String, Long>>()

    suspend fun searchSongs(query: String): Result<List<Song>> = withContext(Dispatchers.IO) {
        val musicSongs = runCatchingWithRetry {
            val musicExtractor = ServiceList.YouTube.getSearchExtractor(
                query,
                listOf(YoutubeSearchQueryHandlerFactory.MUSIC_SONGS),
                ""
            )
            musicExtractor.fetchPage()
            musicExtractor.initialPage.items
                .filterIsInstance<StreamInfoItem>()
                .map { it.toSong() }
        }.getOrDefault(emptyList())

        if (musicSongs.isNotEmpty()) {
            return@withContext Result.success(musicSongs)
        }

        runCatchingWithRetry {
            val searchExtractor = ServiceList.YouTube.getSearchExtractor(query)
            searchExtractor.fetchPage()
            searchExtractor.initialPage.items
                .filterIsInstance<StreamInfoItem>()
                .map { it.toSong() }
                .filter { it.durationSeconds in 30L..900L }
        }
    }

    /**
     * "Radio" for a song = multi-source candidate gathering (YTM mix, related videos, plain mix)
     * filtered through [RadioDiversifier] to ensure artist and title diversity.
     */
    suspend fun getRadio(
        seed: Song,
        avoidArtists: Set<String> = emptySet()
    ): Result<List<Song>> = withContext(Dispatchers.IO) {
        val ytmCandidates = runCatchingWithRetry {
            val ytmUrl = "https://www.youtube.com/watch?v=${seed.id}&list=RDAMVM${seed.id}"
            PlaylistInfo.getInfo(ServiceList.YouTube, ytmUrl)
                .relatedItems
                .filterIsInstance<StreamInfoItem>()
                .map { it.toSong() }
        }.getOrDefault(emptyList())

        val relatedCandidates = runCatchingWithRetry {
            val watchUrl = "https://www.youtube.com/watch?v=${seed.id}"
            val streamExtractor = ServiceList.YouTube.getStreamExtractor(watchUrl)
            streamExtractor.fetchPage()
            streamExtractor.relatedItems?.items
                ?.filterIsInstance<StreamInfoItem>()
                ?.map { it.toSong() }
                .orEmpty()
        }.getOrDefault(emptyList())

        val plainCandidates = runCatchingWithRetry {
            val plainUrl = "https://www.youtube.com/watch?v=${seed.id}&list=RD${seed.id}"
            PlaylistInfo.getInfo(ServiceList.YouTube, plainUrl)
                .relatedItems
                .filterIsInstance<StreamInfoItem>()
                .map { it.toSong() }
        }.getOrDefault(emptyList())

        Log.d(
            "Radio",
            "Sources for '${seed.title}' - YTM: ${ytmCandidates.size}, Related: ${relatedCandidates.size}, Plain: ${plainCandidates.size}"
        )

        val merged = ytmCandidates + relatedCandidates + plainCandidates
        var candidates = merged
        var diversified = if (candidates.isNotEmpty()) {
            RadioDiversifier.diversify(
                candidates = candidates,
                seedArtist = seed.artist,
                avoidArtists = avoidArtists,
                limit = 25
            )
        } else {
            emptyList()
        }

        if (diversified.size < 8) {
            val fallbackResult = searchSongs("songs like ${seed.title}")
            val fallbackCandidates = fallbackResult.getOrDefault(emptyList())
            Log.d("Radio", "Top up for '${seed.title}' - search count: ${fallbackCandidates.size}")
            if (fallbackCandidates.isNotEmpty()) {
                val existingIds = candidates.map { it.id }.toSet()
                val freshFallback = fallbackCandidates.filter { it.id !in existingIds }
                candidates = candidates + freshFallback
                diversified = RadioDiversifier.diversify(
                    candidates = candidates,
                    seedArtist = seed.artist,
                    avoidArtists = avoidArtists,
                    limit = 25
                )
            } else if (diversified.isEmpty() && fallbackResult.isFailure) {
                val ex = fallbackResult.exceptionOrNull()
                if (ex != null) return@withContext Result.failure(ex)
            }
        }

        Log.d("Radio", "Radio for '${seed.title}' final count: ${diversified.size}")
        Result.success(diversified)
    }

    suspend fun getSearchSuggestions(query: String): List<String> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return@withContext emptyList()
        try {
            ServiceList.YouTube.getSuggestionExtractor().suggestionList(trimmed)
        } catch (_: Throwable) {
            emptyList()
        }
    }

    suspend fun resolveStreamUrl(videoId: String): Result<String> = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        streamUrlCache[videoId]?.let { cached ->
            if (now < cached.second) return@withContext Result.success(cached.first)
            streamUrlCache.remove(videoId, cached)
        }

        runCatchingWithRetry {
            val watchUrl = "https://www.youtube.com/watch?v=$videoId"
            val streamExtractor = ServiceList.YouTube.getStreamExtractor(watchUrl)
            streamExtractor.fetchPage()

            val audioStreams = streamExtractor.audioStreams
            val bestAudio = audioStreams.maxByOrNull { it.averageBitrate }
                ?: audioStreams.firstOrNull()
                ?: throw IllegalStateException("No audio streams available for $videoId")

            bestAudio.content ?: throw IllegalStateException("Audio stream URL was empty")
        }.onSuccess { url ->
            streamUrlCache[videoId] = url to (System.currentTimeMillis() + STREAM_URL_TTL_MS)
        }
    }

    fun evictStreamUrl(videoId: String) {
        streamUrlCache.remove(videoId)
    }

    private inline fun <T> runCatchingWithRetry(block: () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (firstError: Throwable) {
            try {
                // Retry once as mandated by rules
                Result.success(block())
            } catch (secondError: Throwable) {
                Result.failure(secondError)
            }
        }
    }

    private fun extractVideoId(url: String): String? {
        if (url.contains("v=")) {
            val id = url.substringAfter("v=").substringBefore("&")
            if (id.isNotBlank()) return id
        }
        if (url.contains("youtu.be/")) {
            val id = url.substringAfter("youtu.be/").substringBefore("?").substringBefore("&")
            if (id.isNotBlank()) return id
        }
        return null
    }

    private fun StreamInfoItem.toSong(): Song {
        val videoId = extractVideoId(url) ?: url
        val thumbUrl = thumbnails.maxByOrNull { it.height }?.url
            ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"

        return Song(
            id = videoId,
            title = name.orEmpty().ifBlank { "Untitled" },
            artist = uploaderName.orEmpty().ifBlank { "Unknown Artist" },
            durationSeconds = duration.coerceAtLeast(0L),
            thumbnailUrl = thumbUrl
        )
    }
}
