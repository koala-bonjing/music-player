package com.sonny.heartymusic.ui.screens.player

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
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
import com.sonny.heartymusic.ui.theme.HeartyOnAccent
import com.sonny.heartymusic.ui.theme.HeartyOutline
import com.sonny.heartymusic.ui.theme.HeartySurface
import com.sonny.heartymusic.ui.theme.HeartySurfaceLow
import com.sonny.heartymusic.ui.theme.HeartyText
import com.sonny.heartymusic.ui.theme.HeartyTextMuted
import com.sonny.heartymusic.ui.theme.applePressable
import com.sonny.heartymusic.ui.theme.rememberPrefersReducedMotion
import java.util.concurrent.TimeUnit

private enum class QueueTab { QUEUE, LYRICS, VIBES }

private data class StationPreset(
    val title: String,
    val query: String,
    val icon: ImageVector
)

private val StationPresets = listOf(
    StationPreset("Hip-Hop Radio", "hip hop rap radio mix songs", Icons.Rounded.Mic),
    StationPreset("Pop Rock", "pop rock alternative radio mix songs", Icons.Rounded.Bolt),
    StationPreset("2000s Throwback", "2000s throwback nostalgia songs playlist", Icons.Rounded.History),
    StationPreset("Lo-Fi Chill", "lo-fi chill beats playlist", Icons.Rounded.Headphones),
    StationPreset("Indie Acoustic", "indie acoustic chill playlist", Icons.Rounded.MusicNote),
    StationPreset("R&B Soul", "r&b soul radio mix songs", Icons.Rounded.GraphicEq)
)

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
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val reducedMotion = rememberPrefersReducedMotion()
    var selectedTab by remember { mutableStateOf(QueueTab.QUEUE) }

    val upNext = queueState.upNext

    val durationMs = if (playerState.durationMs > 0) playerState.durationMs else (song.durationSeconds * 1000L).coerceAtLeast(1L)
    val progressFraction = (playerState.currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)

    // Equalizer dancing bars animation (calm static fractions when reducedMotion is enabled)
    val eq1: Float
    val eq2: Float
    val eq3: Float
    if (reducedMotion) {
        eq1 = 0.45f
        eq2 = 0.75f
        eq3 = 0.55f
    } else {
        val eqTransition = rememberInfiniteTransition(label = "EqWave")
        val a1 by eqTransition.animateFloat(
            initialValue = 0.28f,
            targetValue = 0.93f,
            animationSpec = infiniteRepeatable(tween(380, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "eq1"
        )
        val a2 by eqTransition.animateFloat(
            initialValue = 0.86f,
            targetValue = 0.36f,
            animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "eq2"
        )
        val a3 by eqTransition.animateFloat(
            initialValue = 0.43f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(350, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "eq3"
        )
        eq1 = a1
        eq2 = a2
        eq3 = a3
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(HeartyBg)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(bottom = 72.dp)
        ) {
            AppleGrabberPill(modifier = dragHandleModifier)

            // Top Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(dragHandleModifier)
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .applePressable(pressedScale = 0.88f, hapticOnClick = false, onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Close Queue",
                        tint = HeartyText,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val sourceTitle = playerState.sourceTitle
                    Text(
                        text = "PLAYING FROM",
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
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = HeartyText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.size(48.dp))
            }

            // Pill Tabs (Queue, Lyrics, Vibes)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QueueTabPill(
                    label = "Queue (${upNext.size})",
                    selected = selectedTab == QueueTab.QUEUE,
                    onClick = { selectedTab = QueueTab.QUEUE },
                    modifier = Modifier.weight(1f)
                )
                QueueTabPill(
                    label = "Lyrics",
                    selected = selectedTab == QueueTab.LYRICS,
                    onClick = { selectedTab = QueueTab.LYRICS },
                    modifier = Modifier.weight(1f)
                )
                QueueTabPill(
                    label = "Vibes",
                    selected = selectedTab == QueueTab.VIBES,
                    onClick = { selectedTab = QueueTab.VIBES },
                    modifier = Modifier.weight(1f)
                )
            }

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(tween(150)) togetherWith fadeOut(tween(120))
                    } else {
                        val dir = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                        (slideInHorizontally(AppleMotion.SmoothSpringIntOffset) { dir * it / 4 } + fadeIn(tween(180))) togetherWith
                            (slideOutHorizontally(AppleMotion.SmoothSpringIntOffset) { -dir * it / 4 } + fadeOut(tween(140)))
                    }
                },
                label = "queueTabContent"
            ) { tab ->
                when (tab) {
                    QueueTab.QUEUE -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            // 1. "NOW PLAYING" Card
                            item {
                                NowPlayingCard(
                                    song = song,
                                    playerState = playerState,
                                    isFavorited = favoriteSongIds.contains(song.id),
                                    progressFraction = progressFraction,
                                    eq1 = eq1,
                                    eq2 = eq2,
                                    eq3 = eq3,
                                    onTogglePlayPause = onTogglePlayPause,
                                    onToggleFavorite = { onToggleFavorite(song) },
                                    onSeekTo = onSeekTo
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                            }

                            // 2. Section row: NEXT IN QUEUE + shuffle/repeat
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "NEXT IN QUEUE",
                                        style = MaterialTheme.typography.labelSmall,
                                        letterSpacing = 1.sp,
                                        color = HeartyTextMuted
                                    )

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .applePressable(pressedScale = 0.88f, hapticOnClick = true, onClick = onToggleShuffle),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Shuffle,
                                                contentDescription = "Shuffle",
                                                tint = if (isShuffleActive) HeartyHighlight else HeartyTextMuted,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .applePressable(pressedScale = 0.88f, hapticOnClick = true, onClick = onToggleRepeat),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Repeat,
                                                contentDescription = "Repeat",
                                                tint = if (isRepeatActive) HeartyHighlight else HeartyTextMuted,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // 3. Autoplay row + Clear queue
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable { onToggleAutoplay() }
                                    ) {
                                        Switch(
                                            checked = isAutoplay,
                                            onCheckedChange = { onToggleAutoplay() },
                                            colors = SwitchDefaults.colors(
                                                checkedTrackColor = HeartyAccent,
                                                checkedThumbColor = HeartyText,
                                                uncheckedTrackColor = HeartySurfaceLow,
                                                uncheckedThumbColor = HeartyTextMuted,
                                                uncheckedBorderColor = HeartyOutline
                                            ),
                                            modifier = Modifier.padding(end = 10.dp)
                                        )
                                        Text(
                                            text = "Autoplay",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = HeartyText
                                        )
                                    }

                                    TextButton(
                                        onClick = {
                                            onClearQueue()
                                            Toast.makeText(context, "Queue cleared", Toast.LENGTH_SHORT).show()
                                        }
                                    ) {
                                        Text(
                                            text = "Clear queue",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = HeartyAccent
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                            }

                            // 4. Queue Items
                            if (upNext.isEmpty() && !isLoadingMore) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 28.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "Queue is empty",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = HeartyText
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = if (isAutoplay) "Autoplay will add similar songs automatically" else "Turn on Autoplay to keep listening",
                                                style = MaterialTheme.typography.bodySmall,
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
                                    val queueIndex = queueState.currentIndex + 1 + i
                                    QueueSongRow(
                                        song = entry.song,
                                        isFavorited = favoriteSongIds.contains(entry.song.id),
                                        onPlay = { onPlayQueueItem(queueIndex) },
                                        onToggleFavorite = { onToggleFavorite(entry.song) },
                                        onPlayNext = if (i > 0) ({ onPlayNext(queueIndex) }) else null,
                                        onRemove = { onRemoveFromQueue(queueIndex) }
                                    )
                                }
                                if (isLoadingMore) {
                                    item(key = "loading_more") { LoadingMoreRow() }
                                }
                            }
                        }
                    }

                    QueueTab.LYRICS -> {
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

                        if (lyrics.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No lyrics found",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = HeartyTextMuted
                                )
                            }
                        } else {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 24.dp),
                                contentPadding = PaddingValues(vertical = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                itemsIndexed(lyrics) { idx, line ->
                                    val isCurrent = idx == activeLyricIndex
                                    Text(
                                        text = line.text,
                                        fontSize = if (isCurrent) 17.sp else 15.sp,
                                        fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (isCurrent) HeartyHighlight else HeartyTextMuted,
                                        lineHeight = 24.sp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSeekTo(line.timeMs) }
                                            .padding(vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    QueueTab.VIBES -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp),
                            contentPadding = PaddingValues(vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Text(
                                    text = "STATIONS",
                                    style = MaterialTheme.typography.labelSmall,
                                    letterSpacing = 1.sp,
                                    color = HeartyTextMuted,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }

                            itemsIndexed(StationPresets) { _, station ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(64.dp)
                                        .applePressable(pressedScale = 0.98f, hapticOnClick = true) {
                                            onApplyVibe(station.query, station.title)
                                            selectedTab = QueueTab.QUEUE
                                            Toast.makeText(context, "Playing ${station.title}", Toast.LENGTH_SHORT).show()
                                        }
                                        .clip(MaterialTheme.shapes.medium)
                                        .background(HeartySurfaceLow)
                                        .padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Icon(
                                        imageVector = station.icon,
                                        contentDescription = null,
                                        tint = HeartyAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = station.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = HeartyText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Anchored Mini Player Bar at Bottom
        AnchoredQueueMiniPlayer(
            song = song,
            playerState = playerState,
            progressFraction = progressFraction,
            onTogglePlayPause = onTogglePlayPause,
            onPrevious = onPrevious,
            onNext = onNext,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun QueueTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) HeartyAccent else HeartySurfaceLow,
        animationSpec = tween(180),
        label = "queueTabBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) HeartyOnAccent else HeartyTextMuted,
        animationSpec = tween(180),
        label = "queueTabFg"
    )

    Box(
        modifier = modifier
            .height(40.dp)
            .applePressable(pressedScale = 0.95f, hapticOnClick = true, onClick = onClick)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun NowPlayingCard(
    song: Song,
    playerState: PlayerState,
    isFavorited: Boolean,
    progressFraction: Float,
    eq1: Float,
    eq2: Float,
    eq3: Float,
    onTogglePlayPause: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSeekTo: (Long) -> Unit
) {
    val durationMs = if (playerState.durationMs > 0) playerState.durationMs else (song.durationSeconds * 1000L).coerceAtLeast(1L)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(HeartySurface)
            .padding(16.dp)
    ) {
        // Header Row: "● NOW PLAYING"
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(HeartyHighlight)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "NOW PLAYING",
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.sp,
                color = HeartyTextMuted
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Main Info Row: Artwork + Title/Artist + Heart & Play button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(HeartySurfaceLow)
            ) {
                AsyncImage(
                    model = song.thumbnailUrl,
                    contentDescription = song.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                if (playerState.isPlaying) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                            .background(HeartyBgDeep.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Box(modifier = Modifier.width(2.5.dp).height((eq1 * 14f).dp).background(HeartyHighlight, CircleShape))
                        Box(modifier = Modifier.width(2.5.dp).height((eq2 * 14f).dp).background(HeartyHighlight, CircleShape))
                        Box(modifier = Modifier.width(2.5.dp).height((eq3 * 14f).dp).background(HeartyHighlight, CircleShape))
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = HeartyText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = HeartyTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .applePressable(pressedScale = 0.88f, hapticOnClick = true, onClick = onToggleFavorite),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isFavorited) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorited) HeartyAccent else HeartyTextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .applePressable(pressedScale = 0.90f, hapticOnClick = true, onClick = onTogglePlayPause)
                    .clip(RoundedCornerShape(12.dp))
                    .background(HeartyAccent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (playerState.isPlaying) "Pause" else "Play",
                    tint = HeartyOnAccent,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        var dragFraction by remember { mutableStateOf<Float?>(null) }

        Slider(
            value = dragFraction ?: progressFraction,
            onValueChange = { dragFraction = it },
            onValueChangeFinished = {
                dragFraction?.let { onSeekTo((it * durationMs).toLong()) }
                dragFraction = null
            },
            colors = SliderDefaults.colors(
                thumbColor = HeartyHighlight,
                activeTrackColor = HeartyAccent,
                inactiveTrackColor = HeartyOutline
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatMs(playerState.currentPositionMs),
                style = MaterialTheme.typography.labelSmall,
                color = HeartyTextMuted
            )
            Text(
                text = formatMs(durationMs),
                style = MaterialTheme.typography.labelSmall,
                color = HeartyTextMuted
            )
        }
    }
}

@Composable
private fun QueueSongRow(
    song: Song,
    isFavorited: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPlayNext: (() -> Unit)?,
    onRemove: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .applePressable(pressedScale = 0.98f, hapticOnClick = false, onClick = onPlay)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = song.thumbnailUrl,
            contentDescription = song.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(48.dp)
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
            val mins = song.durationSeconds / 60
            val secs = song.durationSeconds % 60
            Text(
                text = "${song.artist} · $mins:${secs.toString().padStart(2, '0')}",
                style = MaterialTheme.typography.labelSmall,
                color = HeartyTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .size(36.dp)
                .applePressable(pressedScale = 0.88f, hapticOnClick = true, onClick = onToggleFavorite),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isFavorited) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = "Favorite",
                tint = if (isFavorited) HeartyAccent else HeartyTextMuted,
                modifier = Modifier.size(18.dp)
            )
        }

        Box {
            IconButton(
                onClick = { showMenu = true },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "Options",
                    tint = HeartyTextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Play now") },
                    onClick = {
                        showMenu = false
                        onPlay()
                    }
                )
                if (onPlayNext != null) {
                    DropdownMenuItem(
                        text = { Text("Play next") },
                        onClick = {
                            showMenu = false
                            onPlayNext()
                        }
                    )
                }
                DropdownMenuItem(
                    text = { Text("Remove from queue") },
                    onClick = {
                        showMenu = false
                        onRemove()
                    }
                )
            }
        }
    }
}

@Composable
private fun AnchoredQueueMiniPlayer(
    song: Song,
    playerState: PlayerState,
    progressFraction: Float,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(HeartyBgDeep.copy(alpha = 0.92f))
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.5.dp)
                .background(HeartyText.copy(alpha = 0.08f))
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(HeartyOutline)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progressFraction)
                    .height(2.dp)
                    .background(HeartyAccent)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = song.thumbnailUrl,
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(HeartySurfaceLow)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = HeartyText,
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

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .applePressable(pressedScale = 0.90f, hapticOnClick = true, onClick = onPrevious),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = "Previous",
                    tint = HeartyText,
                    modifier = Modifier.size(22.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .applePressable(pressedScale = 0.90f, hapticOnClick = true, onClick = onTogglePlayPause)
                    .clip(CircleShape)
                    .background(HeartyAccent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (playerState.isPlaying) "Pause" else "Play",
                    tint = HeartyOnAccent,
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .applePressable(pressedScale = 0.90f, hapticOnClick = true, onClick = onNext),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Next",
                    tint = HeartyText,
                    modifier = Modifier.size(22.dp)
                )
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
            text = "Loading more songs…",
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
