package com.simats.nritahub.ui.attendance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.simats.nritahub.ui.components.NrityaCard
import com.simats.nritahub.ui.components.NrityaEmptyState
import com.simats.nritahub.ui.components.NrityaFeedbackBanner
import com.simats.nritahub.ui.components.NrityaKolamDivider
import com.simats.nritahub.ui.components.NrityaLoadingIndicator
import com.simats.nritahub.ui.components.NrityaRefreshIconButton
import com.simats.nritahub.ui.components.NrityaSectionHeader
import com.simats.nritahub.ui.components.NrityaStatusBadge
import com.simats.nritahub.ui.components.NrityaStatusTone
import com.simats.nritahub.ui.components.NrityaTintedCard
import com.simats.nritahub.ui.components.NrityaTopBar
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.NrityaShapeTokens
import com.simats.nritahub.ui.theme.NrityaTheme

@Composable
fun AttendanceHistoryScreen(
    viewModel: AttendanceHistoryViewModel = remember { AttendanceHistoryViewModel() },
    onBackToPrevious: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.navigationEvent) {
        when (uiState.navigationEvent) {
            AttendanceHistoryNavigationEvent.NavigateBack -> {
                onBackToPrevious()
                viewModel.onNavigationHandled()
            }
            AttendanceHistoryNavigationEvent.None -> {}
        }
    }

    AttendanceHistoryContent(
        uiState = uiState,
        onRefreshClick = viewModel::refresh,
        onBackClick = viewModel::onBackClicked
    )
}

@Composable
fun AttendanceHistoryContent(
    uiState: AttendanceHistoryUiState,
    onRefreshClick: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing
    val layoutDirection = LocalLayoutDirection.current
    val isLightTheme = scheme.background.luminance() > 0.5f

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
            // Traditional Top Bar with Accessible Back & Refresh Controls
            NrityaTopBar(
                onBackClick = onBackClick,
                trailingContent = {
                    NrityaRefreshIconButton(
                        onClick = onRefreshClick,
                        contentDescriptionText = "Refresh attendance history"
                    )
                }
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            Text(
                text = "ATTENDANCE RECORD",
                style = MaterialTheme.typography.labelSmall,
                color = extended.onGoldContainer
            )
            Spacer(modifier = Modifier.height(spacing.xs))
            Text(
                text = uiState.title,
                style = MaterialTheme.typography.displayMedium,
                color = scheme.onBackground
            )

            Spacer(modifier = Modifier.height(spacing.md))
            NrityaKolamDivider()
            Spacer(modifier = Modifier.height(spacing.md))

            if (uiState.errorMessage != null) {
                NrityaFeedbackBanner(
                    message = uiState.errorMessage,
                    tone = NrityaStatusTone.Error,
                    actionLabel = "Retry",
                    onActionClick = onRefreshClick
                )
                Spacer(modifier = Modifier.height(spacing.md))
            }

            // Attendance Rate Overview Card
            NrityaTintedCard {
                Box(
                    modifier = Modifier
                        .clip(NrityaShapeTokens.Badge)
                        .background(if (isLightTheme) scheme.surface else extended.goldContainer)
                        .border(
                            spacing.borderThin,
                            extended.goldAccent.copy(alpha = if (isLightTheme) 0.75f else 0.5f),
                            NrityaShapeTokens.Badge
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "OVERALL ATTENDANCE",
                        style = MaterialTheme.typography.labelSmall,
                        color = extended.onGoldContainer
                    )
                }

                Spacer(modifier = Modifier.height(spacing.md))

                Text(
                    text = uiState.attendancePercentage,
                    style = MaterialTheme.typography.displayLarge,
                    color = scheme.onPrimaryContainer
                )

                Spacer(modifier = Modifier.height(spacing.xs))

                Text(
                    text = uiState.attendanceSummary,
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onPrimaryContainer
                )

                Spacer(modifier = Modifier.height(spacing.xxs))

                Text(
                    text = uiState.attendanceSubtext,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.secondary
                )

                val progressFraction = remember(uiState.attendancePercentage) {
                    val numeric = uiState.attendancePercentage
                        .trim()
                        .removeSuffix("%")
                        .toFloatOrNull()
                    numeric?.let { (it / 100f).coerceIn(0f, 1f) }
                }

                if (progressFraction != null) {
                    Spacer(modifier = Modifier.height(spacing.md))
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        color = scheme.primary,
                        trackColor = scheme.surface.copy(alpha = if (isLightTheme) 0.7f else 0.35f),
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(MaterialTheme.shapes.extraSmall)
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.md))

            // Equal-Width Breakdown Chips Row (Present / Absent / Excused)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                AttendanceBreakdownTile(
                    label = "Present \u00B7 ${uiState.presentCount}",
                    containerColor = extended.successContainer,
                    contentColor = extended.onSuccessContainer,
                    borderColor = extended.successBorder,
                    modifier = Modifier.weight(1f)
                )
                AttendanceBreakdownTile(
                    label = "Absent \u00B7 ${uiState.absentCount}",
                    containerColor = extended.errorContainer,
                    contentColor = extended.onErrorContainer,
                    borderColor = extended.errorBorder,
                    modifier = Modifier.weight(1f)
                )
                AttendanceBreakdownTile(
                    label = "Excused \u00B7 ${uiState.excusedCount}",
                    containerColor = extended.warningContainer,
                    contentColor = extended.onWarningContainer,
                    borderColor = extended.warningBorder,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(spacing.xl))

            NrityaSectionHeader(
                eyebrow = "Session Log",
                title = uiState.recordsTitle,
                useEditorialSerif = true
            )

            Spacer(modifier = Modifier.height(spacing.md))

            if (uiState.isLoading) {
                NrityaCard {
                    NrityaLoadingIndicator(
                        message = "Loading attendance history...",
                        inline = true
                    )
                }
            } else if (uiState.classRecords.isEmpty()) {
                NrityaEmptyState(
                    eyebrow = "Attendance",
                    title = "No attendance records yet",
                    description = "No attendance records recorded yet. They will appear here once marked by your instructor."
                )
            } else {
                NrityaCard(contentPadding = PaddingValues(0.dp)) {
                    uiState.classRecords.forEachIndexed { index, record ->
                        val (tone, statusLabel, dotColor) = when (record.status) {
                            AttendanceStatus.PRESENT -> Triple(NrityaStatusTone.Success, "Present", extended.success)
                            AttendanceStatus.ABSENT -> Triple(NrityaStatusTone.Error, "Absent", extended.error)
                            AttendanceStatus.EXCUSED -> Triple(NrityaStatusTone.Warning, "Excused", extended.warning)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spacing.cardPadding, vertical = spacing.md),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                                Spacer(modifier = Modifier.width(spacing.md))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = record.dateAndTime,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = scheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(spacing.xxs))
                                    Text(
                                        text = record.instructorAndStudio,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = scheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(spacing.sm))

                            NrityaStatusBadge(
                                text = statusLabel,
                                tone = tone,
                                bordered = true
                            )
                        }

                        if (index < uiState.classRecords.lastIndex) {
                            HorizontalDivider(
                                color = extended.cardBorder,
                                thickness = spacing.borderThin,
                                modifier = Modifier.padding(horizontal = spacing.cardPadding)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.sectionGap))

            // Correction Notice Box
            NrityaTintedCard(
                useWarmAlternate = true,
                shape = MaterialTheme.shapes.medium,
                contentPadding = PaddingValues(spacing.cardPaddingCompact)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(scheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        CalendarGlyph(color = scheme.primary)
                    }

                    Spacer(modifier = Modifier.width(spacing.md))

                    Text(
                        text = uiState.correctionNotice,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.md))

            Text(
                text = uiState.footerNote,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun AttendanceBreakdownTile(
    label: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    val spacing = NrityaTheme.spacing
    Card(
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(spacing.borderThin, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.sm, vertical = spacing.sm),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CalendarGlyph(color: Color) {
    Canvas(modifier = Modifier.size(15.dp)) {
        val w = size.width
        val h = size.height
        drawPath(
            path = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(0f, h * 0.2f, w, h),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                )
            },
            color = color,
            style = Stroke(width = 1.5.dp.toPx())
        )
        drawLine(color = color, start = Offset(w * 0.3f, 0f), end = Offset(w * 0.3f, h * 0.3f), strokeWidth = 1.5.dp.toPx())
        drawLine(color = color, start = Offset(w * 0.7f, 0f), end = Offset(w * 0.7f, h * 0.3f), strokeWidth = 1.5.dp.toPx())
    }
}

@Preview(showBackground = true)
@Composable
fun AttendanceHistoryScreenPreview() {
    NritahubTheme {
        AttendanceHistoryContent(
            uiState = AttendanceHistoryUiState(),
            onBackClick = {}
        )
    }
}
