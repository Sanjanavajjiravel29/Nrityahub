package com.simats.nritahub.ui.admintimetable

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.simats.nritahub.ui.components.NrityaEmptyState
import com.simats.nritahub.ui.components.NrityaFeedbackBanner
import com.simats.nritahub.ui.components.NrityaLoadingIndicator
import com.simats.nritahub.ui.components.NrityaMiniTalaAccent
import com.simats.nritahub.ui.components.NrityaRefreshIconButton
import com.simats.nritahub.ui.components.NrityaScheduleCalendarBadge
import com.simats.nritahub.ui.components.NrityaSectionHeader
import com.simats.nritahub.ui.components.NrityaStatusBadge
import com.simats.nritahub.ui.components.NrityaStatusTone
import com.simats.nritahub.ui.components.NrityaTalaRhythmLine
import com.simats.nritahub.ui.components.NrityaTintedCard
import com.simats.nritahub.ui.components.NrityaTopBar
import com.simats.nritahub.ui.theme.NrityaShapeTokens
import com.simats.nritahub.ui.theme.NrityaTheme
import com.simats.nritahub.ui.theme.NritahubTheme

@Composable
fun AdminTimetableScreen(
    viewModel: AdminTimetableViewModel = remember { AdminTimetableViewModel() },
    onBackToPrevious: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.navigationEvent) {
        when (uiState.navigationEvent) {
            AdminTimetableNavigationEvent.NavigateBack -> {
                onBackToPrevious()
                viewModel.onNavigationHandled()
            }
            AdminTimetableNavigationEvent.None -> {}
        }
    }

    AdminTimetableContent(
        uiState = uiState,
        onBackClick = viewModel::onBackClicked,
        onRefreshClick = viewModel::loadTimetable,
        onViewModeSelect = viewModel::onViewModeSelected,
        onDayFilterSelect = viewModel::onDayFilterSelected,
        onToggleActiveOnly = viewModel::onToggleActiveOnly
    )
}

@Composable
fun AdminTimetableContent(
    uiState: AdminTimetableUiState,
    onBackClick: () -> Unit = {},
    onRefreshClick: () -> Unit = {},
    onViewModeSelect: (TimetableViewMode) -> Unit = {},
    onDayFilterSelect: (String) -> Unit = {},
    onToggleActiveOnly: () -> Unit = {}
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing
    val layoutDirection = LocalLayoutDirection.current

    val statusFilteredBatches = if (uiState.showActiveOnly) {
        uiState.batches.filter { it.status.equals("Active", ignoreCase = true) }
    } else {
        uiState.batches
    }

    val dayOrder = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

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
                    Surface(
                        shape = NrityaShapeTokens.Pill,
                        color = if (uiState.showActiveOnly) scheme.primary else scheme.primaryContainer,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 38.dp)
                            .clip(NrityaShapeTokens.Pill)
                            .clickable { onToggleActiveOnly() }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (uiState.showActiveOnly) "Active Only" else "All Statuses",
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                softWrap = false,
                                fontWeight = FontWeight.Bold,
                                color = if (uiState.showActiveOnly) scheme.onPrimary else scheme.onPrimaryContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(spacing.xxs))
                    NrityaRefreshIconButton(
                        onClick = onRefreshClick,
                        contentDescriptionText = "Refresh academy timetable"
                    )
                }
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            // Heritage Title Card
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
                            text = "ACADEMY SCHEDULE & TIMETABLE",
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
                    NrityaScheduleCalendarBadge(size = 50.dp)
                }

                Spacer(modifier = Modifier.height(spacing.md))
                NrityaTalaRhythmLine()
                Spacer(modifier = Modifier.height(spacing.sm))

                Text(
                    text = uiState.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(spacing.md))

            // View Mode Toggle: By Batch / By Day
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                TimetableViewMode.entries.forEach { mode ->
                    val selected = uiState.viewMode == mode
                    Surface(
                        shape = NrityaShapeTokens.CardNested,
                        color = if (selected) scheme.primary else scheme.surface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) scheme.primary else extended.cardBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(NrityaShapeTokens.CardNested)
                            .clickable { onViewModeSelect(mode) }
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (mode == TimetableViewMode.BY_BATCH) {
                                    "All Batches (${statusFilteredBatches.size})"
                                } else {
                                    "Weekly Day View"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                softWrap = false,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) scheme.onPrimary else scheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.sm))

            // Day Filter Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                uiState.dayFilters.forEach { day ->
                    val selected = uiState.selectedDayFilter == day
                    Surface(
                        shape = NrityaShapeTokens.Pill,
                        color = if (selected) scheme.primary else scheme.surface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) scheme.primary else extended.cardBorder
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 38.dp)
                            .clip(NrityaShapeTokens.Pill)
                            .clickable { onDayFilterSelect(day) }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                softWrap = false,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) scheme.onPrimary else scheme.onSurface
                            )
                        }
                    }
                }
            }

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

            if (uiState.isLoading) {
                NrityaLoadingIndicator(message = "Loading academy timetable...")
            } else {
                val filteredByDay = if (uiState.selectedDayFilter == "All") {
                    statusFilteredBatches
                } else {
                    statusFilteredBatches.filter { batch ->
                        batch.daysList.any { it.equals(uiState.selectedDayFilter, ignoreCase = true) }
                    }
                }

                if (filteredByDay.isEmpty()) {
                    NrityaEmptyState(
                        eyebrow = "TIMETABLE",
                        title = "No scheduled batches",
                        description = "No batches scheduled for ${uiState.selectedDayFilter}."
                    )
                } else if (uiState.viewMode == TimetableViewMode.BY_BATCH) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        filteredByDay.forEach { batch ->
                            AdminTimetableBatchCard(batch = batch)
                        }
                    }
                } else {
                    val activeDaysToShow = if (uiState.selectedDayFilter == "All") {
                        dayOrder
                    } else {
                        listOf(uiState.selectedDayFilter)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                        activeDaysToShow.forEach { day ->
                            val dayBatches = filteredByDay.filter { b ->
                                b.daysList.any { it.equals(day, ignoreCase = true) }
                            }
                            if (dayBatches.isNotEmpty()) {
                                NrityaSectionHeader(
                                    title = day,
                                    useEditorialSerif = true,
                                    trailingContent = { NrityaMiniTalaAccent() }
                                )
                                dayBatches.forEach { batch ->
                                    AdminTimetableBatchCard(batch = batch)
                                }
                            }
                        }

                        val unscheduled = filteredByDay.filter { !it.hasSchedule }
                        if (unscheduled.isNotEmpty() && uiState.selectedDayFilter == "All") {
                            Text(
                                text = "Unscheduled Batches",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = extended.error
                            )
                            unscheduled.forEach { batch ->
                                AdminTimetableBatchCard(batch = batch)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminTimetableBatchCard(batch: AdminTimetableBatchItem) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing
    val isActive = batch.status.equals("Active", ignoreCase = true)

    NrityaCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = batch.batchName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${batch.danceStyle} · ${batch.level} Level",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.primary
                )
            }

            Spacer(modifier = Modifier.width(spacing.xs))

            NrityaStatusBadge(
                text = batch.status,
                tone = if (isActive) NrityaStatusTone.Success else NrityaStatusTone.Error,
                bordered = true
            )
        }

        Spacer(modifier = Modifier.height(spacing.sm))
        HorizontalDivider(color = extended.cardBorder, thickness = 1.dp)
        Spacer(modifier = Modifier.height(spacing.sm))

        TimetableDetailRow("Instructor", batch.instructorName)
        TimetableDetailRow("Class Days", batch.daysText)

        if (batch.hasSchedule) {
            TimetableDetailRow("Timings", "${batch.startTimeText} – ${batch.endTimeText}")
            TimetableDetailRow("Duration", batch.durationText)
        } else {
            TimetableDetailRow("Timings", "Schedule not assigned")
            TimetableDetailRow("Duration", "Not available")
        }

        TimetableDetailRow("Venue", batch.venue)

        Spacer(modifier = Modifier.height(spacing.xs))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            verticalArrangement = Arrangement.spacedBy(spacing.xxs)
        ) {
            NrityaStatusBadge(
                text = "${batch.enrolledCount}/${batch.capacity} enrolled",
                tone = NrityaStatusTone.Plum
            )
        }
    }
}

@Composable
private fun TimetableDetailRow(label: String, value: String) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = scheme.onSurfaceVariant,
            modifier = Modifier.width(86.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = scheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun AdminTimetableScreenPreview() {
    NritahubTheme {
        AdminTimetableContent(uiState = AdminTimetableUiState())
    }
}
