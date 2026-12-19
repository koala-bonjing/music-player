package com.sonny.heartymusic.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.unit.dp
import com.sonny.heartymusic.R
import kotlin.math.abs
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
    val PressSpringFloat = spring<Float>(dampingRatio = 0.8f, stiffness = 620f)
    val SmoothSpringIntOffset = spring<IntOffset>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 360f)
    val ReducedFadeSpec = tween<Float>(durationMillis = 160)

    fun project(velocityPxPerSec: Float, decelerationRate: Float = 0.995f): Float =
        (velocityPxPerSec / 1000f) * decelerationRate / (1f - decelerationRate)

    fun rubberband(overshoot: Float, dimension: Float, constant: Float = 0.55f): Float =
        if (dimension <= 0f) 0f else (overshoot * dimension * constant) / (dimension + constant * abs(overshoot))
}

fun Modifier.applePressable(
    enabled: Boolean = true,
    pressedScale: Float = 0.96f,
    pressedAlpha: Float = 0.86f,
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
    content: @Composable (dragHandleModifier: Modifier) -> Unit
) {
    var isRendered by remember { mutableStateOf(visible) }
    if (visible && !isRendered) isRendered = true

    var containerHeightPx by remember { mutableFloatStateOf(0f) }
    val offsetY = remember { Animatable(0f) }
    val fadeAlpha = remember { Animatable(if (visible) 1f else 0f) }
    val reducedMotion = rememberPrefersReducedMotion()
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(visible, containerHeightPx > 0f) {
        if (visible) {
            if (reducedMotion) {
                offsetY.snapTo(0f)
                fadeAlpha.animateTo(1f, AppleMotion.ReducedFadeSpec)
            } else if (containerHeightPx > 0f) {
                if (fadeAlpha.value == 0f) {
                    offsetY.snapTo(containerHeightPx)
                    fadeAlpha.snapTo(1f)
                }
                offsetY.animateTo(0f, AppleMotion.SmoothSpringFloat)
            }
        } else if (isRendered) {
            if (reducedMotion) {
                fadeAlpha.animateTo(0f, AppleMotion.ReducedFadeSpec)
            } else {
                offsetY.animateTo(containerHeightPx.coerceAtLeast(1f), AppleMotion.SmoothSpringFloat)
                fadeAlpha.snapTo(0f)
            }
            isRendered = false
        }
    }

    if (!isRendered) return

    val dragHandleModifier = Modifier.pointerInput(containerHeightPx, reducedMotion) {
        if (reducedMotion) {
            val dismissThresholdPx = 48.dp.toPx()
            var accY = 0f
            var triggered = false
            detectVerticalDragGestures(
                onDragStart = {
                    accY = 0f
                    triggered = false
                },
                onVerticalDrag = { change, dragAmount ->
                    change.consume()
                    accY = (accY + dragAmount).coerceAtLeast(0f)
                    if (!triggered && accY > dismissThresholdPx) {
                        triggered = true
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDismiss()
                    }
                }
            )
            return@pointerInput
        }
        val velocityTracker = VelocityTracker()
        var rawDragY = 0f
        detectVerticalDragGestures(
            onDragStart = {
                scope.launch { offsetY.stop() }
                velocityTracker.resetTracking()
                rawDragY = offsetY.value
            },
            onVerticalDrag = { change, dragAmount ->
                change.consume()
                rawDragY += dragAmount
                velocityTracker.addPosition(change.uptimeMillis, Offset(0f, rawDragY))
                val targetY = if (rawDragY < 0f) AppleMotion.rubberband(rawDragY, containerHeightPx.coerceAtLeast(300f)) else rawDragY
                scope.launch { offsetY.snapTo(targetY) }
            },
            onDragEnd = {
                val velocityY = velocityTracker.calculateVelocity().y
                val projected = offsetY.value + AppleMotion.project(velocityY, decelerationRate = 0.99f)
                if (projected > containerHeightPx * 0.28f || (velocityY > 900f && offsetY.value > 24f)) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    scope.launch {
                        offsetY.animateTo(containerHeightPx.coerceAtLeast(1f), AppleMotion.MomentumSpringFloat, initialVelocity = velocityY.coerceAtLeast(0f))
                        onDismiss()
                    }
                } else {
                    scope.launch { offsetY.animateTo(0f, AppleMotion.MomentumSpringFloat, initialVelocity = velocityY) }
                }
            },
            onDragCancel = { scope.launch { offsetY.animateTo(0f, AppleMotion.MomentumSpringFloat) } }
        )
    }

    val progress = if (containerHeightPx > 0f) (1f - (offsetY.value / containerHeightPx).coerceIn(0f, 1f)) * fadeAlpha.value else fadeAlpha.value

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { containerHeightPx = it.height.toFloat() }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent(PointerEventPass.Main).changes.forEach { it.consume() }
                    }
                }
            }
    ) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f * progress)))
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                translationY = if (reducedMotion) 0f else offsetY.value
                alpha = fadeAlpha.value
            }
        ) {
            content(dragHandleModifier)
        }
    }
}
