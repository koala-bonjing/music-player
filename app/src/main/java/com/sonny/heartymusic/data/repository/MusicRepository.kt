package com.sonny.heartymusic.data.repository

import android.util.Log
import com.sonny.heartymusic.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.playlist.PlaylistInfo
import org.schabi.newpipe.extractor.stream.StreamInfoItem

class MusicRepository {

    suspend fun searchSongs(query: String): Result<List<Song>> = withContext(Dispatchers.IO) {
        runCatchingWithRetry {
            val searchExtractor = ServiceList.YouTube.getSearchExtractor(query)
            searchExtractor.fetchPage()
            val page = searchExtractor.initialPage
            page.items
                .filterIsInstance<StreamInfoItem>()
                .map { it.toSong() }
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
        if (merged.isNotEmpty()) {
            val diversified = RadioDiversifier.diversify(
                candidates = merged,
                seedArtist = seed.artist,
                avoidArtists = avoidArtists,
                limit = 25
            )
            if (diversified.isNotEmpty()) {
                return@withContext Result.success(diversified)
            }
        }

        // All sources empty or yielded no diverse candidates: fall back to a title-based search
        runCatching {
            val fallbackCandidates = searchSongs("songs like ${seed.title}").getOrThrow()
            Log.d("Radio", "Fallback search for '${seed.title}': count=${fallbackCandidates.size}")
            RadioDiversifier.diversify(
                candidates = fallbackCandidates,
                seedArtist = seed.artist,
                avoidArtists = avoidArtists,
                limit = 25
            )
        }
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
        runCatchingWithRetry {
            val watchUrl = "https://www.youtube.com/watch?v=$videoId"
            val streamExtractor = ServiceList.YouTube.getStreamExtractor(watchUrl)
            streamExtractor.fetchPage()

            val audioStreams = streamExtractor.audioStreams
            val bestAudio = audioStreams.maxByOrNull { it.averageBitrate }
                ?: audioStreams.firstOrNull()
                ?: throw IllegalStateException("No audio streams available for $videoId")

            bestAudio.content ?: throw IllegalStateException("Audio stream URL was empty")
        }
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
