package com.simats.nritahub.ui.markattendance

import android.app.DatePickerDialog
import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.simats.nritahub.ui.components.NrityaCard
import com.simats.nritahub.ui.components.NrityaEmptyState
import com.simats.nritahub.ui.components.NrityaFeedbackBanner
import com.simats.nritahub.ui.components.NrityaLoadingIndicator
import com.simats.nritahub.ui.components.NrityaPrimaryButton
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
import java.util.Calendar
import java.util.Locale

@Composable
fun MarkAttendanceScreen(
    viewModel: MarkAttendanceViewModel = remember { MarkAttendanceViewModel() },
    onBackToPrevious: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.navigationEvent) {
        when (uiState.navigationEvent) {
            MarkAttendanceNavigationEvent.NavigateBack -> {
                onBackToPrevious()
                viewModel.onNavigationHandled()
            }
            MarkAttendanceNavigationEvent.SaveAttendanceSuccess -> {
                onBackToPrevious()
                viewModel.onNavigationHandled()
            }
            MarkAttendanceNavigationEvent.None -> {}
        }
    }

    MarkAttendanceContent(
        uiState = uiState,
        onBatchSelect = viewModel::onBatchSelected,
        onDateSelect = viewModel::onDateSelected,
        onSetStatus = viewModel::setStudentStatus,
        onSaveAttendanceClick = viewModel::onSaveAttendanceClicked,
        onRefreshClick = viewModel::refresh,
        onDismissMessages = viewModel::dismissMessages,
        onBackClick = viewModel::onBackClicked
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MarkAttendanceContent(
    uiState: MarkAttendanceUiState,
    onBatchSelect: (String) -> Unit = {},
    onDateSelect: (String) -> Unit = {},
    onSetStatus: (id: String, status: AttendanceStatus) -> Unit = { _, _ -> },
    onSaveAttendanceClick: () -> Unit = {},
    onRefreshClick: () -> Unit = {},
    onDismissMessages: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing
    val layoutDirection = LocalLayoutDirection.current
    val context = LocalContext.current

    // Prepare DatePickerDialog for selecting attendance date
    val calendar = Calendar.getInstance()
    try {
        val parts = uiState.selectedDate.split("-")
        if (parts.size == 3) {
            calendar.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
        }
    } catch (_: Exception) {}

    val datePickerDialog = remember(context, uiState.selectedDate) {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val formatted = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
                onDateSelect(formatted)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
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
                    NrityaRefreshIconButton(
                        onClick = onRefreshClick,
                        contentDescriptionText = "Refresh attendance records"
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
                            text = "DAILY ATTENDANCE REGISTER",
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

                Spacer(modifier = Modifier.height(spacing.sm))

                NrityaStatusBadge(
                    text = uiState.draftBadge,
                    tone = if (uiState.isSaved) NrityaStatusTone.Success else NrityaStatusTone.Plum,
                    bordered = true
                )

                Spacer(modifier = Modifier.height(spacing.md))
                NrityaTalaRhythmLine()
            }

            Spacer(modifier = Modifier.height(spacing.md))

            // Error banner if any
            if (uiState.errorMessage != null) {
                NrityaFeedbackBanner(
                    message = uiState.errorMessage,
                    tone = NrityaStatusTone.Error,
                    actionLabel = "Retry",
                    onActionClick = onRefreshClick
                )
                Spacer(modifier = Modifier.height(spacing.md))
            }

            // Success banner if any
            if (uiState.successMessage != null) {
                NrityaFeedbackBanner(
                    message = uiState.successMessage,
                    tone = NrityaStatusTone.Success,
                    actionLabel = "Dismiss",
                    onActionClick = onDismissMessages
                )
                Spacer(modifier = Modifier.height(spacing.md))
            }

            // Attendance Date Selector Card
            NrityaCard(
                onClick = { datePickerDialog.show() },
                contentPadding = PaddingValues(spacing.md)
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(spacing.xs),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(scheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(16.dp)) {
                                val w = size.width
                                val h = size.height
                                val stroke = 1.8.dp.toPx()
                                drawRect(
                                    color = scheme.primary,
                                    topLeft = Offset(0f, h * 0.25f),
                                    size = Size(w, h * 0.75f),
                                    style = Stroke(width = stroke)
                                )
                                drawLine(
                                    color = scheme.primary,
                                    start = Offset(0f, h * 0.5f),
                                    end = Offset(w, h * 0.5f),
                                    strokeWidth = stroke
                                )
                                drawLine(
                                    color = scheme.primary,
                                    start = Offset(w * 0.28f, 0f),
                                    end = Offset(w * 0.28f, h * 0.3f),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = scheme.primary,
                                    start = Offset(w * 0.72f, 0f),
                                    end = Offset(w * 0.72f, h * 0.3f),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(spacing.sm))

                        Column {
                            Text(
                                text = "Attendance Date",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = uiState.formattedDateText.ifEmpty { uiState.selectedDate },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface
                            )
                        }
                    }

                    NrityaStatusBadge(
                        text = "Change Date",
                        tone = NrityaStatusTone.Plum,
                        bordered = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            // Batches Selection Section
            NrityaSectionHeader(
                title = "Select batch",
                useEditorialSerif = true
            )

            Spacer(modifier = Modifier.height(spacing.xs))

            if (uiState.batches.isEmpty() && !uiState.isLoading) {
                NrityaEmptyState(
                    eyebrow = "TEACHING BATCHES",
                    title = "No batches available",
                    description = "No batches available for attendance right now."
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
                                text = batch.scheduleAndStudio,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isSelected) scheme.onPrimaryContainer.copy(alpha = 0.85f) else scheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            // Summary Stats Grid Row (3 Cards: Present, Absent, Excused)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                NrityaCard(
                    modifier = Modifier.weight(1f),
                    containerColor = extended.successContainer.copy(alpha = 0.55f),
                    borderColor = extended.successBorder,
                    contentPadding = PaddingValues(spacing.md)
                ) {
                    Text(
                        text = "${uiState.presentCount}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = extended.success
                    )
                    Spacer(modifier = Modifier.height(spacing.xxs))
                    Text(
                        text = "Present",
                        style = MaterialTheme.typography.labelSmall,
                        color = extended.onSuccessContainer
                    )
                }

                NrityaCard(
                    modifier = Modifier.weight(1f),
                    containerColor = extended.errorContainer.copy(alpha = 0.55f),
                    borderColor = extended.errorBorder,
                    contentPadding = PaddingValues(spacing.md)
                ) {
                    Text(
                        text = "${uiState.absentCount}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = extended.error
                    )
                    Spacer(modifier = Modifier.height(spacing.xxs))
                    Text(
                        text = "Absent",
                        style = MaterialTheme.typography.labelSmall,
                        color = extended.onErrorContainer
                    )
                }

                NrityaCard(
                    modifier = Modifier.weight(1f),
                    containerColor = extended.warningContainer.copy(alpha = 0.55f),
                    borderColor = extended.warningBorder,
                    contentPadding = PaddingValues(spacing.md)
                ) {
                    Text(
                        text = "${uiState.excusedCount}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = extended.warning
                    )
                    Spacer(modifier = Modifier.height(spacing.xxs))
                    Text(
                        text = "Excused",
                        style = MaterialTheme.typography.labelSmall,
                        color = extended.onWarningContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.xl))

            // Active Batch Students List Header
            val activeBatch = uiState.batches.find { it.id == uiState.selectedBatchId } ?: uiState.batches.firstOrNull()

            NrityaSectionHeader(
                title = "${activeBatch?.title ?: "Batch"} Roster",
                useEditorialSerif = true
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            // Loading indicator for students
            if (uiState.isLoading) {
                NrityaLoadingIndicator(
                    message = "Loading attendance records...",
                    inline = true
                )
                Spacer(modifier = Modifier.height(spacing.md))
            } else if (uiState.currentStudents.isEmpty()) {
                NrityaEmptyState(
                    title = "No enrolled students found",
                    description = "There are no active students enrolled in this batch."
                )
                Spacer(modifier = Modifier.height(spacing.md))
            } else {
                // Students List Cards
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    uiState.currentStudents.forEach { student ->
                        NrityaCard(contentPadding = PaddingValues(spacing.md)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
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

                                Text(
                                    text = student.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onSurface
                                )
                            }

                            Spacer(modifier = Modifier.height(spacing.sm))

                            // 3 Attendance Toggle Buttons Row (accessible 44.dp touch targets)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                            ) {
                                AttendanceToggleButton(
                                    label = "Present",
                                    selected = student.status == AttendanceStatus.PRESENT,
                                    selectedBg = extended.success,
                                    selectedFg = extended.onSuccess,
                                    onClick = { onSetStatus(student.id, AttendanceStatus.PRESENT) },
                                    modifier = Modifier.weight(1f)
                                )
                                AttendanceToggleButton(
                                    label = "Absent",
                                    selected = student.status == AttendanceStatus.ABSENT,
                                    selectedBg = extended.error,
                                    selectedFg = extended.onError,
                                    onClick = { onSetStatus(student.id, AttendanceStatus.ABSENT) },
                                    modifier = Modifier.weight(1f)
                                )
                                AttendanceToggleButton(
                                    label = "Excused",
                                    selected = student.status == AttendanceStatus.EXCUSED,
                                    selectedBg = extended.warning,
                                    selectedFg = extended.onWarning,
                                    onClick = { onSetStatus(student.id, AttendanceStatus.EXCUSED) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.md))

            // Review Guidance Notice Box
            NrityaTintedCard(
                shape = NrityaShapeTokens.CardNested,
                contentPadding = PaddingValues(spacing.md)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(scheme.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(14.dp)) {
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
                                color = scheme.primary,
                                style = Stroke(width = 1.6.dp.toPx())
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(spacing.sm))

                    Text(
                        text = uiState.noticeText,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            // Primary Action Button ("Save attendance")
            NrityaPrimaryButton(
                text = when {
                    uiState.isSaving -> "Saving attendance..."
                    uiState.isSaved -> "Saved ✓"
                    else -> "Save attendance"
                },
                onClick = onSaveAttendanceClick,
                enabled = !uiState.isSaving && uiState.currentStudents.isNotEmpty(),
                isLoading = uiState.isSaving,
                leadingContent = if (!uiState.isSaving) {
                    {
                        Canvas(modifier = Modifier.size(15.dp)) {
                            val w = size.width
                            val h = size.height
                            val stroke = 2.dp.toPx()
                            drawLine(
                                color = scheme.onPrimary,
                                start = Offset(0f, h * 0.55f),
                                end = Offset(w * 0.38f, h * 0.9f),
                                strokeWidth = stroke,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = scheme.onPrimary,
                                start = Offset(w * 0.38f, h * 0.9f),
                                end = Offset(w, h * 0.15f),
                                strokeWidth = stroke,
                                cap = StrokeCap.Round
                            )
                        }
                        Spacer(modifier = Modifier.width(spacing.xs))
                    }
                } else {
                    null
                }
            )
        }
    }
}

@Composable
private fun AttendanceToggleButton(
    label: String,
    selected: Boolean,
    selectedBg: Color,
    selectedFg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors

    Surface(
        shape = NrityaShapeTokens.Badge,
        color = if (selected) selectedBg else extended.warmSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) selectedBg else extended.cardBorder
        ),
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .clip(NrityaShapeTokens.Badge)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (selected) selectedFg else scheme.onSurface
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun MarkAttendanceScreenPreview() {
    NritahubTheme {
        MarkAttendanceContent(
            uiState = MarkAttendanceUiState()
        )
    }
}
