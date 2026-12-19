package com.sonny.heartymusic.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.sonny.heartymusic.R

private val fontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

private val heartyFont = GoogleFont("Plus Jakarta Sans")
private val heartyBodyFont = GoogleFont("Instrument Sans")
private val heartyMonoFont = GoogleFont("Source Code Pro")

val HeartyFontFamily = FontFamily(
    Font(googleFont = heartyFont, fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = heartyFont, fontProvider = fontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = heartyFont, fontProvider = fontProvider, weight = FontWeight.Bold)
)

val HeartyBodyFontFamily = FontFamily(
    Font(googleFont = heartyBodyFont, fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = heartyBodyFont, fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = heartyBodyFont, fontProvider = fontProvider, weight = FontWeight.SemiBold)
)

val HeartyMonoFontFamily = FontFamily(
    Font(googleFont = heartyMonoFont, fontProvider = fontProvider, weight = FontWeight.Medium)
)

val HeartyMonoStyle = TextStyle(
    fontFamily = HeartyMonoFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    letterSpacing = 0.sp,
    fontFeatureSettings = "tnum",
    color = HeartyTextMuted
)

val HeartyTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = HeartyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.5).sp,
        color = HeartyText
    ),
    headlineLarge = TextStyle(
        fontFamily = HeartyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.4).sp,
        color = HeartyText
    ),
    headlineMedium = TextStyle(
        fontFamily = HeartyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp,
        color = HeartyText
    ),
    headlineSmall = TextStyle(
        fontFamily = HeartyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp,
        color = HeartyText
    ),
    titleLarge = TextStyle(
        fontFamily = HeartyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.25).sp,
        color = HeartyText
    ),
    titleMedium = TextStyle(
        fontFamily = HeartyBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.1).sp,
        color = HeartyText
    ),
    titleSmall = TextStyle(
        fontFamily = HeartyBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.sp,
        color = HeartyText
    ),
    bodyLarge = TextStyle(
        fontFamily = HeartyBodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
        color = HeartyText
    ),
    bodyMedium = TextStyle(
        fontFamily = HeartyBodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
        color = HeartyTextMuted
    ),
    bodySmall = TextStyle(
        fontFamily = HeartyBodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp,
        color = HeartyTextMuted
    ),
    labelLarge = TextStyle(
        fontFamily = HeartyBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
        color = HeartyText
    ),
    labelMedium = TextStyle(
        fontFamily = HeartyBodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.1.sp,
        color = HeartyTextMuted
    ),
    labelSmall = TextStyle(
        fontFamily = HeartyBodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.1.sp,
        color = HeartyTextMuted
    )
)
