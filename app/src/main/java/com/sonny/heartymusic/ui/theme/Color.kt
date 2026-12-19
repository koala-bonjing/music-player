package com.sonny.heartymusic.ui.theme

import androidx.compose.ui.graphics.Color

// Hearty dark palette — single source of truth. Screens use these tokens only, never raw hex.
val HeartyBg = Color(0xFF222831)          // screen background
val HeartyBgDeep = Color(0xFF1A1F26)      // bottom nav / bottom-bar strip
val HeartySurface = Color(0xFF393E46)     // cards, mini player, dialogs, elevated surfaces
val HeartySurfaceLow = Color(0xFF2B313B)  // inputs, unselected chips/tabs, list tiles
val HeartyOutline = Color(0xFF4A515C)     // dividers, inactive slider/progress track
val HeartyAccent = Color(0xFF00ADB5)      // primary buttons, selected tab, active track, liked heart
val HeartyHighlight = Color(0xFF00FFF5)   // ACTIVE state only (see spec R5)
val HeartyText = Color(0xFFEEEEEE)        // primary text & icons
val HeartyTextMuted = Color(0xFF9BA4B5)   // secondary text, inactive icons
val HeartyOnAccent = Color(0xFF12161B)    // text/icons on HeartyAccent / HeartyHighlight
val HeartyError = Color(0xFFFF5C5C)
