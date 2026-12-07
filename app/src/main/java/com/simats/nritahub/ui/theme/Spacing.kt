package com.simats.nritahub.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Standard 4dp-grid spacing, padding, border, and minimum-touch-target tokens
 * derived from the existing NrityaHub layouts and Material accessibility guidelines.
 */
@Immutable
object NrityaSpacing {
    val xxs: Dp = 2.dp
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 20.dp
    val xxl: Dp = 24.dp
    val xxxl: Dp = 32.dp

    // Layout chrome & container defaults
    val screenHorizontal: Dp = 20.dp
    val screenVertical: Dp = 12.dp
    val cardPadding: Dp = 18.dp
    val cardPaddingCompact: Dp = 14.dp
    val sectionGap: Dp = 16.dp
    val itemGap: Dp = 12.dp

    // Borders & controls
    val borderThin: Dp = 1.dp
    val minTouchTarget: Dp = 48.dp
    val buttonHeight: Dp = 50.dp
    val heroButtonHeight: Dp = 54.dp
    val compactButtonHeight: Dp = 40.dp
}
