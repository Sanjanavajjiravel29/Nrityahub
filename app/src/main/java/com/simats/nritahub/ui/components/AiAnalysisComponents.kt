package com.simats.nritahub.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.simats.nritahub.data.remote.dto.AiMovementAnalysisDto
import com.simats.nritahub.ui.theme.CardBackground
import com.simats.nritahub.ui.theme.CardBorder
import com.simats.nritahub.ui.theme.CreamBackground
import com.simats.nritahub.ui.theme.DarkMaroonText
import com.simats.nritahub.ui.theme.DeepPlum
import com.simats.nritahub.ui.theme.MediumMaroonText
import com.simats.nritahub.ui.theme.MutedBodyText
import com.simats.nritahub.ui.theme.SoftLavenderBadge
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
        modifier = modifier.background(Color(0xFFF3ECE5)),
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
                color = DeepPlum
            )
        } else {
            Text(
                text = if (hasError) "Image preview unavailable" else "No image",
                fontSize = 11.sp,
                color = MutedBodyText
            )
        }
    }
}

/**
 * AI Movement Analysis evaluation card rendered for both Instructor and Student.
 */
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
        overall >= 75 -> Color(0xFF2E7D32)
        overall >= 50 -> Color(0xFFA05C1C)
        else -> Color(0xFFC62828)
    }

    val badgeBg = when {
        isCompleted -> Color(0xFFE8F5E9)
        isFailed -> Color(0xFFFFEBEE)
        else -> Color(0xFFFFF3E0)
    }
    val badgeFg = when {
        isCompleted -> Color(0xFF2E7D32)
        isFailed -> Color(0xFFC62828)
        else -> Color(0xFFA05C1C)
    }
    val badgeLabel = when {
        isCompleted -> if (isInstructorView) "AI Complete" else "Validated"
        statusUpper == "PROCESSING" -> "Processing"
        statusUpper == "QUEUED" -> "Queued"
        isFailed -> "Failed"
        else -> ai.status
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF7F4)),
        border = BorderStroke(1.dp, CardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header Row: Sparkles / AI Badge + Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(DeepPlum),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✨", fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = if (isInstructorView) "AI MOVEMENT ANALYSIS" else "AI POSTURE REPORT",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = DeepPlum
                        )
                        Text(
                            text = if (isInstructorView) "Automated Biomechanics Evaluation" else "Validated Posture & Rhythm Analysis",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DarkMaroonText
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .background(badgeBg, shape = RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badgeLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeFg
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (isInProgress) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftLavenderBadge),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                color = DeepPlum,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (statusUpper == "PROCESSING") {
                                    "Analyzing dance posture, araimandi depth, and tala sync..."
                                } else {
                                    "Queued for MediaPipe & FastDTW movement evaluation."
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkMaroonText
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Scores and observations will appear here once processing completes.",
                            fontSize = 11.sp,
                            color = MutedBodyText
                        )
                        if (statusUpper == "QUEUED" && onRetryAi != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = onRetryAi,
                                enabled = !isRetrying,
                                border = BorderStroke(1.dp, DeepPlum),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (isRetrying) "Triggering Analysis..." else "Run AI Analysis Now",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DeepPlum
                                )
                            }
                        }
                    }
                }
                return@Column
            }

            if (!isCompleted) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    border = BorderStroke(1.dp, Color(0xFFFFCDD2)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "AI ANALYSIS UNAVAILABLE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = Color(0xFFC62828)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = ai.errorMessage?.takeIf { it.isNotBlank() }
                                ?: "Movement analysis could not complete for this recording.",
                            fontSize = 12.sp,
                            color = DarkMaroonText,
                            lineHeight = 17.sp
                        )
                        if (onRetryAi != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = onRetryAi,
                                enabled = !isRetrying,
                                colors = ButtonDefaults.buttonColors(containerColor = DeepPlum),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (isRetrying) "Retrying Analysis..." else "Retry AI Analysis",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
                return@Column
            }

            // Overall Score Summary Row (Only rendered when status == COMPLETED)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SoftLavenderBadge),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "OVERALL MOVEMENT MATCH",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = DeepPlum
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = when {
                                overall >= 80 -> "Excellent Alignment & Form"
                                overall >= 65 -> "Good Foundation, Minor Adjustments Needed"
                                overall >= 50 -> "Fair Form, Focus on Araimandi Depth"
                                else -> "Needs Practice on Stance & Alignment"
                            },
                            fontSize = 12.sp,
                            color = DarkMaroonText
                        )
                    }

                    // Score Circle
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(CardBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$overall%",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = scoreColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Biomechanical Breakdown Metrics
            Text(
                text = "Biomechanical Evaluation Parameters:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = DeepPlum
            )

            Spacer(modifier = Modifier.height(8.dp))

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
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = CardBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Observed Strengths:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
                Spacer(modifier = Modifier.height(4.dp))
                ai.strengths.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("✓", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = item, fontSize = 12.sp, color = DarkMaroonText, lineHeight = 16.sp)
                    }
                }
            }

            // Areas for Improvement Section
            if (ai.areasForImprovement.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Areas for Improvement & Practice:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFA05C1C)
                )
                Spacer(modifier = Modifier.height(4.dp))
                ai.areasForImprovement.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("💡", fontSize = 11.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = item, fontSize = 12.sp, color = DarkMaroonText, lineHeight = 16.sp)
                    }
                }
            }

            // Pose Comparison Keyframe Snapshot Preview
            val snapshotUrl = ai.comparisonSnapshotFullUrl ?: ai.comparisonSnapshotUrl
            if (!snapshotUrl.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = CardBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Keyframe Pose Comparison (AI vs Reference):",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepPlum
                )
                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(12.dp))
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
                            .background(Color.Black.copy(alpha = 0.65f), shape = RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .align(Alignment.BottomEnd)
                    ) {
                        Text("Tap to Zoom", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Instructor Apply Suggestions Action Button
            if (isInstructorView && onApplySuggestions != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onApplySuggestions,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepPlum),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Apply AI Suggestions to Checklist",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricRow(
    label: String,
    detail: String,
    score: Int
) {
    val barColor = when {
        score >= 75 -> Color(0xFF2E7D32)
        score >= 50 -> Color(0xFFA05C1C)
        else -> Color(0xFFC62828)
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
                Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DarkMaroonText)
                Text(text = detail, fontSize = 10.sp, color = MutedBodyText)
            }
            Text(
                text = "$score%",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = barColor
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { score / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = barColor,
            trackColor = Color(0xFFEADBCE)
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
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .padding(vertical = 24.dp),
        title = {
            Column {
                Text(
                    text = "Side-by-Side Pose Comparison",
                    fontFamily = FontFamily.Serif,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkMaroonText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Instructor Reference (Left) vs Student Submission (Right)",
                    fontSize = 11.sp,
                    color = MutedBodyText
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    RemoteImage(
                        url = snapshotUrl,
                        contentDescription = "Side-by-side pose comparison",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Pose Key: Cyan skeleton represents Instructor reference. Colored skeleton represents Student posture with Araimandi & Turnout metrics.",
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = MutedBodyText
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = DeepPlum),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Close", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    )
}
