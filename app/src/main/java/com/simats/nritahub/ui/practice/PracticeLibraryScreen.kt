package com.simats.nritahub.ui.practice

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.simats.nritahub.ui.components.NrityaCard
import com.simats.nritahub.ui.components.NrityaEmptyState
import com.simats.nritahub.ui.components.NrityaFeedbackBanner
import com.simats.nritahub.ui.components.NrityaKolamDivider
import com.simats.nritahub.ui.components.NrityaLoadingIndicator
import com.simats.nritahub.ui.components.NrityaMudraBadge
import com.simats.nritahub.ui.components.NrityaMudraKind
import com.simats.nritahub.ui.components.NrityaSectionHeader
import com.simats.nritahub.ui.components.NrityaStatusBadge
import com.simats.nritahub.ui.components.NrityaStatusTone
import com.simats.nritahub.ui.components.NrityaTalaRhythmLine
import com.simats.nritahub.ui.components.NrityaTempleCrestBadge
import com.simats.nritahub.ui.components.NrityaTintedCard
import com.simats.nritahub.ui.home.HomeTab
import com.simats.nritahub.ui.home.TabIcon
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.NrityaShapeTokens
import com.simats.nritahub.ui.theme.NrityaTheme

@Composable
fun PracticeLibraryScreen(
    viewModel: PracticeLibraryViewModel = remember { PracticeLibraryViewModel() },
    onNavigateToHome: () -> Unit,
    onNavigateToAssignment: (Int) -> Unit,
    onNavigateToSchedule: () -> Unit = {},
    onNavigateToProgress: () -> Unit = {},
    onNavigateToAdavuLearning: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.navigationEvent) {
        when (val event = uiState.navigationEvent) {
            PracticeLibraryNavigationEvent.NavigateToHome -> {
                onNavigateToHome()
                viewModel.onNavigationHandled()
            }
            is PracticeLibraryNavigationEvent.OpenAssignment -> {
                onNavigateToAssignment(event.homeworkId)
                viewModel.onNavigationHandled()
            }
            PracticeLibraryNavigationEvent.None -> {}
        }
    }

    PracticeLibraryContent(
        uiState = uiState,
        onAssignmentClick = viewModel::onAssignmentClicked,
        onRetryClick = viewModel::loadDailySadhana,
        onAdavuLearningClick = onNavigateToAdavuLearning,
        onTabSelect = { tab ->
            when (tab) {
                HomeTab.HOME -> onNavigateToHome()
                HomeTab.SCHEDULE -> onNavigateToSchedule()
                HomeTab.PRACTICE -> viewModel.onTabSelected(tab)
                HomeTab.PROGRESS -> onNavigateToProgress()
            }
        }
    )
}

@Composable
fun PracticeLibraryContent(
    uiState: PracticeLibraryUiState,
    onAssignmentClick: (Int) -> Unit,
    onRetryClick: () -> Unit = {},
    onAdavuLearningClick: () -> Unit = {},
    onTabSelect: (HomeTab) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing
    val layoutDirection = LocalLayoutDirection.current
    val isLightTheme = scheme.background.luminance() > 0.5f

    Scaffold(
        containerColor = scheme.background,
        bottomBar = {
            PracticeBottomBar(
                selectedTab = uiState.selectedTab,
                onTabSelect = onTabSelect
            )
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
            // Top Utility Row matching Student Dashboard & Schedule
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NrityaTempleCrestBadge(label = "NRITYAHUB")
            }

            Spacer(modifier = Modifier.height(spacing.sm))

            // Heritage Daily Sadhana Banner with Mudra Illustration
            PracticeHeritageHeaderBanner(
                title = uiState.title,
                subtitle = uiState.subtitle,
                isLightTheme = isLightTheme
            )

            Spacer(modifier = Modifier.height(spacing.lg))

            // Classical Bharatanatyam Hasta Mudras Showcase
            PracticeHastaMudrasShowcase(isLightTheme = isLightTheme)

            Spacer(modifier = Modifier.height(spacing.md))

            // Compact entry to Guided Adavu Learning (separate from assigned homework)
            GuidedAdavuEntryCard(onClick = onAdavuLearningClick)

            Spacer(modifier = Modifier.height(spacing.lg))

            // Tala Rhythmic Divider before Assigned Practice
            NrityaTalaRhythmLine()

            Spacer(modifier = Modifier.height(spacing.lg))

            NrityaSectionHeader(
                eyebrow = "Assigned Sadhana",
                title = "Practice sessions",
                useEditorialSerif = true,
                trailingContent = {
                    if (uiState.assignedItems.isNotEmpty()) {
                        NrityaStatusBadge(
                            text = if (uiState.assignedItems.size == 1) "1 Task" else "${uiState.assignedItems.size} Tasks",
                            tone = NrityaStatusTone.Gold,
                            bordered = true
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(spacing.md))

            when {
                uiState.isLoading -> {
                    NrityaCard {
                        NrityaLoadingIndicator(
                            message = "Loading daily practice...",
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
                uiState.assignedItems.isEmpty() -> {
                    NrityaEmptyState(
                        eyebrow = "YOUR DAILY SADHANA",
                        title = "No practice tasks assigned yet.",
                        description = "Your instructor's assigned practice will appear here."
                    )
                }
                else -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(spacing.itemGap)
                    ) {
                        uiState.assignedItems.forEach { item ->
                            DailySadhanaPracticeCard(
                                item = item,
                                isLightTheme = isLightTheme,
                                onClick = { onAssignmentClick(item.homeworkId) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            NrityaKolamDivider()

            Spacer(modifier = Modifier.height(spacing.sm))
        }
    }
}

@Composable
private fun PracticeHeritageHeaderBanner(
    title: String,
    subtitle: String,
    isLightTheme: Boolean
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing
    val extended = NrityaTheme.colors

    NrityaCard(
        containerColor = extended.warmSurface,
        borderColor = extended.goldAccent.copy(alpha = if (isLightTheme) 0.45f else 0.35f),
        contentPadding = PaddingValues(spacing.lg)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subtitle.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = extended.onGoldContainer
                )
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = title,
                    style = MaterialTheme.typography.displayMedium,
                    color = scheme.onSurface
                )
            }
            Spacer(modifier = Modifier.width(spacing.md))
            NrityaMudraBadge(
                kind = NrityaMudraKind.ALAPADMA,
                size = 54.dp
            )
        }
    }
}

@Composable
private fun PracticeHastaMudrasShowcase(
    isLightTheme: Boolean
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing
    val extended = NrityaTheme.colors

    NrityaCard(
        containerColor = scheme.surfaceVariant,
        borderColor = extended.goldAccent.copy(alpha = if (isLightTheme) 0.45f else 0.30f),
        contentPadding = PaddingValues(spacing.cardPaddingCompact)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "HASTA MUDRAS · WARM-UP",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onPrimaryContainer
            )
            Text(
                text = "Asamyuta",
                style = MaterialTheme.typography.labelMedium,
                color = extended.onGoldContainer
            )
        }

        Spacer(modifier = Modifier.height(spacing.md))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            NrityaMudraKind.entries.forEach { mudra ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    NrityaMudraBadge(
                        kind = mudra,
                        size = 44.dp
                    )
                    Spacer(modifier = Modifier.height(spacing.xs))
                    Text(
                        text = mudra.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = mudra.roleLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.secondary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun GuidedAdavuEntryCard(
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing

    NrityaTintedCard(
        onClick = onClick,
        useWarmAlternate = true,
        contentPadding = PaddingValues(spacing.cardPaddingCompact)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "GUIDED ADAVU PATH",
                    style = MaterialTheme.typography.labelSmall,
                    color = extended.onGoldContainer
                )
                Spacer(modifier = Modifier.height(spacing.xxs))
                Text(
                    text = "Guided Adavu Learning",
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface
                )
                Spacer(modifier = Modifier.height(spacing.xxs))
                Text(
                    text = "Step-by-step Adavu videos, criteria & star progression",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(spacing.sm))
            NrityaStatusBadge(
                text = "Explore \u2192",
                tone = NrityaStatusTone.Gold,
                bordered = true
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DailySadhanaPracticeCard(
    item: DailySadhanaItem,
    isLightTheme: Boolean,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing
    val extended = NrityaTheme.colors

    val isReviewed = item.submissionStatus.equals("Reviewed", ignoreCase = true)
    val statusText = when {
        isReviewed -> "Reviewed"
        item.isSubmitted -> "Submitted \u00B7 Pending Review"
        else -> "Assigned"
    }
    val statusTone = when {
        isReviewed -> NrityaStatusTone.Success
        item.isSubmitted -> NrityaStatusTone.Warning
        else -> NrityaStatusTone.Plum
    }

    NrityaCard(
        onClick = onClick,
        borderColor = extended.goldAccent.copy(alpha = if (isLightTheme) 0.40f else 0.28f)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            NrityaStatusBadge(
                text = item.topicOrStyle,
                tone = NrityaStatusTone.Gold,
                bordered = true
            )

            NrityaStatusBadge(
                text = statusText,
                tone = statusTone,
                bordered = true
            )
        }

        Spacer(modifier = Modifier.height(spacing.md))

        Text(
            text = item.title,
            style = MaterialTheme.typography.titleLarge,
            color = scheme.onSurface
        )

        if (item.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(spacing.xs))
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )
        }

        if (item.metaLine.isNotBlank()) {
            Spacer(modifier = Modifier.height(spacing.sm))
            Text(
                text = item.metaLine,
                style = MaterialTheme.typography.labelMedium,
                color = scheme.secondary
            )
        }

        Spacer(modifier = Modifier.height(spacing.md))
        HorizontalDivider(color = extended.cardBorder, thickness = spacing.borderThin)
        Spacer(modifier = Modifier.height(spacing.md))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (item.hasReferenceVideo) "Includes reference demonstration" else "Practice assignment",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(spacing.sm))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = when {
                        isReviewed -> "View feedback"
                        item.isSubmitted -> "View submission"
                        else -> "Open practice"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = scheme.primary
                )
                Spacer(modifier = Modifier.width(spacing.xs))
                Canvas(modifier = Modifier.size(12.dp)) {
                    val w = size.width
                    val h = size.height
                    val stroke = 1.6.dp.toPx()
                    drawLine(color = scheme.primary, start = Offset(0f, h / 2f), end = Offset(w, h / 2f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(color = scheme.primary, start = Offset(w * 0.58f, h * 0.2f), end = Offset(w, h / 2f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(color = scheme.primary, start = Offset(w * 0.58f, h * 0.8f), end = Offset(w, h / 2f), strokeWidth = stroke, cap = StrokeCap.Round)
                }
            }
        }
    }
}

@Composable
private fun PracticeBottomBar(
    selectedTab: HomeTab,
    onTabSelect: (HomeTab) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing
    val extended = NrityaTheme.colors

    Card(
        shape = NrityaShapeTokens.BottomNavSurface,
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(spacing.borderThin, extended.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = spacing.sm, vertical = spacing.xs),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomeTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                val contentColor = if (isSelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant
                val label = tab.name.lowercase().replaceFirstChar { it.uppercase() }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = spacing.minTouchTarget)
                        .clip(MaterialTheme.shapes.small)
                        .clickable(
                            role = Role.Tab,
                            onClick = { onTabSelect(tab) }
                        )
                        .semantics { selected = isSelected }
                        .padding(vertical = spacing.xs)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .background(if (isSelected) scheme.primaryContainer else Color.Transparent)
                            .padding(horizontal = spacing.md, vertical = spacing.xs),
                        contentAlignment = Alignment.Center
                    ) {
                        TabIcon(tab = tab, color = contentColor)
                    }
                    Spacer(modifier = Modifier.height(spacing.xxs))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = contentColor,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PracticeLibraryScreenPreview() {
    NritahubTheme {
        PracticeLibraryContent(
            uiState = PracticeLibraryUiState(),
            onAssignmentClick = {},
            onTabSelect = {}
        )
    }
}
