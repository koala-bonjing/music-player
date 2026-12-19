package com.sonny.heartymusic

import com.sonny.heartymusic.data.repository.LyricLine
import com.sonny.heartymusic.data.repository.LyricsRepository
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Test

class LyricsRepositoryTest {

    private val repository = LyricsRepository(OkHttpClient())

    @Test
    fun sanitizeQueryPreservesHyphenatedSubtitlesForRealArtist() {
        assertEquals(
            "Song Name - Acoustic Version" to "Sabrina",
            repository.sanitizeQuery("Song Name - Acoustic Version", "Sabrina")
        )
        assertEquals(
            "Yesterday - Remastered 2009" to "The Beatles",
            repository.sanitizeQuery("Yesterday - Remastered 2009", "The Beatles")
        )
        assertEquals(
            "Lover - Live" to "Taylor Swift",
            repository.sanitizeQuery("Lover - Live (Official Video)", "Taylor Swift")
        )
    }

    @Test
    fun sanitizeQuerySplitsArtistFromTitleForVevoAndTopicChannels() {
        assertEquals(
            "Song" to "Sabrina",
            repository.sanitizeQuery("Sabrina - Song (Official Video)", "SabrinaVEVO")
        )
        assertEquals(
            "Yesterday" to "The Beatles",
            repository.sanitizeQuery("The Beatles - Yesterday [Official Audio]", "The Beatles - Topic")
        )
    }

    @Test
    fun sanitizeQuerySplitsArtistFromTitleWhenArtistIsBlank() {
        assertEquals(
            "Wake Me Up" to "Avicii",
            repository.sanitizeQuery("Avicii - Wake Me Up (Lyrics)", "   ")
        )
    }

    @Test
    fun sanitizeQueryStripsMatchingArtistPrefixCaseInsensitively() {
        assertEquals(
            "Cruel Summer" to "Taylor Swift",
            repository.sanitizeQuery("taylor swift - Cruel Summer (Official Audio)", "Taylor Swift")
        )
    }

    @Test
    fun sanitizeQueryStripsNoiseTagsWithoutHyphen() {
        assertEquals(
            "Espresso" to "Sabrina Carpenter",
            repository.sanitizeQuery("Espresso (Official Music Video) [Lyrics] (feat. Someone)", "Sabrina Carpenter")
        )
    }

    @Test
    fun parseSyncedLyricsHandlesTwoAndThreeDigitFractionsAndSkipsBlankLines() {
        val lrc = """
            [ti:Sample]
            [00:05.25] First line
            [01:02.345] Second line
            [01:10.00]
            invalid line
        """.trimIndent()

        assertEquals(
            listOf(
                LyricLine(5_250L, "First line"),
                LyricLine(62_345L, "Second line")
            ),
            repository.parseSyncedLyrics(lrc)
        )
    }

    @Test
    fun parsePlainLyricsDistributesTimestampsAndHandlesZeroDuration() {
        val plain = "\nLine one\n  \nLine two\nLine three\n"

        assertEquals(
            listOf(
                LyricLine(0L, "Line one"),
                LyricLine(30_000L, "Line two"),
                LyricLine(60_000L, "Line three")
            ),
            repository.parsePlainLyrics(plain, durationSeconds = 90L)
        )

        assertEquals(
            listOf(
                LyricLine(0L, "Line one"),
                LyricLine(4_000L, "Line two"),
                LyricLine(8_000L, "Line three")
            ),
            repository.parsePlainLyrics(plain, durationSeconds = 0L)
        )

        assertEquals(emptyList<LyricLine>(), repository.parsePlainLyrics("   \n  ", durationSeconds = 120L))
    }
}
