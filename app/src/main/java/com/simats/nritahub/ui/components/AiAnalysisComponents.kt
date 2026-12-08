package com.simats.nritahub.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.simats.nritahub.data.remote.dto.AiMovementAnalysisDto
import com.simats.nritahub.ui.theme.NrityaShapeTokens
import com.simats.nritahub.ui.theme.NrityaSpacing
import com.simats.nritahub.ui.theme.NrityaTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/**
 * Standard native image loader for Compose using Android HttpURLConnection & BitmapFactory.
 */
@Composable
fun RemoteImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    var bitmap by remember(url) { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember(url) { mutableStateOf(!url.isNullOrBlank()) }
    var hasError by remember(url) { mutableStateOf(false) }

    LaunchedEffect(url) {
        if (url.isNullOrBlank()) {
            isLoading = false
            return@LaunchedEffect
        }
        isLoading = true
        hasError = false
        withContext(Dispatchers.IO) {
            try {
                val connection = URL(url).openConnection() as HttpURLConnection
                connection.connectTimeout = 8000
                connection.readTimeout = 12000
                connection.doInput = true
                connection.connect()
                val input = connection.inputStream
                val decoded = BitmapFactory.decodeStream(input)
                input.close()
                bitmap = decoded
                isLoading = false
            } catch (e: Exception) {
                hasError = true
                isLoading = false
            }
        }
    }

    Box(
        modifier = modifier.background(extended.warmSurface),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale
            )
        } else if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp,
                color = scheme.primary
            )
        } else {
            Text(
                text = if (hasError) "Image preview unavailable" else "No image",
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant
            )
        }
    }
}

/**
 * AI Movement Analysis evaluation card rendered for both Instructor and Student.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiMovementAnalysisCard(
    ai: AiMovementAnalysisDto,
    isInstructorView: Boolean = false,
    onApplySuggestions: (() -> Unit)? = null,
    onOpenSnapshot: () -> Unit = {},
    onRetryAi: (() -> Unit)? = null,
    isRetrying: Boolean = false,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing

    val statusUpper = ai.status.trim().uppercase()
    val isCompleted = statusUpper == "COMPLETED"
    val isFailed = statusUpper == "FAILED"
    val isInProgress = statusUpper == "QUEUED" || statusUpper == "PROCESSING"

    val overall = ai.overallScore?.toInt() ?: 0
    val aramandi = ai.aramandiScore?.toInt() ?: 0
    val posture = ai.postureScore?.toInt() ?: 0
    val arms = ai.armAlignmentScore?.toInt() ?: 0
    val timing = ai.timingSyncScore?.toInt() ?: 0
    val stability = ai.stabilityScore?.toInt() ?: 0

    val scoreColor = when {
        overall >= 75 -> extended.success
        overall >= 50 -> extended.warning
        else -> extended.error
    }

    val badgeTone = when {
        isCompleted -> NrityaStatusTone.Success
        isFailed -> NrityaStatusTone.Error
        else -> NrityaStatusTone.Warning
    }
    val badgeLabel = when {
        isCompleted -> if (isInstructorView) "AI Complete" else "Validated"
        statusUpper == "PROCESSING" -> "Processing"
        statusUpper == "QUEUED" -> "Queued"
        isFailed -> "Failed"
        else -> ai.status
    }

    NrityaTintedCard(
        useWarmAlternate = true,
        modifier = modifier
    ) {
        // Header Row: Sparkles / AI Badge + Status
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(scheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(16.dp)) {
                        val w = size.width
                        val h = size.height
                        val cx = w / 2f
                        val cy = h / 2f
                        drawPath(
                            path = Path().apply {
                                moveTo(cx, 0f)
                                quadraticTo(cx * 1.15f, cy * 0.85f, w, cy)
                                quadraticTo(cx * 1.15f, cy * 1.15f, cx, h)
                                quadraticTo(cx * 0.85f, cy * 1.15f, 0f, cy)
                                quadraticTo(cx * 0.85f, cy * 0.85f, cx, 0f)
                                close()
                            },
                            color = scheme.onPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(spacing.sm))
                Column {
                    Text(
                        text = if (isInstructorView) "AI MOVEMENT ANALYSIS" else "AI POSTURE REPORT",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.primary
                    )
                    Text(
                        text = if (isInstructorView) "Automated Biomechanics Evaluation" else "Validated Posture & Rhythm Analysis",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onSurface
                    )
                }
            }

            NrityaStatusBadge(
                text = badgeLabel,
                tone = badgeTone,
                bordered = true
            )
        }

        Spacer(modifier = Modifier.height(spacing.md))

        if (isInProgress) {
            NrityaTintedCard(
                shape = NrityaShapeTokens.CardNested,
                contentPadding = PaddingValues(spacing.md)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        color = scheme.primary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(spacing.sm))
                    Text(
                        text = if (statusUpper == "PROCESSING") {
                            "Analyzing dance posture, araimandi depth, and tala sync..."
                        } else {
                            "Queued for MediaPipe & FastDTW movement evaluation."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onPrimaryContainer
                    )
                }
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = "Scores and observations will appear here once processing completes.",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant
                )
                if (statusUpper == "QUEUED" && onRetryAi != null) {
                    Spacer(modifier = Modifier.height(spacing.sm))
                    NrityaSecondaryButton(
                        text = if (isRetrying) "Triggering Analysis..." else "Run AI Analysis Now",
                        onClick = onRetryAi,
                        enabled = !isRetrying,
                        minHeight = NrityaSpacing.compactButtonHeight
                    )
                }
            }
            return@NrityaTintedCard
        }

        if (!isCompleted) {
            NrityaCard(
                containerColor = extended.errorContainer,
                borderColor = extended.errorBorder,
                shape = NrityaShapeTokens.CardNested,
                contentPadding = PaddingValues(spacing.md)
            ) {
                Text(
                    text = "AI ANALYSIS UNAVAILABLE",
                    style = MaterialTheme.typography.labelSmall,
                    color = extended.error
                )
                Spacer(modifier = Modifier.height(spacing.xxs))
                Text(
                    text = ai.errorMessage?.takeIf { it.isNotBlank() }
                        ?: "Movement analysis could not complete for this recording.",
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.onErrorContainer
                )
                if (onRetryAi != null) {
                    Spacer(modifier = Modifier.height(spacing.sm))
                    NrityaPrimaryButton(
                        text = if (isRetrying) "Retrying Analysis..." else "Retry AI Analysis",
                        onClick = onRetryAi,
                        enabled = !isRetrying,
                        isLoading = isRetrying,
                        minHeight = NrityaSpacing.compactButtonHeight,
                        shape = NrityaShapeTokens.ButtonCompact
                    )
                }
            }
            return@NrityaTintedCard
        }

        // Overall Score Summary Row (Only rendered when status == COMPLETED)
        NrityaTintedCard(
            shape = NrityaShapeTokens.CardNested,
            contentPadding = PaddingValues(spacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "OVERALL MOVEMENT MATCH",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.primary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = when {
                            overall >= 80 -> "Excellent Alignment & Form"
                            overall >= 65 -> "Good Foundation, Minor Adjustments Needed"
                            overall >= 50 -> "Fair Form, Focus on Araimandi Depth"
                            else -> "Needs Practice on Stance & Alignment"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onPrimaryContainer
                    )
                }

                Spacer(modifier = Modifier.width(spacing.sm))

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(scheme.surface)
                        .border(BorderStroke(1.5.dp, scoreColor.copy(alpha = 0.45f)), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$overall%",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = scoreColor
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spacing.md))

        // Biomechanical Breakdown Metrics
        Text(
            text = "Biomechanical Evaluation Parameters",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = scheme.primary
        )

        Spacer(modifier = Modifier.height(spacing.xs))

        MetricRow(
            label = "Araimandi Stance Depth",
            detail = "Hip-knee flexion & turnout geometry",
            score = aramandi
        )
        MetricRow(
            label = "Spine & Torso Posture",
            detail = "Upper body verticality & Anga Shuddham",
            score = posture
        )
        MetricRow(
            label = "Arm Line Alignment",
            detail = "Elbow elevation & Natyarambham line",
            score = arms
        )
        MetricRow(
            label = "Timing & Tala Sync",
            detail = "Temporal synchronization via Dynamic Time Warping",
            score = timing
        )
        MetricRow(
            label = "Balance & Core Stability",
            detail = "Torso stability throughout movement sequence",
            score = stability
        )

        // Strengths Section
        if (ai.strengths.isNotEmpty()) {
            Spacer(modifier = Modifier.height(spacing.sm))
            HorizontalDivider(color = extended.cardBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(spacing.sm))

            Text(
                text = "Observed Strengths",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = extended.success
            )
            Spacer(modifier = Modifier.height(spacing.xxs))
            ai.strengths.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "✓",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = extended.success
                    )
                    Spacer(modifier = Modifier.width(spacing.xs))
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurface
                    )
                }
            }
        }

        // Areas for Improvement Section
        if (ai.areasForImprovement.isNotEmpty()) {
            Spacer(modifier = Modifier.height(spacing.sm))
            Text(
                text = "Areas for Improvement & Practice",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = extended.warning
            )
            Spacer(modifier = Modifier.height(spacing.xxs))
            ai.areasForImprovement.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Canvas(
                        modifier = Modifier
                            .padding(top = 5.dp)
                            .size(8.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        drawPath(
                            path = Path().apply {
                                moveTo(w / 2f, 0f)
                                lineTo(w, h / 2f)
                                lineTo(w / 2f, h)
                                lineTo(0f, h / 2f)
                                close()
                            },
                            color = extended.warning
                        )
                    }
                    Spacer(modifier = Modifier.width(spacing.xs))
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurface
                    )
                }
            }
        }

        // Pose Comparison Keyframe Snapshot Preview
        val snapshotUrl = ai.comparisonSnapshotFullUrl ?: ai.comparisonSnapshotUrl
        if (!snapshotUrl.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(spacing.md))
            HorizontalDivider(color = extended.cardBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(spacing.sm))

            Text(
                text = "Keyframe Pose Comparison (AI vs Reference)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = scheme.primary
            )
            Spacer(modifier = Modifier.height(spacing.xs))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(NrityaShapeTokens.Badge)
                    .clickable { onOpenSnapshot() }
            ) {
                RemoteImage(
                    url = snapshotUrl,
                    contentDescription = "Side-by-side pose comparison",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .padding(8.dp)
                        .background(Color.Black.copy(alpha = 0.70f), shape = RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .align(Alignment.BottomEnd)
                ) {
                    Text(
                        text = "Tap to Zoom",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Instructor Apply Suggestions Action Button
        if (isInstructorView && onApplySuggestions != null) {
            Spacer(modifier = Modifier.height(spacing.md))
            NrityaPrimaryButton(
                text = "Apply AI Suggestions to Checklist",
                onClick = onApplySuggestions,
                minHeight = NrityaSpacing.compactButtonHeight,
                shape = NrityaShapeTokens.ButtonCompact
            )
        }
    }
}

@Composable
private fun MetricRow(
    label: String,
    detail: String,
    score: Int
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val barColor = when {
        score >= 75 -> extended.success
        score >= 50 -> extended.warning
        else -> extended.error
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurface
                )
                Text(
                    text = detail,
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant
                )
            }
            Text(
                text = "$score%",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = barColor
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (score / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = barColor,
            trackColor = extended.warmSurface
        )
    }
}

/**
 * Full-screen modal dialog showing the side-by-side pose snapshot comparison.
 */
@Composable
fun AiSnapshotDialog(
    snapshotUrl: String?,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = scheme.surface,
        shape = NrityaShapeTokens.CardDefault,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .padding(vertical = 24.dp),
        title = {
            Column {
                Text(
                    text = "Side-by-Side Pose Comparison",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Instructor Reference (Left) vs Student Submission (Right)",
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .clip(NrityaShapeTokens.Badge)
                ) {
                    RemoteImage(
                        url = snapshotUrl,
                        contentDescription = "Side-by-side pose comparison",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }

                Spacer(modifier = Modifier.height(spacing.sm))

                Text(
                    text = "Pose Key: Cyan skeleton represents Instructor reference. Colored skeleton represents Student posture with Araimandi & Turnout metrics.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            NrityaPrimaryButton(
                text = "Close",
                onClick = onDismiss,
                fillMaxWidth = false,
                minHeight = NrityaSpacing.compactButtonHeight,
                shape = NrityaShapeTokens.ButtonCompact
            )
        }
    )
}
