package com.sonny.heartymusic.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.sonny.heartymusic.R
import com.sonny.heartymusic.data.local.entity.PlaylistEntity
import com.sonny.heartymusic.data.model.Song
import com.sonny.heartymusic.ui.components.BrowseGenres
import com.sonny.heartymusic.ui.components.GenreTile
import com.sonny.heartymusic.ui.theme.HeartyAccent
import com.sonny.heartymusic.ui.theme.HeartyBg
import com.sonny.heartymusic.ui.theme.HeartyOutline
import com.sonny.heartymusic.ui.theme.HeartySurface
import com.sonny.heartymusic.ui.theme.HeartySurfaceLow
import com.sonny.heartymusic.ui.theme.HeartyText
import com.sonny.heartymusic.ui.theme.HeartyTextMuted
import com.sonny.heartymusic.ui.theme.applePressable

@Composable
fun getDynamicGreeting(): String {
    val hour = remember { java.time.LocalTime.now().hour }
    return when (hour) {
        in 5..11 -> stringResource(R.string.greeting_morning)
        in 12..16 -> stringResource(R.string.greeting_afternoon)
        else -> stringResource(R.string.greeting_evening)
    }
}

@Composable
fun HomeScreen(
    currentPlayingSong: Song?,
    isPlaying: Boolean,
    recentHistory: List<Song>,
    playlists: List<PlaylistEntity>,
    recommendedSongs: List<Song>,
    onPlaySong: (Song) -> Unit,
    onNavigateToSearchWithQuery: (String) -> Unit,
    onNavigateToLibrary: () -> Unit,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(HeartyBg),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 16.dp,
            bottom = 24.dp + bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        item {
            HomeHeader()
        }

        item {
            HomePlaylistsSection(
                playlists = playlists,
                onNavigateToLibrary = onNavigateToLibrary
            )
        }

        if (recentHistory.isNotEmpty()) {
            item {
                RecentlyPlayedSection(
                    recentHistory = recentHistory,
                    currentPlayingSong = currentPlayingSong,
                    onPlaySong = onPlaySong
                )
            }
        }

        if (recommendedSongs.isNotEmpty()) {
            item {
                RecommendedSection(
                    recommendedSongs = recommendedSongs,
                    currentPlayingSong = currentPlayingSong,
                    isPlaying = isPlaying,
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
private fun HomeHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = getDynamicGreeting(),
            style = MaterialTheme.typography.headlineLarge,
            color = HeartyText,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(HeartySurface.copy(alpha = 0.8f))
                .border(0.5.dp, HeartyOutline.copy(alpha = 0.6f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = stringResource(R.string.cd_account_profile),
                tint = HeartyText,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun HomePlaylistsSection(
    playlists: List<PlaylistEntity>,
    onNavigateToLibrary: () -> Unit
) {
    val gridItems: List<PlaylistEntity?> = remember(playlists) {
        listOf<PlaylistEntity?>(null) + playlists.take(3)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.home_playlists),
                style = MaterialTheme.typography.headlineSmall,
                color = HeartyText
            )
            Text(
                text = stringResource(R.string.home_see_all),
                style = MaterialTheme.typography.labelSmall,
                color = HeartyTextMuted,
                modifier = Modifier
                    .applePressable(
                        pressedScale = 0.95f,
                        hapticOnClick = true,
                        onClick = onNavigateToLibrary
                    )
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            )
        }

        gridItems.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { playlist ->
                    if (playlist == null) {
                        PlaylistQuickCard(
                            title = stringResource(R.string.home_liked_songs),
                            onClick = onNavigateToLibrary,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = HeartyAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        PlaylistQuickCard(
                            title = playlist.title,
                            onClick = onNavigateToLibrary,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = playlist.coverEmoji,
                                fontSize = 18.sp
                            )
                        }
                    }
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PlaylistQuickCard(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    artwork: @Composable () -> Unit
) {
    val cardShape = RoundedCornerShape(8.dp)
    Row(
        modifier = modifier
            .applePressable(pressedScale = 0.96f, hapticOnClick = true, onClick = onClick)
            .clip(cardShape)
            .background(HeartySurfaceLow)
            .border(0.5.dp, HeartyOutline.copy(alpha = 0.3f), cardShape)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(HeartySurface),
            contentAlignment = Alignment.Center
        ) {
            artwork()
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = HeartyText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun RecentlyPlayedSection(
    recentHistory: List<Song>,
    currentPlayingSong: Song?,
    onPlaySong: (Song) -> Unit
) {
    val recentItems = recentHistory.take(3)
    val artShape = RoundedCornerShape(4.dp)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.home_recently_played),
                style = MaterialTheme.typography.headlineSmall,
                color = HeartyText
            )
            Text(
                text = stringResource(R.string.home_history),
                style = MaterialTheme.typography.labelSmall,
                color = HeartyTextMuted
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            recentItems.forEach { song ->
                val isActive = currentPlayingSong?.id == song.id
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .applePressable(pressedScale = 0.96f, hapticOnClick = true) { onPlaySong(song) }
                ) {
                    AsyncImage(
                        model = song.thumbnailUrl,
                        contentDescription = song.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(artShape)
                            .background(HeartySurfaceLow)
                            .border(0.5.dp, HeartyOutline.copy(alpha = 0.3f), artShape)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isActive) HeartyAccent else HeartyText,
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
            repeat(3 - recentItems.size) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun RecommendedSection(
    recommendedSongs: List<Song>,
    currentPlayingSong: Song?,
    isPlaying: Boolean,
    onPlaySong: (Song) -> Unit
) {
    val songs = recommendedSongs.take(4)
    val thumbShape = RoundedCornerShape(4.dp)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.home_recommended),
            style = MaterialTheme.typography.headlineSmall,
            color = HeartyText
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            songs.forEachIndexed { index, song ->
                if (index > 0) {
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = HeartyOutline.copy(alpha = 0.3f)
                    )
                }
                val isActive = currentPlayingSong?.id == song.id
                val isSongPlaying = isActive && isPlaying
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .applePressable(pressedScale = 0.98f, hapticOnClick = true) { onPlaySong(song) }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AsyncImage(
                        model = song.thumbnailUrl,
                        contentDescription = song.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(thumbShape)
                            .background(HeartySurfaceLow)
                            .border(0.5.dp, HeartyOutline.copy(alpha = 0.3f), thumbShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = song.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isActive) HeartyAccent else HeartyText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buildAnnotatedString {
                                append("${song.artist} · ")
                                withStyle(SpanStyle(fontFeatureSettings = "tnum")) {
                                    append(song.formattedDuration)
                                }
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = HeartyTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSongPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isSongPlaying) {
                                stringResource(R.string.btn_pause)
                            } else {
                                stringResource(R.string.cd_play_song, song.title)
                            },
                            tint = HeartyTextMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }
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
            text = stringResource(R.string.home_browse),
            style = MaterialTheme.typography.headlineSmall,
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
