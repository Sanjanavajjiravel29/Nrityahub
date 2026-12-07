package com.simats.nritahub.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * NrityaHub Typography System.
 *
 * Font Strategy: Uses Android's built-in [FontFamily.Serif] for classical display/editorial
 * headings and [FontFamily.SansSerif] for body text, data labels, and controls. Keeping
 * system font families avoids adding third-party font dependencies or unbundled binaries
 * while preserving the warm editorial contrast established across existing screens.
 *
 * Color Policy: No text colors are hardcoded inside Typography styles so MaterialTheme
 * [androidx.compose.material3.ColorScheme] and local content colors control light/dark contrast.
 */
private val NrityaLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.Both
)

private val NrityaPlatformStyle = PlatformTextStyle(
    includeFontPadding = false
)

private fun nrityaTextStyle(
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    letterSpacing: TextUnit = TextUnit.Unspecified
): TextStyle = TextStyle(
    fontFamily = fontFamily,
    fontWeight = fontWeight,
    fontSize = fontSize,
    lineHeight = lineHeight,
    letterSpacing = letterSpacing,
    platformStyle = NrityaPlatformStyle,
    lineHeightStyle = NrityaLineHeightStyle
)

val Typography = Typography(
    // Large display headings (e.g. Splash/Onboarding hero)
    displayLarge = nrityaTextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.5).sp
    ),
    // Primary greeting & dashboard display titles
    displayMedium = nrityaTextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.25).sp
    ),
    // Screen titles
    displaySmall = nrityaTextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp
    ),
    // Sub-module screen titles
    headlineLarge = nrityaTextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp
    ),
    // KPI metrics & featured card headings
    headlineMedium = nrityaTextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    // Section headings & hero card titles
    headlineSmall = nrityaTextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    // Modal / major card titles
    titleLarge = nrityaTextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    // Standard card titles & list headers
    titleMedium = nrityaTextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    // Compact row / nested card titles
    titleSmall = nrityaTextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    // Primary body copy
    bodyLarge = nrityaTextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    // Standard descriptions & form helper copy
    bodyMedium = nrityaTextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    // Supporting metadata & secondary notes
    bodySmall = nrityaTextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    // Primary & secondary button labels
    labelLarge = nrityaTextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    // Chips, segmented tabs & filter labels
    labelMedium = nrityaTextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    // Eyebrow kickers, uppercase badges & captions (minimum 11sp floor)
    labelSmall = nrityaTextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp
    )
)
