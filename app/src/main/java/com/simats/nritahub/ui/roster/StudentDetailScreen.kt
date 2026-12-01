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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.nritahub.ui.theme.CardBackground
import com.simats.nritahub.ui.theme.CardBorder
import com.simats.nritahub.ui.theme.CreamBackground
import com.simats.nritahub.ui.theme.DarkMaroonText
import com.simats.nritahub.ui.theme.DeepPlum
import com.simats.nritahub.ui.theme.MediumMaroonText
import com.simats.nritahub.ui.theme.MutedBodyText
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.SoftLavenderBadge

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
            // Header Back Button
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

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "STUDENT DETAILS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = MediumMaroonText
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = DeepPlum, strokeWidth = 2.dp)
                }
            } else if (uiState.errorMessage != null) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    border = BorderStroke(1.dp, Color(0xFFFFCDD2)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = if (uiState.isAccessDenied) "Access Restricted" else "Unable to Load Student",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC62828)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = uiState.errorMessage,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = Color(0xFFC62828)
                        )
                        if (!uiState.isAccessDenied) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Retry",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepPlum,
                                modifier = Modifier.clickable { onRetryClick() }
                            )
                        }
                    }
                }
            } else {
                // Student Profile Summary Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(SoftLavenderBadge),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = uiState.initials,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepPlum
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    itemVerticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = uiState.fullName.ifBlank { "Student" },
                                        fontFamily = FontFamily.Serif,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkMaroonText
                                    )
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFFE8F5E9), shape = RoundedCornerShape(10.dp))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = uiState.status,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF2E7D32)
                                        )
                                    }
                                }

                                if (uiState.username.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "@${uiState.username}",
                                        fontSize = 12.sp,
                                        color = MediumMaroonText
                                    )
                                }
                            }
                        }

                        if (uiState.email.isNotBlank() || uiState.mobile.isNotBlank()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = CardBorder, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(12.dp))

                            if (uiState.email.isNotBlank()) {
                                Text(
                                    text = "Email: ${uiState.email}",
                                    fontSize = 13.sp,
                                    color = DarkMaroonText
                                )
                            }
                            if (uiState.mobile.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Mobile: ${uiState.mobile}",
                                    fontSize = 13.sp,
                                    color = MutedBodyText
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Batch & Schedule Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftLavenderBadge),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "ENROLLED BATCH",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = DeepPlum
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = uiState.batchName.ifBlank { "Assigned Batch" },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkMaroonText
                        )
                        val meta = listOf(uiState.danceStyle, uiState.level, uiState.studio)
                            .filter { it.isNotBlank() }
                            .joinToString(" · ")
                        if (meta.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = meta,
                                fontSize = 12.sp,
                                color = MediumMaroonText
                            )
                        }
                        if (uiState.scheduleText.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = uiState.scheduleText,
                                fontSize = 12.sp,
                                color = MutedBodyText
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Attendance Summary Card
                Text(
                    text = "Attendance overview",
                    fontFamily = FontFamily.Serif,
                    fontSize = 20.sp,
                    color = DarkMaroonText
                )

                Spacer(modifier = Modifier.height(10.dp))

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = uiState.attendancePercentageText,
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkMaroonText
                                )
                                Text(
                                    text = uiState.attendanceClassesText,
                                    fontSize = 12.sp,
                                    color = MutedBodyText
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFE8F5E9), shape = RoundedCornerShape(10.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${uiState.presentCount} Present",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2E7D32)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFFFEBEE), shape = RoundedCornerShape(10.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${uiState.absentCount} Absent",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFC62828)
                                    )
                                }
                            }
                        }

                        if (uiState.recentAttendance.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = CardBorder, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(10.dp))
                            uiState.recentAttendance.forEachIndexed { idx, rec ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = rec.date,
                                        fontSize = 12.sp,
                                        color = DarkMaroonText,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = rec.status,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when (rec.status.lowercase()) {
                                            "present" -> Color(0xFF2E7D32)
                                            "absent" -> Color(0xFFC62828)
                                            else -> DeepPlum
                                        }
                                    )
                                }
                                if (idx < uiState.recentAttendance.lastIndex) {
                                    HorizontalDivider(color = CardBorder.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Practice Submissions Section
                Text(
                    text = "Practice submissions (${uiState.submissionsCount})",
                    fontFamily = FontFamily.Serif,
                    fontSize = 20.sp,
                    color = DarkMaroonText
                )

                Spacer(modifier = Modifier.height(10.dp))

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (uiState.submissions.isEmpty()) {
                            Text(
                                text = "No practice submissions recorded for your batches yet.",
                                fontSize = 13.sp,
                                color = MutedBodyText,
                                modifier = Modifier.padding(16.dp)
                            )
                        } else {
                            uiState.submissions.forEachIndexed { idx, sub ->
                                val isReviewed = sub.status.equals("Reviewed", ignoreCase = true)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSubmissionClick(sub.id) }
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = sub.topic,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkMaroonText
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Submitted ${sub.submittedAt}",
                                            fontSize = 12.sp,
                                            color = MutedBodyText
                                        )
                                        if (!sub.feedbackPreview.isNullOrBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = sub.feedbackPreview,
                                                fontSize = 12.sp,
                                                color = MediumMaroonText
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (isReviewed) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = sub.status,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isReviewed) Color(0xFF2E7D32) else Color(0xFFA05C1C)
                                        )
                                    }
                                }

                                if (idx < uiState.submissions.lastIndex) {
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
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Preview(showBackground = true)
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
