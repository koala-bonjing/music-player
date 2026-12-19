package com.sonny.heartymusic.ui.screens.player

import android.os.SystemClock
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.sonny.heartymusic.HeartyApp
import com.sonny.heartymusic.R
import com.sonny.heartymusic.data.model.Song
import com.sonny.heartymusic.data.repository.LyricLine
import com.sonny.heartymusic.player.PlayerState
import com.sonny.heartymusic.player.QueueState
import com.sonny.heartymusic.ui.theme.AppleGrabberPill
import com.sonny.heartymusic.ui.theme.AppleMotion
import com.sonny.heartymusic.ui.theme.HeartyAccent
import com.sonny.heartymusic.ui.theme.HeartyBg
import com.sonny.heartymusic.ui.theme.HeartyBgDeep
import com.sonny.heartymusic.ui.theme.HeartyHighlight
import com.sonny.heartymusic.ui.theme.HeartyMonoStyle
import com.sonny.heartymusic.ui.theme.HeartyOnPrimary
import com.sonny.heartymusic.ui.theme.HeartyOutline
import com.sonny.heartymusic.ui.theme.HeartyPrimary
import com.sonny.heartymusic.ui.theme.HeartySurface
import com.sonny.heartymusic.ui.theme.HeartySurfaceHighest
import com.sonny.heartymusic.ui.theme.HeartySurfaceLow
import com.sonny.heartymusic.ui.theme.HeartySurfaceMid
import com.sonny.heartymusic.ui.theme.HeartyText
import com.sonny.heartymusic.ui.theme.HeartyTextMuted
import com.sonny.heartymusic.ui.theme.applePressable
import com.sonny.heartymusic.ui.theme.rememberPrefersReducedMotion
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

@Suppress("UNUSED_PARAMETER")
@Composable
fun PlayerQueueSheet(
    song: Song,
    playerState: PlayerState,
    queueState: QueueState,
    isLoadingMore: Boolean,
    isAutoplay: Boolean,
    isShuffleActive: Boolean,
    isRepeatActive: Boolean,
    favoriteSongIds: Set<String>,
    lyrics: List<LyricLine>,
    activeLyricIndex: Int,
    onDismiss: () -> Unit,
    onPlayQueueItem: (Int) -> Unit,   // absolute index in the player's playlist
    onPlayNext: (Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleAutoplay: () -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
    onClearQueue: () -> Unit,
    onApplyVibe: (vibeQuery: String, vibeTitle: String) -> Unit = { _, _ -> },
    dragHandleModifier: Modifier = Modifier,
    nestedScrollConnection: NestedScrollConnection? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberPrefersReducedMotion()
    val playerManager = remember(context) {
        (context.applicationContext as? HeartyApp)?.container?.musicPlayerManager
    }

    val upNext = queueState.upNext
    val durationMs = if (playerState.durationMs > 0) {
        playerState.durationMs
    } else {
        (song.durationSeconds * 1000L).coerceAtLeast(1L)
    }
    val progressFraction = (playerState.currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HeartyBg)
            .statusBarsPadding()
    ) {
        AppleGrabberPill(modifier = dragHandleModifier)

        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(dragHandleModifier)
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .applePressable(pressedScale = 0.88f, hapticOnClick = false, onClick = onDismiss)
                    .clip(CircleShape)
                    .background(HeartySurface.copy(alpha = 0.8f))
                    .border(0.5.dp, HeartyOutline.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.cd_close_queue),
                    tint = HeartyText,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val sourceTitle = playerState.sourceTitle
                Text(
                    text = stringResource(R.string.player_playing_from_label),
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.sp,
                    color = HeartyTextMuted
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (!sourceTitle.isNullOrBlank()) {
                        sourceTitle
                    } else {
                        stringResource(R.string.queue_title_fallback)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = HeartyText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.size(40.dp))
        }

        // Unified Queue List
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .then(nestedScrollConnection?.let { Modifier.nestedScroll(it) } ?: Modifier)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp)
        ) {
            // 1. Now Playing Frosted Card
            item(key = "now_playing_card") {
                NowPlayingCard(
                    song = song,
                    playerState = playerState,
                    isFavorited = favoriteSongIds.contains(song.id),
                    reducedMotion = reducedMotion,
                    progressFraction = progressFraction,
                    onTogglePlayPause = onTogglePlayPause,
                    onToggleFavorite = { onToggleFavorite(song) },
                    onSeekTo = onSeekTo
                )
                Spacer(modifier = Modifier.height(20.dp))
            }

            // 2. Playing Next Header + Shuffle / Repeat Controls
            item(key = "playing_next_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.queue_playing_next),
                            style = MaterialTheme.typography.headlineSmall,
                            color = HeartyText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.queue_songs_count, upNext.size),
                            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                            color = HeartyTextMuted
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QueueControlPill(
                            onClick = onToggleShuffle,
                            content = {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = stringResource(R.string.cd_shuffle),
                                    tint = if (isShuffleActive) HeartyAccent else HeartyTextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                        QueueControlPill(
                            onClick = onToggleRepeat,
                            content = {
                                Icon(
                                    imageVector = Icons.Rounded.Repeat,
                                    contentDescription = stringResource(R.string.cd_repeat),
                                    tint = if (isRepeatActive) HeartyAccent else HeartyTextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // 3. iOS Autoplay Row + Clear Queue
            item(key = "autoplay_row") {
                val autoplayShape = RoundedCornerShape(16.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(autoplayShape)
                        .background(HeartySurfaceLow)
                        .border(0.5.dp, HeartyOutline.copy(alpha = 0.3f), autoplayShape)
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleAutoplay()
                            }
                            .padding(vertical = 4.dp)
                    ) {
                        IosAutoplaySwitch(
                            checked = isAutoplay,
                            reducedMotion = reducedMotion
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.radio_autoplay_title),
                            style = MaterialTheme.typography.labelLarge,
                            color = HeartyText
                        )
                    }

                    Text(
                        text = stringResource(R.string.queue_clear),
                        style = MaterialTheme.typography.labelLarge,
                        color = HeartyAccent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onClearQueue()
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.queue_cleared),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // 4. Unified Queue Items
            if (upNext.isEmpty() && !isLoadingMore) {
                item(key = "empty_queue") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = stringResource(R.string.queue_empty),
                                style = MaterialTheme.typography.titleMedium,
                                color = HeartyText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(
                                    if (isAutoplay) R.string.queue_empty_autoplay_on
                                    else R.string.queue_empty_autoplay_off
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = HeartyTextMuted
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = upNext,
                    key = { _, entry -> entry.key },
                    contentType = { _, _ -> "queue_song" }
                ) { i, entry ->
                    val currentAbsoluteIndex = queueState.currentIndex + 1 + i
                    val minAbsoluteIndex = queueState.currentIndex + 1
                    val maxAbsoluteIndex = queueState.currentIndex + upNext.size

                    QueueSongRow(
                        entryKey = entry.key,
                        song = entry.song,
                        currentAbsoluteIndex = currentAbsoluteIndex,
                        minAbsoluteIndex = minAbsoluteIndex,
                        maxAbsoluteIndex = maxAbsoluteIndex,
                        showDivider = i > 0,
                        reducedMotion = reducedMotion,
                        onPlay = { onPlayQueueItem(currentAbsoluteIndex) },
                        onPlayNext = if (i > 0) ({ onPlayNext(currentAbsoluteIndex) }) else null,
                        onRemove = { onRemoveFromQueue(currentAbsoluteIndex) },
                        onMoveItem = { fromAbs, toAbs ->
                            playerManager?.moveQueueItem(fromAbs, toAbs)
                        }
                    )
                }
                if (isLoadingMore) {
                    item(key = "loading_more") { LoadingMoreRow() }
                }
            }
        }
    }
}

@Composable
private fun QueueControlPill(
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .applePressable(pressedScale = 0.88f, hapticOnClick = true, onClick = onClick)
            .clip(CircleShape)
            .background(HeartySurfaceLow)
            .border(0.5.dp, HeartyOutline.copy(alpha = 0.4f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun IosAutoplaySwitch(
    checked: Boolean,
    reducedMotion: Boolean
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) HeartyPrimary else HeartySurfaceHighest,
        animationSpec = if (reducedMotion) snap() else tween(180),
        label = "autoplayTrackColor"
    )
    val thumbProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = if (reducedMotion) snap() else AppleMotion.SnappySpringFloat,
        label = "autoplayThumbProgress"
    )
    val density = LocalDensity.current

    Box(
        modifier = Modifier
            .width(44.dp)
            .height(24.dp)
            .clip(CircleShape)
            .background(trackColor),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset {
                    val xPx = with(density) { (4.dp + 20.dp * thumbProgress).toPx() }
                    IntOffset(xPx.roundToInt(), 0)
                }
                .size(16.dp)
                .clip(CircleShape)
                .background(HeartyOnPrimary)
        )
    }
}

@Composable
private fun NowPlayingCard(
    song: Song,
    playerState: PlayerState,
    isFavorited: Boolean,
    reducedMotion: Boolean,
    progressFraction: Float,
    onTogglePlayPause: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSeekTo: (Long) -> Unit
) {
    val durationMs = if (playerState.durationMs > 0) {
        playerState.durationMs
    } else {
        (song.durationSeconds * 1000L).coerceAtLeast(1L)
    }
    val cardShape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(HeartySurfaceLow)
            .border(0.5.dp, HeartyOutline.copy(alpha = 0.4f), cardShape)
            .padding(16.dp)
    ) {
        // Main Info Row: Artwork + NOW PLAYING/Title/Artist + Favorite & Play/Pause
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(HeartySurface)
            ) {
                AsyncImage(
                    model = song.thumbnailUrl,
                    contentDescription = song.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                if (playerState.isPlaying) {
                    EqualizerBars(
                        reducedMotion = reducedMotion,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.player_now_playing_label),
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 0.8.sp,
                    color = HeartyAccent
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = HeartyText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = HeartyTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            val heartScale = remember { Animatable(1f) }
            var wasFavorited by remember(song.id) { mutableStateOf(isFavorited) }
            LaunchedEffect(isFavorited) {
                if (isFavorited != wasFavorited) {
                    wasFavorited = isFavorited
                    if (isFavorited && !reducedMotion) {
                        heartScale.snapTo(1.28f)
                        heartScale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 500f))
                    }
                }
            }
            val heartTint by animateColorAsState(
                targetValue = if (isFavorited) HeartyAccent else HeartyTextMuted,
                animationSpec = if (reducedMotion) snap() else tween(180),
                label = "queueHeartTint"
            )
            val heartBg by animateColorAsState(
                targetValue = if (isFavorited) HeartyAccent.copy(alpha = 0.16f) else Color.Transparent,
                animationSpec = if (reducedMotion) snap() else tween(180),
                label = "queueHeartBg"
            )

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .applePressable(pressedScale = 0.88f, hapticOnClick = true, onClick = onToggleFavorite)
                    .clip(CircleShape)
                    .background(heartBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isFavorited) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = stringResource(R.string.cd_favorite),
                    tint = heartTint,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer {
                            scaleX = heartScale.value
                            scaleY = heartScale.value
                        }
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .applePressable(pressedScale = 0.90f, hapticOnClick = true, onClick = onTogglePlayPause)
                    .clip(CircleShape)
                    .background(HeartyText),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = playerState.isPlaying,
                    transitionSpec = {
                        if (reducedMotion) {
                            fadeIn(AppleMotion.ReducedFadeSpec) togetherWith fadeOut(AppleMotion.ReducedFadeSpec)
                        } else {
                            (scaleIn(initialScale = 0.72f, animationSpec = tween(140)) + fadeIn(tween(140)))
                                .togetherWith(scaleOut(targetScale = 0.72f, animationSpec = tween(110)) + fadeOut(tween(110)))
                        }
                    },
                    label = "queuePlayPauseIcon"
                ) { playing ->
                    Icon(
                        imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(
                            if (playing) R.string.btn_pause else R.string.btn_play
                        ),
                        tint = HeartyBg,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        var dragFraction by remember(song.id) { mutableStateOf<Float?>(null) }
        val activeFraction = dragFraction ?: progressFraction
        val displayedPositionMs = (activeFraction * durationMs).toLong()

        Slider(
            value = activeFraction,
            onValueChange = { dragFraction = it },
            onValueChangeFinished = {
                dragFraction?.let { onSeekTo((it * durationMs).toLong()) }
                dragFraction = null
            },
            colors = SliderDefaults.colors(
                thumbColor = HeartyText,
                activeTrackColor = HeartyText,
                inactiveTrackColor = HeartySurfaceHighest
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatMs(displayedPositionMs),
                style = HeartyMonoStyle
            )
            Text(
                text = formatMs(durationMs),
                style = HeartyMonoStyle
            )
        }
    }
}

@Composable
private fun EqualizerBars(
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val a1: State<Float>?
    val a2: State<Float>?
    val a3: State<Float>?
    if (reducedMotion) {
        a1 = null
        a2 = null
        a3 = null
    } else {
        val eqTransition = rememberInfiniteTransition(label = "EqWave")
        a1 = eqTransition.animateFloat(
            initialValue = 0.28f,
            targetValue = 0.93f,
            animationSpec = infiniteRepeatable(tween(380, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "eq1"
        )
        a2 = eqTransition.animateFloat(
            initialValue = 0.86f,
            targetValue = 0.36f,
            animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "eq2"
        )
        a3 = eqTransition.animateFloat(
            initialValue = 0.43f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(350, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "eq3"
        )
    }

    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier
            .background(HeartyBgDeep.copy(alpha = 0.75f), RoundedCornerShape(3.dp))
            .padding(horizontal = 3.dp, vertical = 2.dp)
    ) {
        val bars = listOf(
            0.45f to a1,
            0.75f to a2,
            0.55f to a3
        )
        bars.forEach { (staticFrac, animState) ->
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(12.dp)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0.5f, 1f)
                        scaleY = if (reducedMotion) staticFrac else (animState?.value ?: staticFrac)
                    }
                    .background(HeartyHighlight, CircleShape)
            )
        }
    }
}

@Composable
private fun QueueSongRow(
    entryKey: Long,
    song: Song,
    currentAbsoluteIndex: Int,
    minAbsoluteIndex: Int,
    maxAbsoluteIndex: Int,
    showDivider: Boolean,
    reducedMotion: Boolean,
    onPlay: () -> Unit,
    onPlayNext: (() -> Unit)?,
    onRemove: () -> Unit,
    onMoveItem: (fromAbs: Int, toAbs: Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val fallbackRowHeightPx = remember(density) { with(density) { 64.dp.toPx() } }

    var rowHeightPx by remember { mutableFloatStateOf(0f) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var lastLongPressMs by remember { mutableLongStateOf(0L) }

    val latestAbsIndex by rememberUpdatedState(currentAbsoluteIndex)
    val latestMinAbs by rememberUpdatedState(minAbsoluteIndex)
    val latestMaxAbs by rememberUpdatedState(maxAbsoluteIndex)
    val latestOnMove by rememberUpdatedState(onMoveItem)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(if (isDragging) 1f else 0f)
            .graphicsLayer {
                translationY = dragOffsetY
                val scale = if (isDragging && !reducedMotion) 1.03f else 1f
                scaleX = scale
                scaleY = scale
            }
            .onSizeChanged { rowHeightPx = it.height.toFloat() }
            .then(
                if (isDragging) {
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(HeartySurfaceMid)
                } else {
                    Modifier
                }
            )
    ) {
        if (showDivider && !isDragging) {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = HeartyOutline.copy(alpha = 0.3f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .applePressable(pressedScale = 0.98f, hapticOnClick = false, onClick = onPlay)
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = song.thumbnailUrl,
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(HeartySurfaceLow)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = HeartyText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${song.artist} · ${song.formattedDuration}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = HeartyTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            if (SystemClock.uptimeMillis() - lastLongPressMs > 250L) {
                                showMenu = true
                            }
                        }
                        .pointerInput(entryKey) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = {
                                    isDragging = true
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragOffsetY += dragAmount.y
                                    val effectiveHeight = if (rowHeightPx > 0f) rowHeightPx else fallbackRowHeightPx
                                    val threshold = effectiveHeight * 0.65f
                                    var fromAbs = latestAbsIndex

                                    while (dragOffsetY > threshold && fromAbs < latestMaxAbs) {
                                        val toAbs = fromAbs + 1
                                        latestOnMove(fromAbs, toAbs)
                                        dragOffsetY -= effectiveHeight
                                        fromAbs = toAbs
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    while (dragOffsetY < -threshold && fromAbs > latestMinAbs) {
                                        val toAbs = fromAbs - 1
                                        latestOnMove(fromAbs, toAbs)
                                        dragOffsetY += effectiveHeight
                                        fromAbs = toAbs
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                },
                                onDragEnd = {
                                    isDragging = false
                                    dragOffsetY = 0f
                                    lastLongPressMs = SystemClock.uptimeMillis()
                                },
                                onDragCancel = {
                                    isDragging = false
                                    dragOffsetY = 0f
                                    lastLongPressMs = SystemClock.uptimeMillis()
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DragHandle,
                        contentDescription = stringResource(R.string.cd_reorder_track, song.title),
                        tint = HeartyTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    containerColor = HeartySurface
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.action_play_now),
                                color = HeartyText
                            )
                        },
                        onClick = {
                            showMenu = false
                            onPlay()
                        }
                    )
                    if (onPlayNext != null) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(R.string.action_play_next),
                                    color = HeartyText
                                )
                            },
                            onClick = {
                                showMenu = false
                                onPlayNext()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.queue_remove),
                                color = HeartyText
                            )
                        },
                        onClick = {
                            showMenu = false
                            onRemove()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingMoreRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(16.dp),
            strokeWidth = 2.dp,
            color = HeartyAccent
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.queue_loading_more),
            style = MaterialTheme.typography.labelSmall,
            color = HeartyTextMuted
        )
    }
}

private fun formatMs(ms: Long): String {
    val totalSeconds = TimeUnit.MILLISECONDS.toSeconds(ms).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%d:%02d", minutes, seconds)
}
