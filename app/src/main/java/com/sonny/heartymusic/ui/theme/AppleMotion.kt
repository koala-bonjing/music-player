package com.sonny.heartymusic.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.sonny.heartymusic.R
import kotlin.math.abs
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

@Composable
fun rememberPrefersReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }
}

object AppleMotion {
    val SmoothSpringFloat = spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 300f)
    val SnappySpringFloat = spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 440f)
    val MomentumSpringFloat = spring<Float>(dampingRatio = 0.8f, stiffness = 440f)
    val PressSpringFloat = spring<Float>(dampingRatio = 0.62f, stiffness = 560f)
    val SmoothSpringIntOffset = spring<IntOffset>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 360f)
    val ReducedFadeSpec = tween<Float>(durationMillis = 160)

    fun project(velocityPxPerSec: Float, decelerationRate: Float = 0.995f): Float =
        (velocityPxPerSec / 1000f) * decelerationRate / (1f - decelerationRate)

    fun rubberband(overshoot: Float, dimension: Float, constant: Float = 0.55f): Float =
        if (dimension <= 0f) 0f else (overshoot * dimension * constant) / (dimension + constant * abs(overshoot))
}

fun Modifier.applePressable(
    enabled: Boolean = true,
    pressedScale: Float = 0.95f,
    pressedAlpha: Float = 0.84f,
    hapticOnClick: Boolean = false,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val reducedMotion = rememberPrefersReducedMotion()
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !reducedMotion) pressedScale else 1f,
        animationSpec = if (isPressed) tween(85) else AppleMotion.PressSpringFloat,
        label = "applePressScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedAlpha else 1f,
        animationSpec = tween(85),
        label = "applePressAlpha"
    )
    graphicsLayer { scaleX = scale; scaleY = scale; this.alpha = alpha }
        .clickable(interactionSource = interactionSource, indication = null, enabled = enabled) {
            if (hapticOnClick) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        }
}

@Composable
fun AppleGrabberPill(modifier: Modifier = Modifier) {
    val cdDragHandle = stringResource(R.string.cd_drag_handle)
    Box(
        modifier = modifier.fillMaxWidth().padding(vertical = 8.dp).semantics { contentDescription = cdDragHandle },
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.size(width = 36.dp, height = 4.dp).background(HeartyTextMuted.copy(alpha = 0.45f), CircleShape))
    }
}

@Composable
fun AppleScrollEdgeFade(color: Color, height: Dp = 24.dp, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().height(height).background(Brush.verticalGradient(listOf(Color.Transparent, color))))
}

@Composable
fun FluidSheetContainer(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    externalProgress: Animatable<Float, AnimationVector1D>? = null, // 0f = hidden, 1f = open
    content: @Composable (dragHandleModifier: Modifier, nestedScrollConnection: NestedScrollConnection) -> Unit
) {
    val internalProgress = remember { Animatable(if (visible) 1f else 0f) }
    val openProgress = externalProgress ?: internalProgress
    val reducedMotion = rememberPrefersReducedMotion()
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(visible, externalProgress) {
        if (externalProgress != null) return@LaunchedEffect
        val target = if (visible) 1f else 0f
        if (openProgress.value != target) {
            openProgress.animateTo(
                targetValue = target,
                animationSpec = if (reducedMotion) AppleMotion.ReducedFadeSpec else AppleMotion.SmoothSpringFloat
            )
        }
    }

    val shouldRender by remember(visible, openProgress) {
        derivedStateOf { visible || openProgress.value > 0.001f || openProgress.isRunning }
    }
    if (!shouldRender) return

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        var measuredHeightPx by remember { mutableFloatStateOf(0f) }
        val h = (if (measuredHeightPx > 0f) measuredHeightPx else constraints.maxHeight.toFloat()).coerceAtLeast(1f)

        fun settle(shouldDismiss: Boolean, velocityY: Float) {
            if (shouldDismiss) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                scope.launch {
                    openProgress.animateTo(
                        targetValue = 0f,
                        animationSpec = if (reducedMotion) AppleMotion.ReducedFadeSpec else AppleMotion.SmoothSpringFloat,
                        initialVelocity = if (reducedMotion) 0f else (-velocityY / h).coerceAtMost(0f)
                    )
                    onDismiss()
                }
            } else {
                scope.launch {
                    openProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = if (reducedMotion) AppleMotion.ReducedFadeSpec else AppleMotion.MomentumSpringFloat,
                        initialVelocity = if (reducedMotion) 0f else (-velocityY / h)
                    )
                }
            }
        }

        val dragHandleModifier = remember(h, reducedMotion) {
            Modifier.pointerInput(h, reducedMotion) {
                val velocityTracker = VelocityTracker()
                var rawOffsetPx = 0f
                var lastWindowY = 0f
                detectVerticalDragGestures(
                    onDragStart = { startOffset ->
                        scope.launch(start = CoroutineStart.UNDISPATCHED) { openProgress.stop() }
                        velocityTracker.resetTracking()
                        val currentVisualY = if (reducedMotion) 0f else (1f - openProgress.value) * h
                        rawOffsetPx = (1f - openProgress.value) * h
                        lastWindowY = startOffset.y + currentVisualY
                    },
                    onVerticalDrag = { change, _ ->
                        change.consume()
                        val currentVisualY = if (reducedMotion) 0f else (1f - openProgress.value) * h
                        val windowY = change.position.y + currentVisualY
                        val deltaY = windowY - lastWindowY
                        lastWindowY = windowY
                        rawOffsetPx += deltaY
                        velocityTracker.addPosition(change.uptimeMillis, Offset(0f, rawOffsetPx))
                        val effectiveOffset = when {
                            reducedMotion -> rawOffsetPx.coerceIn(0f, h)
                            rawOffsetPx < 0f -> AppleMotion.rubberband(rawOffsetPx, h.coerceAtLeast(300f))
                            else -> rawOffsetPx.coerceAtMost(h)
                        }
                        val targetProgress = 1f - (effectiveOffset / h)
                        scope.launch(start = CoroutineStart.UNDISPATCHED) {
                            openProgress.snapTo(targetProgress)
                        }
                    },
                    onDragEnd = {
                        val velocityY = velocityTracker.calculateVelocity().y
                        val currentOffsetPx = (1f - openProgress.value) * h
                        val projected = if (reducedMotion) {
                            currentOffsetPx
                        } else {
                            currentOffsetPx + AppleMotion.project(velocityY, decelerationRate = 0.99f)
                        }
                        val shouldDismiss = projected > h * 0.28f || (velocityY > 750f && currentOffsetPx > 24f)
                        settle(shouldDismiss = shouldDismiss, velocityY = velocityY)
                    },
                    onDragCancel = {
                        settle(shouldDismiss = false, velocityY = 0f)
                    }
                )
            }
        }

        val nestedScrollConnection = remember(h, reducedMotion) {
            object : NestedScrollConnection {
                private var settledInPreFling = false

                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if (source == NestedScrollSource.UserInput) {
                        settledInPreFling = false
                    }
                    if (source == NestedScrollSource.UserInput && openProgress.value < 1f && available.y != 0f) {
                        val currentOffset = (1f - openProgress.value) * h
                        val newOffset = (currentOffset + available.y).coerceIn(0f, h)
                        val consumedY = newOffset - currentOffset
                        if (consumedY != 0f) {
                            val targetProgress = 1f - (newOffset / h)
                            scope.launch(start = CoroutineStart.UNDISPATCHED) {
                                openProgress.snapTo(targetProgress)
                            }
                        }
                        return Offset(0f, consumedY)
                    }
                    return Offset.Zero
                }

                override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                    if (source == NestedScrollSource.UserInput) {
                        settledInPreFling = false
                    }
                    if (source == NestedScrollSource.UserInput && available.y > 0f) {
                        val currentOffset = ((1f - openProgress.value) * h).coerceAtLeast(0f)
                        val newOffset = (currentOffset + available.y).coerceIn(0f, h)
                        val consumedY = newOffset - currentOffset
                        if (consumedY != 0f) {
                            val targetProgress = 1f - (newOffset / h)
                            scope.launch(start = CoroutineStart.UNDISPATCHED) {
                                openProgress.snapTo(targetProgress)
                            }
                        }
                        return Offset(0f, consumedY)
                    }
                    return Offset.Zero
                }

                override suspend fun onPreFling(available: Velocity): Velocity {
                    if (openProgress.value < 1f) {
                        settledInPreFling = true
                        val currentOffset = (1f - openProgress.value) * h
                        val projected = if (reducedMotion) {
                            currentOffset
                        } else {
                            currentOffset + AppleMotion.project(available.y, decelerationRate = 0.99f)
                        }
                        val shouldDismiss = projected > h * 0.28f || (available.y > 750f && currentOffset > 24f)
                        settle(shouldDismiss = shouldDismiss, velocityY = available.y)
                        return available
                    }
                    return Velocity.Zero
                }

                override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                    if (settledInPreFling) {
                        settledInPreFling = false
                        return Velocity.Zero
                    }
                    if (openProgress.value < 1f) {
                        val shouldDismiss = openProgress.value < 0.72f
                        settle(shouldDismiss = shouldDismiss, velocityY = available.y)
                        return available
                    }
                    return Velocity.Zero
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { if (it.height > 0) measuredHeightPx = it.height.toFloat() }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = 0.5f * openProgress.value.coerceIn(0f, 1f) }
                    .background(Color.Black)
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                awaitPointerEvent(PointerEventPass.Main).changes.forEach { it.consume() }
                            }
                        }
                    }
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationY = if (reducedMotion) 0f else (1f - openProgress.value) * h
                        alpha = if (reducedMotion) openProgress.value.coerceIn(0f, 1f) else 1f
                    }
            ) {
                content(dragHandleModifier, nestedScrollConnection)
            }
        }
    }
}
