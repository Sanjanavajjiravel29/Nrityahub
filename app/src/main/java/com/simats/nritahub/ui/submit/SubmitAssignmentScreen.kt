package com.simats.nritahub.ui.submit

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.nritahub.ui.review.SubmissionVideoPlayer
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
fun SubmitAssignmentScreen(
    viewModel: SubmitAssignmentViewModel = remember { SubmitAssignmentViewModel() },
    initialHomeworkId: Int? = null,
    onBackToPrevious: () -> Unit,
    onSubmitSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(initialHomeworkId) {
        viewModel.setPreferredHomeworkId(initialHomeworkId)
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.onFilePicked(context, uri)
        }
    }

    LaunchedEffect(uiState.navigationEvent) {
        when (uiState.navigationEvent) {
            SubmitAssignmentNavigationEvent.NavigateBack -> {
                onBackToPrevious()
                viewModel.onNavigationHandled()
            }
            SubmitAssignmentNavigationEvent.ChooseFileClicked -> {
                filePickerLauncher.launch("*/*")
                viewModel.onNavigationHandled()
            }
            SubmitAssignmentNavigationEvent.RemoveFileClicked -> {
                viewModel.onNavigationHandled()
            }
            SubmitAssignmentNavigationEvent.SubmittedToInstructor -> {
                // Keep the confirmation visible or navigate if desired
                viewModel.onNavigationHandled()
            }
            SubmitAssignmentNavigationEvent.None -> {}
        }
    }

    SubmitAssignmentContent(
        uiState = uiState,
        onInstructorNoteChange = viewModel::onInstructorNoteChanged,
        onToggleConsentClick = viewModel::toggleConsent,
        onChooseFileClick = { filePickerLauncher.launch("*/*") },
        onRemoveFileClick = viewModel::onRemoveFileClicked,
        onSubmitClick = { viewModel.onSubmitClicked(context.contentResolver) },
        onBackClick = viewModel::onBackClicked,
        onSelectHomework = viewModel::onSelectHomework,
        onRetryClick = viewModel::loadAssignedHomework,
        onRetryAiClick = viewModel::retryAiAnalysis
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubmitAssignmentContent(
    uiState: SubmitAssignmentUiState,
    onInstructorNoteChange: (String) -> Unit,
    onToggleConsentClick: () -> Unit,
    onChooseFileClick: () -> Unit,
    onRemoveFileClick: () -> Unit,
    onSubmitClick: () -> Unit,
    onBackClick: () -> Unit,
    onSelectHomework: (Int) -> Unit = {},
    onRetryClick: () -> Unit = {},
    onRetryAiClick: () -> Unit = {}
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

            // Loading state banner
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = DeepPlum, strokeWidth = 2.dp)
                }
            }

            // Error banner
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

            // Success banner
            if (uiState.successMessage != null) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    border = BorderStroke(1.5.dp, Color(0xFF81C784)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2E7D32)),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(12.dp)) {
                                val w = size.width
                                val h = size.height
                                drawPath(
                                    path = Path().apply {
                                        moveTo(0f, h * 0.5f)
                                        lineTo(w * 0.35f, h * 0.85f)
                                        lineTo(w, h * 0.2f)
                                    },
                                    color = Color.White,
                                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = uiState.successMessage,
                            color = Color(0xFF1B5E20),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Homework Selector (displays retained Tattadavu chip and wraps cleanly across screen widths)
            if (uiState.homeworkList.isNotEmpty()) {
                Text(
                    text = "SELECT ASSIGNMENT",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = MediumMaroonText
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.homeworkList.forEach { hw ->
                        val isSelected = hw.id == uiState.selectedHomeworkId
                        Box(
                            modifier = Modifier
                                .background(
                                    if (isSelected) DeepPlum else SoftLavenderBadge,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { onSelectHomework(hw.id) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = hw.title,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else DeepPlum
                            )
                        }
                    }
                }
            }

            // Main Title
            Text(
                text = uiState.title,
                fontFamily = FontFamily.Serif,
                fontSize = 28.sp,
                color = DarkMaroonText
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Assignment Badge & Status Row (wraps cleanly on narrow screens)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(SoftLavenderBadge, shape = RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = uiState.badgeText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = DeepPlum
                    )
                }

                if (uiState.submissionStatus != null) {
                    val isReviewed = uiState.submissionStatus.equals("Reviewed", ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .background(
                                if (isReviewed) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isReviewed) "Reviewed" else "Submitted · Pending Review",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isReviewed) Color(0xFF2E7D32) else Color(0xFFE65100)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Subtitle / Description
            Text(
                text = uiState.subtitle,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = MutedBodyText
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Reference Video Demonstration Section (Stage 2C)
            val reference = uiState.selectedHomework?.reference
            val refVideoUrl = uiState.selectedHomework?.referenceVideoFullUrl
                ?: uiState.selectedHomework?.referenceMediaFullUrl
                ?: reference?.videoFullUrl

            if (reference != null || !refVideoUrl.isNullOrBlank()) {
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(SoftLavenderBadge),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🎬", fontSize = 16.sp)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f, fill = false)) {
                                    Text(
                                        text = "REFERENCE DEMONSTRATION",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp,
                                        color = DeepPlum
                                    )
                                    Text(
                                        text = reference?.title ?: uiState.selectedHomework?.topic ?: "Instructor Demonstration Video",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkMaroonText
                                    )
                                }
                            }

                            if (uiState.selectedHomework?.isAiEvaluable == true) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFE8F5E9), shape = RoundedCornerShape(12.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "AI Evaluable",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2E7D32)
                                    )
                                }
                            }
                        }

                        // Category & Difficulty badges
                        if (reference != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .background(SoftLavenderBadge, shape = RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = reference.category,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = DeepPlum
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .background(CreamBackground, shape = RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = reference.difficultyLevel ?: "All Levels",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MediumMaroonText
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Video Player (TextureView Streaming)
                        if (!refVideoUrl.isNullOrBlank()) {
                            SubmissionVideoPlayer(
                                videoUrl = refVideoUrl,
                                fileName = reference?.videoFilename ?: "Reference Video"
                            )
                        }

                        // Sollukattu Rhythm Guide Box
                        val sollukattu = reference?.sollukattu
                        if (!sollukattu.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = SoftLavenderBadge),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(DeepPlum),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("♪", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "SOLLUKATTU / RHYTHM GUIDE",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp,
                                            color = DeepPlum
                                        )
                                        Text(
                                            text = sollukattu,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = DarkMaroonText
                                        )
                                    }
                                }
                            }
                        }

                        // Description
                        val desc = reference?.description ?: uiState.selectedHomework?.description
                        if (!desc.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = desc,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = MutedBodyText
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Upload Box Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SoftLavenderBadge),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    // Cloud Upload Icon
                    Canvas(modifier = Modifier.size(24.dp)) {
                        val w = size.width
                        val h = size.height
                        drawPath(
                            path = Path().apply {
                                moveTo(w * 0.5f, h * 0.6f)
                                lineTo(w * 0.5f, h * 0.15f)
                                moveTo(w * 0.3f, h * 0.35f)
                                lineTo(w * 0.5f, h * 0.15f)
                                lineTo(w * 0.7f, h * 0.35f)
                            },
                            color = DeepPlum,
                            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawPath(
                            path = Path().apply {
                                moveTo(w * 0.15f, h * 0.7f)
                                cubicTo(0f, h * 0.7f, 0f, h, w * 0.5f, h)
                                cubicTo(w, h, w, h * 0.7f, w * 0.85f, h * 0.7f)
                            },
                            color = DeepPlum,
                            style = Stroke(width = 1.8.dp.toPx())
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Add a practice recording",
                        fontFamily = FontFamily.Serif,
                        fontSize = 22.sp,
                        color = DarkMaroonText
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Choose a video or document from your device.",
                        fontSize = 13.sp,
                        color = MutedBodyText
                    )

                    Text(
                        text = "MP4, MOV or PDF · up to 100 MB",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MediumMaroonText
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = onChooseFileClick,
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CardBackground,
                            contentColor = DarkMaroonText
                        ),
                        border = BorderStroke(1.dp, CardBorder),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = if (uiState.isFileAttached) "Choose another file" else "Select file from device",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkMaroonText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Uploaded File Card (if attached)
            if (uiState.isFileAttached) {
                Card(
                    shape = RoundedCornerShape(20.dp),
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = uiState.attachedFileName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkMaroonText
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = uiState.attachedFileDetails,
                                    fontSize = 12.sp,
                                    color = MutedBodyText
                                )
                            }

                            // Checkmark Icon
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE8F5E9)),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(12.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    drawPath(
                                        path = Path().apply {
                                            moveTo(0f, h * 0.5f)
                                            lineTo(w * 0.35f, h * 0.85f)
                                            lineTo(w, h * 0.2f)
                                        },
                                        color = Color(0xFF2E7D32),
                                        style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Remove file",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC62828),
                            modifier = Modifier.clickable { onRemoveFileClick() }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            val isSubmissionReviewed = uiState.hasReview ||
                uiState.submissionStatus.equals("Reviewed", ignoreCase = true) ||
                !uiState.reviewedFeedback.isNullOrBlank()

            // AI Movement Analysis Status Banner (shows genuine QUEUED / PROCESSING / FAILED / Awaiting Instructor Review without 0% placeholder scores)
            val studentAi = uiState.aiAnalysis
            val studentAiStatus = studentAi?.status?.trim()?.uppercase()
            if (studentAi != null && (!isSubmissionReviewed || studentAiStatus != "COMPLETED")) {
                val (aiBg, aiBorder, aiTitle, aiBody) = when (studentAiStatus) {
                    "PROCESSING" -> listOf(
                        SoftLavenderBadge,
                        CardBorder,
                        "AI MOVEMENT ANALYSIS · PROCESSING",
                        "Evaluating your dance posture, araimandi depth, and timing. Results will be shared with your instructor once complete."
                    )
                    "QUEUED" -> listOf(
                        SoftLavenderBadge,
                        CardBorder,
                        "AI MOVEMENT ANALYSIS · QUEUED",
                        "Your practice recording is queued for automated movement evaluation."
                    )
                    "FAILED" -> listOf(
                        Color(0xFFFFEBEE),
                        Color(0xFFFFCDD2),
                        "AI MOVEMENT ANALYSIS · UNAVAILABLE",
                        studentAi.errorMessage?.takeIf { it.isNotBlank() }
                            ?: "Automated movement evaluation could not complete for this recording."
                    )
                    "COMPLETED" -> listOf(
                        Color(0xFFE8F5E9),
                        Color(0xFFC8E6C9),
                        "AI MOVEMENT ANALYSIS · READY FOR REVIEW",
                        "Movement evaluation is complete and awaiting your instructor's approval before feedback is published."
                    )
                    else -> listOf(
                        SoftLavenderBadge,
                        CardBorder,
                        "AI MOVEMENT ANALYSIS",
                        "Status: ${studentAi.status}"
                    )
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = aiBg as Color),
                    border = BorderStroke(1.dp, aiBorder as Color),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (studentAiStatus == "QUEUED" || studentAiStatus == "PROCESSING") {
                                CircularProgressIndicator(
                                    color = DeepPlum,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Text("✨", fontSize = 13.sp)
                            }
                            Text(
                                text = aiTitle as String,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = if (studentAiStatus == "FAILED") Color(0xFFC62828) else DeepPlum
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = aiBody as String,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = DarkMaroonText
                        )
                        if ((studentAiStatus == "FAILED" || studentAiStatus == "QUEUED") && uiState.selectedSubmissionId != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = onRetryAiClick,
                                enabled = !uiState.isRetryingAi,
                                border = BorderStroke(1.dp, DeepPlum),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = if (uiState.isRetryingAi) "Running AI Analysis..." else if (studentAiStatus == "FAILED") "Retry AI Analysis" else "Run Analysis Now",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DeepPlum
                                )
                            }
                        }
                    }
                }
            }

            // 1. Common "Review & Feedback" Section
            if (isSubmissionReviewed) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFBF7F2)),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        // Section Header: "Review & Feedback"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Review & Feedback",
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkMaroonText
                                )
                                val reviewer = uiState.reviewerName
                                if (!reviewer.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = buildString {
                                            append("Reviewed by $reviewer")
                                            if (!uiState.reviewedAt.isNullOrBlank()) {
                                                append(" · ${uiState.reviewedAt}")
                                            }
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MediumMaroonText
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFE8F5E9), shape = RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Reviewed",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        }

                        val parsedReview = remember(
                            uiState.reviewedFeedback,
                            uiState.reviewedNextStep,
                            uiState.aiAnalysis
                        ) {
                            parseStudentReview(
                                reviewedFeedback = uiState.reviewedFeedback,
                                reviewedNextStep = uiState.reviewedNextStep,
                                aiStrengths = uiState.aiAnalysis?.strengths.orEmpty(),
                                aiImprovements = uiState.aiAnalysis?.areasForImprovement.orEmpty()
                            )
                        }

                        // Actual Instructor Written Comments
                        if (parsedReview.instructorComment.isNotBlank()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "INSTRUCTOR COMMENTS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = DeepPlum
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = parsedReview.instructorComment,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = DarkMaroonText
                            )
                        }

                        // Instructor's Actionable Next Step
                        if (parsedReview.actionableNextStep.isNotBlank()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "ACTIONABLE NEXT STEP",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = DeepPlum
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = parsedReview.actionableNextStep,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = DarkMaroonText
                            )
                        }

                        // Useful AI-Generated Observations Approved by Instructor (Without scores, percentages or keyframes)
                        val showAiObservations = (uiState.isAiValidated || isSubmissionReviewed) &&
                            (parsedReview.approvedAiStrengths.isNotEmpty() || parsedReview.approvedAiImprovements.isNotEmpty())

                        if (showAiObservations) {
                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = CardBorder, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(12.dp))

                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = SoftLavenderBadge),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f, fill = false)
                                        ) {
                                            Text("✨", fontSize = 13.sp)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "AI MOVEMENT OBSERVATIONS",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.8.sp,
                                                color = DeepPlum
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFFE8F5E9), shape = RoundedCornerShape(8.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "Instructor-Approved",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF2E7D32)
                                            )
                                        }
                                    }

                                    if (parsedReview.approvedAiStrengths.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "Observed Strengths:",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF2E7D32)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        parsedReview.approvedAiStrengths.forEach { item ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 2.dp),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Text("✓", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = item,
                                                    fontSize = 12.sp,
                                                    lineHeight = 16.sp,
                                                    color = DarkMaroonText
                                                )
                                            }
                                        }
                                    }

                                    if (parsedReview.approvedAiImprovements.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "Form & Alignment Suggestions:",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFFA05C1C)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        parsedReview.approvedAiImprovements.forEach { item ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 2.dp),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Text("💡", fontSize = 11.sp)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = item,
                                                    fontSize = 12.sp,
                                                    lineHeight = 16.sp,
                                                    color = DarkMaroonText
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Instructor's Evaluation Checklist
                        if (uiState.reviewedChecklist.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = CardBorder, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "EVALUATION CHECKLIST",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = DeepPlum
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            uiState.reviewedChecklist.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (item.isChecked) "✓" else "○",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (item.isChecked) Color(0xFF2E7D32) else Color(0xFF9E9E9E)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = item.title,
                                        fontSize = 12.sp,
                                        color = DarkMaroonText,
                                        fontWeight = if (item.isChecked) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Student's Own Note (Kept strictly separate from Review & Feedback)
            if (isSubmissionReviewed && uiState.instructorNote.isNotBlank()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3ECE5)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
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
                                text = "YOUR SUBMISSION NOTE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = DeepPlum
                            )
                            Text(
                                text = "Sent with practice video",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = MediumMaroonText
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "\"${uiState.instructorNote}\"",
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            fontStyle = FontStyle.Italic,
                            color = DarkMaroonText
                        )
                    }
                }
            }

            // "A note for your instructor" Field (Editable input when submitting / resubmitting)
            Text(
                text = if (isSubmissionReviewed) "A note for your instructor (for resubmission)" else "A note for your instructor",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = DarkMaroonText
            )

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = uiState.instructorNote,
                onValueChange = onInstructorNoteChange,
                minLines = 3,
                placeholder = {
                    Text(
                        text = "e.g. My count feels steadier now. I'd love help with posture in the third speed set.",
                        fontSize = 12.sp,
                        color = MutedBodyText
                    )
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground,
                    focusedBorderColor = DeepPlum,
                    unfocusedBorderColor = CardBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Consent Checkbox Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleConsentClick() }
            ) {
                Canvas(modifier = Modifier.size(20.dp)) {
                    val r = size.width / 2
                    if (uiState.isConsentChecked) {
                        drawCircle(color = Color(0xFF2E7D32), radius = r)
                        drawPath(
                            path = Path().apply {
                                moveTo(r * 0.5f, r)
                                lineTo(r * 0.85f, r * 1.35f)
                                lineTo(r * 1.5f, r * 0.65f)
                            },
                            color = Color.White,
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    } else {
                        drawCircle(color = CardBorder, radius = r, style = Stroke(width = 1.5.dp.toPx()))
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "I consent to sharing this recording with my instructor for learning feedback.",
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = DarkMaroonText,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Privacy Notice Box
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SoftLavenderBadge),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(CardBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        // Shield Icon
                        Canvas(modifier = Modifier.size(14.dp)) {
                            val w = size.width
                            val h = size.height
                            drawPath(
                                path = Path().apply {
                                    moveTo(w * 0.5f, 0f)
                                    lineTo(w, h * 0.25f)
                                    lineTo(w, h * 0.65f)
                                    cubicTo(w, h, w * 0.5f, h, w * 0.5f, h)
                                    cubicTo(w * 0.5f, h, 0f, h, 0f, h * 0.65f)
                                    lineTo(0f, h * 0.25f)
                                    close()
                                },
                                color = DeepPlum,
                                style = Stroke(width = 1.5.dp.toPx())
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = uiState.privacyNotice,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = DeepPlum,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Real-time Upload Progress Indicator
            if (uiState.isSubmitting) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.uploadProgressText ?: "Uploading recording...",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DeepPlum
                        )
                        if (uiState.uploadProgress > 0f) {
                            Text(
                                text = "${(uiState.uploadProgress * 100).toInt()}%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepPlum
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { uiState.uploadProgress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = DeepPlum,
                        trackColor = SoftLavenderBadge
                    )
                }
            }

            // Primary Action Button ("Submit to Meera" / "Submit to Instructor")
            Button(
                onClick = onSubmitClick,
                enabled = !uiState.isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkMaroonText,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = uiState.uploadProgressText ?: "Uploading Practice...",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                } else {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (uiState.submissionStatus != null) "Resubmit Practice" else uiState.submitButtonText,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        // Send Paperplane Icon
                        Canvas(modifier = Modifier.size(16.dp)) {
                            val w = size.width
                            val h = size.height
                            drawPath(
                                path = Path().apply {
                                    moveTo(0f, 0f)
                                    lineTo(w, h * 0.5f)
                                    lineTo(0f, h)
                                    lineTo(w * 0.3f, h * 0.5f)
                                    close()
                                },
                                color = Color.White
                            )
                        }
                    }
                }
            }

            if (uiState.isSubmitting && uiState.uploadProgress > 0f) {
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { uiState.uploadProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = DeepPlum,
                    trackColor = SoftLavenderBadge
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SubmitAssignmentScreenPreview() {
    NritahubTheme {
        SubmitAssignmentContent(
            uiState = SubmitAssignmentUiState(),
            onInstructorNoteChange = {},
            onToggleConsentClick = {},
            onChooseFileClick = {},
            onRemoveFileClick = {},
            onSubmitClick = {},
            onBackClick = {}
        )
    }
}

/**
 * Structured model for displaying student review without score cards or duplicate advice.
 */
data class ParsedStudentReview(
    val instructorComment: String,
    val actionableNextStep: String,
    val approvedAiStrengths: List<String>,
    val approvedAiImprovements: List<String>
)

fun parseStudentReview(
    reviewedFeedback: String?,
    reviewedNextStep: String?,
    aiStrengths: List<String>,
    aiImprovements: List<String>
): ParsedStudentReview {
    val rawFeedback = reviewedFeedback.orEmpty().trim()
    val nextStep = reviewedNextStep.orEmpty().trim()

    val instructorCommentLines = mutableListOf<String>()
    val extractedAiStrengths = mutableListOf<String>()

    rawFeedback.lines().forEach { line ->
        val trimmed = line.trim()
        if (trimmed.startsWith("AI Strengths:", ignoreCase = true)) {
            val content = trimmed.substringAfter(":").trim()
            if (content.isNotBlank()) {
                val items = content.split(". ")
                    .map { it.trim().removeSuffix(".") }
                    .filter { it.isNotBlank() }
                extractedAiStrengths.addAll(items)
            }
        } else if (trimmed.isNotBlank()) {
            instructorCommentLines.add(trimmed)
        }
    }

    val finalInstructorComment = instructorCommentLines.joinToString("\n").trim()

    // Deduplicate AI strengths
    val combinedStrengths = (aiStrengths + extractedAiStrengths)
        .map { it.trim().removeSuffix(".") }
        .filter { it.isNotBlank() }
        .distinct()

    val deduplicatedStrengths = combinedStrengths.filter { strength ->
        !finalInstructorComment.contains(strength, ignoreCase = true)
    }

    // Deduplicate AI improvements against both instructor comment and next step
    val deduplicatedImprovements = aiImprovements
        .map { it.trim().removeSuffix(".") }
        .filter { it.isNotBlank() }
        .distinct()
        .filter { tip ->
            !finalInstructorComment.contains(tip, ignoreCase = true) &&
            !nextStep.contains(tip, ignoreCase = true)
        }

    return ParsedStudentReview(
        instructorComment = finalInstructorComment,
        actionableNextStep = nextStep,
        approvedAiStrengths = deduplicatedStrengths,
        approvedAiImprovements = deduplicatedImprovements
    )
}
