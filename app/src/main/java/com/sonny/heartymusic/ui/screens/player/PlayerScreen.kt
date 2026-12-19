package com.sonny.heartymusic.ui.screens.player

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.sonny.heartymusic.data.local.entity.PlaylistEntity
import com.sonny.heartymusic.data.model.Song
import com.sonny.heartymusic.data.repository.LyricLine
import com.sonny.heartymusic.data.repository.LyricsRepository
import com.sonny.heartymusic.player.PlayerState
import com.sonny.heartymusic.player.QueueState
import com.sonny.heartymusic.ui.theme.AppleGrabberPill
import com.sonny.heartymusic.ui.theme.AppleMotion
import com.sonny.heartymusic.ui.theme.FluidSheetContainer
import com.sonny.heartymusic.ui.theme.HeartyAccent
import com.sonny.heartymusic.ui.theme.HeartyBg
import com.sonny.heartymusic.ui.theme.HeartyHighlight
import com.sonny.heartymusic.ui.theme.HeartyOnAccent
import com.sonny.heartymusic.ui.theme.HeartyOutline
import com.sonny.heartymusic.ui.theme.HeartySurface
import com.sonny.heartymusic.ui.theme.HeartySurfaceLow
import com.sonny.heartymusic.ui.theme.HeartyText
import com.sonny.heartymusic.ui.theme.HeartyTextMuted
import com.sonny.heartymusic.ui.theme.applePressable
import com.sonny.heartymusic.ui.theme.rememberPrefersReducedMotion
import java.util.concurrent.TimeUnit
import kotlin.math.abs

@Composable
fun PlayerScreen(
    song: Song,
    playerState: PlayerState,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onDismiss: () -> Unit,
    onPrevious: () -> Unit = {},
    onNext: () -> Unit = {},
    onToggleShuffle: () -> Unit = {},
    onToggleRepeat: () -> Unit = {},
    onToggleFavorite: (Song) -> Unit = {},
    isShuffleActive: Boolean = false,
    isRepeatActive: Boolean = false,
    isFavorited: Boolean = false,
    lyricsRepository: LyricsRepository? = null,
    playlists: List<PlaylistEntity> = emptyList(),
    onAddToPlaylist: (playlistId: String, song: Song) -> Unit = { _, _ -> },
    onCreatePlaylistAndAddSong: (title: String, emoji: String, song: Song) -> Unit = { _, _, _ -> },
    queueState: QueueState = QueueState(),
    isLoadingMore: Boolean = false,
    queue: List<Song> = emptyList(),
    isAutoplay: Boolean = true,
    onToggleAutoplay: () -> Unit = {},
    onPlaySong: (Song) -> Unit = {},
    onPlayQueueItem: (Int) -> Unit = {},
    onPlayNext: (Int) -> Unit = {},
    onRemoveFromQueue: (Int) -> Unit = {},
    onClearQueue: () -> Unit = {},
    onApplyVibe: (String, String) -> Unit = { _, _ -> },
    favoriteSongIds: Set<String> = emptySet(),
    dragToDismissModifier: Modifier = Modifier,
    nestedScrollConnection: NestedScrollConnection? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val reducedMotion = rememberPrefersReducedMotion()
    var isLyricsExpanded by remember { mutableStateOf(false) }
    var isQueueExpanded by remember { mutableStateOf(false) }
    var showAddToPlaylistDialog by remember { mutableStateOf(false) }

    var lyrics by remember { mutableStateOf<List<LyricLine>>(emptyList()) }
    var isLoadingLyrics by remember { mutableStateOf(false) }

    LaunchedEffect(song.id, lyricsRepository) {
        if (lyricsRepository != null) {
            isLoadingLyrics = true
            lyrics = lyricsRepository.getLyrics(song.title, song.artist, song.durationSeconds)
            isLoadingLyrics = false
        }
    }

    var sliderPosition by remember { mutableFloatStateOf(0f) }
    var isDraggingSlider by remember { mutableStateOf(false) }
    var pendingSeekMs by remember { mutableStateOf<Long?>(null) }

    val durationMs = if (playerState.durationMs > 0) playerState.durationMs else (song.durationSeconds * 1000L).coerceAtLeast(1L)

    LaunchedEffect(playerState.currentPositionMs, playerState.isLoading) {
        pendingSeekMs?.let { target ->
            if (!playerState.isLoading && abs(playerState.currentPositionMs - target) < 1500L) {
                pendingSeekMs = null
            }
        }
    }

    val activePendingSeek = pendingSeekMs
    val currentPositionMs = when {
        isDraggingSlider -> (sliderPosition * durationMs).toLong()
        activePendingSeek != null -> activePendingSeek
        else -> playerState.currentPositionMs
    }

    // Lead time offset (+450ms) so lyrics highlight right on vocal attack instead of trailing half a second late
    val syncedPositionMs = currentPositionMs + 450L
    val activeLyricIndex = remember(syncedPositionMs, lyrics) {
        if (lyrics.isEmpty()) -1 else lyrics.indexOfLast { it.timeMs <= syncedPositionMs }
    }

    val backgroundBrush = Brush.verticalGradient(listOf(HeartySurface, HeartyBg))

    val artScale by animateFloatAsState(
        targetValue = if (playerState.isPlaying || reducedMotion) 1f else 0.92f,
        animationSpec = AppleMotion.SmoothSpringFloat,
        label = "albumArtScale"
    )

    BackHandler(enabled = isLyricsExpanded || isQueueExpanded) {
        if (isQueueExpanded) {
            isQueueExpanded = false
        } else if (isLyricsExpanded) {
            isLyricsExpanded = false
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .statusBarsPadding()
                .navigationBarsPadding()
                .then(nestedScrollConnection?.let { Modifier.nestedScroll(it) } ?: Modifier)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppleGrabberPill(modifier = dragToDismissModifier)

            // 1. Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(dragToDismissModifier)
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .applePressable(pressedScale = 0.88f, hapticOnClick = false, onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Minimize",
                        tint = HeartyText,
                        modifier = Modifier.size(28.dp)
                    )
                }

                val sourceTitle = playerState.sourceTitle
                Column(
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "PLAYING FROM",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.sp,
                        color = HeartyTextMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (!sourceTitle.isNullOrBlank()) sourceTitle else "Spotibai",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = HeartyText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .applePressable(pressedScale = 0.88f, hapticOnClick = false) {
                            showAddToPlaylistDialog = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                        contentDescription = "Add to playlist",
                        tint = HeartyText,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. Artwork
            AsyncImage(
                model = song.thumbnailUrl,
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .graphicsLayer {
                        scaleX = artScale
                        scaleY = artScale
                    }
                    .clip(MaterialTheme.shapes.medium)
                    .background(HeartySurfaceLow)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Title Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = HeartyText,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodyLarge,
                        color = HeartyTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .applePressable(pressedScale = 0.88f, hapticOnClick = true) {
                            val willBeFavorited = !isFavorited
                            onToggleFavorite(song)
                            Toast.makeText(
                                context,
                                if (willBeFavorited) "Added to Liked Songs" else "Removed from Liked Songs",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFavorited) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorited) HeartyAccent else HeartyTextMuted,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Scrubber
            Column(modifier = Modifier.fillMaxWidth()) {
                val progressFraction = if (durationMs > 0) {
                    (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                } else 0f

                Slider(
                    value = if (isDraggingSlider) sliderPosition else progressFraction,
                    onValueChange = {
                        isDraggingSlider = true
                        sliderPosition = it
                    },
                    onValueChangeFinished = {
                        val targetMs = (sliderPosition * durationMs).toLong()
                        pendingSeekMs = targetMs
                        isDraggingSlider = false
                        onSeekTo(targetMs)
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = HeartyHighlight,
                        activeTrackColor = HeartyAccent,
                        inactiveTrackColor = HeartyOutline
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatMs(currentPositionMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = HeartyTextMuted
                    )
                    Text(
                        text = "-${formatMs((durationMs - currentPositionMs).coerceAtLeast(0L))}",
                        style = MaterialTheme.typography.labelSmall,
                        color = HeartyTextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 5. Transport
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .applePressable(pressedScale = 0.88f, hapticOnClick = true, onClick = onToggleShuffle),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Shuffle",
                            tint = if (isShuffleActive) HeartyHighlight else HeartyTextMuted,
                            modifier = Modifier.size(22.dp)
                        )
                        if (isShuffleActive) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(HeartyHighlight)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .applePressable(pressedScale = 0.88f, hapticOnClick = true, onClick = onPrevious),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous",
                        tint = HeartyText,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .applePressable(
                            enabled = !playerState.isLoading,
                            pressedScale = 0.91f,
                            hapticOnClick = true,
                            onClick = onTogglePlayPause
                        )
                        .clip(CircleShape)
                        .background(HeartyAccent),
                    contentAlignment = Alignment.Center
                ) {
                    if (playerState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(30.dp),
                            color = HeartyOnAccent,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (playerState.isPlaying) "Pause" else "Play",
                            tint = HeartyOnAccent,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .applePressable(pressedScale = 0.88f, hapticOnClick = true, onClick = onNext),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        tint = HeartyText,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .applePressable(pressedScale = 0.88f, hapticOnClick = true, onClick = onToggleRepeat),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Repeat,
                            contentDescription = "Repeat",
                            tint = if (isRepeatActive) HeartyHighlight else HeartyTextMuted,
                            modifier = Modifier.size(22.dp)
                        )
                        if (isRepeatActive) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(HeartyHighlight)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 6. Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .applePressable(pressedScale = 0.88f, hapticOnClick = false) {
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Listening to \"${song.title}\" by ${song.artist} https://music.youtube.com/watch?v=${song.id}"
                                )
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Track"))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Share",
                        tint = HeartyTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .applePressable(pressedScale = 0.88f, hapticOnClick = false) {
                            isQueueExpanded = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = "Queue",
                        tint = if (isQueueExpanded) HeartyHighlight else HeartyTextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 7. Lyrics Preview Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .applePressable(pressedScale = 0.98f, hapticOnClick = false) {
                        isLyricsExpanded = true
                    }
                    .clip(MaterialTheme.shapes.medium)
                    .background(HeartySurface)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "LYRICS",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 1.sp,
                            color = HeartyTextMuted
                        )
                        if (lyrics.isNotEmpty()) {
                            Text(
                                text = "Synced",
                                style = MaterialTheme.typography.labelSmall,
                                color = HeartyAccent
                            )
                        }
                    }

                    Text(
                        text = "Expand",
                        style = MaterialTheme.typography.labelSmall,
                        color = HeartyTextMuted
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isLoadingLyrics) {
                    Text(
                        text = "Loading lyrics…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = HeartyTextMuted
                    )
                } else if (lyrics.isEmpty()) {
                    Text(
                        text = "No lyrics found for this song",
                        style = MaterialTheme.typography.bodyMedium,
                        color = HeartyTextMuted
                    )
                } else {
                    val prevLine = if (activeLyricIndex > 0) lyrics[activeLyricIndex - 1].text else ""
                    if (prevLine.isNotBlank()) {
                        Text(
                            text = prevLine,
                            style = MaterialTheme.typography.bodyMedium,
                            color = HeartyTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    val activeLine = if (activeLyricIndex in lyrics.indices) lyrics[activeLyricIndex].text else lyrics.first().text
                    Text(
                        text = activeLine,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = HeartyHighlight
                    )

                    val nextLine = if (activeLyricIndex + 1 in lyrics.indices) lyrics[activeLyricIndex + 1].text else ""
                    if (nextLine.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = nextLine,
                            style = MaterialTheme.typography.bodyMedium,
                            color = HeartyTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 8. Next-in-queue bar
            val next = queueState.upNext.firstOrNull()?.song
            if (next != null) {
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "NEXT IN QUEUE",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.sp,
                        color = HeartyTextMuted
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "${queueState.upNext.size} up next",
                        style = MaterialTheme.typography.labelSmall,
                        color = HeartyAccent
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .applePressable(pressedScale = 0.98f, hapticOnClick = false) {
                            isQueueExpanded = true
                        }
                        .clip(MaterialTheme.shapes.medium)
                        .background(HeartySurface)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AsyncImage(
                        model = next.thumbnailUrl,
                        contentDescription = next.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(HeartySurfaceLow)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = next.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = HeartyText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = next.artist,
                            style = MaterialTheme.typography.labelSmall,
                            color = HeartyTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = "Open queue",
                        tint = HeartyTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Expandable Full-Screen Lyrics View
        FluidSheetContainer(
            visible = isLyricsExpanded,
            onDismiss = { isLyricsExpanded = false }
        ) { dragHandleMod ->
            val listState = rememberLazyListState()

            LaunchedEffect(activeLyricIndex) {
                if (activeLyricIndex >= 0 && lyrics.isNotEmpty()) {
                    val targetIndex = (activeLyricIndex - 2).coerceAtLeast(0)
                    if (reducedMotion) {
                        listState.scrollToItem(targetIndex)
                    } else {
                        listState.animateScrollToItem(targetIndex)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(HeartyBg)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                AppleGrabberPill(modifier = dragHandleMod)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(dragHandleMod)
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .applePressable(pressedScale = 0.88f, hapticOnClick = false) {
                                isLyricsExpanded = false
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = HeartyText,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = song.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = HeartyText,
                            maxLines = 1,
                            modifier = Modifier.basicMarquee()
                        )
                        Text(
                            text = song.artist,
                            style = MaterialTheme.typography.labelSmall,
                            color = HeartyTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = "Lyrics",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = HeartyAccent,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isLoadingLyrics) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = HeartyAccent)
                    }
                } else if (lyrics.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No lyrics found for this song",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                            color = HeartyTextMuted
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        itemsIndexed(lyrics) { index, line ->
                            KaraokeLyricItem(
                                line = line,
                                isActive = index == activeLyricIndex,
                                isPast = index < activeLyricIndex,
                                onClick = { onSeekTo(line.timeMs) }
                            )
                        }
                    }
                }
            }
        }

        if (showAddToPlaylistDialog) {
            AddToPlaylistDialog(
                song = song,
                playlists = playlists,
                onSelectPlaylist = { playlist ->
                    onAddToPlaylist(playlist.id, song)
                    Toast.makeText(context, "Added to \"${playlist.title}\"", Toast.LENGTH_SHORT).show()
                    showAddToPlaylistDialog = false
                },
                onCreatePlaylistAndAdd = { title, emoji ->
                    onCreatePlaylistAndAddSong(title, emoji, song)
                    Toast.makeText(context, "Created \"$title\"", Toast.LENGTH_SHORT).show()
                    showAddToPlaylistDialog = false
                },
                onDismiss = { showAddToPlaylistDialog = false }
            )
        }

        // Expandable Full-Screen Queue View
        FluidSheetContainer(
            visible = isQueueExpanded,
            onDismiss = { isQueueExpanded = false }
        ) { dragHandleMod ->
            PlayerQueueSheet(
                song = song,
                playerState = playerState,
                queueState = queueState,
                isLoadingMore = isLoadingMore,
                isAutoplay = isAutoplay,
                isShuffleActive = isShuffleActive,
                isRepeatActive = isRepeatActive,
                favoriteSongIds = favoriteSongIds,
                lyrics = lyrics,
                activeLyricIndex = activeLyricIndex,
                onDismiss = { isQueueExpanded = false },
                onPlayQueueItem = onPlayQueueItem,
                onPlayNext = onPlayNext,
                onTogglePlayPause = onTogglePlayPause,
                onSeekTo = onSeekTo,
                onPrevious = onPrevious,
                onNext = onNext,
                onToggleShuffle = onToggleShuffle,
                onToggleRepeat = onToggleRepeat,
                onToggleAutoplay = onToggleAutoplay,
                onToggleFavorite = onToggleFavorite,
                onRemoveFromQueue = onRemoveFromQueue,
                onClearQueue = onClearQueue,
                onApplyVibe = onApplyVibe,
                dragHandleModifier = dragHandleMod
            )
        }
    }
}

private fun formatMs(ms: Long): String {
    val totalSeconds = TimeUnit.MILLISECONDS.toSeconds(ms).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%d:%02d", minutes, seconds)
}

@Composable
private fun KaraokeLyricItem(
    line: LyricLine,
    isActive: Boolean,
    isPast: Boolean,
    onClick: () -> Unit
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val targetScale by animateFloatAsState(
        targetValue = if (isActive && !reducedMotion) 1.03f else 1.0f,
        animationSpec = AppleMotion.SmoothSpringFloat,
        label = "lyricScale"
    )
    val textColor by animateColorAsState(
        targetValue = when {
            isActive -> HeartyHighlight
            isPast -> HeartyTextMuted.copy(alpha = 0.5f)
            else -> HeartyTextMuted
        },
        animationSpec = if (reducedMotion) tween(160) else spring(stiffness = 300f),
        label = "lyricTextColor"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = targetScale
                scaleY = targetScale
            }
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Text(
            text = line.text,
            fontSize = if (isActive) 18.sp else 16.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
            lineHeight = if (isActive) 25.sp else 22.sp
        )
    }
}

private val playlistEmojis = listOf("🎵", "🎧", "🎸", "🎹", "🎤", "🔥")

@Composable
private fun AddToPlaylistDialog(
    song: Song,
    playlists: List<PlaylistEntity>,
    onSelectPlaylist: (PlaylistEntity) -> Unit,
    onCreatePlaylistAndAdd: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var isCreatingNew by remember { mutableStateOf(playlists.isEmpty()) }
    var newTitle by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf("🎵") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = HeartySurface,
        shape = MaterialTheme.shapes.large,
        title = {
            Column {
                Text(
                    text = if (isCreatingNew) "New playlist" else "Add to playlist",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = HeartyText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${song.title} · ${song.artist}",
                    style = MaterialTheme.typography.labelSmall,
                    color = HeartyTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                if (isCreatingNew) {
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
                                        if (isSelected) Modifier.border(2.dp, HeartyAccent, RoundedCornerShape(10.dp))
                                        else Modifier
                                    )
                                    .clickable { selectedEmoji = emoji },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, fontSize = 18.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        placeholder = {
                            Text(
                                text = "Playlist name",
                                color = HeartyTextMuted,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = HeartySurfaceLow,
                            unfocusedContainerColor = HeartySurfaceLow,
                            focusedBorderColor = HeartyAccent,
                            unfocusedBorderColor = HeartyOutline,
                            focusedTextColor = HeartyText,
                            unfocusedTextColor = HeartyText,
                            cursorColor = HeartyAccent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .background(HeartySurfaceLow)
                            .clickable { isCreatingNew = true }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(HeartyAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = HeartyOnAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "New playlist",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = HeartyAccent
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    playlists.forEach { playlist ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .background(HeartySurfaceLow)
                                .clickable { onSelectPlaylist(playlist) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(HeartySurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = playlist.coverEmoji.ifEmpty { "🎵" },
                                    fontSize = 18.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = playlist.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = HeartyText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${playlist.songCount} songs",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HeartyTextMuted
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add to this playlist",
                                tint = HeartyAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        },
        confirmButton = {
            if (isCreatingNew) {
                Button(
                    onClick = {
                        val title = newTitle.trim()
                        if (title.isNotEmpty()) {
                            onCreatePlaylistAndAdd(title, selectedEmoji)
                        }
                    },
                    enabled = newTitle.trim().isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HeartyAccent,
                        contentColor = HeartyOnAccent,
                        disabledContainerColor = HeartyAccent.copy(alpha = 0.4f),
                        disabledContentColor = HeartyOnAccent.copy(alpha = 0.6f)
                    ),
                    shape = CircleShape
                ) {
                    Text(text = "Create", fontWeight = FontWeight.SemiBold)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    if (isCreatingNew && playlists.isNotEmpty()) {
                        isCreatingNew = false
                    } else {
                        onDismiss()
                    }
                }
            ) {
                Text(
                    text = if (isCreatingNew && playlists.isNotEmpty()) "Back" else "Cancel",
                    color = HeartyTextMuted,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}
