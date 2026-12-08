package com.simats.nritahub.ui.roster

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.simats.nritahub.ui.components.NrityaCard
import com.simats.nritahub.ui.components.NrityaEmptyState
import com.simats.nritahub.ui.components.NrityaFeedbackBanner
import com.simats.nritahub.ui.components.NrityaLoadingIndicator
import com.simats.nritahub.ui.components.NrityaRefreshIconButton
import com.simats.nritahub.ui.components.NrityaScheduleCalendarBadge
import com.simats.nritahub.ui.components.NrityaSecondaryButton
import com.simats.nritahub.ui.components.NrityaSectionHeader
import com.simats.nritahub.ui.components.NrityaStatusBadge
import com.simats.nritahub.ui.components.NrityaStatusTone
import com.simats.nritahub.ui.components.NrityaTalaRhythmLine
import com.simats.nritahub.ui.components.NrityaTintedCard
import com.simats.nritahub.ui.components.NrityaTopBar
import com.simats.nritahub.ui.instructor.InstructorBottomNavigationBar
import com.simats.nritahub.ui.instructor.InstructorTab
import com.simats.nritahub.ui.theme.NrityaTheme
import com.simats.nritahub.ui.theme.NritahubTheme

@Composable
fun BatchStudentRosterScreen(
    initialBatchId: Int? = null,
    viewModel: BatchStudentRosterViewModel = remember { BatchStudentRosterViewModel(initialBatchId = initialBatchId) },
    onNavigateToToday: () -> Unit,
    onNavigateToReviews: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToStudentDetail: (studentId: Int, batchId: Int?) -> Unit = { _, _ -> },
    onNavigateToAttendance: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(initialBatchId) {
        viewModel.setInitialBatchIfNeeded(initialBatchId)
    }

    LaunchedEffect(uiState.navigationEvent) {
        when (val event = uiState.navigationEvent) {
            BatchStudentRosterNavigationEvent.NavigateToToday,
            BatchStudentRosterNavigationEvent.NavigateBack -> {
                onNavigateToToday()
                viewModel.onNavigationHandled()
            }
            BatchStudentRosterNavigationEvent.NavigateToReviews -> {
                onNavigateToReviews()
                viewModel.onNavigationHandled()
            }
            BatchStudentRosterNavigationEvent.NavigateToProfile -> {
                onNavigateToProfile()
                viewModel.onNavigationHandled()
            }
            BatchStudentRosterNavigationEvent.OpenBatchAttendanceClicked -> {
                onNavigateToAttendance()
                viewModel.onNavigationHandled()
            }
            is BatchStudentRosterNavigationEvent.StudentClicked -> {
                val selectedBatchNumericId = uiState.selectedBatchId.toIntOrNull()
                onNavigateToStudentDetail(event.studentId, selectedBatchNumericId)
                viewModel.onNavigationHandled()
            }
            BatchStudentRosterNavigationEvent.None -> {}
        }
    }

    BatchStudentRosterContent(
        uiState = uiState,
        onBatchSelect = viewModel::onBatchSelected,
        onStudentClick = viewModel::onStudentClicked,
        onOpenBatchAttendanceClick = viewModel::onOpenBatchAttendanceClicked,
        onRetryClick = viewModel::fetchInstructorBatches,
        onTabSelect = viewModel::onTabSelected,
        onBackClick = viewModel::onBackClicked
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BatchStudentRosterContent(
    uiState: BatchStudentRosterUiState,
    onBatchSelect: (String) -> Unit = {},
    onStudentClick: (StudentRosterItem) -> Unit = {},
    onOpenBatchAttendanceClick: () -> Unit = {},
    onRetryClick: () -> Unit = {},
    onTabSelect: (InstructorTab) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing
    val layoutDirection = LocalLayoutDirection.current

    Scaffold(
        containerColor = scheme.background,
        bottomBar = {
            InstructorBottomNavigationBar(
                selectedTab = uiState.selectedTab,
                onTabSelect = onTabSelect
            )
        }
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
                        contentDescriptionText = "Refresh batches and roster"
                    )
                }
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            // Heritage Header Card
            NrityaTintedCard(
                useWarmAlternate = true,
                contentPadding = PaddingValues(spacing.cardPadding)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "GURU BATCHES & ROSTER",
                            style = MaterialTheme.typography.labelSmall,
                            color = extended.onGoldContainer
                        )
                        Spacer(modifier = Modifier.height(spacing.xxs))
                        Text(
                            text = uiState.title,
                            style = MaterialTheme.typography.displaySmall,
                            color = scheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(spacing.sm))
                    NrityaScheduleCalendarBadge(size = 48.dp)
                }

                Spacer(modifier = Modifier.height(spacing.md))
                NrityaTalaRhythmLine()
            }

            Spacer(modifier = Modifier.height(spacing.md))

            if (uiState.isLoading) {
                NrityaLoadingIndicator(
                    message = "Loading teaching batches...",
                    inline = true
                )
                Spacer(modifier = Modifier.height(spacing.md))
            }

            if (uiState.errorMessage != null) {
                NrityaFeedbackBanner(
                    message = uiState.errorMessage,
                    tone = NrityaStatusTone.Error,
                    actionLabel = "Retry",
                    onActionClick = onRetryClick
                )
                Spacer(modifier = Modifier.height(spacing.md))
            }

            // Batches Selection Section
            NrityaSectionHeader(
                title = "Select batch",
                useEditorialSerif = true
            )

            Spacer(modifier = Modifier.height(spacing.xs))

            if (uiState.batches.isEmpty() && !uiState.isLoading) {
                NrityaEmptyState(
                    eyebrow = "TEACHING BATCHES",
                    title = "No teaching batches assigned.",
                    description = "Your assigned academy batches will appear here once configured."
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    uiState.batches.forEach { batch ->
                        val isSelected = uiState.selectedBatchId == batch.id
                        NrityaCard(
                            onClick = { onBatchSelect(batch.id) },
                            containerColor = if (isSelected) scheme.primaryContainer else scheme.surface,
                            borderColor = if (isSelected) scheme.primary else extended.cardBorder,
                            borderWidth = if (isSelected) 1.5.dp else 1.dp,
                            contentPadding = PaddingValues(spacing.md)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = batch.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) scheme.onPrimaryContainer else scheme.onSurface,
                                    modifier = Modifier.weight(1f, fill = false)
                                )

                                if (isSelected) {
                                    Spacer(modifier = Modifier.width(spacing.xs))
                                    NrityaStatusBadge(
                                        text = "Active",
                                        tone = NrityaStatusTone.Plum
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(spacing.xxs))

                            Text(
                                text = batch.schedule,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isSelected) scheme.onPrimaryContainer.copy(alpha = 0.85f) else scheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(spacing.sm))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                                verticalArrangement = Arrangement.spacedBy(spacing.xxs)
                            ) {
                                NrityaStatusBadge(
                                    text = batch.studentCountBadge,
                                    tone = NrityaStatusTone.Gold,
                                    bordered = true
                                )
                                NrityaStatusBadge(
                                    text = batch.studioBadge,
                                    tone = NrityaStatusTone.Neutral,
                                    bordered = true
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.xl))

            // Active Batch Students Section Header
            val activeBatch = uiState.batches.find { it.id == uiState.selectedBatchId } ?: uiState.batches.firstOrNull()
            val currentStudents = uiState.batchStudents

            NrityaSectionHeader(
                title = if (activeBatch != null) "${activeBatch.title} Students" else "Batch Students",
                useEditorialSerif = true,
                trailingContent = {
                    NrityaStatusBadge(
                        text = "Name A–Z ⇅",
                        tone = NrityaStatusTone.Plum
                    )
                }
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            // Roster Students Card
            NrityaCard(contentPadding = PaddingValues(0.dp)) {
                if (uiState.isLoadingStudents) {
                    NrityaLoadingIndicator(
                        message = "Loading student roster...",
                        inline = true
                    )
                } else if (currentStudents.isEmpty()) {
                    Text(
                        text = "No active students enrolled in this batch.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(spacing.cardPadding)
                    )
                } else {
                    currentStudents.forEachIndexed { index, student ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 56.dp)
                                .clickable { onStudentClick(student) }
                                .padding(spacing.md),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(scheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = student.initials,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = scheme.primary
                                    )
                                }

                                Spacer(modifier = Modifier.width(spacing.sm))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = student.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = scheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = student.levelAndAttendance,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = scheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(spacing.xs))

                            Canvas(modifier = Modifier.size(12.dp)) {
                                val w = size.width
                                val h = size.height
                                val stroke = 1.6.dp.toPx()
                                drawLine(
                                    color = scheme.primary,
                                    start = Offset(0f, 0f),
                                    end = Offset(w, h / 2),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = scheme.primary,
                                    start = Offset(w, h / 2),
                                    end = Offset(0f, h),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        if (index < currentStudents.size - 1) {
                            HorizontalDivider(
                                color = extended.cardBorder,
                                thickness = 1.dp,
                                modifier = Modifier.padding(horizontal = spacing.md)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.md))

            // Guidance Note
            Text(
                text = uiState.guidanceNotice,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(spacing.md))

            // Open batch attendance CTA
            NrityaSecondaryButton(
                text = "Open batch attendance",
                onClick = onOpenBatchAttendanceClick
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun BatchStudentRosterScreenPreview() {
    NritahubTheme {
        BatchStudentRosterContent(
            uiState = BatchStudentRosterUiState(),
            onBatchSelect = {},
            onStudentClick = {},
            onOpenBatchAttendanceClick = {},
            onTabSelect = {},
            onBackClick = {}
        )
    }
}
