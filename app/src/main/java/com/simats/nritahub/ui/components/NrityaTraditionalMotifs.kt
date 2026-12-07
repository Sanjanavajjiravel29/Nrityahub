package com.simats.nritahub.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.NrityaSpacing
import com.simats.nritahub.ui.theme.NrityaTheme

/**
 * Subtle traditional temple-arch & lotus emblem badge used in Student headers
 * and formal document headings.
 */
@Composable
fun NrityaTempleCrestBadge(
    modifier: Modifier = Modifier,
    label: String? = "NRITYAHUB"
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(scheme.primaryContainer)
                .border(spacing.borderThin, extended.goldAccent.copy(alpha = 0.65f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(16.dp)) {
                val w = size.width
                val h = size.height
                // Minimal stepped temple gopuram arch + center lotus dot
                drawPath(
                    path = Path().apply {
                        moveTo(w * 0.5f, h * 0.05f)
                        lineTo(w * 0.88f, h * 0.36f)
                        lineTo(w * 0.12f, h * 0.36f)
                        close()
                    },
                    color = scheme.primary
                )
                drawLine(
                    color = scheme.primary,
                    start = Offset(w * 0.28f, h * 0.44f),
                    end = Offset(w * 0.28f, h * 0.90f),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = scheme.primary,
                    start = Offset(w * 0.72f, h * 0.44f),
                    end = Offset(w * 0.72f, h * 0.90f),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = extended.goldAccent,
                    start = Offset(w * 0.15f, h * 0.92f),
                    end = Offset(w * 0.85f, h * 0.92f),
                    strokeWidth = 1.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = extended.goldAccent,
                    radius = 1.4.dp.toPx(),
                    center = Offset(w * 0.5f, h * 0.64f)
                )
            }
        }
        if (!label.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(spacing.sm))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.secondary
            )
        }
    }
}

/**
 * Delicate kolam-inspired diamond and petal hairline divider that frames
 * Bharatanatyam sections without visual clutter in Light and Dark themes.
 */
@Composable
fun NrityaKolamDivider(
    modifier: Modifier = Modifier,
    lineColor: Color = NrityaTheme.colors.cardBorder,
    accentColor: Color = NrityaTheme.colors.goldAccent
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
    ) {
        val w = size.width
        val cy = size.height / 2f
        val center = w / 2f
        val motifHalfWidth = 16.dp.toPx()
        val diamondRadius = 4.2.dp.toPx()
        val hairline = 1.dp.toPx()

        drawLine(
            color = lineColor,
            start = Offset(0f, cy),
            end = Offset((center - motifHalfWidth).coerceAtLeast(0f), cy),
            strokeWidth = hairline
        )
        drawLine(
            color = lineColor,
            start = Offset((center + motifHalfWidth).coerceAtMost(w), cy),
            end = Offset(w, cy),
            strokeWidth = hairline
        )

        // Central kolam diamond
        drawPath(
            path = Path().apply {
                moveTo(center, cy - diamondRadius)
                lineTo(center + diamondRadius, cy)
                lineTo(center, cy + diamondRadius)
                lineTo(center - diamondRadius, cy)
                close()
            },
            color = accentColor.copy(alpha = 0.85f),
            style = Stroke(width = 1.2.dp.toPx(), join = StrokeJoin.Round)
        )

        // Flanking lotus dots
        drawCircle(
            color = accentColor.copy(alpha = 0.75f),
            radius = 1.5.dp.toPx(),
            center = Offset(center - diamondRadius * 2.3f, cy)
        )
        drawCircle(
            color = accentColor.copy(alpha = 0.75f),
            radius = 1.5.dp.toPx(),
            center = Offset(center + diamondRadius * 2.3f, cy)
        )
        drawCircle(
            color = accentColor,
            radius = 1.4.dp.toPx(),
            center = Offset(center, cy)
        )
    }
}

/**
 * Accessible top navigation bar with 48dp minimum touch targets for back navigation,
 * subtle temple crest branding, and optional trailing action(s).
 */
@Composable
fun NrityaTopBar(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    showBrandCrest: Boolean = true,
    trailingContent: (@Composable RowScope.() -> Unit)? = null
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(spacing.minTouchTarget)
                    .semantics { contentDescription = "Back" }
            ) {
                BackArrowGlyph(color = scheme.primary)
            }
            if (showBrandCrest) {
                Spacer(modifier = Modifier.width(spacing.xs))
                NrityaTempleCrestBadge(label = "NRITYAHUB")
            }
        }

        if (trailingContent != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                content = trailingContent
            )
        }
    }
}

/**
 * Reusable 48dp accessible refresh action button replacing Unicode "↻" text glyphs.
 */
@Composable
fun NrityaRefreshIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescriptionText: String = "Refresh"
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing

    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(spacing.minTouchTarget)
            .semantics { contentDescription = contentDescriptionText }
    ) {
        Canvas(modifier = Modifier.size(18.dp)) {
            val stroke = 1.9.dp.toPx()
            drawArc(
                color = scheme.primary,
                startAngle = 45f,
                sweepAngle = 270f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawLine(
                color = scheme.primary,
                start = Offset(size.width * 0.78f, size.height * 0.34f),
                end = Offset(size.width * 0.95f, size.height * 0.50f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = scheme.primary,
                start = Offset(size.width * 0.95f, size.height * 0.50f),
                end = Offset(size.width * 0.74f, size.height * 0.64f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun BackArrowGlyph(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val stroke = 2.dp.toPx()
        drawLine(
            color = color,
            start = Offset(w, h / 2f),
            end = Offset(0f, h / 2f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(w * 0.42f, h * 0.18f),
            end = Offset(0f, h / 2f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(w * 0.42f, h * 0.82f),
            end = Offset(0f, h / 2f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NrityaTraditionalMotifsPreview() {
    NritahubTheme {
        Box(modifier = Modifier.padding(NrityaSpacing.lg)) {
            NrityaTopBar(
                onBackClick = {},
                trailingContent = { NrityaRefreshIconButton(onClick = {}) }
            )
        }
    }
}
