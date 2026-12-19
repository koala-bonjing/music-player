package com.sonny.heartymusic.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sonny.heartymusic.HeartyApp
import com.sonny.heartymusic.ui.components.MiniPlayerBar
import com.sonny.heartymusic.ui.screens.home.HomeScreen
import com.sonny.heartymusic.ui.screens.library.LibraryScreen
import com.sonny.heartymusic.ui.screens.player.PlayerScreen
import com.sonny.heartymusic.ui.screens.search.SearchScreen
import com.sonny.heartymusic.ui.screens.search.SearchViewModel
import com.sonny.heartymusic.ui.theme.AppleMotion
import com.sonny.heartymusic.ui.theme.AppleScrollEdgeFade
import com.sonny.heartymusic.ui.theme.HeartyAccent
import com.sonny.heartymusic.ui.theme.HeartyBg
import com.sonny.heartymusic.ui.theme.HeartyOutline
import com.sonny.heartymusic.ui.theme.HeartySurface
import com.sonny.heartymusic.ui.theme.HeartySurfaceHighest
import com.sonny.heartymusic.ui.theme.HeartyTextMuted
import com.sonny.heartymusic.ui.theme.applePressable
import com.sonny.heartymusic.ui.theme.rememberPrefersReducedMotion
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

private val bottomNavItems = listOf(
    Screen.Home,
    Screen.Search,
    Screen.Library
)

@Composable
fun HeartyMainScreen(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val app = context.applicationContext as HeartyApp

    val searchViewModel: SearchViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SearchViewModel(
                    app.container.musicRepository,
                    app.container.musicPlayerManager
                ) as T
            }
        }
    )

    val playerState by app.container.musicPlayerManager.playerState.collectAsState()
    val favoriteIds by app.container.musicPlayerManager.favoriteSongIds.collectAsState()
    val isShuffleActive by app.container.musicPlayerManager.isShuffleMode.collectAsState()
    val isRepeatActive by app.container.musicPlayerManager.isRepeatMode.collectAsState()
    val queue by app.container.musicPlayerManager.queue.collectAsState()
    val queueState by app.container.musicPlayerManager.queueState.collectAsState()
    val isLoadingMore by app.container.musicPlayerManager.isLoadingMore.collectAsState()
    val isAutoplay by app.container.musicPlayerManager.isAutoplay.collectAsState()

    val favorites by app.container.libraryRepository.favorites.collectAsState(initial = emptyList())
    val recentHistory by app.container.libraryRepository.recentHistory.collectAsState(initial = emptyList())
    val playlists by app.container.libraryRepository.playlists.collectAsState(initial = emptyList())

    val coroutineScope = rememberCoroutineScope()
    val reducedMotion = rememberPrefersReducedMotion()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Home.route

    val currentSong = playerState.currentSong
    var screenHeightPx by remember { mutableFloatStateOf(0f) }
    var bottomChromeHeightPx by remember { mutableIntStateOf(0) }
    val bottomContentPadding = with(density) { bottomChromeHeightPx.toDp() }

    val playerProgress = remember { Animatable(0f) }
    var isPlayerTargetExpanded by remember { mutableStateOf(false) }

    fun settlePlayer(expand: Boolean, velocityPxPerSec: Float = 0f, useMomentum: Boolean = false) {
        isPlayerTargetExpanded = expand
        val target = if (expand) 1f else 0f
        coroutineScope.launch {
            if (reducedMotion) {
                playerProgress.animateTo(target, AppleMotion.ReducedFadeSpec)
            } else if (useMomentum) {
                val initialVelocity = if (screenHeightPx > 0f) -velocityPxPerSec / screenHeightPx else 0f
                playerProgress.animateTo(
                    targetValue = target,
                    animationSpec = AppleMotion.MomentumSpringFloat,
                    initialVelocity = initialVelocity
                )
            } else {
                playerProgress.animateTo(target, AppleMotion.SmoothSpringFloat)
            }
        }
    }

    LaunchedEffect(currentSong == null) {
        if (currentSong == null) {
            playerProgress.snapTo(0f)
            isPlayerTargetExpanded = false
        }
    }

    val miniPlayerDragModifier = Modifier.pointerInput(screenHeightPx, reducedMotion) {
        if (screenHeightPx <= 0f) return@pointerInput
        val velocityTracker = VelocityTracker()
        var rawOffsetPx = screenHeightPx
        detectVerticalDragGestures(
            onDragStart = {
                coroutineScope.launch { playerProgress.stop() }
                velocityTracker.resetTracking()
                rawOffsetPx = (1f - playerProgress.value) * screenHeightPx
            },
            onVerticalDrag = { change, dragAmount ->
                if (playerProgress.value <= 0f && dragAmount > 0f && rawOffsetPx >= screenHeightPx) {
                    return@detectVerticalDragGestures
                }
                change.consume()
                rawOffsetPx = (rawOffsetPx + dragAmount).coerceIn(0f, screenHeightPx)
                velocityTracker.addPosition(change.uptimeMillis, Offset(0f, rawOffsetPx))
                val next = (1f - rawOffsetPx / screenHeightPx).coerceIn(0f, 1f)
                coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) { playerProgress.snapTo(next) }
            },
            onDragEnd = {
                val velocityY = velocityTracker.calculateVelocity().y
                val currentOffsetPx = (1f - playerProgress.value) * screenHeightPx
                val projected = currentOffsetPx + AppleMotion.project(velocityY, 0.99f)
                if (projected < screenHeightPx * 0.72f || velocityY < -700f) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    settlePlayer(expand = true, velocityPxPerSec = velocityY, useMomentum = true)
                } else {
                    settlePlayer(expand = false, velocityPxPerSec = velocityY, useMomentum = true)
                }
            },
            onDragCancel = {
                settlePlayer(expand = false)
            }
        )
    }

    val playerHeaderDragModifier = Modifier.pointerInput(screenHeightPx, reducedMotion) {
        if (screenHeightPx <= 0f) return@pointerInput
        val h = screenHeightPx
        val velocityTracker = VelocityTracker()
        var rawOffsetPx = 0f
        var lastWindowY = 0f
        detectVerticalDragGestures(
            onDragStart = { startOffset ->
                coroutineScope.launch { playerProgress.stop() }
                velocityTracker.resetTracking()
                val translationOffset = if (reducedMotion) 0f else (1f - playerProgress.value) * h
                lastWindowY = startOffset.y + translationOffset
                rawOffsetPx = (1f - playerProgress.value) * h
            },
            onVerticalDrag = { change, _ ->
                change.consume()
                val translationOffset = if (reducedMotion) 0f else (1f - playerProgress.value) * h
                val windowY = change.position.y + translationOffset
                val deltaY = windowY - lastWindowY
                lastWindowY = windowY
                rawOffsetPx += deltaY
                velocityTracker.addPosition(change.uptimeMillis, Offset(0f, windowY))
                val effectiveOffset = if (rawOffsetPx < 0f) {
                    if (reducedMotion) 0f else AppleMotion.rubberband(rawOffsetPx, h)
                } else {
                    rawOffsetPx.coerceAtMost(h)
                }
                coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) {
                    playerProgress.snapTo(1f - effectiveOffset / h)
                }
            },
            onDragEnd = {
                val velocityY = velocityTracker.calculateVelocity().y
                val effectiveOffset = (1f - playerProgress.value) * h
                val projected = effectiveOffset + AppleMotion.project(velocityY, 0.99f)
                if (projected > h * 0.28f || (velocityY > 700f && effectiveOffset > 24f)) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    settlePlayer(expand = false, velocityPxPerSec = velocityY, useMomentum = true)
                } else {
                    settlePlayer(expand = true, velocityPxPerSec = velocityY, useMomentum = true)
                }
            },
            onDragCancel = {
                settlePlayer(expand = true)
            }
        )
    }

    val playerNestedScrollConnection = remember(screenHeightPx, reducedMotion) {
        object : NestedScrollConnection {
            var settledInPreFling = false

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero
                if (screenHeightPx <= 0f) return Offset.Zero
                val current = playerProgress.value
                if (current < 1f && available.y != 0f) {
                    settledInPreFling = false
                    val next = (current - available.y / screenHeightPx).coerceIn(0f, 1f)
                    val consumedY = (current - next) * screenHeightPx
                    coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) { playerProgress.snapTo(next) }
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (screenHeightPx <= 0f) return Offset.Zero
                if (source == NestedScrollSource.UserInput && available.y > 0f) {
                    settledInPreFling = false
                    val current = playerProgress.value
                    val next = (current - available.y / screenHeightPx).coerceIn(0f, 1f)
                    val consumedY = (current - next) * screenHeightPx
                    coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) { playerProgress.snapTo(next) }
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (screenHeightPx <= 0f) return Velocity.Zero
                if (playerProgress.value < 1f) {
                    settledInPreFling = true
                    val currentOffset = (1f - playerProgress.value) * screenHeightPx
                    val projected = currentOffset + AppleMotion.project(available.y, 0.99f)
                    val shouldDismiss = projected > screenHeightPx * 0.28f ||
                        (available.y > 700f && currentOffset > 24f)
                    if (shouldDismiss) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    settlePlayer(
                        expand = !shouldDismiss,
                        velocityPxPerSec = available.y,
                        useMomentum = true
                    )
                    return available
                }
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (settledInPreFling) {
                    settledInPreFling = false
                    return Velocity.Zero
                }
                if (screenHeightPx > 0f && playerProgress.value < 1f) {
                    settlePlayer(
                        expand = playerProgress.value > 0.72f,
                        velocityPxPerSec = available.y,
                        useMomentum = true
                    )
                }
                return Velocity.Zero
            }
        }
    }

    val showPlayerScrim by remember { derivedStateOf { playerProgress.value > 0.001f } }
    val showPlayerOverlay by remember { derivedStateOf { isPlayerTargetExpanded || playerProgress.value > 0.001f } }
    val bgSheetShape = remember { RoundedCornerShape(18.dp) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HeartyBg)
            .onSizeChanged { screenHeightPx = it.height.toFloat() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (!reducedMotion) {
                        val prog = playerProgress.value.coerceIn(0f, 1f)
                        val s = 1f - 0.05f * prog
                        scaleX = s
                        scaleY = s
                        if (prog > 0.001f) {
                            shape = bgSheetShape
                            clip = true
                        } else {
                            clip = false
                        }
                    }
                }
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                enterTransition = { fadeIn(tween(180)) },
                exitTransition = { fadeOut(tween(140)) },
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                composable(Screen.Home.route) {
                    val recommendedSongs = remember(queueState.upNext, favorites, recentHistory) {
                        if (queueState.upNext.isNotEmpty()) {
                            queueState.upNext.take(4).map { it.song }
                        } else {
                            favorites
                                .filterNot { fav -> recentHistory.take(3).any { it.id == fav.id } }
                                .ifEmpty { recentHistory.drop(3) }
                                .take(4)
                        }
                    }
                    HomeScreen(
                        currentPlayingSong = playerState.currentSong,
                        isPlaying = playerState.isPlaying,
                        recentHistory = recentHistory,
                        playlists = playlists,
                        recommendedSongs = recommendedSongs,
                        onPlaySong = { song ->
                            if (playerState.currentSong?.id == song.id) {
                                app.container.musicPlayerManager.togglePlayPause()
                            } else {
                                app.container.musicPlayerManager.play(song)
                            }
                        },
                        onNavigateToSearchWithQuery = { query ->
                            searchViewModel.onQueryChange(query)
                            searchViewModel.search()
                            navController.navigate(Screen.Search.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onNavigateToLibrary = {
                            navController.navigate(Screen.Library.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        bottomContentPadding = bottomContentPadding
                    )
                }
                composable(Screen.Search.route) {
                    SearchScreen(
                        viewModel = searchViewModel,
                        bottomContentPadding = bottomContentPadding
                    )
                }
                composable(Screen.Library.route) {
                    LibraryScreen(
                        favorites = favorites,
                        playlists = playlists,
                        onCreatePlaylist = { title, emoji ->
                            coroutineScope.launch {
                                app.container.libraryRepository.createPlaylist(title = title, coverEmoji = emoji)
                            }
                        },
                        onPlaySong = { song ->
                            app.container.musicPlayerManager.play(song, sourceTitle = "Library")
                        },
                        getPlaylistSongs = { playlistId ->
                            app.container.libraryRepository.getSongsForPlaylist(playlistId)
                        },
                        onDeletePlaylist = { playlistId ->
                            coroutineScope.launch {
                                app.container.libraryRepository.deletePlaylist(playlistId)
                            }
                        },
                        onRemoveSongFromPlaylist = { playlistId, songId ->
                            coroutineScope.launch {
                                app.container.libraryRepository.removeSongFromPlaylist(playlistId, songId)
                            }
                        },
                        bottomContentPadding = bottomContentPadding
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .onSizeChanged { bottomChromeHeightPx = it.height }
            ) {
                AppleScrollEdgeFade(
                    color = HeartyBg.copy(alpha = 0.92f),
                    height = 120.dp,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
                val horizontalChromePadding = if (LocalConfiguration.current.screenWidthDp < 360) 12.dp else 20.dp
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = horizontalChromePadding, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniPlayerBar(
                        playerState = playerState,
                        onTogglePlayPause = { app.container.musicPlayerManager.togglePlayPause() },
                        onExpandPlayer = { settlePlayer(expand = true) },
                        isFavorited = currentSong?.let { favoriteIds.contains(it.id) } ?: false,
                        onToggleFavorite = { currentSong?.let { app.container.musicPlayerManager.toggleFavorite(it) } },
                        onNext = { app.container.musicPlayerManager.seekToNext() },
                        modifier = Modifier,
                        dragModifier = miniPlayerDragModifier
                    )
                    HeartyBottomBar(
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            navController.navigate(route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }

        if (showPlayerScrim) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = 0.52f * playerProgress.value.coerceIn(0f, 1f) }
                    .background(Color.Black)
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                awaitPointerEvent(PointerEventPass.Main).changes.forEach { it.consume() }
                            }
                        }
                    }
            )
        }

        BackHandler(enabled = isPlayerTargetExpanded) {
            settlePlayer(expand = false)
        }

        if (currentSong != null && showPlayerOverlay) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (reducedMotion) {
                            alpha = playerProgress.value.coerceIn(0f, 1f)
                        } else {
                            translationY = (1f - playerProgress.value) * screenHeightPx
                        }
                    }
            ) {
                PlayerScreen(
                    song = currentSong,
                    playerState = playerState,
                    onTogglePlayPause = { app.container.musicPlayerManager.togglePlayPause() },
                    onSeekTo = { posMs -> app.container.musicPlayerManager.seekTo(posMs) },
                    onDismiss = { settlePlayer(expand = false) },
                    onPrevious = { app.container.musicPlayerManager.seekToPrevious() },
                    onNext = { app.container.musicPlayerManager.seekToNext() },
                    onToggleShuffle = { app.container.musicPlayerManager.toggleShuffle() },
                    onToggleRepeat = { app.container.musicPlayerManager.toggleRepeat() },
                    onToggleFavorite = { s -> app.container.musicPlayerManager.toggleFavorite(s) },
                    isShuffleActive = isShuffleActive,
                    isRepeatActive = isRepeatActive,
                    isFavorited = favoriteIds.contains(currentSong.id),
                    lyricsRepository = app.container.lyricsRepository,
                    playlists = playlists,
                    onAddToPlaylist = { playlistId, songToAdd ->
                        coroutineScope.launch {
                            app.container.libraryRepository.addSongToPlaylist(playlistId, songToAdd)
                        }
                    },
                    onCreatePlaylistAndAddSong = { title, emoji, songToAdd ->
                        coroutineScope.launch {
                            app.container.libraryRepository.createPlaylistAndAddSong(title, emoji, songToAdd)
                        }
                    },
                    queueState = queueState,
                    isLoadingMore = isLoadingMore,
                    queue = queue,
                    isAutoplay = isAutoplay,
                    onToggleAutoplay = { app.container.musicPlayerManager.toggleAutoplay() },
                    onPlaySong = { s -> app.container.musicPlayerManager.play(s) },
                    onPlayQueueItem = { idx -> app.container.musicPlayerManager.skipToQueueItem(idx) },
                    onPlayNext = { idx -> app.container.musicPlayerManager.moveToPlayNext(idx) },
                    onRemoveFromQueue = { idx -> app.container.musicPlayerManager.removeQueueItem(idx) },
                    onClearQueue = { app.container.musicPlayerManager.clearQueue() },
                    onApplyVibe = { query, title -> app.container.musicPlayerManager.populateVibeQueue(query, title) },
                    favoriteSongIds = favoriteIds,
                    dragToDismissModifier = playerHeaderDragModifier,
                    nestedScrollConnection = playerNestedScrollConnection
                )
            }
        }
    }
}

@Composable
private fun HeartyBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(0.5.dp, HeartyOutline.copy(alpha = 0.6f), CircleShape),
        shape = CircleShape,
        color = HeartySurface.copy(alpha = 0.88f),
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            bottomNavItems.forEach { screen ->
                val isSelected = currentRoute == screen.route
                val contentColor = if (isSelected) HeartyAccent else HeartyTextMuted
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .semantics { selected = isSelected }
                        .applePressable(
                            pressedScale = 0.95f,
                            hapticOnClick = true,
                            onClick = { onNavigate(screen.route) }
                        )
                        .background(
                            color = if (isSelected) HeartySurfaceHighest.copy(alpha = 0.95f) else Color.Transparent,
                            shape = CircleShape
                        )
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = screen.icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = stringResource(id = screen.titleRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
