package com.sonny.heartymusic

import com.sonny.heartymusic.data.model.Song
import com.sonny.heartymusic.data.repository.RadioDiversifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RadioDiversifierTest {

    private fun song(id: String, title: String, artist: String): Song {
        return Song(
            id = id,
            title = title,
            artist = artist,
            durationSeconds = 200L,
            thumbnailUrl = "https://example.com/$id.jpg"
        )
    }

    @Test
    fun testAllSeedArtistCandidatesCappedAtMaxSeedArtist() {
        val candidates = (1..10).map { i ->
            song("id$i", "Song Title $i", "The Vamps")
        }

        val result = RadioDiversifier.diversify(
            candidates = candidates,
            seedArtist = "The Vamps",
            avoidArtists = emptySet(),
            limit = 15,
            maxPerArtist = 1,
            maxSeedArtist = 1
        )

        assertEquals(1, result.size)
        assertEquals("The Vamps", result.first().artist)
    }

    @Test
    fun testMixedListPreservesOrderRemovesDuplicateTitlesAndCapsArtists() {
        val candidates = listOf(
            song("1", "Can We Dance", "The Vamps"),
            song("2", "Wild Heart", "The Vamps"),
            song("3", "Can We Dance (Official Video)", "Another Artist"), // duplicate title
            song("4", "Counting Stars", "OneRepublic"),
            song("5", "Wake Me Up", "Avicii"),
            song("6", "Maps", "Maroon 5"),
            song("7", "Sugar", "Maroon 5"), // second Maroon 5 song
            song("8", "Stitches", "Shawn Mendes")
        )

        val result = RadioDiversifier.diversify(
            candidates = candidates,
            seedArtist = "The Vamps",
            avoidArtists = emptySet(),
            limit = 10,
            maxPerArtist = 1,
            maxSeedArtist = 1
        )

        // Expected in order:
        // 1: "Can We Dance" (The Vamps)
        // 2: skipped (The Vamps seed cap reached)
        // 3: skipped (duplicate titleKey "canwedance")
        // 4: "Counting Stars" (OneRepublic)
        // 5: "Wake Me Up" (Avicii)
        // 6: "Maps" (Maroon 5)
        // 7: accepted in Pass 3 (under 8 songs, maxPerArtist=2)
        // 8: "Stitches" (Shawn Mendes)
        assertEquals(listOf("1", "4", "5", "6", "8", "7"), result.map { it.id })
    }

    @Test
    fun testAvoidArtistsExcludedInStrictPassBroughtBackInRelaxedWhenUnderFive() {
        val avoid = setOf(RadioDiversifier.artistKey("OneRepublic"))

        // 6 candidates, 5 different artists (OneRepublic avoided)
        // With OneRepublic skipped, strict pass yields 4 songs (< 5).
        // Therefore relaxed pass must bring OneRepublic back to reach 5 songs.
        val candidates = listOf(
            song("1", "Song A", "Artist A"),
            song("2", "Song B", "Artist B"),
            song("3", "Song C", "OneRepublic"),
            song("4", "Song D", "Artist C"),
            song("5", "Song E", "Artist D")
        )

        val result = RadioDiversifier.diversify(
            candidates = candidates,
            seedArtist = "Artist A",
            avoidArtists = avoid,
            limit = 10,
            maxPerArtist = 1,
            maxSeedArtist = 1
        )

        assertEquals(5, result.size)
        assertTrue(result.any { it.artist == "OneRepublic" })
    }

    @Test
    fun testAvoidArtistsStrictlyExcludedWhenEnoughCandidatesExist() {
        val avoid = setOf(RadioDiversifier.artistKey("Maroon 5"))

        val candidates = listOf(
            song("1", "Song 1", "Artist 1"),
            song("2", "Song 2", "Artist 2"),
            song("3", "Song 3", "Maroon 5"),
            song("4", "Song 4", "Artist 3"),
            song("5", "Song 5", "Artist 4"),
            song("6", "Song 6", "Artist 5"),
            song("7", "Song 7", "Artist 6")
        )

        val result = RadioDiversifier.diversify(
            candidates = candidates,
            seedArtist = "Artist 1",
            avoidArtists = avoid,
            limit = 10,
            maxPerArtist = 1,
            maxSeedArtist = 1
        )

        // Strict pass yields 6 songs (>= 5), so Maroon 5 remains excluded
        assertTrue(result.none { it.artist == "Maroon 5" })
        assertEquals(6, result.size)
    }

    @Test
    fun testArtistKeyNormalization() {
        val topicKey = RadioDiversifier.artistKey("The Vamps - Topic")
        val vevoKey = RadioDiversifier.artistKey("TheVampsVEVO")
        val officialKey = RadioDiversifier.artistKey("The Vamps Official")
        val plainKey = RadioDiversifier.artistKey("The Vamps")

        assertEquals(topicKey, vevoKey)
        assertEquals(plainKey, topicKey)
        assertEquals(officialKey, plainKey)
    }

    @Test
    fun testTitleKeyNormalization() {
        val original = RadioDiversifier.titleKey("Can We Dance")
        val withVideo = RadioDiversifier.titleKey("Can We Dance (Official Music Video)")
        val withLyrics = RadioDiversifier.titleKey("Can We Dance [Lyrics]")
        val withFeat = RadioDiversifier.titleKey("Can We Dance ft. Bruno Mars")
        val withAudio = RadioDiversifier.titleKey("Can We Dance - Official Audio")

        assertEquals(original, withVideo)
        assertEquals(original, withLyrics)
        assertEquals(original, withFeat)
        assertEquals(original, withAudio)
    }

    @Test
    fun testPass3RelaxesMaxPerArtistWhenUnderEightWhilePreservingSeedCap() {
        val candidates = listOf(
            song("v1", "Can We Dance", "The Vamps"),
            song("v2", "Wild Heart", "The Vamps"),
            song("v3", "Last Night", "The Vamps"),
            song("a1", "Counting Stars", "OneRepublic"),
            song("a2", "Apologize", "OneRepublic"),
            song("b1", "Wake Me Up", "Avicii"),
            song("b2", "Hey Brother", "Avicii"),
            song("c1", "Maps", "Maroon 5"),
            song("c2", "Sugar", "Maroon 5"),
            song("d1", "Stitches", "Shawn Mendes"),
            song("d2", "Treat You Better", "Shawn Mendes")
        )

        val result = RadioDiversifier.diversify(
            candidates = candidates,
            seedArtist = "The Vamps",
            avoidArtists = emptySet(),
            limit = 10,
            maxPerArtist = 1,
            maxSeedArtist = 1
        )

        // Pass 1: v1 (The Vamps), a1 (OneRepublic), b1 (Avicii), c1 (Maroon 5), d1 (Shawn Mendes) -> 5 songs
        // Pass 2: (< 5) skipped
        // Pass 3: (< 8) relaxes maxPerArtist to 2.
        // v2, v3 skipped (The Vamps still capped at maxSeedArtist = 1)
        // a2, b2, c2, d2 accepted (up to limit 10)
        assertEquals(9, result.size)
        assertEquals(1, result.count { it.artist == "The Vamps" })
        assertEquals(2, result.count { it.artist == "OneRepublic" })
        assertEquals(2, result.count { it.artist == "Avicii" })
        assertEquals(2, result.count { it.artist == "Maroon 5" })
        assertEquals(2, result.count { it.artist == "Shawn Mendes" })
        assertEquals(listOf("v1", "a1", "b1", "c1", "d1", "a2", "b2", "c2", "d2"), result.map { it.id })
    }

    @Test
    fun testPass3DoesNotRunWhenResultHasAtLeastEightSongs() {
        val candidates = (1..8).flatMap { i ->
            listOf(
                song("${i}_1", "Song $i Part 1", "Artist $i"),
                song("${i}_2", "Song $i Part 2", "Artist $i")
            )
        }

        val result = RadioDiversifier.diversify(
            candidates = candidates,
            seedArtist = "Artist 1",
            avoidArtists = emptySet(),
            limit = 10,
            maxPerArtist = 1,
            maxSeedArtist = 1
        )

        assertEquals(8, result.size)
        assertEquals(8, result.map { it.artist }.distinct().size)
        assertTrue(result.none { it.id.endsWith("_2") })
    }

    @Test
    fun testPass3StopsAtLimitWhenLimitIsEight() {
        val candidates = listOf(
            song("v1", "Can We Dance", "The Vamps"),
            song("v2", "Wild Heart", "The Vamps"),
            song("a1", "Counting Stars", "OneRepublic"),
            song("a2", "Apologize", "OneRepublic"),
            song("b1", "Wake Me Up", "Avicii"),
            song("b2", "Hey Brother", "Avicii"),
            song("c1", "Maps", "Maroon 5"),
            song("c2", "Sugar", "Maroon 5"),
            song("d1", "Stitches", "Shawn Mendes"),
            song("d2", "Treat You Better", "Shawn Mendes")
        )

        val result = RadioDiversifier.diversify(
            candidates = candidates,
            seedArtist = "The Vamps",
            avoidArtists = emptySet(),
            limit = 8,
            maxPerArtist = 1,
            maxSeedArtist = 1
        )

        assertEquals(8, result.size)
        assertEquals(listOf("v1", "a1", "b1", "c1", "d1", "a2", "b2", "c2"), result.map { it.id })
    }
}
