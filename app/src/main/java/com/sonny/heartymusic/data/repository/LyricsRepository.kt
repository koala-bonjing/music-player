package com.sonny.heartymusic.data.repository

import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs

@Immutable
data class LyricLine(
    val timeMs: Long,
    val text: String
)

class LyricsRepository(
    private val client: OkHttpClient
) {
    suspend fun getLyrics(title: String, artist: String, durationSeconds: Long = 0L): List<LyricLine> = withContext(Dispatchers.IO) {
        val (cleanTitle, cleanArtist) = sanitizeQuery(title, artist)
        if (cleanTitle.isBlank()) return@withContext emptyList()

        val getUrl = "https://lrclib.net/api/get".toHttpUrlOrNull()?.newBuilder()?.apply {
            addQueryParameter("track_name", cleanTitle)
            if (cleanArtist.isNotBlank()) addQueryParameter("artist_name", cleanArtist)
            if (durationSeconds > 0) addQueryParameter("duration", durationSeconds.toString())
        }?.build()

        if (getUrl != null) {
            fetchBody(getUrl)?.let { body ->
                try {
                    val lyrics = extractLyrics(JSONObject(body), durationSeconds)
                    if (lyrics.isNotEmpty()) return@withContext lyrics
                } catch (_: Exception) {
                    // Fall through to /api/search
                }
            }
        }

        val searchUrl = "https://lrclib.net/api/search".toHttpUrlOrNull()?.newBuilder()?.apply {
            addQueryParameter("track_name", cleanTitle)
            if (cleanArtist.isNotBlank()) addQueryParameter("artist_name", cleanArtist)
        }?.build() ?: return@withContext emptyList()

        fetchBody(searchUrl)?.let { body ->
            try {
                return@withContext pickBestResult(JSONArray(body), durationSeconds)
            } catch (_: Exception) {
                // Graceful fallback on parse error
            }
        }
        emptyList()
    }

    private fun fetchBody(url: HttpUrl): String? {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "HeartyMusic/1.0 (Android)")
            .build()
        return try {
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) response.body?.string() else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun extractLyrics(json: JSONObject, durationSeconds: Long): List<LyricLine> {
        val synced = json.optNonNullString("syncedLyrics")
        if (synced.isNotBlank()) {
            val parsed = parseSyncedLyrics(synced)
            if (parsed.isNotEmpty()) return parsed
        }

        val plain = json.optNonNullString("plainLyrics")
        if (plain.isNotBlank()) {
            return parsePlainLyrics(plain, durationSeconds)
        }
        return emptyList()
    }

    private fun pickBestResult(results: JSONArray, durationSeconds: Long): List<LyricLine> {
        val candidates = (0 until results.length()).mapNotNull { results.optJSONObject(it) }
        val ordered = if (durationSeconds > 0) {
            candidates.sortedBy { item ->
                if (item.isNull("duration")) Long.MAX_VALUE
                else abs(item.optDouble("duration", 0.0).toLong() - durationSeconds)
            }
        } else {
            candidates
        }

        for (item in ordered) {
            val synced = item.optNonNullString("syncedLyrics")
            if (synced.isNotBlank()) {
                val parsed = parseSyncedLyrics(synced)
                if (parsed.isNotEmpty()) return parsed
            }
        }
        for (item in ordered) {
            val lyrics = extractLyrics(item, durationSeconds)
            if (lyrics.isNotEmpty()) return lyrics
        }
        return emptyList()
    }

    private fun JSONObject.optNonNullString(key: String): String =
        if (isNull(key)) "" else optString(key, "")

    internal fun parseSyncedLyrics(synced: String): List<LyricLine> {
        val regex = Regex("""\[(\d{2}):(\d{2})\.(\d{2,3})\](.*)""")
        val list = mutableListOf<LyricLine>()
        synced.lineSequence().forEach { line ->
            val match = regex.matchEntire(line.trim())
            if (match != null) {
                val min = match.groupValues[1].toLongOrNull() ?: 0L
                val sec = match.groupValues[2].toLongOrNull() ?: 0L
                val fractionStr = match.groupValues[3]
                val ms = if (fractionStr.length == 2) {
                    (fractionStr.toLongOrNull() ?: 0L) * 10
                } else {
                    fractionStr.toLongOrNull() ?: 0L
                }
                val text = match.groupValues[4].trim()
                if (text.isNotBlank()) {
                    list.add(LyricLine(min * 60000L + sec * 1000L + ms, text))
                }
            }
        }
        return list
    }

    internal fun parsePlainLyrics(plain: String, durationSeconds: Long): List<LyricLine> {
        val lines = plain.lines().map { it.trim() }.filter { it.isNotBlank() }
        if (lines.isEmpty()) return emptyList()

        val stepMs = if (durationSeconds > 0) (durationSeconds * 1000L) / lines.size else 4000L
        return lines.mapIndexed { index, line ->
            LyricLine(index * stepMs, line)
        }
    }

    internal fun sanitizeQuery(title: String, artist: String): Pair<String, String> {
        var cleanTitle = title.trim()
        var cleanArtist = artist.trim()

        if (cleanTitle.contains(" - ")) {
            val parts = cleanTitle.split(" - ", limit = 2)
            val prefix = parts[0].trim()
            val isNoisyArtist = cleanArtist.isBlank() ||
                cleanArtist.contains("Topic", ignoreCase = true) ||
                cleanArtist.contains("VEVO", ignoreCase = true)
            if (isNoisyArtist || prefix.equals(cleanArtist, ignoreCase = true)) {
                if (isNoisyArtist) {
                    cleanArtist = prefix
                }
                cleanTitle = parts[1].trim()
            }
        }

        val cleanupRegex = Regex("""(?i)\(official[^\)]*\)|\[official[^\]]*\]|\(lyrics?\)|\[lyrics?\]|\(audio\)|\(video\)|\(feat[^\)]*\)""")
        cleanTitle = cleanTitle.replace(cleanupRegex, "").trim()

        return Pair(cleanTitle, cleanArtist)
    }
}
