package com.simats.nritahub.ui.roster

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.nritahub.ui.instructor.InstructorBottomNavigationBar
import com.simats.nritahub.ui.instructor.InstructorTab
import com.simats.nritahub.ui.theme.CardBackground
import com.simats.nritahub.ui.theme.CardBorder
import com.simats.nritahub.ui.theme.CreamBackground
import com.simats.nritahub.ui.theme.DarkMaroonText
import com.simats.nritahub.ui.theme.DeepPlum
import com.simats.nritahub.ui.theme.MutedBodyText
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.SoftLavenderBadge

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
    Scaffold(
        containerColor = CreamBackground,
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
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Canvas(modifier = Modifier.size(16.dp)) {
                        val w = size.width
                        val h = size.height
                        val stroke = 2.dp.toPx()
                        drawLine(
                            color = DeepPlum,
                            start = Offset(w, h / 2),
                            end = Offset(0f, h / 2),
                            strokeWidth = stroke,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = DeepPlum,
                            start = Offset(w * 0.4f, h * 0.2f),
                            end = Offset(0f, h / 2),
                            strokeWidth = stroke,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = DeepPlum,
                            start = Offset(w * 0.4f, h * 0.8f),
                            end = Offset(0f, h / 2),
                            strokeWidth = stroke,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Title
            Text(
                text = uiState.title,
                fontFamily = FontFamily.Serif,
                fontSize = 32.sp,
                color = DarkMaroonText
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = DeepPlum, strokeWidth = 2.dp)
                }
            }

            if (uiState.errorMessage != null) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    border = BorderStroke(1.dp, Color(0xFFFFCDD2)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            color = Color(0xFFC62828),
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Retry",
                            color = Color(0xFFC62828),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .clickable { onRetryClick() }
                                .padding(start = 8.dp)
                        )
                    }
                }
            }

            // Batches Selection Cards
            Text(
                text = "Select batch",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = DarkMaroonText
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.batches.isEmpty() && !uiState.isLoading) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No teaching batches assigned.",
                        fontSize = 13.sp,
                        color = MutedBodyText,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.batches.forEach { batch ->
                        val isSelected = uiState.selectedBatchId == batch.id
                        val cardBg = if (isSelected) SoftLavenderBadge else CardBackground
                        val cardBorder = if (isSelected) BorderStroke(1.5.dp, DeepPlum) else BorderStroke(1.dp, CardBorder)

                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            border = cardBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onBatchSelect(batch.id) }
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
                                    Text(
                                        text = batch.title,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkMaroonText,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )

                                    if (isSelected) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(DeepPlum, shape = RoundedCornerShape(10.dp))
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = "Active",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = batch.schedule,
                                    fontSize = 12.sp,
                                    color = MutedBodyText
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(CardBackground, shape = RoundedCornerShape(10.dp))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = batch.studentCountBadge,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepPlum
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .background(CardBackground, shape = RoundedCornerShape(10.dp))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = batch.studioBadge,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepPlum
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Active Batch Students Section Header
            val activeBatch = uiState.batches.find { it.id == uiState.selectedBatchId } ?: uiState.batches.firstOrNull()
            val currentStudents = uiState.batchStudents

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (activeBatch != null) "${activeBatch.title} Students" else "Batch Students",
                    fontFamily = FontFamily.Serif,
                    fontSize = 18.sp,
                    color = DarkMaroonText
                )

                Text(
                    text = "Name A–Z ⇅",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepPlum
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Roster Students Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (uiState.isLoadingStudents) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = DeepPlum, strokeWidth = 2.dp)
                        }
                    } else if (currentStudents.isEmpty()) {
                        Text(
                            text = "No active students enrolled in this batch.",
                            fontSize = 13.sp,
                            color = MutedBodyText,
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        currentStudents.forEachIndexed { index, student ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onStudentClick(student) }
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(SoftLavenderBadge),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = student.initials,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepPlum
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = student.name,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkMaroonText
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = student.levelAndAttendance,
                                            fontSize = 12.sp,
                                            color = MutedBodyText
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                IconButton(
                                    onClick = { onStudentClick(student) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Canvas(modifier = Modifier.size(12.dp)) {
                                        val w = size.width
                                        val h = size.height
                                        val stroke = 1.5.dp.toPx()
                                        drawLine(color = DeepPlum, start = Offset(0f, 0f), end = Offset(w, h / 2), strokeWidth = stroke, cap = StrokeCap.Round)
                                        drawLine(color = DeepPlum, start = Offset(w, h / 2), end = Offset(0f, h), strokeWidth = stroke, cap = StrokeCap.Round)
                                    }
                                }
                            }

                            if (index < currentStudents.size - 1) {
                                HorizontalDivider(
                                    color = CardBorder,
                                    thickness = 1.dp,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Guidance Note
            Text(
                text = uiState.guidanceNotice,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = MutedBodyText,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Open batch attendance button
            OutlinedButton(
                onClick = onOpenBatchAttendanceClick,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CardBackground,
                    contentColor = DeepPlum
                ),
                border = BorderStroke(1.dp, CardBorder),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "Open batch attendance",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepPlum
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Preview(showBackground = true)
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
