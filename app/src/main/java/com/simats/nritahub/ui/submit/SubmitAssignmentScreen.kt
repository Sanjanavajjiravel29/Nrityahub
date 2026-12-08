package com.simats.nritahub.ui.submit

import android.content.res.Configuration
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.simats.nritahub.ui.components.NrityaCard
import com.simats.nritahub.ui.components.NrityaFeedbackBanner
import com.simats.nritahub.ui.components.NrityaKolamDivider
import com.simats.nritahub.ui.components.NrityaLoadingIndicator
import com.simats.nritahub.ui.components.NrityaMudraBadge
import com.simats.nritahub.ui.components.NrityaMudraKind
import com.simats.nritahub.ui.components.NrityaPrimaryButton
import com.simats.nritahub.ui.components.NrityaRefreshIconButton
import com.simats.nritahub.ui.components.NrityaSecondaryButton
import com.simats.nritahub.ui.components.NrityaStatusBadge
import com.simats.nritahub.ui.components.NrityaStatusTone
import com.simats.nritahub.ui.components.NrityaTalaRhythmLine
import com.simats.nritahub.ui.components.NrityaTintedCard
import com.simats.nritahub.ui.components.NrityaTopBar
import com.simats.nritahub.ui.review.SubmissionVideoPlayer
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.NrityaShapeTokens
import com.simats.nritahub.ui.theme.NrityaTheme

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
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing
    val layoutDirection = LocalLayoutDirection.current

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
            // Heritage Top Bar with Back & Refresh Controls
            NrityaTopBar(
                onBackClick = onBackClick,
                trailingContent = {
                    NrityaRefreshIconButton(
                        onClick = onRetryClick,
                        contentDescriptionText = "Refresh assignment details"
                    )
                }
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            // Loading state banner
            if (uiState.isLoading) {
                NrityaLoadingIndicator(
                    message = "Loading your practice assignment...",
                    inline = true
                )
                Spacer(modifier = Modifier.height(spacing.md))
            }

            // Error banner
            if (uiState.errorMessage != null) {
                NrityaFeedbackBanner(
                    message = uiState.errorMessage,
                    tone = NrityaStatusTone.Error,
                    actionLabel = "Retry",
                    onActionClick = onRetryClick
                )
                Spacer(modifier = Modifier.height(spacing.md))
            }

            // Success banner
            if (uiState.successMessage != null) {
                NrityaFeedbackBanner(
                    message = uiState.successMessage,
                    tone = NrityaStatusTone.Success
                )
                Spacer(modifier = Modifier.height(spacing.md))
            }

            // Homework Selector
            if (uiState.homeworkList.isNotEmpty()) {
                Text(
                    text = "SELECT ASSIGNMENT",
                    style = MaterialTheme.typography.labelSmall,
                    color = extended.onGoldContainer
                )
                Spacer(modifier = Modifier.height(spacing.xs))
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = spacing.md),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    uiState.homeworkList.forEach { hw ->
                        val isSelected = hw.id == uiState.selectedHomeworkId
                        Surface(
                            shape = NrityaShapeTokens.Pill,
                            color = if (isSelected) scheme.primary else scheme.surface,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) scheme.primary else extended.cardBorder
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 38.dp)
                                .clip(NrityaShapeTokens.Pill)
                                .clickable { onSelectHomework(hw.id) }
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = hw.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) scheme.onPrimary else scheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Heritage Assignment Header Card with Mudra Accent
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
                            text = "DAILY SADHANA SUBMISSION",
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
                    NrityaMudraBadge(
                        kind = NrityaMudraKind.ANJALI,
                        size = 50.dp
                    )
                }

                Spacer(modifier = Modifier.height(spacing.md))
                NrityaTalaRhythmLine()
                Spacer(modifier = Modifier.height(spacing.sm))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    NrityaStatusBadge(
                        text = uiState.badgeText,
                        tone = NrityaStatusTone.Plum,
                        bordered = true
                    )

                    if (uiState.submissionStatus != null) {
                        val isReviewed = uiState.submissionStatus.equals("Reviewed", ignoreCase = true)
                        NrityaStatusBadge(
                            text = if (isReviewed) "Reviewed" else "Submitted · Pending Review",
                            tone = if (isReviewed) NrityaStatusTone.Success else NrityaStatusTone.Warning,
                            bordered = true
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spacing.sm))

                Text(
                    text = uiState.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(spacing.md))

            // Reference Video Demonstration Section (Stage 2C)
            val reference = uiState.selectedHomework?.reference
            val refVideoUrl = uiState.selectedHomework?.referenceVideoFullUrl
                ?: uiState.selectedHomework?.referenceMediaFullUrl
                ?: reference?.videoFullUrl

            if (reference != null || !refVideoUrl.isNullOrBlank()) {
                NrityaCard {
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
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(scheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(18.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    drawRoundRect(
                                        color = scheme.primary,
                                        topLeft = Offset(w * 0.08f, h * 0.16f),
                                        size = Size(w * 0.84f, h * 0.68f),
                                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                                        style = Stroke(width = 1.6.dp.toPx())
                                    )
                                    drawPath(
                                        path = Path().apply {
                                            moveTo(w * 0.42f, h * 0.34f)
                                            lineTo(w * 0.68f, h * 0.50f)
                                            lineTo(w * 0.42f, h * 0.66f)
                                            close()
                                        },
                                        color = scheme.primary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(spacing.sm))
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Text(
                                    text = "REFERENCE DEMONSTRATION",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.primary
                                )
                                Text(
                                    text = reference?.title
                                        ?: uiState.selectedHomework?.topic
                                        ?: "Instructor Demonstration Video",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onSurface
                                )
                            }
                        }

                        if (uiState.selectedHomework?.isAiEvaluable == true) {
                            Spacer(modifier = Modifier.width(spacing.xs))
                            NrityaStatusBadge(
                                text = "AI Evaluable",
                                tone = NrityaStatusTone.Success,
                                bordered = true
                            )
                        }
                    }

                    // Category & Difficulty badges
                    if (reference != null) {
                        Spacer(modifier = Modifier.height(spacing.xs))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                            verticalArrangement = Arrangement.spacedBy(spacing.xxs)
                        ) {
                            NrityaStatusBadge(
                                text = reference.category,
                                tone = NrityaStatusTone.Plum
                            )
                            NrityaStatusBadge(
                                text = reference.difficultyLevel ?: "All Levels",
                                tone = NrityaStatusTone.Gold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.sm))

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
                        Spacer(modifier = Modifier.height(spacing.sm))
                        NrityaTintedCard(
                            useWarmAlternate = false,
                            shape = NrityaShapeTokens.CardNested,
                            contentPadding = PaddingValues(spacing.sm)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(scheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Vector musical rhythm glyph
                                    Canvas(modifier = Modifier.size(14.dp)) {
                                        val w = size.width
                                        val h = size.height
                                        drawCircle(
                                            color = scheme.onPrimary,
                                            radius = w * 0.19f,
                                            center = Offset(w * 0.36f, h * 0.72f)
                                        )
                                        drawLine(
                                            color = scheme.onPrimary,
                                            start = Offset(w * 0.52f, h * 0.72f),
                                            end = Offset(w * 0.52f, h * 0.16f),
                                            strokeWidth = 1.8.dp.toPx(),
                                            cap = StrokeCap.Round
                                        )
                                        drawPath(
                                            path = Path().apply {
                                                moveTo(w * 0.52f, h * 0.16f)
                                                quadraticTo(w * 0.85f, h * 0.28f, w * 0.74f, h * 0.48f)
                                            },
                                            color = scheme.onPrimary,
                                            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(spacing.sm))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "SOLLUKATTU / RHYTHM GUIDE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = scheme.primary
                                    )
                                    Text(
                                        text = sollukattu,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = scheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // Description
                    val desc = reference?.description ?: uiState.selectedHomework?.description
                    if (!desc.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(spacing.xs))
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spacing.md))
            }

            // Upload Box Card
            NrityaTintedCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(scheme.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(22.dp)) {
                            val w = size.width
                            val h = size.height
                            drawPath(
                                path = Path().apply {
                                    moveTo(w * 0.5f, h * 0.65f)
                                    lineTo(w * 0.5f, h * 0.15f)
                                    moveTo(w * 0.28f, h * 0.36f)
                                    lineTo(w * 0.5f, h * 0.15f)
                                    lineTo(w * 0.72f, h * 0.36f)
                                },
                                color = scheme.primary,
                                style = Stroke(
                                    width = 1.8.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                            drawPath(
                                path = Path().apply {
                                    moveTo(w * 0.16f, h * 0.68f)
                                    cubicTo(0f, h * 0.68f, 0f, h * 0.94f, w * 0.5f, h * 0.94f)
                                    cubicTo(w, h * 0.94f, w, h * 0.68f, w * 0.84f, h * 0.68f)
                                },
                                color = scheme.primary,
                                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(spacing.sm))
                    Text(
                        text = "Add a practice recording",
                        style = MaterialTheme.typography.headlineSmall,
                        color = scheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(spacing.xs))

                Text(
                    text = "Choose a video or document from your device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(spacing.xxs))

                Text(
                    text = "MP4, MOV or PDF · up to 100 MB",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = extended.onGoldContainer
                )

                Spacer(modifier = Modifier.height(spacing.md))

                NrityaSecondaryButton(
                    text = if (uiState.isFileAttached) "Choose another file" else "Select file from device",
                    onClick = onChooseFileClick,
                    contentColor = scheme.onSurface,
                    borderColor = extended.cardBorder
                )
            }

            Spacer(modifier = Modifier.height(spacing.md))

            // Uploaded File Card (if attached)
            if (uiState.isFileAttached) {
                NrityaCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.attachedFileName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = uiState.attachedFileDetails,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.width(spacing.xs))

                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(extended.successContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(13.dp)) {
                                val w = size.width
                                val h = size.height
                                drawPath(
                                    path = Path().apply {
                                        moveTo(w * 0.1f, h * 0.5f)
                                        lineTo(w * 0.4f, h * 0.82f)
                                        lineTo(w * 0.92f, h * 0.2f)
                                    },
                                    color = extended.success,
                                    style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.xs))

                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(NrityaShapeTokens.Badge)
                            .clickable { onRemoveFileClick() }
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = "Remove file",
                            style = MaterialTheme.typography.labelLarge,
                            color = extended.error
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spacing.md))
            }

            val isSubmissionReviewed = uiState.hasReview ||
                uiState.submissionStatus.equals("Reviewed", ignoreCase = true) ||
                !uiState.reviewedFeedback.isNullOrBlank()

            // AI Movement Analysis Status Banner (QUEUED / PROCESSING / FAILED / READY FOR REVIEW)
            val studentAi = uiState.aiAnalysis
            val studentAiStatus = studentAi?.status?.trim()?.uppercase()
            if (studentAi != null && (!isSubmissionReviewed || studentAiStatus != "COMPLETED")) {
                val (aiBg, aiBorder, aiAccent, aiTitle, aiBody) = when (studentAiStatus) {
                    "PROCESSING" -> AiBannerTokens(
                        container = scheme.primaryContainer,
                        border = extended.cardBorder,
                        accent = scheme.primary,
                        title = "AI MOVEMENT ANALYSIS · PROCESSING",
                        body = "Evaluating your dance posture, araimandi depth, and timing. Results will be shared with your instructor once complete."
                    )
                    "QUEUED" -> AiBannerTokens(
                        container = scheme.primaryContainer,
                        border = extended.cardBorder,
                        accent = scheme.primary,
                        title = "AI MOVEMENT ANALYSIS · QUEUED",
                        body = "Your practice recording is queued for automated movement evaluation."
                    )
                    "FAILED" -> AiBannerTokens(
                        container = extended.errorContainer,
                        border = extended.errorBorder,
                        accent = extended.error,
                        title = "AI MOVEMENT ANALYSIS · UNAVAILABLE",
                        body = studentAi.errorMessage?.takeIf { it.isNotBlank() }
                            ?: "Automated movement evaluation could not complete for this recording."
                    )
                    "COMPLETED" -> AiBannerTokens(
                        container = extended.successContainer,
                        border = extended.successBorder,
                        accent = extended.success,
                        title = "AI MOVEMENT ANALYSIS · READY FOR REVIEW",
                        body = "Movement evaluation is complete and awaiting your instructor's approval before feedback is published."
                    )
                    else -> AiBannerTokens(
                        container = scheme.primaryContainer,
                        border = extended.cardBorder,
                        accent = scheme.primary,
                        title = "AI MOVEMENT ANALYSIS",
                        body = "Status: ${studentAi.status}"
                    )
                }

                NrityaCard(
                    containerColor = aiBg,
                    borderColor = aiBorder,
                    shape = NrityaShapeTokens.CardNested,
                    contentPadding = PaddingValues(spacing.md)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                    ) {
                        if (studentAiStatus == "QUEUED" || studentAiStatus == "PROCESSING") {
                            CircularProgressIndicator(
                                color = aiAccent,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            SparkleMotifIcon(color = aiAccent)
                        }
                        Text(
                            text = aiTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = aiAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(spacing.xs))
                    Text(
                        text = aiBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurface
                    )
                    if ((studentAiStatus == "FAILED" || studentAiStatus == "QUEUED") && uiState.selectedSubmissionId != null) {
                        Spacer(modifier = Modifier.height(spacing.sm))
                        NrityaSecondaryButton(
                            text = when {
                                uiState.isRetryingAi -> "Running AI Analysis..."
                                studentAiStatus == "FAILED" -> "Retry AI Analysis"
                                else -> "Run Analysis Now"
                            },
                            onClick = onRetryAiClick,
                            enabled = !uiState.isRetryingAi,
                            contentColor = aiAccent,
                            borderColor = aiAccent
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spacing.md))
            }

            // 1. Common "Review & Feedback" Section
            if (isSubmissionReviewed) {
                NrityaTintedCard(useWarmAlternate = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Review & Feedback",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface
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
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extended.onGoldContainer
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(spacing.xs))

                        NrityaStatusBadge(
                            text = "Reviewed",
                            tone = NrityaStatusTone.Success,
                            bordered = true
                        )
                    }

                    Spacer(modifier = Modifier.height(spacing.sm))
                    NrityaKolamDivider()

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
                        Spacer(modifier = Modifier.height(spacing.md))
                        Text(
                            text = "INSTRUCTOR COMMENTS",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.primary
                        )
                        Spacer(modifier = Modifier.height(spacing.xxs))
                        Text(
                            text = parsedReview.instructorComment,
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurface
                        )
                    }

                    // Instructor's Actionable Next Step
                    if (parsedReview.actionableNextStep.isNotBlank()) {
                        Spacer(modifier = Modifier.height(spacing.md))
                        Text(
                            text = "ACTIONABLE NEXT STEP",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.primary
                        )
                        Spacer(modifier = Modifier.height(spacing.xxs))
                        Text(
                            text = parsedReview.actionableNextStep,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurface
                        )
                    }

                    // Useful AI-Generated Observations Approved by Instructor
                    val showAiObservations = (uiState.isAiValidated || isSubmissionReviewed) &&
                        (parsedReview.approvedAiStrengths.isNotEmpty() || parsedReview.approvedAiImprovements.isNotEmpty())

                    if (showAiObservations) {
                        Spacer(modifier = Modifier.height(spacing.md))
                        HorizontalDivider(color = extended.cardBorder, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(spacing.sm))

                        NrityaTintedCard(
                            useWarmAlternate = false,
                            shape = NrityaShapeTokens.CardNested,
                            contentPadding = PaddingValues(spacing.md)
                        ) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalArrangement = Arrangement.spacedBy(spacing.xs),
                                itemVerticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    SparkleMotifIcon(color = scheme.primary)
                                    Spacer(modifier = Modifier.width(spacing.xs))
                                    Text(
                                        text = "AI MOVEMENT OBSERVATIONS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = scheme.primary
                                    )
                                }
                                NrityaStatusBadge(
                                    text = "Instructor-Approved",
                                    tone = NrityaStatusTone.Success
                                )
                            }

                            if (parsedReview.approvedAiStrengths.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(spacing.sm))
                                Text(
                                    text = "Observed Strengths",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = extended.success
                                )
                                Spacer(modifier = Modifier.height(spacing.xxs))
                                parsedReview.approvedAiStrengths.forEach { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = "✓",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = extended.success
                                        )
                                        Spacer(modifier = Modifier.width(spacing.xs))
                                        Text(
                                            text = item,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = scheme.onSurface
                                        )
                                    }
                                }
                            }

                            if (parsedReview.approvedAiImprovements.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(spacing.sm))
                                Text(
                                    text = "Form & Alignment Suggestions",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = extended.warning
                                )
                                Spacer(modifier = Modifier.height(spacing.xxs))
                                parsedReview.approvedAiImprovements.forEach { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        // Clean diamond motif indicator replacing emoji
                                        Canvas(
                                            modifier = Modifier
                                                .padding(top = 5.dp)
                                                .size(8.dp)
                                        ) {
                                            val w = size.width
                                            val h = size.height
                                            drawPath(
                                                path = Path().apply {
                                                    moveTo(w / 2f, 0f)
                                                    lineTo(w, h / 2f)
                                                    lineTo(w / 2f, h)
                                                    lineTo(0f, h / 2f)
                                                    close()
                                                },
                                                color = extended.warning
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(spacing.xs))
                                        Text(
                                            text = item,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = scheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Instructor's Evaluation Checklist
                    if (uiState.reviewedChecklist.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(spacing.md))
                        HorizontalDivider(color = extended.cardBorder, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(spacing.sm))
                        Text(
                            text = "EVALUATION CHECKLIST",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.primary
                        )
                        Spacer(modifier = Modifier.height(spacing.xs))
                        uiState.reviewedChecklist.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (item.isChecked) "✓" else "○",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.isChecked) extended.success else scheme.outline
                                )
                                Spacer(modifier = Modifier.width(spacing.xs))
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurface,
                                    fontWeight = if (item.isChecked) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(spacing.md))
            }

            // 2. Student's Own Note (Kept strictly separate from Review & Feedback)
            if (isSubmissionReviewed && uiState.instructorNote.isNotBlank()) {
                NrityaCard(
                    containerColor = extended.warmSurface,
                    borderColor = extended.cardBorder,
                    shape = NrityaShapeTokens.CardNested,
                    contentPadding = PaddingValues(spacing.md)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "YOUR SUBMISSION NOTE",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.primary
                        )
                        Text(
                            text = "Sent with practice video",
                            style = MaterialTheme.typography.labelMedium,
                            color = extended.onGoldContainer
                        )
                    }

                    Spacer(modifier = Modifier.height(spacing.xs))

                    Text(
                        text = "\"${uiState.instructorNote}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic,
                        color = scheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(spacing.md))
            }

            // "A note for your instructor" Field (Editable input when submitting / resubmitting)
            Text(
                text = if (isSubmissionReviewed) {
                    "A note for your instructor (for resubmission)"
                } else {
                    "A note for your instructor"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface
            )

            Spacer(modifier = Modifier.height(spacing.xs))

            OutlinedTextField(
                value = uiState.instructorNote,
                onValueChange = onInstructorNoteChange,
                minLines = 3,
                placeholder = {
                    Text(
                        text = "e.g. My count feels steadier now. I'd love help with posture in the third speed set.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                },
                shape = NrityaShapeTokens.CardNested,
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

            Spacer(modifier = Modifier.height(spacing.md))

            // Consent Checkbox Row (48.dp touch target)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(NrityaShapeTokens.Badge)
                    .clickable { onToggleConsentClick() }
                    .padding(vertical = spacing.xs)
            ) {
                Canvas(modifier = Modifier.size(22.dp)) {
                    val r = size.width / 2
                    if (uiState.isConsentChecked) {
                        drawCircle(color = extended.success, radius = r)
                        drawPath(
                            path = Path().apply {
                                moveTo(r * 0.5f, r)
                                lineTo(r * 0.85f, r * 1.35f)
                                lineTo(r * 1.5f, r * 0.65f)
                            },
                            color = extended.onSuccess,
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    } else {
                        drawCircle(
                            color = extended.cardBorder,
                            radius = r,
                            style = Stroke(width = 1.6.dp.toPx())
                        )
                    }
                }

                Spacer(modifier = Modifier.width(spacing.sm))

                Text(
                    text = "I consent to sharing this recording with my instructor for learning feedback.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(spacing.sm))

            // Privacy Notice Box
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
                        Canvas(modifier = Modifier.size(16.dp)) {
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
                                color = scheme.primary,
                                style = Stroke(width = 1.6.dp.toPx())
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(spacing.sm))

                    Text(
                        text = uiState.privacyNotice,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            // Real-time Upload Progress Indicator
            if (uiState.isSubmitting) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = spacing.sm)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.uploadProgressText ?: "Uploading recording...",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.primary
                        )
                        if (uiState.uploadProgress > 0f) {
                            Text(
                                text = "${(uiState.uploadProgress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = scheme.primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(spacing.xs))
                    LinearProgressIndicator(
                        progress = { uiState.uploadProgress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = scheme.primary,
                        trackColor = scheme.primaryContainer
                    )
                }
            }

            // Primary Action Button
            NrityaPrimaryButton(
                text = when {
                    uiState.isSubmitting -> uiState.uploadProgressText ?: "Uploading Practice..."
                    uiState.submissionStatus != null -> "Resubmit Practice"
                    else -> uiState.submitButtonText
                },
                onClick = onSubmitClick,
                enabled = !uiState.isSubmitting,
                isLoading = uiState.isSubmitting,
                containerColor = scheme.onBackground,
                contentColor = scheme.background,
                leadingContent = if (!uiState.isSubmitting) {
                    {
                        Canvas(modifier = Modifier.size(15.dp)) {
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
                                color = scheme.background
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

private data class AiBannerTokens(
    val container: Color,
    val border: Color,
    val accent: Color,
    val title: String,
    val body: String
)

@Composable
private fun SparkleMotifIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(16.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        drawPath(
            path = Path().apply {
                moveTo(cx, 0f)
                quadraticTo(cx * 1.15f, cy * 0.85f, w, cy)
                quadraticTo(cx * 1.15f, cy * 1.15f, cx, h)
                quadraticTo(cx * 0.85f, cy * 1.15f, 0f, cy)
                quadraticTo(cx * 0.85f, cy * 0.85f, cx, 0f)
                close()
            },
            color = color
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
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
