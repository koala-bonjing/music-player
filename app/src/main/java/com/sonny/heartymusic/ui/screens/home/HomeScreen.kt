package com.sonny.heartymusic.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.sonny.heartymusic.data.model.Song
import com.sonny.heartymusic.ui.components.BrowseGenres
import com.sonny.heartymusic.ui.components.GenreTile
import com.sonny.heartymusic.ui.theme.HeartyAccent
import com.sonny.heartymusic.ui.theme.HeartyBg
import com.sonny.heartymusic.ui.theme.HeartyHighlight
import com.sonny.heartymusic.ui.theme.HeartyOnAccent
import com.sonny.heartymusic.ui.theme.HeartySurface
import com.sonny.heartymusic.ui.theme.HeartySurfaceLow
import com.sonny.heartymusic.ui.theme.HeartyText
import com.sonny.heartymusic.ui.theme.HeartyTextMuted
import com.sonny.heartymusic.ui.theme.applePressable

fun getDynamicGreeting(): String {
    val hour = java.time.LocalTime.now().hour
    return when (hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        else -> "Good evening"
    }
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onNavigateToSearchWithQuery: (String) -> Unit = {},
    currentPlayingSong: Song? = null,
    isPlaying: Boolean = false,
    recentHistory: List<Song> = emptyList(),
    favorites: List<Song> = emptyList(),
    onPlaySong: (Song) -> Unit = {},
    bottomContentPadding: Dp = 0.dp
) {
    val greeting = remember { getDynamicGreeting() }
    val seed = remember(favorites, recentHistory) {
        favorites.ifEmpty { recentHistory }.let {
            if (it.isEmpty()) null else it[java.time.LocalDate.now().dayOfYear % it.size]
        }
    }
    val recentItems = remember(recentHistory) {
        recentHistory.distinctBy { it.id }.take(6)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(HeartyBg),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp + bottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        item {
            Text(
                text = greeting,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                color = HeartyText
            )
        }

        if (seed != null) {
            item {
                DailyMixCard(
                    seed = seed,
                    onPlay = { onPlaySong(seed) }
                )
            }
        }

        if (recentItems.isNotEmpty()) {
            item {
                JumpBackInSection(
                    songs = recentItems,
                    currentPlayingSong = currentPlayingSong,
                    onPlaySong = onPlaySong
                )
            }
        }

        item {
            BrowseSection(onGenreClick = onNavigateToSearchWithQuery)
        }
    }
}

@Composable
private fun DailyMixCard(
    seed: Song,
    onPlay: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(HeartySurface)
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "DAILY MIX",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.sp,
                    color = HeartyHighlight
                )
                Text(
                    text = "Daily Mix",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = HeartyText
                )
                Text(
                    text = "Radio from ${seed.artist}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HeartyTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .height(34.dp)
                    .applePressable(pressedScale = 0.94f, hapticOnClick = true, onClick = onPlay)
                    .clip(CircleShape)
                    .background(HeartyAccent)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = HeartyOnAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Play",
                    style = MaterialTheme.typography.labelLarge,
                    color = HeartyOnAccent
                )
            }
        }

        AsyncImage(
            model = seed.thumbnailUrl,
            contentDescription = seed.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(100.dp)
                .clip(RoundedCornerShape(12.dp))
        )
    }
}

@Composable
private fun JumpBackInSection(
    songs: List<Song>,
    currentPlayingSong: Song?,
    onPlaySong: (Song) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Jump back in",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = HeartyText
        )

        songs.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { song ->
                    val isCurrent = currentPlayingSong?.id == song.id
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .applePressable(pressedScale = 0.96f, hapticOnClick = true) { onPlaySong(song) }
                            .clip(MaterialTheme.shapes.medium)
                            .background(HeartySurfaceLow)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AsyncImage(
                            model = song.thumbnailUrl,
                            contentDescription = song.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = song.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isCurrent) HeartyHighlight else HeartyText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = song.artist,
                                style = MaterialTheme.typography.labelSmall,
                                color = HeartyTextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (row.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun BrowseSection(
    onGenreClick: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Browse",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = HeartyText
        )

        BrowseGenres.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { genre ->
                    GenreTile(
                        genre = genre,
                        onClick = { onGenreClick(genre.query) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (row.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
