package com.sonny.heartymusic.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.sonny.heartymusic.R
import com.sonny.heartymusic.player.PlayerState
import com.sonny.heartymusic.ui.theme.AppleMotion
import com.sonny.heartymusic.ui.theme.HeartyAccent
import com.sonny.heartymusic.ui.theme.HeartyOutline
import com.sonny.heartymusic.ui.theme.HeartySurface
import com.sonny.heartymusic.ui.theme.HeartyText
import com.sonny.heartymusic.ui.theme.HeartyTextMuted
import com.sonny.heartymusic.ui.theme.applePressable
import com.sonny.heartymusic.ui.theme.rememberPrefersReducedMotion

@Composable
fun MiniPlayerBar(
    playerState: PlayerState,
    onTogglePlayPause: () -> Unit,
    onExpandPlayer: () -> Unit = {},
    isFavorited: Boolean = false,
    onToggleFavorite: () -> Unit = {},
    onNext: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    dragModifier: Modifier = Modifier
) {
    val song = playerState.currentSong
    val reducedMotion = rememberPrefersReducedMotion()
    val isNarrowWidth = LocalConfiguration.current.screenWidthDp < 360
    val rowPaddingH = if (isNarrowWidth) 10.dp else 12.dp
    val gapWidth = if (isNarrowWidth) 8.dp else 12.dp
    val cardShape = RoundedCornerShape(20.dp)
    val artShape = RoundedCornerShape(8.dp)

    AnimatedVisibility(
        visible = song != null,
        enter = if (reducedMotion) {
            fadeIn(AppleMotion.ReducedFadeSpec)
        } else {
            slideInVertically(
                animationSpec = AppleMotion.SmoothSpringIntOffset,
                initialOffsetY = { it }
            ) + fadeIn(tween(180))
        },
        exit = if (reducedMotion) {
            fadeOut(AppleMotion.ReducedFadeSpec)
        } else {
            slideOutVertically(
                animationSpec = AppleMotion.SmoothSpringIntOffset,
                targetOffsetY = { it }
            ) + fadeOut(tween(150))
        },
        modifier = modifier
    ) {
        if (song == null) return@AnimatedVisibility

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .then(dragModifier)
                .applePressable(pressedScale = 0.98f, hapticOnClick = false, onClick = onExpandPlayer)
                .clip(cardShape)
                .background(HeartySurface.copy(alpha = 0.88f))
                .border(0.5.dp, HeartyOutline.copy(alpha = 0.6f), cardShape)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = rowPaddingH),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = song.thumbnailUrl,
                    contentDescription = song.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(artShape)
                        .border(0.5.dp, HeartyOutline.copy(alpha = 0.6f), artShape)
                )

                Spacer(modifier = Modifier.width(gapWidth))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = HeartyText,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = HeartyTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .applePressable(
                                enabled = !playerState.isLoading,
                                pressedScale = 0.90f,
                                hapticOnClick = true,
                                onClick = onTogglePlayPause
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (playerState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = HeartyText,
                                strokeWidth = 2.dp
                            )
                        } else {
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
                                label = "miniPlayPauseIcon"
                            ) { playing ->
                                Icon(
                                    imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (playing) {
                                        stringResource(id = R.string.btn_pause)
                                    } else {
                                        stringResource(id = R.string.btn_play)
                                    },
                                    tint = HeartyText,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    if (onNext != null) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .applePressable(
                                    pressedScale = 0.90f,
                                    hapticOnClick = true,
                                    onClick = onNext
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FastForward,
                                contentDescription = stringResource(id = R.string.cd_next_track),
                                tint = HeartyText,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .applePressable(
                                    pressedScale = 0.90f,
                                    hapticOnClick = true,
                                    onClick = onToggleFavorite
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isFavorited) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = stringResource(id = R.string.cd_favorite),
                                tint = if (isFavorited) HeartyAccent else HeartyTextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            val progress = if (playerState.durationMs > 0) {
                (playerState.currentPositionMs.toFloat() / playerState.durationMs.toFloat()).coerceIn(0f, 1f)
            } else 0f

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp),
                color = HeartyAccent,
                trackColor = HeartyOutline.copy(alpha = 0.4f)
            )
        }
    }
}
