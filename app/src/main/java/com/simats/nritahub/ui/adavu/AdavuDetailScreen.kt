package com.simats.nritahub.ui.adavu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.simats.nritahub.data.remote.dto.AdavuAttemptDto
import com.simats.nritahub.data.remote.dto.AdavuCriterionDto
import com.simats.nritahub.data.remote.dto.AdavuCriterionResultDto
import com.simats.nritahub.data.remote.dto.AdavuItemDto
import com.simats.nritahub.data.remote.dto.AdavuStepDto
import com.simats.nritahub.data.remote.dto.ReferenceVideoDto
import com.simats.nritahub.ui.components.NrityaCard
import com.simats.nritahub.ui.components.NrityaEmptyState
import com.simats.nritahub.ui.components.NrityaFeedbackBanner
import com.simats.nritahub.ui.components.NrityaKolamDivider
import com.simats.nritahub.ui.components.NrityaLoadingIndicator
import com.simats.nritahub.ui.components.NrityaSectionHeader
import com.simats.nritahub.ui.components.NrityaStatusBadge
import com.simats.nritahub.ui.components.NrityaStatusTone
import com.simats.nritahub.ui.components.NrityaTalaRhythmLine
import com.simats.nritahub.ui.components.NrityaTempleCrestBadge
import com.simats.nritahub.ui.components.NrityaTintedCard
import com.simats.nritahub.ui.review.SubmissionVideoPlayer
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.NrityaTheme
import java.util.Locale

@Composable
fun AdavuDetailScreen(
    adavuId: Int,
    viewModel: AdavuDetailViewModel = remember { AdavuDetailViewModel() },
    onBackToPrevious: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(adavuId) {
        viewModel.loadAdavuDetail(adavuId)
    }

    LaunchedEffect(uiState.navigationEvent) {
        when (uiState.navigationEvent) {
            AdavuDetailNavigationEvent.NavigateBack -> {
                onBackToPrevious()
                viewModel.onNavigationHandled()
            }
            AdavuDetailNavigationEvent.None -> {}
        }
    }

    AdavuDetailContent(
        uiState = uiState,
        onBackClick = viewModel::onBackClicked,
        onRetryClick = { viewModel.loadAdavuDetail(adavuId) }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdavuDetailContent(
    uiState: AdavuDetailUiState,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing
    val layoutDirection = LocalLayoutDirection.current
    val isLightTheme = scheme.background.luminance() > 0.5f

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
                .navigationBarsPadding()
                .padding(
                    start = spacing.screenHorizontal,
                    end = spacing.screenHorizontal,
                    top = spacing.screenVertical,
                    bottom = innerPadding.calculateBottomPadding() + spacing.xxxl
                )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NrityaTempleCrestBadge(label = "NRITYAHUB")
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.small)
                        .clickable { onBackClick() }
                        .padding(horizontal = spacing.sm, vertical = spacing.xs)
                ) {
                    Text(
                        text = "\u2190 Back",
                        style = MaterialTheme.typography.labelLarge,
                        color = scheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.md))

            when {
                uiState.isLoading -> {
                    NrityaCard {
                        NrityaLoadingIndicator(
                            message = "Loading Adavu lesson...",
                            inline = true
                        )
                    }
                }
                uiState.errorMessage != null -> {
                    NrityaFeedbackBanner(
                        message = uiState.errorMessage,
                        tone = NrityaStatusTone.Error,
                        actionLabel = "Retry",
                        onActionClick = onRetryClick
                    )
                }
                uiState.adavu != null -> {
                    val adavu = uiState.adavu

                    // Header Card with Stars & Status
                    NrityaTintedCard(
                        useWarmAlternate = true,
                        contentPadding = PaddingValues(spacing.lg)
                    ) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalArrangement = Arrangement.spacedBy(spacing.xs),
                            itemVerticalAlignment = Alignment.CenterVertically
                        ) {
                            NrityaStatusBadge(
                                text = "ADAVU ${adavu.sequenceOrder}",
                                tone = NrityaStatusTone.Gold,
                                bordered = true
                            )
                            NrityaStatusBadge(
                                text = if (adavu.isMastered) "Mastered" else "Unlocked",
                                tone = if (adavu.isMastered) NrityaStatusTone.Success else NrityaStatusTone.Plum,
                                bordered = true
                            )
                        }

                        Spacer(modifier = Modifier.height(spacing.sm))

                        Text(
                            text = adavu.name,
                            style = MaterialTheme.typography.displaySmall,
                            color = scheme.onSurface
                        )

                        if (!adavu.description.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(spacing.xs))
                            Text(
                                text = adavu.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(spacing.md))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AdavuStarRatingRow(stars = adavu.bestStars, maxStars = 5, starSize = 20.dp)
                            Text(
                                text = "Best: ${adavu.bestStars}/5 \u00B7 Need ${adavu.minStarsToUnlock}+ to unlock next",
                                style = MaterialTheme.typography.labelMedium,
                                color = scheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.lg))

                    // Section 1: Approved Reference Demonstration Video
                    NrityaSectionHeader(
                        eyebrow = "Approved Demonstration",
                        title = "Reference video",
                        useEditorialSerif = true
                    )
                    Spacer(modifier = Modifier.height(spacing.md))

                    val ref = adavu.reference
                    NrityaCard(
                        borderColor = extended.goldAccent.copy(alpha = if (isLightTheme) 0.45f else 0.30f)
                    ) {
                        if (ref != null && !ref.videoFullUrl.isNullOrBlank()) {
                            SubmissionVideoPlayer(
                                videoUrl = ref.videoFullUrl,
                                fileName = ref.videoFilename ?: ref.title
                            )
                            Spacer(modifier = Modifier.height(spacing.md))
                            Text(
                                text = ref.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = scheme.onSurface
                            )
                            if (!ref.sollukattu.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(spacing.xs))
                                Text(
                                    text = "Sollukattu: ${ref.sollukattu}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = scheme.primary
                                )
                            }
                            if (!ref.description.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(spacing.xs))
                                Text(
                                    text = ref.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Text(
                                text = "Approved reference demonstration video is not linked yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.lg))
                    NrityaTalaRhythmLine()
                    Spacer(modifier = Modifier.height(spacing.lg))

                    // Section 2: Learning Steps & Instructions
                    NrityaSectionHeader(
                        eyebrow = "Step Breakdown",
                        title = "Learning steps & sollukattu",
                        useEditorialSerif = true
                    )
                    Spacer(modifier = Modifier.height(spacing.md))

                    if (uiState.steps.isEmpty()) {
                        NrityaEmptyState(
                            eyebrow = "STEP INSTRUCTIONS",
                            title = "Detailed step breakdown pending",
                            description = "Your instructor has not authored individual step timestamps yet. Follow the full approved reference video above."
                        )
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(spacing.itemGap)
                        ) {
                            uiState.steps.forEach { step ->
                                AdavuStepCard(step = step, isLightTheme = isLightTheme)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.lg))

                    // Section 3: Teacher-Approved Criteria & Practice Guidance
                    NrityaSectionHeader(
                        eyebrow = "Teacher-Approved Standards",
                        title = "Practice guidance & criteria",
                        useEditorialSerif = true
                    )
                    Spacer(modifier = Modifier.height(spacing.md))

                    if (uiState.criteria.isEmpty()) {
                        NrityaCard {
                            Text(
                                text = "Teacher-approved evaluation criteria are required before practice assessment begins.",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(spacing.itemGap)
                        ) {
                            uiState.criteria.forEach { criterion ->
                                CriterionGuidanceCard(criterion = criterion, isLightTheme = isLightTheme)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.md))
                    NrityaTintedCard {
                        Text(
                            text = "LIVE CAMERA PRACTICE · PHASE 3",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.primary
                        )
                        Spacer(modifier = Modifier.height(spacing.xs))
                        Text(
                            text = "In-app CameraX pose guidance and automated star evaluation for this Adavu will connect to these teacher-approved criteria in Phase 3.",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }

                    // Section 4: Recent Practice Attempts & Feedback History
                    if (uiState.recentAttempts.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(spacing.lg))
                        NrityaSectionHeader(
                            eyebrow = "Feedback History",
                            title = "Recent practice attempts",
                            useEditorialSerif = true
                        )
                        Spacer(modifier = Modifier.height(spacing.md))

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(spacing.itemGap)
                        ) {
                            uiState.recentAttempts.forEach { attempt ->
                                AttemptFeedbackCard(attempt = attempt)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))
            NrityaKolamDivider()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdavuStepCard(
    step: AdavuStepDto,
    isLightTheme: Boolean
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing

    NrityaCard(
        borderColor = extended.goldAccent.copy(alpha = if (isLightTheme) 0.40f else 0.25f)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Step ${step.stepNumber}: ${step.title}",
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onSurface
            )

            if (step.refStartSec != null && step.refEndSec != null) {
                NrityaStatusBadge(
                    text = "${formatSecondsLabel(step.refStartSec)} \u2013 ${formatSecondsLabel(step.refEndSec)}",
                    tone = NrityaStatusTone.Gold,
                    bordered = true
                )
            }
        }

        Spacer(modifier = Modifier.height(spacing.xs))
        Text(
            text = step.instruction,
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant
        )

        if (!step.sollukattu.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(spacing.sm))
            NrityaStatusBadge(
                text = "Sollukattu: ${step.sollukattu}",
                tone = NrityaStatusTone.Plum
            )
        }

        if (!step.practiceGuidance.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(spacing.sm))
            Text(
                text = "Tip: ${step.practiceGuidance}",
                style = MaterialTheme.typography.labelMedium,
                color = scheme.secondary
            )
        }
    }
}

@Composable
private fun CriterionGuidanceCard(
    criterion: AdavuCriterionDto,
    isLightTheme: Boolean
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing

    NrityaCard(
        borderColor = extended.goldAccent.copy(alpha = if (isLightTheme) 0.38f else 0.24f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = criterion.criterionName,
                style = MaterialTheme.typography.titleSmall,
                color = scheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            NrityaStatusBadge(
                text = "Approved",
                tone = NrityaStatusTone.Success,
                bordered = true
            )
        }

        if (!criterion.suggestedNextAction.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(spacing.xs))
            Text(
                text = criterion.suggestedNextAction,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(spacing.xs))
        Text(
            text = "Goal cue: ${criterion.positiveFeedback}",
            style = MaterialTheme.typography.labelMedium,
            color = extended.onSuccessContainer
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AttemptFeedbackCard(attempt: AdavuAttemptDto) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing

    val isUncertain = attempt.assessmentStatus.equals("UNCERTAIN", ignoreCase = true)

    NrityaCard {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Attempt #${attempt.attemptNumber}",
                style = MaterialTheme.typography.titleSmall,
                color = scheme.onSurface
            )

            if (isUncertain) {
                NrityaStatusBadge(
                    text = "Uncertain Detection · Retry",
                    tone = NrityaStatusTone.Warning,
                    bordered = true
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AdavuStarRatingRow(stars = attempt.starsAwarded ?: 0, starSize = 15.dp)
                    Spacer(modifier = Modifier.width(spacing.xs))
                    NrityaStatusBadge(
                        text = "${attempt.starsAwarded ?: 0}/5",
                        tone = if ((attempt.starsAwarded ?: 0) >= 4) NrityaStatusTone.Success else NrityaStatusTone.Plum
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spacing.sm))
        Text(
            text = attempt.overallFeedback,
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurface
        )

        if (!attempt.suggestedNextAction.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(spacing.xs))
            Text(
                text = "Next step: ${attempt.suggestedNextAction}",
                style = MaterialTheme.typography.labelMedium,
                color = scheme.primary
            )
        }

        if (attempt.criteriaResults.isNotEmpty()) {
            Spacer(modifier = Modifier.height(spacing.sm))
            HorizontalDivider(color = extended.cardBorder, thickness = spacing.borderThin)
            Spacer(modifier = Modifier.height(spacing.sm))

            Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                attempt.criteriaResults.forEach { cr ->
                    CriterionFeedbackRow(cr)
                }
            }
        }
    }
}

@Composable
private fun CriterionFeedbackRow(result: AdavuCriterionResultDto) {
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing
    val tone = when (result.feedbackType.uppercase()) {
        "POSITIVE" -> NrityaStatusTone.Success
        "CORRECTIVE" -> NrityaStatusTone.Warning
        else -> NrityaStatusTone.Neutral
    }
    val statusLabel = when (result.feedbackType.uppercase()) {
        "POSITIVE" -> "Good"
        "CORRECTIVE" -> "Improve"
        else -> "Uncertain"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        NrityaStatusBadge(text = statusLabel, tone = tone)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = result.criterionName,
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurface
            )
            Text(
                text = result.feedbackComment,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )
        }
    }
}

private fun formatSecondsLabel(sec: Double): String {
    val totalSec = sec.toInt().coerceAtLeast(0)
    val mins = totalSec / 60
    val remSec = totalSec % 60
    return String.format(Locale.US, "%d:%02d", mins, remSec)
}

@Preview(showBackground = true)
@Composable
private fun AdavuDetailPreview() {
    NritahubTheme {
        AdavuDetailContent(
            uiState = AdavuDetailUiState(
                adavu = AdavuItemDto(
                    id = 1,
                    sequenceOrder = 1,
                    name = "Tatta Adavu",
                    description = "Practice with proper Aramandi, Anga sudham and Smile",
                    isActive = true,
                    isUnlocked = true,
                    bestStars = 4,
                    reference = ReferenceVideoDto(
                        id = 3,
                        title = "Tattadavu 1 - 8 steps",
                        category = "Tatta Adavu"
                    )
                ),
                steps = listOf(
                    AdavuStepDto(
                        id = 1,
                        adavuId = 1,
                        stepNumber = 1,
                        title = "First Stamp",
                        instruction = "Hold Araimandi and stamp right foot on beat.",
                        sollukattu = "Tai Ya Tai"
                    )
                ),
                criteria = listOf(
                    AdavuCriterionDto(
                        id = 1,
                        adavuId = 1,
                        criterionKey = "aramandi",
                        criterionName = "Araimandi Stance",
                        positiveFeedback = "Good araimandi. Maintain this posture.",
                        correctiveFeedback = "Bend your knees a little more.",
                        suggestedNextAction = "Check knee bend depth before foot stamps."
                    )
                )
            ),
            onBackClick = {},
            onRetryClick = {}
        )
    }
}
