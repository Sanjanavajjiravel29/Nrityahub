package com.simats.nritahub.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.NrityaShapeTokens
import com.simats.nritahub.ui.theme.NrityaSpacing
import com.simats.nritahub.ui.theme.NrityaTheme

/**
 * Standard bordered surface card container following NrityaHub's warm flat card style.
 */
@Composable
fun NrityaCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = NrityaTheme.colors.cardBorder,
    borderWidth: Dp = NrityaSpacing.borderThin,
    shape: Shape = NrityaShapeTokens.CardDefault,
    contentPadding: PaddingValues = PaddingValues(NrityaSpacing.cardPadding),
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = CardDefaults.cardColors(containerColor = containerColor)
    val elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    val border = if (borderWidth > 0.dp) BorderStroke(borderWidth, borderColor) else null

    if (onClick != null) {
        Card(
            onClick = onClick,
            shape = shape,
            colors = colors,
            elevation = elevation,
            border = border,
            modifier = modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                content = content
            )
        }
    } else {
        Card(
            shape = shape,
            colors = colors,
            elevation = elevation,
            border = border,
            modifier = modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                content = content
            )
        }
    }
}

/**
 * Soft-tinted highlighted card (Soft Lavender or Warm Surface) for featured schedules
 * and callouts.
 */
@Composable
fun NrityaTintedCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    useWarmAlternate: Boolean = false,
    shape: Shape = NrityaShapeTokens.CardDefault,
    contentPadding: PaddingValues = PaddingValues(NrityaSpacing.cardPadding),
    content: @Composable ColumnScope.() -> Unit
) {
    val bgColor = if (useWarmAlternate) {
        NrityaTheme.colors.warmSurface
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    NrityaCard(
        modifier = modifier,
        onClick = onClick,
        containerColor = bgColor,
        borderColor = NrityaTheme.colors.cardBorder,
        shape = shape,
        contentPadding = contentPadding,
        content = content
    )
}

/**
 * Consistent section heading block supporting an optional uppercase eyebrow kicker,
 * serif/sans title, supporting subtitle, and trailing slot.
 */
@Composable
fun NrityaSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    subtitle: String? = null,
    useEditorialSerif: Boolean = false,
    trailingContent: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (!eyebrow.isNullOrBlank()) {
                Text(
                    text = eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(NrityaSpacing.xs))
            }
            Text(
                text = title,
                style = if (useEditorialSerif) {
                    MaterialTheme.typography.headlineSmall
                } else {
                    MaterialTheme.typography.titleMedium
                },
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(NrityaSpacing.xxs))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        trailingContent?.invoke()
    }
}

@Preview(showBackground = true)
@Composable
private fun NrityaCardsPreview() {
    NritahubTheme {
        Column(
            modifier = Modifier.padding(NrityaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(NrityaSpacing.md)
        ) {
            NrityaSectionHeader(
                eyebrow = "Upcoming Practice",
                title = "Adavu Foundations",
                subtitle = "Tuesday & Thursday · 6:00 PM",
                useEditorialSerif = true
            )
            NrityaTintedCard {
                Text(
                    text = "Evening Bharatanatyam Batch",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(NrityaSpacing.xs))
                Text(
                    text = "Studio A · Focus on Araimandi posture",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            NrityaCard {
                Text(
                    text = "Standard Surface Card",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
