package com.simats.nritahub.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.NrityaShapeTokens
import com.simats.nritahub.ui.theme.NrityaSpacing
import com.simats.nritahub.ui.theme.NrityaTheme

/**
 * Semantic status variants mapped centrally to the active Material/extended color scheme.
 */
enum class NrityaStatusTone {
    Neutral,
    Plum,
    Gold,
    Success,
    Warning,
    Error
}

@Immutable
private data class ToneColorPair(
    val container: Color,
    val content: Color,
    val border: Color
)

@Composable
private fun resolveToneColors(tone: NrityaStatusTone): ToneColorPair {
    val extended = NrityaTheme.colors
    val scheme = MaterialTheme.colorScheme
    return when (tone) {
        NrityaStatusTone.Neutral -> ToneColorPair(
            container = extended.warmSurface,
            content = scheme.onSurfaceVariant,
            border = extended.cardBorder
        )
        NrityaStatusTone.Plum -> ToneColorPair(
            container = scheme.primaryContainer,
            content = scheme.primary,
            border = extended.cardBorder
        )
        NrityaStatusTone.Gold -> ToneColorPair(
            container = extended.goldContainer,
            content = extended.onGoldContainer,
            border = extended.goldAccent.copy(alpha = 0.4f)
        )
        NrityaStatusTone.Success -> ToneColorPair(
            container = extended.successContainer,
            content = extended.onSuccessContainer,
            border = extended.successBorder
        )
        NrityaStatusTone.Warning -> ToneColorPair(
            container = extended.warningContainer,
            content = extended.onWarningContainer,
            border = extended.warningBorder
        )
        NrityaStatusTone.Error -> ToneColorPair(
            container = extended.errorContainer,
            content = extended.onErrorContainer,
            border = extended.errorBorder
        )
    }
}

/**
 * Compact status pill badge replacing inline color literals for fee, attendance,
 * homework, and AI status indicators.
 */
@Composable
fun NrityaStatusBadge(
    text: String,
    modifier: Modifier = Modifier,
    tone: NrityaStatusTone = NrityaStatusTone.Neutral,
    bordered: Boolean = false,
    shape: Shape = NrityaShapeTokens.Badge
) {
    val palette = resolveToneColors(tone)
    val baseModifier = modifier
        .clip(shape)
        .background(palette.container)
        .let { if (bordered) it.border(NrityaSpacing.borderThin, palette.border, shape) else it }
        .padding(horizontal = 10.dp, vertical = 4.dp)

    Box(
        modifier = baseModifier,
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = palette.content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Shared feedback banner for inline error, warning, or success messages with optional retry.
 */
@Composable
fun NrityaFeedbackBanner(
    message: String,
    modifier: Modifier = Modifier,
    tone: NrityaStatusTone = NrityaStatusTone.Error,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val palette = resolveToneColors(tone)
    Card(
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(containerColor = palette.container),
        border = BorderStroke(NrityaSpacing.borderThin, palette.border),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(NrityaSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = palette.content,
                modifier = Modifier.weight(1f)
            )
            if (!actionLabel.isNullOrBlank() && onActionClick != null) {
                Spacer(modifier = Modifier.width(NrityaSpacing.sm))
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.content,
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.extraSmall)
                        .clickable { onActionClick() }
                        .padding(horizontal = NrityaSpacing.sm, vertical = NrityaSpacing.xs)
                )
            }
        }
    }
}

/**
 * Standard NrityaHub loading indicator with optional supporting label and inline layout mode.
 */
@Composable
fun NrityaLoadingIndicator(
    modifier: Modifier = Modifier,
    message: String? = null,
    inline: Boolean = false
) {
    if (inline) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = NrityaSpacing.sm),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 2.dp
            )
            if (!message.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(NrityaSpacing.sm))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = NrityaSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 2.5.dp
            )
            if (!message.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(NrityaSpacing.md))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Standard empty-state card used when a list, schedule, or review queue has no records.
 */
@Composable
fun NrityaEmptyState(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    NrityaCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
            Spacer(modifier = Modifier.height(NrityaSpacing.md))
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
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(NrityaSpacing.xs))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (!actionLabel.isNullOrBlank() && onActionClick != null) {
                Spacer(modifier = Modifier.height(NrityaSpacing.lg))
                NrityaTonalButton(
                    text = actionLabel,
                    onClick = onActionClick
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NrityaStatusFeedbackPreview() {
    NritahubTheme {
        Column(
            modifier = Modifier.padding(NrityaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(NrityaSpacing.md)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(NrityaSpacing.sm)) {
                NrityaStatusBadge(text = "Paid", tone = NrityaStatusTone.Success, bordered = true)
                NrityaStatusBadge(text = "Pending", tone = NrityaStatusTone.Warning, bordered = true)
                NrityaStatusBadge(text = "Overdue", tone = NrityaStatusTone.Error, bordered = true)
                NrityaStatusBadge(text = "Stage Gold", tone = NrityaStatusTone.Gold)
            }
            NrityaFeedbackBanner(
                message = "Unable to refresh notifications.",
                tone = NrityaStatusTone.Error,
                actionLabel = "Retry",
                onActionClick = {}
            )
            NrityaLoadingIndicator(message = "Loading practice records...", inline = true)
            NrityaEmptyState(
                eyebrow = "Practice Queue",
                title = "No Pending Submissions",
                description = "Student dance practice recordings will appear here once submitted."
            )
        }
    }
}
