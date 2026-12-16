package com.simats.nritahub.ui.adavu

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.simats.nritahub.data.remote.dto.AdavuCurriculumSummaryDto
import com.simats.nritahub.data.remote.dto.AdavuItemDto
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
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.NrityaTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AdavuPathScreen(
    viewModel: AdavuPathViewModel = remember { AdavuPathViewModel() },
    onBackToPrevious: () -> Unit,
    onNavigateToAdavuDetail: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadAdavuProgression()
    }

    LaunchedEffect(uiState.navigationEvent) {
        when (val event = uiState.navigationEvent) {
            AdavuPathNavigationEvent.NavigateBack -> {
                onBackToPrevious()
                viewModel.onNavigationHandled()
            }
            is AdavuPathNavigationEvent.OpenAdavuDetail -> {
                onNavigateToAdavuDetail(event.adavuId)
                viewModel.onNavigationHandled()
            }
            AdavuPathNavigationEvent.None -> {}
        }
    }

    AdavuPathContent(
        uiState = uiState,
        onBackClick = viewModel::onBackClicked,
        onRetryClick = viewModel::loadAdavuProgression,
        onAdavuClick = viewModel::onAdavuClicked
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdavuPathContent(
    uiState: AdavuPathUiState,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    onAdavuClick: (AdavuItemDto) -> Unit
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

            NrityaTintedCard(
                useWarmAlternate = true,
                contentPadding = PaddingValues(spacing.lg)
            ) {
                Text(
                    text = "GUIDED ADAVU PATH",
                    style = MaterialTheme.typography.labelSmall,
                    color = extended.onGoldContainer
                )
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = uiState.title,
                    style = MaterialTheme.typography.displaySmall,
                    color = scheme.onSurface
                )
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = uiState.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )

                val summary = uiState.summary
                if (summary != null && summary.totalActive > 0) {
                    Spacer(modifier = Modifier.height(spacing.md))
                    val progressRatio = if (summary.maxPossibleStars > 0) {
                        (summary.totalStarsEarned.toFloat() / summary.maxPossibleStars.toFloat()).coerceIn(0f, 1f)
                    } else 0f

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${summary.masteredCount}/${summary.totalActive} Adavus mastered \u00B7 ${summary.unlockedCount} unlocked",
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.onPrimaryContainer
                        )
                        NrityaStatusBadge(
                            text = "${summary.totalStarsEarned}/${summary.maxPossibleStars} \u2605",
                            tone = NrityaStatusTone.Gold,
                            bordered = true
                        )
                    }
                    Spacer(modifier = Modifier.height(spacing.sm))
                    LinearProgressIndicator(
                        progress = { progressRatio },
                        color = extended.goldAccent,
                        trackColor = scheme.outlineVariant.copy(alpha = 0.4f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(MaterialTheme.shapes.extraSmall)
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))
            NrityaTalaRhythmLine()
            Spacer(modifier = Modifier.height(spacing.lg))

            if (!uiState.lockAlertMessage.isNullOrBlank()) {
                NrityaFeedbackBanner(
                    message = uiState.lockAlertMessage,
                    tone = NrityaStatusTone.Warning
                )
                Spacer(modifier = Modifier.height(spacing.md))
            }

            NrityaSectionHeader(
                eyebrow = "Sequential Curriculum",
                title = "Adavu progression",
                subtitle = "Earn 4 or 5 stars to unlock the next Adavu",
                useEditorialSerif = true
            )

            Spacer(modifier = Modifier.height(spacing.md))

            when {
                uiState.isLoading -> {
                    NrityaCard {
                        NrityaLoadingIndicator(
                            message = "Loading guided Adavu curriculum...",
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
                uiState.adavus.isEmpty() -> {
                    NrityaEmptyState(
                        eyebrow = "CURRICULUM SETUP",
                        title = "No Adavus activated for practice yet.",
                        description = uiState.summary?.curriculumNotice
                            ?: "Adavus appear here once your instructor links an active reference video and approves evaluation criteria."
                    )
                }
                else -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(spacing.itemGap)
                    ) {
                        uiState.adavus.forEach { item ->
                            AdavuProgressionCard(
                                item = item,
                                isLightTheme = isLightTheme,
                                onClick = { onAdavuClick(item) }
                            )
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
private fun AdavuProgressionCard(
    item: AdavuItemDto,
    isLightTheme: Boolean,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing

    val borderColor = when {
        item.isMastered -> extended.successBorder
        item.isUnlocked -> extended.goldAccent.copy(alpha = if (isLightTheme) 0.55f else 0.40f)
        else -> extended.cardBorder
    }
    val containerColor = if (item.isUnlocked) scheme.surface else extended.warmSurface.copy(alpha = 0.65f)

    val statusText = when {
        item.isMastered -> "Mastered \u00B7 Next Unlocked"
        item.isUnlocked -> "Unlocked"
        else -> "Locked"
    }
    val statusTone = when {
        item.isMastered -> NrityaStatusTone.Success
        item.isUnlocked -> NrityaStatusTone.Gold
        else -> NrityaStatusTone.Neutral
    }

    NrityaCard(
        onClick = onClick,
        containerColor = containerColor,
        borderColor = borderColor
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
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (item.isUnlocked) scheme.primaryContainer else scheme.surfaceVariant)
                        .border(spacing.borderThin, borderColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.sequenceOrder.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (item.isUnlocked) scheme.onPrimaryContainer else scheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(spacing.sm))
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (item.isUnlocked) scheme.onSurface else scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            NrityaStatusBadge(
                text = statusText,
                tone = statusTone,
                bordered = true
            )
        }

        Spacer(modifier = Modifier.height(spacing.md))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AdavuStarRatingRow(
                stars = item.bestStars,
                maxStars = 5,
                starSize = 18.dp
            )

            Text(
                text = if (item.attemptsCount > 0) {
                    "${item.bestStars}/5 best \u00B7 ${item.attemptsCount} ${if (item.attemptsCount == 1) "attempt" else "attempts"}"
                } else {
                    "${item.bestStars}/5 \u00B7 Not practised yet"
                },
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant
            )
        }

        if (item.unlockReason.isNotBlank()) {
            Spacer(modifier = Modifier.height(spacing.sm))
            Text(
                text = item.unlockReason,
                style = MaterialTheme.typography.bodySmall,
                color = if (item.isUnlocked) scheme.secondary else scheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(spacing.md))
        HorizontalDivider(color = extended.cardBorder, thickness = spacing.borderThin)
        Spacer(modifier = Modifier.height(spacing.sm))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (item.isUnlocked) {
                    val stepsInfo = if (item.stepsCount > 0) "${item.stepsCount} steps" else "Reference ready"
                    val criteriaInfo = "${item.approvedCriteriaCount} approved criteria"
                    "$stepsInfo \u00B7 $criteriaInfo"
                } else {
                    "Unlock at ${item.minStarsToUnlock}+ stars on previous Adavu"
                },
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (item.isUnlocked) "Open Lesson \u2192" else "Locked",
                style = MaterialTheme.typography.labelLarge,
                color = if (item.isUnlocked) scheme.primary else scheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AdavuStarRatingRow(
    stars: Int,
    maxStars: Int = 5,
    starSize: Dp = 18.dp,
    modifier: Modifier = Modifier
) {
    val extended = NrityaTheme.colors
    val scheme = MaterialTheme.colorScheme
    val filledColor = extended.goldAccent
    val unfilledBorderColor = scheme.outlineVariant

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (idx in 1..maxStars) {
            val isFilled = idx <= stars
            Canvas(modifier = Modifier.size(starSize)) {
                val path = createFivePointStarPath(size.width, size.height)
                if (isFilled) {
                    drawPath(path = path, color = filledColor, style = Fill)
                } else {
                    drawPath(
                        path = path,
                        color = unfilledBorderColor,
                        style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
        }
    }
}

private fun createFivePointStarPath(width: Float, height: Float): Path {
    val cx = width / 2f
    val cy = height / 2f
    val outerRadius = minOf(width, height) * 0.46f
    val innerRadius = outerRadius * 0.44f
    val path = Path()
    for (i in 0 until 10) {
        val angleRad = (-90.0 + i * 36.0) * PI / 180.0
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = cx + (r * cos(angleRad)).toFloat()
        val y = cy + (r * sin(angleRad)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

@Preview(showBackground = true)
@Composable
private fun AdavuPathScreenPreview() {
    NritahubTheme {
        AdavuPathContent(
            uiState = AdavuPathUiState(
                summary = AdavuCurriculumSummaryDto(
                    totalActive = 2,
                    unlockedCount = 1,
                    masteredCount = 0,
                    totalStarsEarned = 3,
                    maxPossibleStars = 10
                ),
                adavus = listOf(
                    AdavuItemDto(
                        id = 1,
                        sequenceOrder = 1,
                        name = "Tatta Adavu",
                        isActive = true,
                        isUnlocked = true,
                        bestStars = 3,
                        attemptsCount = 2,
                        unlockReason = "Unlocked — Starting Adavu",
                        approvedCriteriaCount = 3
                    ),
                    AdavuItemDto(
                        id = 2,
                        sequenceOrder = 2,
                        name = "Natta Adavu",
                        isActive = true,
                        isUnlocked = false,
                        bestStars = 0,
                        unlockReason = "Earn 4+ stars on Tatta Adavu to unlock."
                    )
                )
            ),
            onBackClick = {},
            onRetryClick = {},
            onAdavuClick = {}
        )
    }
}
