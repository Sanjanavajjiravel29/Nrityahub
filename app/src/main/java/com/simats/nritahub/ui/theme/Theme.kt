package com.simats.nritahub.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Extended semantic color tokens covering domain needs outside stock Material 3
 * slots (status badges, subtle card borders, warm alternate surfaces, temple gold).
 */
@Immutable
data class NrityaExtendedColors(
    val warmSurface: Color,
    val cardBorder: Color,
    val mutedFooter: Color,
    val darkMaroonAccent: Color,
    val goldAccent: Color,
    val onGoldAccent: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val successBorder: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val warningBorder: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val errorBorder: Color
)

private val LightNrityaExtendedColors = NrityaExtendedColors(
    warmSurface = WarmSurfaceAlt,
    cardBorder = CardBorder,
    mutedFooter = MutedFooterText,
    darkMaroonAccent = DarkMaroonText,
    goldAccent = TempleGold,
    onGoldAccent = Color.White,
    goldContainer = TempleGoldSoft,
    onGoldContainer = TempleGoldDeepText,
    success = SuccessGreen,
    onSuccess = Color.White,
    successContainer = SuccessGreenContainer,
    onSuccessContainer = SuccessGreen,
    successBorder = SuccessGreenBorder,
    warning = WarningAmber,
    onWarning = Color.White,
    warningContainer = WarningAmberContainer,
    onWarningContainer = WarningAmber,
    warningBorder = WarningAmberBorder,
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorCrimsonContainer,
    onErrorContainer = ErrorCrimson,
    errorBorder = ErrorCrimsonBorder
)

private val DarkNrityaExtendedColors = NrityaExtendedColors(
    warmSurface = DarkPlumSurfaceAlt,
    cardBorder = DarkPlumBorder,
    mutedFooter = DarkFooterText,
    darkMaroonAccent = DarkPrimaryPlum,
    goldAccent = DarkGoldAccent,
    onGoldAccent = DarkPlumBackground,
    goldContainer = DarkGoldContainer,
    onGoldContainer = DarkGoldText,
    success = DarkSuccessGreen,
    onSuccess = DarkPlumBackground,
    successContainer = DarkSuccessContainer,
    onSuccessContainer = DarkSuccessGreen,
    successBorder = DarkSuccessBorder,
    warning = DarkWarningAmber,
    onWarning = DarkPlumBackground,
    warningContainer = DarkWarningContainer,
    onWarningContainer = DarkWarningAmber,
    warningBorder = DarkWarningBorder,
    error = DarkErrorCrimson,
    onError = DarkPlumBackground,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkErrorCrimson,
    errorBorder = DarkErrorBorder
)

val LocalNrityaColors = staticCompositionLocalOf { LightNrityaExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = DeepPlum,
    onPrimary = Color.White,
    primaryContainer = SoftLavenderBadge,
    onPrimaryContainer = DarkMaroonText,
    secondary = MediumMaroonText,
    onSecondary = Color.White,
    secondaryContainer = WarmSurfaceAlt,
    onSecondaryContainer = DarkMaroonText,
    tertiary = TempleGold,
    onTertiary = Color.White,
    tertiaryContainer = TempleGoldSoft,
    onTertiaryContainer = TempleGoldDeepText,
    background = CreamBackground,
    onBackground = DarkMaroonText,
    surface = CardBackground,
    onSurface = DarkMaroonText,
    surfaceVariant = SoftLavenderBadge,
    onSurfaceVariant = MutedBodyText,
    surfaceContainerLowest = CardBackground,
    surfaceContainerLow = CreamBackground,
    surfaceContainer = WarmSurfaceAlt,
    surfaceContainerHigh = SoftLavenderBadge,
    surfaceContainerHighest = SoftLavenderBadge,
    outline = CardBorder,
    outlineVariant = CardBorder,
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorCrimsonContainer,
    onErrorContainer = ErrorCrimson
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimaryPlum,
    onPrimary = DarkOnPrimaryPlum,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondaryRose,
    onSecondary = DarkOnSecondaryRose,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkGoldAccent,
    onTertiary = DarkPlumBackground,
    tertiaryContainer = DarkGoldContainer,
    onTertiaryContainer = DarkGoldText,
    background = DarkPlumBackground,
    onBackground = DarkIvoryText,
    surface = DarkPlumSurface,
    onSurface = DarkIvoryText,
    surfaceVariant = DarkPlumSurfaceVariant,
    onSurfaceVariant = DarkMutedText,
    surfaceContainerLowest = DarkPlumBackground,
    surfaceContainerLow = DarkPlumSurface,
    surfaceContainer = DarkPlumSurfaceAlt,
    surfaceContainerHigh = DarkPlumSurfaceVariant,
    surfaceContainerHighest = DarkPlumSurfaceVariant,
    outline = DarkPlumBorder,
    outlineVariant = DarkPlumBorder,
    error = DarkErrorCrimson,
    onError = DarkPlumBackground,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkErrorCrimson
)

/**
 * Convenience accessor for NrityaHub extended color & spacing tokens inside Composables.
 */
object NrityaTheme {
    val colors: NrityaExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNrityaColors.current

    val spacing: NrityaSpacing
        get() = NrityaSpacing
}

@Composable
fun NritahubTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    @Suppress("UNUSED_PARAMETER") dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkNrityaExtendedColors else LightNrityaExtendedColors

    CompositionLocalProvider(LocalNrityaColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = NrityaShapes,
            content = content
        )
    }
}
