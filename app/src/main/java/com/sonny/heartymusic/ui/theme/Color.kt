package com.sonny.heartymusic.ui.theme

import androidx.compose.ui.graphics.Color

// Hearty Apple dark palette — single source of truth. Screens use these tokens only, never raw hex.
val HeartyBg = Color(0xFF131315)              // dark-surface / dark-background
val HeartyBgDeep = Color(0xFF0E0E10)          // dark-surface-container-lowest
val HeartySurface = Color(0xFF2A2A2C)         // dark-surface-container-high (cards, mini player, dock)
val HeartySurfaceHighest = Color(0xFF353437)  // dark-surface-container-highest (active dock pill, raised cards)
val HeartySurfaceMid = Color(0xFF1F1F21)      // dark-surface-container
val HeartySurfaceLow = Color(0xFF1B1B1D)      // dark-surface-container-low (inputs, list tiles)
val HeartyOutline = Color(0xFF38383A)         // dark-outline-variant
val HeartyOutlineStrong = Color(0xFF8E8E93)   // dark-outline
val HeartyAccent = Color(0xFFFF6785)          // accent (active controls, selected tab, liked heart)
val HeartyPrimary = Color(0xFFB90039)         // light-primary (primary CTAs, Liked badge, Autoplay switch)
val HeartyOnPrimary = Color(0xFFFFFFFF)       // text/icons on HeartyPrimary
val HeartyHighlight = Color(0xFFFF6785)       // active accent highlight
val HeartyText = Color(0xFFE4E2E4)            // dark-on-surface
val HeartyTextMuted = Color(0xFFACAAAD)       // dark-on-surface-variant
val HeartyOnAccent = Color(0xFF131315)        // contrast text/icons on bright #E4E2E4 or #FF6785 surfaces
val HeartyError = Color(0xFFFFB4AB)           // dark-error
