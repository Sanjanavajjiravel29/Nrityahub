package com.simats.nritahub.ui.roster

import android.content.res.Configuration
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
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.simats.nritahub.ui.components.NrityaCard
import com.simats.nritahub.ui.components.NrityaKolamDivider
import com.simats.nritahub.ui.components.NrityaLoadingIndicator
import com.simats.nritahub.ui.components.NrityaMiniTalaAccent
import com.simats.nritahub.ui.components.NrityaRefreshIconButton
import com.simats.nritahub.ui.components.NrityaSecondaryButton
import com.simats.nritahub.ui.components.NrityaSectionHeader
import com.simats.nritahub.ui.components.NrityaStatusBadge
import com.simats.nritahub.ui.components.NrityaStatusTone
import com.simats.nritahub.ui.components.NrityaTintedCard
import com.simats.nritahub.ui.components.NrityaTopBar
import com.simats.nritahub.ui.theme.NrityaTheme
import com.simats.nritahub.ui.theme.NritahubTheme

@Composable
fun StudentDetailScreen(
    studentId: Int,
    viewModel: StudentDetailViewModel = remember(studentId) {
        StudentDetailViewModel(studentId = studentId)
    },
    onBackToPrevious: () -> Unit,
    onOpenSubmissionReview: (Int) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.navigationEvent) {
        when (val event = uiState.navigationEvent) {
            StudentDetailNavigationEvent.NavigateBack -> {
                onBackToPrevious()
                viewModel.onNavigationHandled()
            }
            is StudentDetailNavigationEvent.OpenSubmissionReview -> {
                onOpenSubmissionReview(event.submissionId)
                viewModel.onNavigationHandled()
            }
            StudentDetailNavigationEvent.None -> {}
        }
    }

    StudentDetailContent(
        uiState = uiState,
        onBackClick = viewModel::onBackClicked,
        onRetryClick = viewModel::loadStudentDetails,
        onSubmissionClick = viewModel::onSubmissionClicked
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentDetailContent(
    uiState: StudentDetailUiState,
    onBackClick: () -> Unit = {},
    onRetryClick: () -> Unit = {},
    onSubmissionClick: (Int) -> Unit = {}
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing
    val layoutDirection = LocalLayoutDirection.current

    Scaffold(
        containerColor = scheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = innerPadding.calculateStartPadding(layoutDirection),
                    top = innerPadding.calculateTopPadding(),
                    end = innerPadding.calculateEndPadding(layoutDirection)
                )
                .consumeWindowInsets(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(
                    start = spacing.screenHorizontal,
                    end = spacing.screenHorizontal,
                    top = spacing.screenVertical,
                    bottom = innerPadding.calculateBottomPadding() + spacing.xxxl
                )
        ) {
            // Heritage Top Bar
            NrityaTopBar(
                onBackClick = onBackClick,
                trailingContent = {
                    NrityaRefreshIconButton(
                        onClick = onRetryClick,
                        contentDescriptionText = "Refresh student details"
                    )
                }
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            if (uiState.isLoading) {
                NrityaLoadingIndicator(message = "Loading student profile...")
            } else if (uiState.errorMessage != null) {
                NrityaCard(
                    containerColor = extended.errorContainer,
                    borderColor = extended.errorBorder
                ) {
                    Text(
                        text = if (uiState.isAccessDenied) "Access Restricted" else "Unable to Load Student",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = extended.error
                    )
                    Spacer(modifier = Modifier.height(spacing.xs))
                    Text(
                        text = uiState.errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extended.onErrorContainer
                    )
                    if (!uiState.isAccessDenied) {
                        Spacer(modifier = Modifier.height(spacing.md))
                        NrityaSecondaryButton(
                            text = "Retry",
                            onClick = onRetryClick,
                            contentColor = extended.error,
                            borderColor = extended.errorBorder
                        )
                    }
                }
            } else {
                // Student Profile Summary Card
                NrityaTintedCard(useWarmAlternate = true) {
                    Text(
                        text = "STUDENT PROFILE",
                        style = MaterialTheme.typography.labelSmall,
                        color = extended.onGoldContainer
                    )

                    Spacer(modifier = Modifier.height(spacing.sm))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(scheme.primaryContainer)
                                .border(1.5.dp, extended.goldAccent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = uiState.initials,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = scheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.width(spacing.md))

                        Column(modifier = Modifier.weight(1f)) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                                verticalArrangement = Arrangement.spacedBy(spacing.xs),
                                itemVerticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = uiState.fullName.ifBlank { "Student" },
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onSurface
                                )
                                val statusLower = uiState.status.trim().lowercase()
                                val statusTone = when {
                                    statusLower.contains("inactive") || statusLower.contains("suspend") -> NrityaStatusTone.Error
                                    statusLower.contains("pending") -> NrityaStatusTone.Warning
                                    else -> NrityaStatusTone.Success
                                }
                                NrityaStatusBadge(
                                    text = uiState.status,
                                    tone = statusTone,
                                    bordered = true
                                )
                            }

                            if (uiState.username.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "@${uiState.username}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = extended.onGoldContainer
                                )
                            }
                        }
                    }

                    if (uiState.email.isNotBlank() || uiState.mobile.isNotBlank()) {
                        Spacer(modifier = Modifier.height(spacing.md))
                        NrityaKolamDivider()
                        Spacer(modifier = Modifier.height(spacing.sm))

                        if (uiState.email.isNotBlank()) {
                            Text(
                                text = "Email: ${uiState.email}",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurface
                            )
                        }
                        if (uiState.mobile.isNotBlank()) {
                            Spacer(modifier = Modifier.height(spacing.xxs))
                            Text(
                                text = "Mobile: ${uiState.mobile}",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(spacing.md))

                // Batch & Schedule Card
                NrityaTintedCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ENROLLED BATCH",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.primary
                        )
                        NrityaMiniTalaAccent()
                    }
                    Spacer(modifier = Modifier.height(spacing.xs))
                    Text(
                        text = uiState.batchName.ifBlank { "Assigned Batch" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onPrimaryContainer
                    )
                    val meta = listOf(uiState.danceStyle, uiState.level, uiState.studio)
                        .filter { it.isNotBlank() }
                        .joinToString(" · ")
                    if (meta.isNotBlank()) {
                        Spacer(modifier = Modifier.height(spacing.xxs))
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = extended.onGoldContainer
                        )
                    }
                    if (uiState.scheduleText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(spacing.xxs))
                        Text(
                            text = uiState.scheduleText,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spacing.xl))

                // Attendance Summary Section
                NrityaSectionHeader(
                    title = "Attendance overview",
                    useEditorialSerif = true
                )

                Spacer(modifier = Modifier.height(spacing.sm))

                NrityaCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.attendancePercentageText,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface
                            )
                            Text(
                                text = uiState.attendanceClassesText,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                            verticalArrangement = Arrangement.spacedBy(spacing.xs)
                        ) {
                            NrityaStatusBadge(
                                text = "${uiState.presentCount} Present",
                                tone = NrityaStatusTone.Success,
                                bordered = true
                            )
                            NrityaStatusBadge(
                                text = "${uiState.absentCount} Absent",
                                tone = NrityaStatusTone.Error,
                                bordered = true
                            )
                        }
                    }

                    if (uiState.recentAttendance.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(spacing.md))
                        HorizontalDivider(color = extended.cardBorder, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(spacing.sm))
                        uiState.recentAttendance.forEachIndexed { idx, rec ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = rec.date,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                val recLower = rec.status.lowercase()
                                val recTone = when (recLower) {
                                    "present" -> NrityaStatusTone.Success
                                    "absent" -> NrityaStatusTone.Error
                                    else -> NrityaStatusTone.Plum
                                }
                                NrityaStatusBadge(
                                    text = rec.status,
                                    tone = recTone
                                )
                            }
                            if (idx < uiState.recentAttendance.lastIndex) {
                                HorizontalDivider(color = extended.cardBorder.copy(alpha = 0.6f))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(spacing.xl))

                // Practice Submissions Section
                NrityaSectionHeader(
                    title = "Practice submissions (${uiState.submissionsCount})",
                    useEditorialSerif = true
                )

                Spacer(modifier = Modifier.height(spacing.sm))

                NrityaCard(contentPadding = PaddingValues(0.dp)) {
                    if (uiState.submissions.isEmpty()) {
                        Text(
                            text = "No practice submissions recorded for your batches yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                            modifier = Modifier.padding(spacing.cardPadding)
                        )
                    } else {
                        uiState.submissions.forEachIndexed { idx, sub ->
                            val isReviewed = sub.status.equals("Reviewed", ignoreCase = true)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 56.dp)
                                    .clickable { onSubmissionClick(sub.id) }
                                    .padding(spacing.md),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = sub.topic,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = scheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Submitted ${sub.submittedAt}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = scheme.onSurfaceVariant
                                    )
                                    if (!sub.feedbackPreview.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = sub.feedbackPreview,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = extended.onGoldContainer
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(spacing.xs))

                                NrityaStatusBadge(
                                    text = sub.status,
                                    tone = if (isReviewed) NrityaStatusTone.Success else NrityaStatusTone.Warning,
                                    bordered = true
                                )
                            }

                            if (idx < uiState.submissions.lastIndex) {
                                HorizontalDivider(
                                    color = extended.cardBorder,
                                    thickness = 1.dp,
                                    modifier = Modifier.padding(horizontal = spacing.md)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun StudentDetailScreenPreview() {
    NritahubTheme {
        StudentDetailContent(
            uiState = StudentDetailUiState(
                studentId = 28,
                initials = "NS",
                fullName = "Niharika Sen",
                email = "niharika.sen@example.com",
                batchName = "Bharatanatyam - Foundation F1",
                danceStyle = "Bharatanatyam",
                level = "Foundation",
                studio = "Studio 2",
                attendancePercentageText = "92%",
                attendanceClassesText = "11/12 classes attended",
                presentCount = 11,
                absentCount = 1
            )
        )
    }
}
