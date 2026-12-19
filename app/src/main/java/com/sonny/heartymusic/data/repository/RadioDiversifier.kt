package com.sonny.heartymusic.data.repository

import com.sonny.heartymusic.data.model.Song

object RadioDiversifier {

    private val TOPIC_SUFFIX_REGEX = Regex("(?i)\\s*-\\s*topic\\b")
    private val VEVO_REGEX = Regex("(?i)vevo\\b")
    private val ARTIST_NOISE_WORDS_REGEX = Regex("(?i)\\b(official|music|records)\\b")

    private val TITLE_PARENTHESES_REGEX = Regex("(?i)\\([^)]*\\)|\\[[^\\]]*\\]")
    private val TITLE_FEAT_REGEX = Regex("(?i)\\b(ft\\.?|feat\\.?|featuring)\\b.*")
    private val TITLE_NOISE_WORDS_REGEX = Regex("(?i)\\b(official|music|video|audio|lyrics?|visualizer|hd|4k)\\b")
    private val NON_ALPHANUMERIC_REGEX = Regex("[^a-z0-9]")

    fun artistKey(raw: String): String {
        return raw.lowercase()
            .replace(TOPIC_SUFFIX_REGEX, "")
            .replace(VEVO_REGEX, "")
            .replace(ARTIST_NOISE_WORDS_REGEX, "")
            .replace(NON_ALPHANUMERIC_REGEX, "")
    }

    fun titleKey(raw: String): String {
        return raw.lowercase()
            .replace(TITLE_PARENTHESES_REGEX, "")
            .replace(TITLE_FEAT_REGEX, "")
            .replace(TITLE_NOISE_WORDS_REGEX, "")
            .replace(NON_ALPHANUMERIC_REGEX, "")
    }

    fun diversify(
        candidates: List<Song>,
        seedArtist: String,
        avoidArtists: Set<String>,
        limit: Int,
        maxPerArtist: Int = 1,
        maxSeedArtist: Int = 1
    ): List<Song> {
        if (candidates.isEmpty() || limit <= 0) return emptyList()

        val seedArtistKey = artistKey(seedArtist)
        val result = ArrayList<Song>(limit.coerceAtMost(candidates.size))
        val seenIds = HashSet<String>()
        val seenTitleKeys = HashSet<String>()
        val artistCounts = HashMap<String, Int>()

        fun canAccept(song: Song, checkAvoid: Boolean, effectiveMaxPerArtist: Int = maxPerArtist): Boolean {
            if (song.id in seenIds) return false

            val tKey = titleKey(song.title)
            if (tKey.isNotEmpty() && tKey in seenTitleKeys) return false

            val aKey = artistKey(song.artist)
            if (checkAvoid && aKey in avoidArtists) return false

            val currentCount = artistCounts[aKey] ?: 0
            val maxAllowed = if (aKey.isNotEmpty() && aKey == seedArtistKey) maxSeedArtist else effectiveMaxPerArtist
            if (currentCount >= maxAllowed) return false

            return true
        }

        fun accept(song: Song) {
            result.add(song)
            seenIds.add(song.id)
            val tKey = titleKey(song.title)
            if (tKey.isNotEmpty()) seenTitleKeys.add(tKey)
            val aKey = artistKey(song.artist)
            artistCounts[aKey] = (artistCounts[aKey] ?: 0) + 1
        }

        // Pass 1 (strict): avoid recently played artists and respect caps
        for (song in candidates) {
            if (result.size >= limit) break
            if (canAccept(song, checkAvoid = true, effectiveMaxPerArtist = maxPerArtist)) {
                accept(song)
            }
        }

        // Pass 2 (relaxed): if fewer than 5 songs found, ignore avoidArtists but keep per-artist caps
        if (result.size < 5 && result.size < limit) {
            for (song in candidates) {
                if (result.size >= limit) break
                if (canAccept(song, checkAvoid = false, effectiveMaxPerArtist = maxPerArtist)) {
                    accept(song)
                }
            }
        }

        // Pass 3 (relaxed artist cap): if fewer than 8 songs found, allow maxPerArtist = 2 (seed still capped)
        if (result.size < 8 && result.size < limit) {
            val relaxedCap = maxOf(maxPerArtist, 2)
            for (song in candidates) {
                if (result.size >= limit) break
                if (canAccept(song, checkAvoid = true, effectiveMaxPerArtist = relaxedCap)) {
                    accept(song)
                }
            }
        }

        return result
    }
}
