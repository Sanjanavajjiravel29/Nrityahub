package com.simats.nritahub.ui.adminprograms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
fun AdminProgramsScreen(
    viewModel: AdminProgramsViewModel = remember { AdminProgramsViewModel() },
    onBackToPrevious: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.navigationEvent) {
        when (uiState.navigationEvent) {
            AdminProgramsNavigationEvent.NavigateBack -> {
                onBackToPrevious()
                viewModel.onNavigationHandled()
            }
            AdminProgramsNavigationEvent.None -> {}
        }
    }

    AdminProgramsContent(
        uiState = uiState,
        onBackClick = viewModel::onBackClicked,
        onRefreshClick = viewModel::loadProgramsAndBatches,
        onToggleCreateForm = viewModel::toggleCreateForm,
        onTitleChange = viewModel::onTitleChanged,
        onDescriptionChange = viewModel::onDescriptionChanged,
        onCategorySelect = viewModel::onCategorySelected,
        onEventDateChange = viewModel::onEventDateChanged,
        onStartTimeChange = viewModel::onStartTimeChanged,
        onEndTimeChange = viewModel::onEndTimeChanged,
        onVenueChange = viewModel::onVenueChanged,
        onToggleAllBatches = viewModel::onToggleAllBatches,
        onToggleBatchSelection = viewModel::onToggleBatchSelection,
        onAdditionalInfoChange = viewModel::onAdditionalInfoChanged,
        onTogglePublishImmediately = viewModel::onTogglePublishImmediately,
        onSubmitProgram = viewModel::submitProgram,
        onFilterSelect = viewModel::onFilterSelected,
        onToggleProgramPublishStatus = viewModel::toggleProgramPublishStatus
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminProgramsContent(
    uiState: AdminProgramsUiState,
    onBackClick: () -> Unit = {},
    onRefreshClick: () -> Unit = {},
    onToggleCreateForm: () -> Unit = {},
    onTitleChange: (String) -> Unit = {},
    onDescriptionChange: (String) -> Unit = {},
    onCategorySelect: (String) -> Unit = {},
    onEventDateChange: (String) -> Unit = {},
    onStartTimeChange: (String) -> Unit = {},
    onEndTimeChange: (String) -> Unit = {},
    onVenueChange: (String) -> Unit = {},
    onToggleAllBatches: () -> Unit = {},
    onToggleBatchSelection: (String) -> Unit = {},
    onAdditionalInfoChange: (String) -> Unit = {},
    onTogglePublishImmediately: () -> Unit = {},
    onSubmitProgram: () -> Unit = {},
    onFilterSelect: (AdminProgramFilter) -> Unit = {},
    onToggleProgramPublishStatus: (AdminProgramItem) -> Unit = {}
) {
    val visiblePrograms = when (uiState.selectedFilter) {
        AdminProgramFilter.ALL -> uiState.programs
        AdminProgramFilter.PUBLISHED -> uiState.programs.filter { it.status.equals("Published", ignoreCase = true) }
        AdminProgramFilter.DRAFT -> uiState.programs.filter { !it.status.equals("Published", ignoreCase = true) }
    }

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
                    IconButton(onClick = onRefreshClick, modifier = Modifier.size(34.dp)) {
                        Text(text = "↻", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DeepPlum)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (uiState.showCreateForm) DeepPlum else SoftLavenderBadge)
                            .clickable { onToggleCreateForm() }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = if (uiState.showCreateForm) "Hide Form" else "+ New Program",
                            fontSize = 11.sp,
                            maxLines = 1,
                            softWrap = false,
                            fontWeight = FontWeight.Bold,
                            color = if (uiState.showCreateForm) Color.White else DeepPlum
                        )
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
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFC62828),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (uiState.successMessage != null) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    border = BorderStroke(1.dp, Color(0xFFC8E6C9)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Text(
                        text = "✓ ${uiState.successMessage}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (uiState.showCreateForm) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.5.dp, DeepPlum),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "Create New Academy Program",
                            style = adminTextStyle(
                                fontSize = 18.sp,
                                lineHeight = 23.sp,
                                color = DarkMaroonText,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        ProgramInputField(
                            label = "Program Name / Title *",
                            value = uiState.titleInput,
                            placeholder = "e.g. Margazhi Arangetram Festival",
                            onValueChange = onTitleChange
                        )

                        ProgramInputField(
                            label = "Program Description *",
                            value = uiState.descriptionInput,
                            placeholder = "Program details, guest artists, and instructions",
                            minLines = 3,
                            onValueChange = onDescriptionChange
                        )

                        Text(
                            text = "Program Type / Category",
                            style = adminTextStyle(fontSize = 11.sp, lineHeight = 15.sp, color = DarkMaroonText, fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.categoryOptions.forEach { cat ->
                                val selected = uiState.selectedCategory == cat
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) DeepPlum else SoftLavenderBadge)
                                        .clickable { onCategorySelect(cat) }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = cat,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else DeepPlum
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        ProgramInputField(
                            label = "Program Date *",
                            value = uiState.eventDateInput,
                            placeholder = "e.g. 20 Dec 2026",
                            onValueChange = onEventDateChange
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                ProgramInputField(
                                    label = "Start Time",
                                    value = uiState.startTimeInput,
                                    placeholder = "e.g. 6:00 PM",
                                    onValueChange = onStartTimeChange
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                ProgramInputField(
                                    label = "End Time",
                                    value = uiState.endTimeInput,
                                    placeholder = "e.g. 8:30 PM",
                                    onValueChange = onEndTimeChange
                                )
                            }
                        }

                        ProgramInputField(
                            label = "Venue / Location",
                            value = uiState.venueInput,
                            placeholder = "e.g. Kalamandir Main Auditorium",
                            onValueChange = onVenueChange
                        )

                        Text(
                            text = "Target Audience / Eligible Batches",
                            style = adminTextStyle(fontSize = 11.sp, lineHeight = 15.sp, color = DarkMaroonText, fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (uiState.allBatchesSelected) DeepPlum else SoftLavenderBadge)
                                    .clickable { onToggleAllBatches() }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "All Batches",
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                    fontWeight = FontWeight.Bold,
                                    color = if (uiState.allBatchesSelected) Color.White else DeepPlum
                                )
                            }

                            uiState.availableBatchNames.forEach { batchName ->
                                val selected = !uiState.allBatchesSelected && uiState.selectedBatchNames.contains(batchName)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) DeepPlum else SoftLavenderBadge)
                                        .clickable { onToggleBatchSelection(batchName) }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = batchName,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else DeepPlum
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        ProgramInputField(
                            label = "Additional Information / Registration Notes",
                            value = uiState.additionalInfoInput,
                            placeholder = "e.g. Reporting time 5:15 PM · Traditional costume required",
                            minLines = 2,
                            onValueChange = onAdditionalInfoChange
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SoftLavenderBadge)
                                .clickable { onTogglePublishImmediately() }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Publish to Student Upcoming Events",
                                    style = adminTextStyle(fontSize = 12.sp, lineHeight = 16.sp, color = DarkMaroonText, fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = if (uiState.publishToStudentsImmediately) "Students will see this immediately after publishing" else "Saves privately as an Admin draft first",
                                    style = adminTextStyle(fontSize = 11.sp, lineHeight = 15.sp, color = MutedBodyText)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = uiState.publishToStudentsImmediately,
                                onCheckedChange = { onTogglePublishImmediately() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = DeepPlum
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = onSubmitProgram,
                            enabled = !uiState.isSubmitting,
                            colors = ButtonDefaults.buttonColors(containerColor = DeepPlum, contentColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                text = when {
                                    uiState.isSubmitting -> "Saving..."
                                    uiState.publishToStudentsImmediately -> "Publish Program"
                                    else -> "Save Program Draft"
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
            }

            // Filter Chips for Published / Draft / All
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminProgramFilter.entries.forEach { filter ->
                    val selected = uiState.selectedFilter == filter
                    val label = when (filter) {
                        AdminProgramFilter.ALL -> "All (${uiState.programs.size})"
                        AdminProgramFilter.PUBLISHED -> "Published"
                        AdminProgramFilter.DRAFT -> "Draft / Inactive"
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) DeepPlum else CardBackground)
                            .clickable { onFilterSelect(filter) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            maxLines = 1,
                            softWrap = false,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else DarkMaroonText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = DeepPlum, strokeWidth = 2.dp)
                }
            } else if (visiblePrograms.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No programs found in this category.",
                        style = adminTextStyle(fontSize = 13.sp, lineHeight = 18.sp, color = MutedBodyText),
                        modifier = Modifier.padding(18.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    visiblePrograms.forEach { program ->
                        AdminProgramCard(
                            program = program,
                            isUpdating = uiState.updatingProgramId == program.id,
                            onToggleStatus = { onToggleProgramPublishStatus(program) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminProgramCard(
    program: AdminProgramItem,
    isUpdating: Boolean,
    onToggleStatus: () -> Unit
) {
    val isPublished = program.status.equals("Published", ignoreCase = true)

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
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .background(SoftLavenderBadge, shape = RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = program.category,
                            fontSize = 10.sp,
                            maxLines = 1,
                            softWrap = false,
                            fontWeight = FontWeight.Bold,
                            color = DeepPlum
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFF3ECE5), shape = RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = program.eventDate,
                            fontSize = 10.sp,
                            maxLines = 1,
                            softWrap = false,
                            fontWeight = FontWeight.SemiBold,
                            color = DarkMaroonText
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .background(if (isPublished) Color(0xFFE8F5E9) else Color(0xFFFFF8E1), shape = RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = program.status,
                        fontSize = 10.sp,
                        maxLines = 1,
                        softWrap = false,
                        fontWeight = FontWeight.Bold,
                        color = if (isPublished) Color(0xFF2E7D32) else Color(0xFFB26A00)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = program.title,
                style = adminTextStyle(
                    fontSize = 18.sp,
                    lineHeight = 23.sp,
                    color = DarkMaroonText,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = program.description,
                style = adminTextStyle(fontSize = 13.sp, lineHeight = 18.sp, color = MutedBodyText)
            )

            val metaLines = buildList {
                val timeText = listOfNotNull(program.startTime, program.endTime).joinToString(" – ")
                if (timeText.isNotBlank()) add("Time: $timeText")
                program.venue?.let { add("Venue: $it") }
                program.targetBatches?.let { add("Audience: $it") }
                program.additionalInfo?.let { add("Notes: $it") }
            }

            if (metaLines.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                metaLines.forEach { line ->
                    Text(
                        text = line,
                        style = adminTextStyle(fontSize = 11.sp, lineHeight = 16.sp, color = DarkMaroonText, fontWeight = FontWeight.Medium)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = CardBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = program.authorName?.let { "By $it" } ?: "Academy Program",
                    style = adminTextStyle(fontSize = 11.sp, lineHeight = 15.sp, color = MutedBodyText),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onToggleStatus,
                    enabled = !isUpdating,
                    border = BorderStroke(1.dp, DeepPlum),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text(
                        text = when {
                            isUpdating -> "Updating..."
                            isPublished -> "Unpublish to Draft"
                            else -> "Publish to Students"
                        },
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
private fun ProgramInputField(
    label: String,
    value: String,
    placeholder: String,
    minLines: Int = 1,
    onValueChange: (String) -> Unit
) {
    Text(
        text = label,
        style = adminTextStyle(fontSize = 11.sp, lineHeight = 15.sp, color = DarkMaroonText, fontWeight = FontWeight.Bold)
    )
    Spacer(modifier = Modifier.height(4.dp))
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.padding(12.dp)) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    fontSize = 13.sp,
                    color = MutedBodyText.copy(alpha = 0.7f)
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                minLines = minLines,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
    Spacer(modifier = Modifier.height(10.dp))
}

@Preview(showBackground = true)
@Composable
fun AdminProgramsScreenPreview() {
    NritahubTheme {
        AdminProgramsContent(uiState = AdminProgramsUiState())
    }
}
