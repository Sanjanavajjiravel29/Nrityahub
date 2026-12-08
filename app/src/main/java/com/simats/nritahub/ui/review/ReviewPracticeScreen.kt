package com.simats.nritahub.ui.review

import android.content.Intent
import android.content.res.Configuration
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.simats.nritahub.R
import com.simats.nritahub.ui.components.AiMovementAnalysisCard
import com.simats.nritahub.ui.components.AiSnapshotDialog
import com.simats.nritahub.ui.components.NrityaCard
import com.simats.nritahub.ui.components.NrityaFeedbackBanner
import com.simats.nritahub.ui.components.NrityaLoadingIndicator
import com.simats.nritahub.ui.components.NrityaMudraBadge
import com.simats.nritahub.ui.components.NrityaMudraKind
import com.simats.nritahub.ui.components.NrityaPrimaryButton
import com.simats.nritahub.ui.components.NrityaRefreshIconButton
import com.simats.nritahub.ui.components.NrityaSecondaryButton
import com.simats.nritahub.ui.components.NrityaSectionHeader
import com.simats.nritahub.ui.components.NrityaStatusBadge
import com.simats.nritahub.ui.components.NrityaStatusTone
import com.simats.nritahub.ui.components.NrityaTalaRhythmLine
import com.simats.nritahub.ui.components.NrityaTintedCard
import com.simats.nritahub.ui.components.NrityaTopBar
import com.simats.nritahub.ui.instructor.InstructorBottomNavigationBar
import com.simats.nritahub.ui.instructor.InstructorTab
import com.simats.nritahub.ui.theme.NrityaShapeTokens
import com.simats.nritahub.ui.theme.NrityaSpacing
import com.simats.nritahub.ui.theme.NrityaTheme
import com.simats.nritahub.ui.theme.NritahubTheme
import java.util.Locale

@Composable
fun ReviewPracticeScreen(
    initialSubmissionId: Int? = null,
    viewModel: ReviewPracticeViewModel = remember(initialSubmissionId) {
        ReviewPracticeViewModel(initialSubmissionId = initialSubmissionId)
    },
    showInstructorBottomBar: Boolean = false,
    onNavigateToToday: () -> Unit = {},
    onNavigateToBatches: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onBackToPrevious: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.navigationEvent) {
        when (uiState.navigationEvent) {
            ReviewPracticeNavigationEvent.NavigateBack -> {
                onBackToPrevious()
                viewModel.onNavigationHandled()
            }
            ReviewPracticeNavigationEvent.PublishFeedbackSuccess -> {
                viewModel.onNavigationHandled()
            }
            ReviewPracticeNavigationEvent.SaveDraftSuccess -> {
                viewModel.onNavigationHandled()
            }
            ReviewPracticeNavigationEvent.CreateHomeworkSuccess -> {
                viewModel.onNavigationHandled()
            }
            ReviewPracticeNavigationEvent.None -> {}
        }
    }

    ReviewPracticeContent(
        uiState = uiState,
        showInstructorBottomBar = showInstructorBottomBar,
        onTabSelect = { tab ->
            when (tab) {
                InstructorTab.TODAY -> onNavigateToToday()
                InstructorTab.BATCHES -> onNavigateToBatches()
                InstructorTab.PROFILE -> onNavigateToProfile()
                InstructorTab.REVIEWS -> {}
            }
        },
        onFeedbackChange = viewModel::onFeedbackChanged,
        onNextStepChange = viewModel::onNextStepChanged,
        onChecklistItemToggle = viewModel::onChecklistItemToggled,
        onPublishFeedbackClick = viewModel::onPublishFeedbackClicked,
        onSaveDraftClick = viewModel::onSaveDraftClicked,
        onBackClick = viewModel::onBackClicked,
        onSelectSubmission = viewModel::selectSubmission,
        onFilterSelect = viewModel::setFilter,
        onOpenCreateHomework = viewModel::openCreateHomeworkDialog,
        onDismissCreateHomework = viewModel::dismissCreateHomeworkDialog,
        onCreateHomeworkClick = viewModel::createHomework,
        onNewBatchSelect = viewModel::onNewBatchSelected,
        onNewTitleChange = viewModel::onNewTitleChanged,
        onNewTopicChange = viewModel::onNewTopicChanged,
        onNewDescriptionChange = viewModel::onNewDescriptionChanged,
        onNewDueDateChange = viewModel::onNewDueDateChanged,
        onApplyAiSuggestions = viewModel::applyAiSuggestionsToChecklist,
        onRetryAi = viewModel::retryAiAnalysis,
        onToggleAiSnapshotModal = viewModel::onToggleAiSnapshotModal,
        onRetryClick = { viewModel.loadSubmissions() }
    )

    if (uiState.showAiSnapshotModal) {
        AiSnapshotDialog(
            snapshotUrl = uiState.aiAnalysis?.comparisonSnapshotFullUrl ?: uiState.aiAnalysis?.comparisonSnapshotUrl,
            onDismiss = { viewModel.onToggleAiSnapshotModal(false) }
        )
    }

    if (uiState.showCreateHomeworkDialog) {
        CreateHomeworkDialog(
            uiState = uiState,
            onDismiss = viewModel::dismissCreateHomeworkDialog,
            onConfirm = viewModel::createHomework,
            onBatchSelected = viewModel::onNewBatchSelected,
            onTitleChanged = viewModel::onNewTitleChanged,
            onTopicChanged = viewModel::onNewTopicChanged,
            onDescriptionChanged = viewModel::onNewDescriptionChanged,
            onDueDateChanged = viewModel::onNewDueDateChanged,
            onReferenceSelected = viewModel::onReferenceVideoSelected,
            onAiEvaluableToggled = viewModel::onAiEvaluableToggled
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReviewPracticeContent(
    uiState: ReviewPracticeUiState,
    showInstructorBottomBar: Boolean = false,
    onTabSelect: (InstructorTab) -> Unit = {},
    onFeedbackChange: (String) -> Unit,
    onNextStepChange: (String) -> Unit,
    onChecklistItemToggle: (String) -> Unit = {},
    onPublishFeedbackClick: () -> Unit,
    onSaveDraftClick: () -> Unit,
    onBackClick: () -> Unit,
    onSelectSubmission: (Int) -> Unit = {},
    onFilterSelect: (String) -> Unit = {},
    onOpenCreateHomework: () -> Unit = {},
    onDismissCreateHomework: () -> Unit = {},
    onCreateHomeworkClick: () -> Unit = {},
    onNewBatchSelect: (Int) -> Unit = {},
    onNewTitleChange: (String) -> Unit = {},
    onNewTopicChange: (String) -> Unit = {},
    onNewDescriptionChange: (String) -> Unit = {},
    onNewDueDateChange: (String) -> Unit = {},
    onApplyAiSuggestions: () -> Unit = {},
    onRetryAi: () -> Unit = {},
    onToggleAiSnapshotModal: (Boolean) -> Unit = {},
    onRetryClick: () -> Unit = {}
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing
    val layoutDirection = LocalLayoutDirection.current
    val fieldColors = reviewFieldColors()

    Scaffold(
        containerColor = scheme.background,
        bottomBar = {
            if (showInstructorBottomBar) {
                InstructorBottomNavigationBar(
                    selectedTab = InstructorTab.REVIEWS,
                    onTabSelect = onTabSelect
                )
            }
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
            // Heritage Top Bar with Single Assign Practice Action & Refresh
            NrityaTopBar(
                onBackClick = onBackClick,
                trailingContent = {
                    NrityaPrimaryButton(
                        text = "+ Assign Practice",
                        onClick = onOpenCreateHomework,
                        fillMaxWidth = false,
                        minHeight = NrityaSpacing.compactButtonHeight,
                        shape = NrityaShapeTokens.Pill
                    )
                    Spacer(modifier = Modifier.width(spacing.xxs))
                    NrityaRefreshIconButton(
                        onClick = onRetryClick,
                        contentDescriptionText = "Refresh submissions"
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
                            text = "GURU EVALUATION & FEEDBACK",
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
                        kind = NrityaMudraKind.TRIPATAKA,
                        size = 48.dp
                    )
                }

                Spacer(modifier = Modifier.height(spacing.md))
                NrityaTalaRhythmLine()
            }

            Spacer(modifier = Modifier.height(spacing.md))

            // Loading state banner
            if (uiState.isLoading) {
                NrityaLoadingIndicator(
                    message = "Loading practice submissions...",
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

            // Filter Tabs (All / Pending / Reviewed)
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                listOf("All", "Pending", "Reviewed").forEach { filter ->
                    val isSelected = uiState.selectedFilter.equals(filter, ignoreCase = true)
                    Surface(
                        shape = NrityaShapeTokens.Pill,
                        color = if (isSelected) scheme.primary else scheme.surface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) scheme.primary else extended.cardBorder
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .clip(NrityaShapeTokens.Pill)
                            .clickable { onFilterSelect(filter) }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = filter,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) scheme.onPrimary else scheme.onSurface
                            )
                        }
                    }
                }
            }

            // Empty Submissions State Card with prominent "+ Create & Assign Homework" action
            if (uiState.submissionsList.isEmpty() && !uiState.isLoading) {
                NrityaTintedCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No Student Submissions Yet",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onPrimaryContainer,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(spacing.xs))
                        Text(
                            text = "Assign practice exercises or homework to your batches so students can submit their recordings for review.",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(spacing.md))
                        NrityaPrimaryButton(
                            text = "+ Create & Assign Homework",
                            onClick = onOpenCreateHomework,
                            fillMaxWidth = false,
                            minHeight = NrityaSpacing.compactButtonHeight,
                            shape = NrityaShapeTokens.Pill
                        )
                    }
                }
                Spacer(modifier = Modifier.height(spacing.md))
            }

            // Submissions Selector Chips (Horizontal Scroll)
            if (uiState.submissionsList.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(bottom = spacing.md),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    uiState.submissionsList.forEach { sub ->
                        val isSelected = sub.id == uiState.selectedSubmissionId
                        val isSubReviewed = sub.status.equals("Reviewed", ignoreCase = true)
                        Surface(
                            shape = NrityaShapeTokens.CardNested,
                            color = if (isSelected) scheme.primaryContainer else scheme.surface,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) scheme.primary else extended.cardBorder
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 52.dp)
                                .clip(NrityaShapeTokens.CardNested)
                                .clickable { onSelectSubmission(sub.id) }
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(
                                    text = sub.studentName ?: "Student",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) scheme.onPrimaryContainer else scheme.onSurface
                                )
                                Text(
                                    text = "${sub.topic} · ${if (isSubReviewed) "Reviewed" else "Pending"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSubReviewed) extended.success else extended.warning
                                )
                            }
                        }
                    }
                }
            }

            // Student Info Card
            NrityaCard(contentPadding = PaddingValues(spacing.md)) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(spacing.xs),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(scheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = uiState.studentInitials,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = scheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.width(spacing.sm))

                        Text(
                            text = uiState.studentNameAndBatch,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface
                        )
                    }

                    val isReviewed = uiState.statusBadge.equals("Reviewed", ignoreCase = true)
                    NrityaStatusBadge(
                        text = uiState.statusBadge,
                        tone = if (isReviewed) NrityaStatusTone.Success else NrityaStatusTone.Warning,
                        bordered = true
                    )
                }

                Spacer(modifier = Modifier.height(spacing.xs))

                Text(
                    text = uiState.submissionDetails,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(spacing.md))

            // Video Player Card with Real Streaming Playback Controls
            SubmissionVideoPlayer(
                videoUrl = uiState.videoFullUrl ?: uiState.videoUrl,
                fileName = uiState.fileName
            )

            Spacer(modifier = Modifier.height(spacing.md))

            // AI Movement Evaluation Card (Stage 2D)
            val ai = uiState.aiAnalysis
            if (ai != null) {
                AiMovementAnalysisCard(
                    ai = ai,
                    isInstructorView = true,
                    onApplySuggestions = onApplyAiSuggestions,
                    onOpenSnapshot = { onToggleAiSnapshotModal(true) },
                    onRetryAi = onRetryAi,
                    isRetrying = uiState.isRetryingAi
                )
                Spacer(modifier = Modifier.height(spacing.md))
            }

            // Student Note Box
            NrityaCard(
                containerColor = extended.warmSurface,
                borderColor = extended.cardBorder,
                shape = NrityaShapeTokens.CardNested,
                contentPadding = PaddingValues(spacing.md)
            ) {
                Text(
                    text = uiState.studentNoteTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.primary
                )

                Spacer(modifier = Modifier.height(spacing.xs))

                Text(
                    text = uiState.studentNoteText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(spacing.xl))

            // "Instructor Evaluation Checklist" Section
            NrityaSectionHeader(
                title = uiState.checklistTitle,
                subtitle = uiState.checklistSubtitle.takeIf { it.isNotEmpty() },
                useEditorialSerif = true
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            NrityaCard(contentPadding = PaddingValues(spacing.sm)) {
                uiState.checklistItems.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .clip(NrityaShapeTokens.Badge)
                            .clickable { onChecklistItemToggle(item.id) }
                            .padding(vertical = spacing.xs, horizontal = spacing.xxs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.isChecked,
                            onCheckedChange = { onChecklistItemToggle(item.id) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = scheme.primary,
                                uncheckedColor = scheme.onSurfaceVariant,
                                checkmarkColor = scheme.onPrimary
                            )
                        )

                        Spacer(modifier = Modifier.width(spacing.xs))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    }

                    if (index < uiState.checklistItems.size - 1) {
                        HorizontalDivider(
                            color = extended.cardBorder,
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.xl))

            // "Instructor Comments" Section
            NrityaSectionHeader(
                title = uiState.commentBoxTitle,
                subtitle = uiState.commentBoxSubtitle.takeIf { it.isNotEmpty() },
                useEditorialSerif = true
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            // Detailed Feedback Comment Box
            Text(
                text = "Detailed Feedback for Student",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface
            )

            Spacer(modifier = Modifier.height(spacing.xs))

            OutlinedTextField(
                value = uiState.feedbackText,
                onValueChange = onFeedbackChange,
                minLines = 3,
                placeholder = {
                    Text(
                        text = "e.g. Your rhythm is settling beautifully! Practice relaxing your shoulders during the 3rd speed set.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                },
                shape = NrityaShapeTokens.CardNested,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(spacing.md))

            // Actionable Next Step Box
            Text(
                text = "Actionable Next Step for Student",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface
            )

            Spacer(modifier = Modifier.height(spacing.xs))

            OutlinedTextField(
                value = uiState.nextStepText,
                onValueChange = onNextStepChange,
                minLines = 2,
                placeholder = {
                    Text(
                        text = "e.g. Practice a comfortable araimandi for 2 minutes daily before recording.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                },
                shape = NrityaShapeTokens.CardNested,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(spacing.md))

            // Privacy / Visibility Notice Box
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
                                    moveTo(0f, h * 0.5f)
                                    cubicTo(w * 0.25f, h * 0.1f, w * 0.75f, h * 0.1f, w, h * 0.5f)
                                    cubicTo(w * 0.75f, h * 0.9f, w * 0.25f, h * 0.9f, 0f, h * 0.5f)
                                },
                                color = scheme.primary,
                                style = Stroke(width = 1.6.dp.toPx())
                            )
                            drawCircle(
                                color = scheme.primary,
                                radius = 2.5f,
                                center = Offset(w * 0.5f, h * 0.5f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(spacing.sm))

                    Text(
                        text = if (uiState.isPublished) {
                            "Feedback published successfully for student!"
                        } else {
                            uiState.privacyNotice
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            // Primary Button ("Publish feedback")
            NrityaPrimaryButton(
                text = when {
                    uiState.isSaving -> "Saving..."
                    uiState.isPublished -> "Published ✓"
                    else -> "Publish feedback"
                },
                onClick = onPublishFeedbackClick,
                enabled = !uiState.isSaving,
                isLoading = uiState.isSaving,
                leadingContent = if (!uiState.isSaving) {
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
                                color = scheme.onPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(spacing.xs))
                    }
                } else {
                    null
                }
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            // Secondary Button ("Save as draft")
            NrityaSecondaryButton(
                text = if (uiState.isDraftSaved) "Draft saved ✓" else "Save as draft",
                onClick = onSaveDraftClick,
                enabled = !uiState.isSaving
            )
        }
    }
}

@Composable
private fun reviewFieldColors(): TextFieldColors {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor = scheme.surface,
        unfocusedContainerColor = scheme.surface,
        focusedTextColor = scheme.onSurface,
        unfocusedTextColor = scheme.onSurface,
        focusedBorderColor = scheme.primary,
        unfocusedBorderColor = extended.cardBorder,
        cursorColor = scheme.primary
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateHomeworkDialog(
    uiState: ReviewPracticeUiState,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onBatchSelected: (Int) -> Unit,
    onTitleChanged: (String) -> Unit,
    onTopicChanged: (String) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onDueDateChanged: (String) -> Unit,
    onReferenceSelected: (Int?) -> Unit,
    onAiEvaluableToggled: (Boolean) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing
    val fieldColors = reviewFieldColors()

    var isBatchDropdownExpanded by remember { mutableStateOf(false) }
    var isRefDropdownExpanded by remember { mutableStateOf(false) }
    val selectedBatch = uiState.authorizedBatches.find { it.id == uiState.newHomeworkBatchId }
    val selectedRef = uiState.availableReferenceVideos.find { it.id == uiState.selectedReferenceId }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = scheme.surface,
        shape = NrityaShapeTokens.CardDefault,
        title = {
            Text(
                text = "Assign Practice Homework",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                if (uiState.createHomeworkError != null) {
                    Text(
                        text = uiState.createHomeworkError,
                        style = MaterialTheme.typography.bodySmall,
                        color = extended.error
                    )
                }

                // Batch Selector
                Text(
                    text = "Select Batch",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                ExposedDropdownMenuBox(
                    expanded = isBatchDropdownExpanded,
                    onExpandedChange = { isBatchDropdownExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedBatch?.batchName ?: "Select Batch",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isBatchDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = NrityaShapeTokens.Badge,
                        colors = fieldColors
                    )
                    ExposedDropdownMenu(
                        expanded = isBatchDropdownExpanded,
                        onDismissRequest = { isBatchDropdownExpanded = false }
                    ) {
                        uiState.authorizedBatches.forEach { batch ->
                            DropdownMenuItem(
                                text = { Text("${batch.batchName} (${batch.level ?: "All"})") },
                                onClick = {
                                    onBatchSelected(batch.id)
                                    isBatchDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Title Field
                Text(
                    text = "Homework Title *",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                OutlinedTextField(
                    value = uiState.newHomeworkTitle,
                    onValueChange = onTitleChanged,
                    placeholder = {
                        Text(
                            "e.g. Tatta Adavu Practice 2",
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = NrityaShapeTokens.Badge,
                    colors = fieldColors
                )

                // Topic Field
                Text(
                    text = "Dance Topic / Adavu",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                OutlinedTextField(
                    value = uiState.newHomeworkTopic,
                    onValueChange = onTopicChanged,
                    placeholder = {
                        Text(
                            "e.g. Tatta Adavu Steps 1-4",
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = NrityaShapeTokens.Badge,
                    colors = fieldColors
                )

                // Description Field
                Text(
                    text = "Description / Instructions",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                OutlinedTextField(
                    value = uiState.newHomeworkDescription,
                    onValueChange = onDescriptionChanged,
                    placeholder = {
                        Text(
                            "e.g. Record with steady aramandi in 3 speeds.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                    shape = NrityaShapeTokens.Badge,
                    colors = fieldColors
                )

                // Due Date Field
                Text(
                    text = "Due Date (YYYY-MM-DD)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                OutlinedTextField(
                    value = uiState.newHomeworkDueDate,
                    onValueChange = onDueDateChanged,
                    placeholder = {
                        Text(
                            "2026-11-15",
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = NrityaShapeTokens.Badge,
                    colors = fieldColors
                )

                HorizontalDivider(
                    color = extended.cardBorder.copy(alpha = 0.6f),
                    modifier = Modifier.padding(vertical = spacing.xxs)
                )

                // AI-Evaluable Checkbox
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(NrityaShapeTokens.Badge)
                        .clickable { onAiEvaluableToggled(!uiState.isAiEvaluable) }
                        .padding(vertical = spacing.xxs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = uiState.isAiEvaluable,
                        onCheckedChange = onAiEvaluableToggled,
                        colors = CheckboxDefaults.colors(
                            checkedColor = scheme.primary,
                            checkmarkColor = scheme.onPrimary
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Make Assignment AI-Evaluable",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface
                        )
                        Text(
                            text = "Requires an instructor demonstration video for automated posture evaluation",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }

                // Reference Demonstration Video Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (uiState.isAiEvaluable) "Reference Video * (Required)" else "Reference Video (Optional)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (uiState.isAiEvaluable && uiState.selectedReferenceId == null) {
                            extended.error
                        } else {
                            scheme.onSurface
                        }
                    )
                    if (uiState.isLoadingReferences) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = scheme.primary,
                            strokeWidth = 2.dp
                        )
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = isRefDropdownExpanded,
                    onExpandedChange = { isRefDropdownExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedRef?.title ?: if (uiState.availableReferenceVideos.isEmpty()) "No active reference videos" else "Select Reference Video",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isRefDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = NrityaShapeTokens.Badge,
                        colors = fieldColors
                    )
                    ExposedDropdownMenu(
                        expanded = isRefDropdownExpanded,
                        onDismissRequest = { isRefDropdownExpanded = false }
                    ) {
                        if (!uiState.isAiEvaluable) {
                            DropdownMenuItem(
                                text = { Text("None (No reference video)") },
                                onClick = {
                                    onReferenceSelected(null)
                                    isRefDropdownExpanded = false
                                }
                            )
                        }
                        uiState.availableReferenceVideos.forEach { ref ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = ref.title,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            text = "${ref.category} · ${ref.difficultyLevel ?: "All Levels"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = scheme.onSurfaceVariant
                                        )
                                    }
                                },
                                onClick = {
                                    onReferenceSelected(ref.id)
                                    isRefDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            NrityaPrimaryButton(
                text = if (uiState.isCreatingHomework) "Assigning..." else "Assign Homework",
                onClick = onConfirm,
                enabled = !uiState.isCreatingHomework,
                isLoading = uiState.isCreatingHomework,
                fillMaxWidth = false,
                minHeight = NrityaSpacing.compactButtonHeight,
                shape = NrityaShapeTokens.ButtonCompact
            )
        },
        dismissButton = {
            NrityaSecondaryButton(
                text = "Cancel",
                onClick = onDismiss,
                fillMaxWidth = false,
                minHeight = NrityaSpacing.compactButtonHeight,
                shape = NrityaShapeTokens.ButtonCompact
            )
        }
    )
}

@Composable
fun SubmissionVideoPlayer(
    videoUrl: String?,
    fileName: String?,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    var isStarted by remember(videoUrl) { mutableStateOf(false) }
    var isBuffering by remember(videoUrl) { mutableStateOf(false) }
    var isPlaying by remember(videoUrl) { mutableStateOf(false) }
    var playbackError by remember(videoUrl) { mutableStateOf<String?>(null) }
    var currentPositionMs by remember(videoUrl) { mutableStateOf(0) }
    var totalDurationMs by remember(videoUrl) { mutableStateOf(0) }
    var showControlsOverlay by remember(videoUrl) { mutableStateOf(true) }

    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var surfaceRef by remember { mutableStateOf<Surface?>(null) }

    // Periodically update current position while playing
    LaunchedEffect(isStarted, isPlaying) {
        while (isStarted && isPlaying) {
            val mp = mediaPlayerRef
            if (mp != null && mp.isPlaying) {
                currentPositionMs = mp.currentPosition
            }
            kotlinx.coroutines.delay(500L)
        }
    }

    DisposableEffect(videoUrl) {
        onDispose {
            try {
                mediaPlayerRef?.stop()
                mediaPlayerRef?.reset()
                mediaPlayerRef?.release()
                mediaPlayerRef = null
                surfaceRef?.release()
                surfaceRef = null
            } catch (_: Exception) {}
        }
    }

    Card(
        shape = NrityaShapeTokens.CardDefault,
        colors = CardDefaults.cardColors(containerColor = Color.Black),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(230.dp)
    ) {
        if (videoUrl.isNullOrBlank()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No practice video attached",
                    color = Color.White.copy(alpha = 0.72f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        } else if (playbackError != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Unable to stream video",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = playbackError ?: "Playback error",
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                playbackError = null
                                isStarted = true
                                isBuffering = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = scheme.primary,
                                contentColor = scheme.onPrimary
                            )
                        ) {
                            Text("Retry", style = MaterialTheme.typography.labelMedium)
                        }
                        Button(
                            onClick = {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(Uri.parse(videoUrl), "video/*")
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                    playbackError = "No external video player found."
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = scheme.surfaceVariant,
                                contentColor = scheme.onSurfaceVariant
                            )
                        ) {
                            Text("Open in External Player", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        } else if (isStarted) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { showControlsOverlay = !showControlsOverlay }
            ) {
                AndroidView(
                    factory = { ctx ->
                        TextureView(ctx).apply {
                            surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                                override fun onSurfaceTextureAvailable(st: android.graphics.SurfaceTexture, width: Int, height: Int) {
                                    try {
                                        val surface = Surface(st)
                                        surfaceRef = surface

                                        val mp = MediaPlayer().apply {
                                            setSurface(surface)
                                            val headers = mapOf("ngrok-skip-browser-warning" to "true")
                                            setDataSource(ctx, Uri.parse(videoUrl), headers)
                                            setAudioAttributes(
                                                AudioAttributes.Builder()
                                                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                                    .setUsage(AudioAttributes.USAGE_MEDIA)
                                                    .build()
                                            )
                                            setOnPreparedListener { player ->
                                                isBuffering = false
                                                totalDurationMs = player.duration
                                                player.start()
                                                isPlaying = true
                                            }
                                            setOnCompletionListener { player ->
                                                isPlaying = false
                                                player.seekTo(0)
                                                currentPositionMs = 0
                                                showControlsOverlay = true
                                            }
                                            setOnErrorListener { _, what, extra ->
                                                isBuffering = false
                                                isPlaying = false
                                                playbackError = "Streaming error (Code $what, $extra)"
                                                true
                                            }
                                            isBuffering = true
                                            prepareAsync()
                                        }
                                        mediaPlayerRef = mp
                                    } catch (e: Exception) {
                                        isBuffering = false
                                        playbackError = e.localizedMessage ?: "Failed to initialize video player."
                                    }
                                }

                                override fun onSurfaceTextureSizeChanged(st: android.graphics.SurfaceTexture, width: Int, height: Int) {}
                                override fun onSurfaceTextureDestroyed(st: android.graphics.SurfaceTexture): Boolean {
                                    mediaPlayerRef?.stop()
                                    mediaPlayerRef?.release()
                                    mediaPlayerRef = null
                                    surfaceRef?.release()
                                    surfaceRef = null
                                    return true
                                }
                                override fun onSurfaceTextureUpdated(st: android.graphics.SurfaceTexture) {}
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Buffering indicator
                if (isBuffering) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(
                                color = scheme.primaryContainer,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Buffering practice video...",
                                color = Color.White,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Overlay Controls
                if (showControlsOverlay && !isBuffering) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.4f))
                    ) {
                        // Top bar: filename + external player shortcut
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                                .align(Alignment.TopCenter),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!fileName.isNullOrBlank()) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f, fill = false)
                                        .background(Color.Black.copy(alpha = 0.65f), shape = RoundedCornerShape(12.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = fileName,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.width(1.dp))
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Box(
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.65f), shape = RoundedCornerShape(12.dp))
                                    .clickable {
                                        try {
                                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                                setDataAndType(Uri.parse(videoUrl), "video/*")
                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(intent)
                                        } catch (_: Exception) {}
                                    }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "External Player ↗",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        // Center Play/Pause button
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(scheme.primary.copy(alpha = 0.92f))
                                .align(Alignment.Center)
                                .clickable {
                                    val mp = mediaPlayerRef ?: return@clickable
                                    if (mp.isPlaying) {
                                        mp.pause()
                                        isPlaying = false
                                    } else {
                                        mp.start()
                                        isPlaying = true
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isPlaying) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(modifier = Modifier.width(4.dp).height(18.dp).background(scheme.onPrimary, RoundedCornerShape(2.dp)))
                                    Box(modifier = Modifier.width(4.dp).height(18.dp).background(scheme.onPrimary, RoundedCornerShape(2.dp)))
                                }
                            } else {
                                Canvas(modifier = Modifier.size(20.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    drawPath(
                                        path = Path().apply {
                                            moveTo(w * 0.3f, h * 0.15f)
                                            lineTo(w * 0.85f, h * 0.5f)
                                            lineTo(w * 0.3f, h * 0.85f)
                                            close()
                                        },
                                        color = scheme.onPrimary
                                    )
                                }
                            }
                        }

                        // Bottom time & progress bar
                        val currentSec = currentPositionMs / 1000
                        val totalSec = totalDurationMs / 1000
                        val timeFormatted = String.format(
                            Locale.US,
                            "%02d:%02d / %02d:%02d",
                            currentSec / 60,
                            currentSec % 60,
                            totalSec / 60,
                            totalSec % 60
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = timeFormatted,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )

                            val progressFraction = if (totalDurationMs > 0) (currentPositionMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f) else 0f
                            LinearProgressIndicator(
                                progress = { progressFraction },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 10.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = scheme.primaryContainer,
                                trackColor = Color.White.copy(alpha = 0.3f)
                            )
                        }
                    }
                }
            }
        } else {
            // Video Thumbnail Poster with Play Overlay & File Name
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable {
                        isStarted = true
                        isBuffering = true
                        playbackError = null
                    }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.splash),
                    contentDescription = "Practice Recording Preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f))
                )

                if (!fileName.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .padding(12.dp)
                            .background(Color.Black.copy(alpha = 0.65f), shape = RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .align(Alignment.TopStart)
                    ) {
                        Text(
                            text = fileName,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(scheme.primary.copy(alpha = 0.92f))
                        .align(Alignment.Center),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(22.dp)) {
                        val w = size.width
                        val h = size.height
                        drawPath(
                            path = Path().apply {
                                moveTo(w * 0.32f, h * 0.18f)
                                lineTo(w * 0.82f, h * 0.5f)
                                lineTo(w * 0.32f, h * 0.82f)
                                close()
                            },
                            color = scheme.onPrimary
                        )
                    }
                }

                Text(
                    text = "Tap to stream practice recording",
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun ReviewPracticeScreenPreview() {
    NritahubTheme {
        ReviewPracticeContent(
            uiState = ReviewPracticeUiState(),
            onFeedbackChange = {},
            onNextStepChange = {},
            onPublishFeedbackClick = {},
            onSaveDraftClick = {},
            onBackClick = {}
        )
    }
}
