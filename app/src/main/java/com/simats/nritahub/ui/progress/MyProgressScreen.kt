package com.simats.nritahub.ui.progress

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.simats.nritahub.ui.components.NrityaCard
import com.simats.nritahub.ui.components.NrityaKolamDivider
import com.simats.nritahub.ui.components.NrityaMiniTalaAccent
import com.simats.nritahub.ui.components.NrityaProgressGraphBadge
import com.simats.nritahub.ui.components.NrityaSectionHeader
import com.simats.nritahub.ui.components.NrityaStatusBadge
import com.simats.nritahub.ui.components.NrityaStatusTone
import com.simats.nritahub.ui.components.NrityaTalaRhythmLine
import com.simats.nritahub.ui.components.NrityaTempleCrestBadge
import com.simats.nritahub.ui.home.HomeTab
import com.simats.nritahub.ui.home.TabIcon
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.NrityaShapeTokens
import com.simats.nritahub.ui.theme.NrityaTheme

@Composable
fun MyProgressScreen(
    viewModel: MyProgressViewModel = remember { MyProgressViewModel() },
    onNavigateToHome: () -> Unit,
    onNavigateToSchedule: () -> Unit = {},
    onNavigateToPractice: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToAttendanceHistory: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadProgress()
    }

    LaunchedEffect(uiState.navigationEvent) {
        when (uiState.navigationEvent) {
            MyProgressNavigationEvent.NavigateToHome -> {
                onNavigateToHome()
                viewModel.onNavigationHandled()
            }
            MyProgressNavigationEvent.ViewAttendanceHistory -> {
                onNavigateToAttendanceHistory()
                viewModel.onNavigationHandled()
            }
            MyProgressNavigationEvent.None -> {}
        }
    }

    MyProgressContent(
        uiState = uiState,
        onViewAttendanceClick = viewModel::onViewAttendanceHistoryClicked,
        onTabSelect = { tab ->
            when (tab) {
                HomeTab.HOME -> onNavigateToHome()
                HomeTab.SCHEDULE -> onNavigateToSchedule()
                HomeTab.PRACTICE -> onNavigateToPractice()
                HomeTab.PROGRESS -> viewModel.onTabSelected(tab)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MyProgressContent(
    uiState: MyProgressUiState,
    onViewAttendanceClick: () -> Unit,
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
            ProgressBottomBar(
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
            // Top Utility Row matching Student Dashboard, Schedule & Practice
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NrityaTempleCrestBadge(label = "NRITYAHUB")
            }

            Spacer(modifier = Modifier.height(spacing.sm))

            // Heritage Progress Header Banner with Classical Nattuvangam Cymbals Emblem
            ProgressHeritageHeaderBanner(
                title = uiState.title,
                subtitle = uiState.subtitle,
                batchLabel = uiState.monthLabel,
                isLightTheme = isLightTheme
            )

            Spacer(modifier = Modifier.height(spacing.sectionGap))

            // Section 1: Class Attendance Summary
            val attendanceTone = when {
                uiState.attendanceBadgeLabel.contains("Excellent", ignoreCase = true) ||
                    uiState.attendanceBadgeLabel.contains("Good", ignoreCase = true) -> NrityaStatusTone.Success
                uiState.attendanceBadgeLabel.contains("Focus", ignoreCase = true) -> NrityaStatusTone.Warning
                else -> NrityaStatusTone.Plum
            }

            NrityaSectionHeader(
                eyebrow = "Attendance",
                title = "Class attendance summary",
                useEditorialSerif = true,
                trailingContent = {
                    NrityaStatusBadge(
                        text = uiState.attendanceBadgeLabel,
                        tone = attendanceTone,
                        bordered = true
                    )
                }
            )

            Spacer(modifier = Modifier.height(spacing.md))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(spacing.itemGap)
            ) {
                ProgressMetricTile(
                    value = uiState.totalClassesAttended,
                    label = "Total classes attended",
                    onClick = onViewAttendanceClick,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                ProgressMetricTile(
                    value = uiState.totalSessionsInMonth,
                    label = "Total month sessions",
                    onClick = onViewAttendanceClick,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            // Nattuvangam & Tala Rhythmic Divider
            NrityaTalaRhythmLine()

            Spacer(modifier = Modifier.height(spacing.lg))

            // Section 2: Practice Summary
            NrityaSectionHeader(
                eyebrow = "Sadhana Metrics",
                title = "Practice summary",
                useEditorialSerif = true
            )

            Spacer(modifier = Modifier.height(spacing.md))

            NrityaCard(
                borderColor = extended.goldAccent.copy(alpha = if (isLightTheme) 0.45f else 0.30f)
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(spacing.xs),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Weekly practice score",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(spacing.xxs))
                        Text(
                            text = uiState.practiceWeeklyScore,
                            style = MaterialTheme.typography.titleMedium,
                            color = scheme.onSurface
                        )
                    }

                    NrityaStatusBadge(
                        text = formatBalancedBatchLabel(uiState.monthLabel),
                        tone = NrityaStatusTone.Gold,
                        bordered = true
                    )
                }

                Spacer(modifier = Modifier.height(spacing.md))
                HorizontalDivider(color = extended.cardBorder, thickness = spacing.borderThin)
                Spacer(modifier = Modifier.height(spacing.md))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Total practice time",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(spacing.xxs))
                        Text(
                            text = uiState.totalPracticeTime,
                            style = MaterialTheme.typography.titleMedium,
                            color = scheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.width(spacing.sm))

                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Assignments submitted",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(spacing.xxs))
                        Text(
                            text = uiState.assignmentsSubmitted,
                            style = MaterialTheme.typography.titleMedium,
                            color = scheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            // Kolam Divider framing Instructor Feedback
            NrityaKolamDivider()

            Spacer(modifier = Modifier.height(spacing.lg))

            // Section 3: Instructor Feedback & Comments
            NrityaSectionHeader(
                eyebrow = "Mentorship",
                title = "Instructor feedback & comments",
                useEditorialSerif = true
            )

            Spacer(modifier = Modifier.height(spacing.md))

            NrityaCard(
                containerColor = scheme.surfaceVariant,
                borderColor = extended.goldAccent.copy(alpha = if (isLightTheme) 0.45f else 0.30f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(scheme.surface)
                            .border(spacing.borderThin, extended.goldAccent.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = uiState.instructorInitials,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = scheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.width(spacing.md))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${uiState.instructorName} \u00B7 Instructor Feedback",
                            style = MaterialTheme.typography.titleSmall,
                            color = scheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(spacing.xxs))
                        Text(
                            text = "Edited & verified by instructor",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.secondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spacing.md))
                HorizontalDivider(color = extended.cardBorder, thickness = spacing.borderThin)
                Spacer(modifier = Modifier.height(spacing.md))

                Text(
                    text = uiState.instructorComment,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.height(spacing.sm))
        }
    }
}

@Composable
private fun ProgressHeritageHeaderBanner(
    title: String,
    subtitle: String,
    batchLabel: String,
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
                    text = "STUDENT PROGRESS",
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
            NrityaProgressGraphBadge(size = 54.dp)
        }

        Spacer(modifier = Modifier.height(spacing.md))
        HorizontalDivider(color = extended.cardBorder, thickness = spacing.borderThin)
        Spacer(modifier = Modifier.height(spacing.sm))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant
        )
        if (batchLabel.isNotBlank()) {
            Spacer(modifier = Modifier.height(spacing.sm))
            NrityaStatusBadge(
                text = formatBalancedBatchLabel(batchLabel),
                tone = NrityaStatusTone.Plum,
                bordered = true
            )
        }
    }
}

@Composable
private fun ProgressMetricTile(
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing

    NrityaCard(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(spacing.cardPaddingCompact),
        modifier = modifier
    ) {
        NrityaMiniTalaAccent()
        Spacer(modifier = Modifier.height(spacing.sm))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineLarge,
            color = scheme.onSurface
        )
        Spacer(modifier = Modifier.height(spacing.xs))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ProgressBottomBar(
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

private fun formatBalancedBatchLabel(batchName: String): String {
    val trimmed = batchName.trim()
    val lastSpace = trimmed.lastIndexOf(' ')
    if (lastSpace <= 0 || lastSpace >= trimmed.length - 1) return trimmed
    val tail = trimmed.substring(lastSpace + 1)
    return if (tail.length <= 4) {
        trimmed.substring(0, lastSpace) + "\u00A0" + tail
    } else {
        trimmed
    }
}

@Preview(showBackground = true)
@Composable
fun MyProgressScreenPreview() {
    NritahubTheme {
        MyProgressContent(
            uiState = MyProgressUiState(),
            onViewAttendanceClick = {},
            onTabSelect = {}
        )
    }
}
