package com.simats.nritahub.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Central Material 3 shape scale for NrityaHub, consolidating the codebase's
 * most common corner radii into four clear tiers plus pill containers.
 */
val NrityaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

/**
 * Supplemental shape tokens not covered by stock Material 3 shape slots.
 */
object NrityaShapeTokens {
    val BottomNavSurface = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    val Pill = CircleShape
    val CardDefault = NrityaShapes.large
    val CardNested = NrityaShapes.medium
    val ButtonPrimary = NrityaShapes.large
    val ButtonCompact = NrityaShapes.small
    val Badge = NrityaShapes.small
}
