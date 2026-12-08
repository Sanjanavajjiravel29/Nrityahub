package com.simats.nritahub.ui.adminprograms

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.simats.nritahub.ui.components.NrityaCard
import com.simats.nritahub.ui.components.NrityaEmptyState
import com.simats.nritahub.ui.components.NrityaFeedbackBanner
import com.simats.nritahub.ui.components.NrityaKolamDivider
import com.simats.nritahub.ui.components.NrityaLoadingIndicator
import com.simats.nritahub.ui.components.NrityaPrimaryButton
import com.simats.nritahub.ui.components.NrityaRefreshIconButton
import com.simats.nritahub.ui.components.NrityaSecondaryButton
import com.simats.nritahub.ui.components.NrityaStageTheatreBadge
import com.simats.nritahub.ui.components.NrityaStatusBadge
import com.simats.nritahub.ui.components.NrityaStatusTone
import com.simats.nritahub.ui.components.NrityaTalaRhythmLine
import com.simats.nritahub.ui.components.NrityaTintedCard
import com.simats.nritahub.ui.components.NrityaTopBar
import com.simats.nritahub.ui.theme.NrityaShapeTokens
import com.simats.nritahub.ui.theme.NrityaSpacing
import com.simats.nritahub.ui.theme.NrityaTheme
import com.simats.nritahub.ui.theme.NritahubTheme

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
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing
    val layoutDirection = LocalLayoutDirection.current

    val visiblePrograms = when (uiState.selectedFilter) {
        AdminProgramFilter.ALL -> uiState.programs
        AdminProgramFilter.PUBLISHED -> uiState.programs.filter { it.status.equals("Published", ignoreCase = true) }
        AdminProgramFilter.DRAFT -> uiState.programs.filter { !it.status.equals("Published", ignoreCase = true) }
    }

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
                    NrityaPrimaryButton(
                        text = if (uiState.showCreateForm) "Hide Form" else "+ New Program",
                        onClick = onToggleCreateForm,
                        fillMaxWidth = false,
                        minHeight = NrityaSpacing.compactButtonHeight,
                        shape = NrityaShapeTokens.Pill,
                        containerColor = if (uiState.showCreateForm) scheme.primary else scheme.primaryContainer,
                        contentColor = if (uiState.showCreateForm) scheme.onPrimary else scheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.width(spacing.xxs))
                    NrityaRefreshIconButton(
                        onClick = onRefreshClick,
                        contentDescriptionText = "Refresh academy programs"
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
                            text = "ACADEMY PROGRAMMES & NOTICES",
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
                    NrityaStageTheatreBadge(size = 50.dp)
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

            if (uiState.errorMessage != null) {
                NrityaFeedbackBanner(
                    message = uiState.errorMessage,
                    tone = NrityaStatusTone.Error,
                    actionLabel = "Retry",
                    onActionClick = onRefreshClick
                )
                Spacer(modifier = Modifier.height(spacing.md))
            }

            if (uiState.successMessage != null) {
                NrityaFeedbackBanner(
                    message = uiState.successMessage,
                    tone = NrityaStatusTone.Success
                )
                Spacer(modifier = Modifier.height(spacing.md))
            }

            if (uiState.showCreateForm) {
                NrityaCard(
                    borderColor = scheme.primary,
                    borderWidth = 1.5.dp
                ) {
                    Text(
                        text = "Create New Academy Program",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(spacing.md))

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
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(spacing.xs))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(spacing.xs)
                    ) {
                        uiState.categoryOptions.forEach { cat ->
                            val selected = uiState.selectedCategory == cat
                            ProgramChip(
                                label = cat,
                                selected = selected,
                                onClick = { onCategorySelect(cat) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.md))

                    ProgramInputField(
                        label = "Program Date *",
                        value = uiState.eventDateInput,
                        placeholder = "e.g. 20 Dec 2026",
                        onValueChange = onEventDateChange
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm)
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
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(spacing.xs))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(spacing.xs)
                    ) {
                        ProgramChip(
                            label = "All Batches",
                            selected = uiState.allBatchesSelected,
                            onClick = onToggleAllBatches
                        )

                        uiState.availableBatchNames.forEach { batchName ->
                            val selected = !uiState.allBatchesSelected && uiState.selectedBatchNames.contains(batchName)
                            ProgramChip(
                                label = batchName,
                                selected = selected,
                                onClick = { onToggleBatchSelection(batchName) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.md))

                    ProgramInputField(
                        label = "Additional Information / Registration Notes",
                        value = uiState.additionalInfoInput,
                        placeholder = "e.g. Reporting time 5:15 PM · Traditional costume required",
                        minLines = 2,
                        onValueChange = onAdditionalInfoChange
                    )

                    NrityaTintedCard(
                        onClick = onTogglePublishImmediately,
                        shape = NrityaShapeTokens.CardNested,
                        contentPadding = PaddingValues(horizontal = spacing.md, vertical = spacing.xs)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Publish to Student Upcoming Events",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onPrimaryContainer
                                )
                                Text(
                                    text = if (uiState.publishToStudentsImmediately) {
                                        "Students will see this immediately after publishing"
                                    } else {
                                        "Saves privately as an Admin draft first"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(spacing.xs))
                            Switch(
                                checked = uiState.publishToStudentsImmediately,
                                onCheckedChange = { onTogglePublishImmediately() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = scheme.onPrimary,
                                    checkedTrackColor = scheme.primary
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.md))

                    NrityaPrimaryButton(
                        text = when {
                            uiState.isSubmitting -> "Saving..."
                            uiState.publishToStudentsImmediately -> "Publish Program"
                            else -> "Save Program Draft"
                        },
                        onClick = onSubmitProgram,
                        enabled = !uiState.isSubmitting,
                        isLoading = uiState.isSubmitting
                    )
                }

                Spacer(modifier = Modifier.height(spacing.lg))
            }

            // Filter Chips for Published / Draft / All
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                AdminProgramFilter.entries.forEach { filter ->
                    val selected = uiState.selectedFilter == filter
                    val label = when (filter) {
                        AdminProgramFilter.ALL -> "All (${uiState.programs.size})"
                        AdminProgramFilter.PUBLISHED -> "Published"
                        AdminProgramFilter.DRAFT -> "Draft / Inactive"
                    }
                    Surface(
                        shape = NrityaShapeTokens.Badge,
                        color = if (selected) scheme.primary else scheme.surface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) scheme.primary else extended.cardBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 40.dp)
                            .clip(NrityaShapeTokens.Badge)
                            .clickable { onFilterSelect(filter) }
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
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

            if (uiState.isLoading) {
                NrityaLoadingIndicator(message = "Loading academy programs...")
            } else if (visiblePrograms.isEmpty()) {
                NrityaEmptyState(
                    eyebrow = "PROGRAMS",
                    title = "No programs found",
                    description = "No programs match this category filter right now."
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    visiblePrograms.forEach { program ->
                        AdminProgramCard(
                            program = program,
                            isUpdating = uiState.updatingProgramId == program.id,
                            onToggleStatus = { onToggleProgramPublishStatus(program) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgramChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors

    Surface(
        shape = NrityaShapeTokens.Pill,
        color = if (selected) scheme.primary else scheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) scheme.primary else extended.cardBorder
        ),
        modifier = Modifier
            .defaultMinSize(minHeight = 36.dp)
            .clip(NrityaShapeTokens.Pill)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                softWrap = false,
                fontWeight = FontWeight.Bold,
                color = if (selected) scheme.onPrimary else scheme.onSurface
            )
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
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing
    val isPublished = program.status.equals("Published", ignoreCase = true)

    NrityaCard {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalArrangement = Arrangement.spacedBy(spacing.xxs)
            ) {
                NrityaStatusBadge(
                    text = program.category,
                    tone = NrityaStatusTone.Plum
                )
                NrityaStatusBadge(
                    text = program.eventDate,
                    tone = NrityaStatusTone.Gold
                )
            }

            NrityaStatusBadge(
                text = program.status,
                tone = if (isPublished) NrityaStatusTone.Success else NrityaStatusTone.Warning,
                bordered = true
            )
        }

        Spacer(modifier = Modifier.height(spacing.sm))

        Text(
            text = program.title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = scheme.onSurface
        )
        Spacer(modifier = Modifier.height(spacing.xxs))
        Text(
            text = program.description,
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant
        )

        val metaLines = buildList {
            val timeText = listOfNotNull(program.startTime, program.endTime).joinToString(" – ")
            if (timeText.isNotBlank()) add("Time: $timeText")
            program.venue?.let { add("Venue: $it") }
            program.targetBatches?.let { add("Audience: $it") }
            program.additionalInfo?.let { add("Notes: $it") }
        }

        if (metaLines.isNotEmpty()) {
            Spacer(modifier = Modifier.height(spacing.xs))
            metaLines.forEach { line ->
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = scheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(spacing.sm))
        NrityaKolamDivider()
        Spacer(modifier = Modifier.height(spacing.sm))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = program.authorName?.let { "By $it" } ?: "Academy Program",
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant
            )
            NrityaSecondaryButton(
                text = when {
                    isUpdating -> "Updating..."
                    isPublished -> "Unpublish to Draft"
                    else -> "Publish to Students"
                },
                onClick = onToggleStatus,
                enabled = !isUpdating,
                fillMaxWidth = false,
                minHeight = NrityaSpacing.compactButtonHeight,
                shape = NrityaShapeTokens.ButtonCompact
            )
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
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = scheme.onSurface
        )
        Spacer(modifier = Modifier.height(spacing.xxs))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            minLines = minLines,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant.copy(alpha = 0.75f)
                )
            },
            shape = NrityaShapeTokens.Badge,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = scheme.surface,
                unfocusedContainerColor = scheme.surface,
                focusedTextColor = scheme.onSurface,
                unfocusedTextColor = scheme.onSurface,
                focusedBorderColor = scheme.primary,
                unfocusedBorderColor = extended.cardBorder,
                cursorColor = scheme.primary
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(spacing.sm))
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun AdminProgramsScreenPreview() {
    NritahubTheme {
        AdminProgramsContent(uiState = AdminProgramsUiState())
    }
}
