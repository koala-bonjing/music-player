package com.sonny.heartymusic.ui.screens.library

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.sonny.heartymusic.data.local.entity.PlaylistEntity
import com.sonny.heartymusic.data.model.Song
import com.sonny.heartymusic.ui.theme.AppleMotion
import com.sonny.heartymusic.ui.theme.HeartyAccent
import com.sonny.heartymusic.ui.theme.HeartyBg
import com.sonny.heartymusic.ui.theme.HeartyError
import com.sonny.heartymusic.ui.theme.HeartyOnAccent
import com.sonny.heartymusic.ui.theme.HeartyOutline
import com.sonny.heartymusic.ui.theme.HeartySurface
import com.sonny.heartymusic.ui.theme.HeartySurfaceLow
import com.sonny.heartymusic.ui.theme.HeartyText
import com.sonny.heartymusic.ui.theme.HeartyTextMuted
import com.sonny.heartymusic.ui.theme.applePressable
import com.sonny.heartymusic.ui.theme.rememberPrefersReducedMotion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val playlistEmojis = listOf("🎵", "🎧", "🎸", "🎹", "🎤", "🔥")

private sealed interface LibraryViewMode {
    data object Root : LibraryViewMode
    data object LikedSongs : LibraryViewMode
    data class Playlist(val id: String) : LibraryViewMode
}

@Composable
fun LibraryScreen(
    favorites: List<Song> = emptyList(),
    playlists: List<PlaylistEntity> = emptyList(),
    onCreatePlaylist: (String, String) -> Unit = { _, _ -> },
    onPlaySong: (Song) -> Unit = {},
    getPlaylistSongs: (String) -> Flow<List<Song>> = { emptyFlow() },
    onDeletePlaylist: (String) -> Unit = {},
    onRemoveSongFromPlaylist: (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp
) {
    var isCreatingPlaylist by remember { mutableStateOf(false) }
    var viewMode by remember { mutableStateOf<LibraryViewMode>(LibraryViewMode.Root) }
    val reducedMotion = rememberPrefersReducedMotion()

    LaunchedEffect(playlists, viewMode) {
        val current = viewMode
        if (current is LibraryViewMode.Playlist && playlists.none { it.id == current.id }) {
            viewMode = LibraryViewMode.Root
        }
    }

    BackHandler(enabled = viewMode != LibraryViewMode.Root) {
        viewMode = LibraryViewMode.Root
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HeartyBg)
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp)
    ) {
        AnimatedContent(
            targetState = viewMode,
            transitionSpec = {
                if (reducedMotion) {
                    fadeIn(tween(160)) togetherWith fadeOut(tween(120))
                } else if (targetState != LibraryViewMode.Root) {
                    (slideInHorizontally(AppleMotion.SmoothSpringIntOffset) { it } + fadeIn(tween(180)))
                        .togetherWith(slideOutHorizontally(AppleMotion.SmoothSpringIntOffset) { -it / 4 } + fadeOut(tween(140)))
                } else {
                    (slideInHorizontally(AppleMotion.SmoothSpringIntOffset) { -it / 4 } + fadeIn(tween(180)))
                        .togetherWith(slideOutHorizontally(AppleMotion.SmoothSpringIntOffset) { it } + fadeOut(tween(140)))
                }
            },
            label = "libraryViewMode",
            modifier = Modifier.fillMaxSize()
        ) { mode ->
            when (mode) {
                LibraryViewMode.LikedSongs -> {
                    LikedSongsDetailView(
                        favorites = favorites,
                        bottomContentPadding = bottomContentPadding,
                        onBack = { viewMode = LibraryViewMode.Root },
                        onSongClick = onPlaySong
                    )
                }
                is LibraryViewMode.Playlist -> {
                    val playlist = playlists.find { it.id == mode.id }
                    if (playlist != null) {
                        val playlistSongs by remember(playlist.id) { getPlaylistSongs(playlist.id) }.collectAsState(initial = emptyList())
                        PlaylistDetailView(
                            playlist = playlist,
                            songs = playlistSongs,
                            bottomContentPadding = bottomContentPadding,
                            onBack = { viewMode = LibraryViewMode.Root },
                            onSongClick = onPlaySong,
                            onRemoveSong = { songId -> onRemoveSongFromPlaylist(playlist.id, songId) }
                        )
                    }
                }
                LibraryViewMode.Root -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Library",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = HeartyText,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .applePressable(pressedScale = 0.88f, hapticOnClick = true) { isCreatingPlaylist = true }
                                    .clip(CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Create playlist",
                                    tint = HeartyAccent
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 24.dp + bottomContentPadding)
                        ) {
                            item {
                                LikedSongsCard(
                                    count = favorites.size,
                                    onClick = { viewMode = LibraryViewMode.LikedSongs }
                                )
                            }

                            item {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Playlists",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = HeartyText
                                )
                            }

                            if (playlists.isEmpty()) {
                                item {
                                    Text(
                                        text = "No playlists yet. Tap + to create one.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = HeartyTextMuted
                                    )
                                }
                            } else {
                                items(playlists, key = { it.id }) { playlist ->
                                    SwipeToRevealDeleteRow(
                                        onDelete = { onDeletePlaylist(playlist.id) }
                                    ) {
                                        PlaylistItemRow(
                                            playlist = playlist,
                                            onClick = { viewMode = LibraryViewMode.Playlist(playlist.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (isCreatingPlaylist) {
        CreatePlaylistDialog(
            onDismiss = { isCreatingPlaylist = false },
            onConfirm = { title, emoji ->
                onCreatePlaylist(title, emoji)
                isCreatingPlaylist = false
            }
        )
    }
}

@Composable
private fun LikedSongsCard(
    count: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .applePressable(pressedScale = 0.97f, onClick = onClick)
            .clip(MaterialTheme.shapes.medium)
            .background(HeartySurface)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(HeartyAccent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = "Liked Songs",
                tint = HeartyOnAccent,
                modifier = Modifier.size(26.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Liked Songs",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = HeartyText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "$count ${if (count == 1) "song" else "songs"}",
                style = MaterialTheme.typography.bodyMedium,
                color = HeartyTextMuted
            )
        }

        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = HeartyTextMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun PlaylistItemRow(
    playlist: PlaylistEntity,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .applePressable(pressedScale = 0.98f, onClick = onClick)
            .clip(MaterialTheme.shapes.medium)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(HeartySurfaceLow),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = playlist.coverEmoji.ifEmpty { "🎵" },
                fontSize = 22.sp
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = playlist.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = HeartyText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${playlist.songCount} ${if (playlist.songCount == 1) "song" else "songs"}",
                style = MaterialTheme.typography.bodyMedium,
                color = HeartyTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = HeartyTextMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun LikedSongsDetailView(
    favorites: List<Song>,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onSongClick: (Song) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .applePressable(pressedScale = 0.88f, hapticOnClick = true, onClick = onBack)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = HeartyText
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(HeartyAccent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = HeartyOnAccent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Liked Songs",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = HeartyText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${favorites.size} ${if (favorites.size == 1) "song" else "songs"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = HeartyTextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (favorites.isEmpty()) {
            Text(
                text = "No liked songs yet. Tap the heart on any song to save it.",
                style = MaterialTheme.typography.bodyMedium,
                color = HeartyTextMuted,
                modifier = Modifier.padding(top = 12.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp + bottomContentPadding)
            ) {
                items(favorites, key = { it.id }) { song ->
                    LibrarySongRow(song = song, onClick = { onSongClick(song) })
                }
            }
        }
    }
}

@Composable
private fun PlaylistDetailView(
    playlist: PlaylistEntity,
    songs: List<Song>,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onSongClick: (Song) -> Unit,
    onRemoveSong: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .applePressable(pressedScale = 0.88f, hapticOnClick = true, onClick = onBack)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = HeartyText
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(HeartySurfaceLow),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = playlist.coverEmoji.ifEmpty { "🎵" },
                    fontSize = 20.sp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playlist.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = HeartyText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${songs.size} ${if (songs.size == 1) "song" else "songs"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = HeartyTextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (songs.isEmpty()) {
            Text(
                text = "No songs in this playlist yet. Add songs from the player.",
                style = MaterialTheme.typography.bodyMedium,
                color = HeartyTextMuted,
                modifier = Modifier.padding(top = 12.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp + bottomContentPadding)
            ) {
                items(songs, key = { it.id }) { song ->
                    SwipeToRevealDeleteRow(
                        onDelete = { onRemoveSong(song.id) }
                    ) {
                        LibrarySongRow(song = song, onClick = { onSongClick(song) })
                    }
                }
            }
        }
    }
}

@Composable
private fun SwipeToRevealDeleteRow(
    onDelete: () -> Unit,
    content: @Composable () -> Unit
) {
    val revealWidthDp = 68.dp
    val revealWidthPx = with(LocalDensity.current) { revealWidthDp.toPx() }
    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberPrefersReducedMotion()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(12.dp))
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(revealWidthDp)
                .fillMaxHeight()
                .background(HeartyError)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    scope.launch { offsetX.snapTo(0f) }
                    onDelete()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Delete,
                contentDescription = "Delete",
                tint = HeartyText
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .background(HeartyBg)
                .pointerInput(revealWidthPx, reducedMotion) {
                    val velocityTracker = VelocityTracker()
                    var rawOffsetX = 0f
                    var crossedThreshold = false
                    detectHorizontalDragGestures(
                        onDragStart = {
                            scope.launch { offsetX.stop() }
                            velocityTracker.resetTracking()
                            rawOffsetX = offsetX.value
                            crossedThreshold = rawOffsetX <= -revealWidthPx * 0.5f
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            rawOffsetX += dragAmount
                            velocityTracker.addPosition(change.uptimeMillis, Offset(rawOffsetX, 0f))
                            val effectiveX = when {
                                rawOffsetX > 0f -> AppleMotion.rubberband(rawOffsetX, revealWidthPx, constant = 0.35f)
                                rawOffsetX < -revealWidthPx -> -revealWidthPx + AppleMotion.rubberband(rawOffsetX + revealWidthPx, revealWidthPx, constant = 0.45f)
                                else -> rawOffsetX
                            }
                            val nowCrossed = effectiveX <= -revealWidthPx * 0.5f
                            if (nowCrossed && !crossedThreshold) {
                                crossedThreshold = true
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            } else if (!nowCrossed && crossedThreshold) {
                                crossedThreshold = false
                            }
                            scope.launch { offsetX.snapTo(effectiveX) }
                        },
                        onDragEnd = {
                            val velocityX = velocityTracker.calculateVelocity().x
                            val projectedX = offsetX.value + AppleMotion.project(velocityX, decelerationRate = 0.99f)
                            val target = if (projectedX <= -revealWidthPx * 0.45f) -revealWidthPx else 0f
                            scope.launch {
                                offsetX.animateTo(
                                    targetValue = target,
                                    animationSpec = if (reducedMotion) AppleMotion.ReducedFadeSpec else AppleMotion.MomentumSpringFloat,
                                    initialVelocity = if (reducedMotion) 0f else velocityX
                                )
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                offsetX.animateTo(
                                    targetValue = 0f,
                                    animationSpec = if (reducedMotion) AppleMotion.ReducedFadeSpec else AppleMotion.SmoothSpringFloat
                                )
                            }
                        }
                    )
                }
        ) {
            content()
        }
    }
}

@Composable
private fun LibrarySongRow(
    song: Song,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .applePressable(pressedScale = 0.98f, hapticOnClick = true, onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = song.thumbnailUrl,
            contentDescription = song.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(HeartySurfaceLow)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.bodyLarge,
                color = HeartyText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${song.artist} · ${song.formattedDuration}",
                style = MaterialTheme.typography.labelSmall,
                color = HeartyTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = "Play",
            tint = HeartyTextMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun CreatePlaylistDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, emoji: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf("🎵") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = HeartySurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "New playlist",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = HeartyText
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    playlistEmojis.forEach { emoji ->
                        val isSelected = emoji == selectedEmoji
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(HeartySurfaceLow)
                                .then(
                                    if (isSelected) {
                                        Modifier.border(2.dp, HeartyAccent, RoundedCornerShape(10.dp))
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { selectedEmoji = emoji },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = emoji, fontSize = 18.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = {
                        Text(
                            text = "Playlist name",
                            style = MaterialTheme.typography.bodyMedium,
                            color = HeartyTextMuted
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = HeartySurfaceLow,
                        unfocusedContainerColor = HeartySurfaceLow,
                        focusedTextColor = HeartyText,
                        unfocusedTextColor = HeartyText,
                        cursorColor = HeartyAccent,
                        focusedBorderColor = HeartyAccent,
                        unfocusedBorderColor = HeartyOutline
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(title.trim(), selectedEmoji)
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text(
                    text = "Create",
                    color = if (title.isNotBlank()) HeartyAccent else HeartyTextMuted,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    color = HeartyTextMuted
                )
            }
        }
    )
}
