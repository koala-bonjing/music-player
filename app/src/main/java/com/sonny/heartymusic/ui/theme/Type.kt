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

val HeartyFontFamily = FontFamily(
    Font(googleFont = heartyFont, fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = heartyFont, fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = heartyFont, fontProvider = fontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = heartyFont, fontProvider = fontProvider, weight = FontWeight.Bold)
)

val HeartyTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = HeartyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 35.sp,
        letterSpacing = (-0.6).sp,
        color = HeartyText
    ),
    headlineMedium = TextStyle(
        fontFamily = HeartyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 29.sp,
        letterSpacing = (-0.4).sp,
        color = HeartyText
    ),
    titleLarge = TextStyle(
        fontFamily = HeartyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.25).sp,
        color = HeartyText
    ),
    titleMedium = TextStyle(
        fontFamily = HeartyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.1).sp,
        color = HeartyText
    ),
    titleSmall = TextStyle(
        fontFamily = HeartyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.sp,
        color = HeartyText
    ),
    bodyLarge = TextStyle(
        fontFamily = HeartyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.sp,
        color = HeartyText
    ),
    bodyMedium = TextStyle(
        fontFamily = HeartyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.05.sp,
        color = HeartyTextMuted
    ),
    bodySmall = TextStyle(
        fontFamily = HeartyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.15.sp,
        color = HeartyTextMuted
    ),
    labelLarge = TextStyle(
        fontFamily = HeartyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp,
        color = HeartyText
    ),
    labelMedium = TextStyle(
        fontFamily = HeartyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.25.sp,
        color = HeartyTextMuted
    ),
    labelSmall = TextStyle(
        fontFamily = HeartyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp,
        color = HeartyTextMuted
    )
)
