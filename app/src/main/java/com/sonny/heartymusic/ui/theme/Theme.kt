package com.sonny.heartymusic.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val HeartyColorScheme = darkColorScheme(
    primary = HeartyAccent,
    onPrimary = HeartyOnAccent,
    primaryContainer = HeartySurfaceLow,
    onPrimaryContainer = HeartyText,
    secondary = HeartyHighlight,
    onSecondary = HeartyOnAccent,
    background = HeartyBg,
    onBackground = HeartyText,
    surface = HeartyBg,
    onSurface = HeartyText,
    surfaceVariant = HeartySurface,
    onSurfaceVariant = HeartyTextMuted,
    surfaceTint = Color.Transparent, // no cyan cast on tonal elevation
    surfaceContainerLowest = HeartyBgDeep,
    surfaceContainerLow = HeartySurfaceLow,
    surfaceContainer = HeartySurfaceMid,
    surfaceContainerHigh = HeartySurface,   // AlertDialog default container
    surfaceContainerHighest = HeartySurfaceHighest,
    outline = HeartyOutlineStrong,
    outlineVariant = HeartyOutline,
    error = HeartyError,
    onError = HeartyOnAccent
)

@Composable
fun HeartyMusicTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HeartyColorScheme,
        typography = HeartyTypography,
        shapes = HeartyShapes,
        content = content
    )
}
