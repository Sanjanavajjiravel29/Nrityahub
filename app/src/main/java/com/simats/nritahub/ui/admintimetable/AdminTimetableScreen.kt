package com.simats.nritahub.ui.admintimetable

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.nritahub.ui.admin.AdminBackButton
import com.simats.nritahub.ui.admin.adminTextStyle
import com.simats.nritahub.ui.theme.CardBackground
import com.simats.nritahub.ui.theme.CardBorder
import com.simats.nritahub.ui.theme.CreamBackground
import com.simats.nritahub.ui.theme.DarkMaroonText
import com.simats.nritahub.ui.theme.DeepPlum
import com.simats.nritahub.ui.theme.MutedBodyText
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.SoftLavenderBadge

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
    val statusFilteredBatches = if (uiState.showActiveOnly) {
        uiState.batches.filter { it.status.equals("Active", ignoreCase = true) }
    } else {
        uiState.batches
    }

    val dayOrder = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    Scaffold(
        containerColor = CreamBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AdminBackButton(onClick = onBackClick)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (uiState.showActiveOnly) DeepPlum else SoftLavenderBadge)
                            .clickable { onToggleActiveOnly() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (uiState.showActiveOnly) "Active Only" else "All Statuses",
                            fontSize = 11.sp,
                            maxLines = 1,
                            softWrap = false,
                            fontWeight = FontWeight.Bold,
                            color = if (uiState.showActiveOnly) Color.White else DeepPlum
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(onClick = onRefreshClick, modifier = Modifier.size(34.dp)) {
                        Text(text = "↻", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DeepPlum)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = uiState.title,
                style = adminTextStyle(
                    fontSize = 26.sp,
                    lineHeight = 32.sp,
                    color = DarkMaroonText,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = uiState.subtitle,
                style = adminTextStyle(fontSize = 13.sp, lineHeight = 18.sp, color = MutedBodyText)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // View Mode Toggle: By Batch / By Day
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TimetableViewMode.entries.forEach { mode ->
                    val selected = uiState.viewMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) DeepPlum else SoftLavenderBadge)
                            .clickable { onViewModeSelect(mode) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (mode == TimetableViewMode.BY_BATCH) "All Batches (${statusFilteredBatches.size})" else "Weekly Day View",
                            fontSize = 12.sp,
                            maxLines = 1,
                            softWrap = false,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else DarkMaroonText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Day Filter Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                uiState.dayFilters.forEach { day ->
                    val selected = uiState.selectedDayFilter == day
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) DeepPlum else CardBackground)
                            .clickable { onDayFilterSelect(day) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = day,
                            fontSize = 11.sp,
                            maxLines = 1,
                            softWrap = false,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else DarkMaroonText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (uiState.errorMessage != null) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    border = BorderStroke(1.dp, Color(0xFFFFCDD2)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Text(
                        text = uiState.errorMessage,
                        fontSize = 12.sp,
                        color = Color(0xFFC62828),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = DeepPlum, strokeWidth = 2.dp)
                }
            } else {
                val filteredByDay = if (uiState.selectedDayFilter == "All") {
                    statusFilteredBatches
                } else {
                    statusFilteredBatches.filter { batch ->
                        batch.daysList.any { it.equals(uiState.selectedDayFilter, ignoreCase = true) }
                    }
                }

                if (filteredByDay.isEmpty()) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = CardBackground),
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No batches scheduled for ${uiState.selectedDayFilter}.",
                            style = adminTextStyle(fontSize = 13.sp, lineHeight = 18.sp, color = MutedBodyText),
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                } else if (uiState.viewMode == TimetableViewMode.BY_BATCH) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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

                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        activeDaysToShow.forEach { day ->
                            val dayBatches = filteredByDay.filter { b ->
                                b.daysList.any { it.equals(day, ignoreCase = true) }
                            }
                            if (dayBatches.isNotEmpty()) {
                                Text(
                                    text = day,
                                    style = adminTextStyle(
                                        fontSize = 17.sp,
                                        lineHeight = 22.sp,
                                        color = DeepPlum,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Serif
                                    )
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
                                style = adminTextStyle(
                                    fontSize = 17.sp,
                                    lineHeight = 22.sp,
                                    color = Color(0xFFC62828),
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif
                                )
                            )
                            unscheduled.forEach { batch ->
                                AdminTimetableBatchCard(batch = batch)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminTimetableBatchCard(batch: AdminTimetableBatchItem) {
    val isActive = batch.status.equals("Active", ignoreCase = true)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = batch.batchName,
                        style = adminTextStyle(
                            fontSize = 17.sp,
                            lineHeight = 22.sp,
                            color = DarkMaroonText,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${batch.danceStyle} · ${batch.level} Level",
                        style = adminTextStyle(fontSize = 12.sp, lineHeight = 16.sp, color = DeepPlum, fontWeight = FontWeight.SemiBold)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .background(
                            color = if (isActive) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = batch.status,
                        fontSize = 11.sp,
                        maxLines = 1,
                        softWrap = false,
                        fontWeight = FontWeight.Bold,
                        color = if (isActive) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = CardBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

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

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(SoftLavenderBadge, shape = RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${batch.enrolledCount}/${batch.capacity} enrolled",
                        fontSize = 11.sp,
                        maxLines = 1,
                        softWrap = false,
                        fontWeight = FontWeight.Bold,
                        color = DeepPlum
                    )
                }
            }
        }
    }
}

@Composable
private fun TimetableDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = adminTextStyle(fontSize = 12.sp, lineHeight = 16.sp, color = MutedBodyText, fontWeight = FontWeight.Medium),
            modifier = Modifier.width(86.dp)
        )
        Text(
            text = value,
            style = adminTextStyle(fontSize = 12.sp, lineHeight = 16.sp, color = DarkMaroonText, fontWeight = FontWeight.SemiBold),
            modifier = Modifier.weight(1f)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AdminTimetableScreenPreview() {
    NritahubTheme {
        AdminTimetableContent(uiState = AdminTimetableUiState())
    }
}
