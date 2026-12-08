package com.simats.nritahub.ui.schedule

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.simats.nritahub.ui.components.NrityaEmptyState
import com.simats.nritahub.ui.components.NrityaKolamDivider
import com.simats.nritahub.ui.components.NrityaLoadingIndicator
import com.simats.nritahub.ui.components.NrityaScheduleCalendarBadge
import com.simats.nritahub.ui.components.NrityaSectionHeader
import com.simats.nritahub.ui.components.NrityaStageTheatreBadge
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
fun ClassScheduleScreen(
    viewModel: ClassScheduleViewModel = remember { ClassScheduleViewModel() },
    onNavigateToHome: () -> Unit,
    onNavigateToClassDetail: () -> Unit,
    onNavigateToPractice: () -> Unit = {},
    onNavigateToProgress: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadSchedule()
    }

    LaunchedEffect(uiState.navigationEvent) {
        when (uiState.navigationEvent) {
            ClassScheduleNavigationEvent.NavigateToHome -> {
                onNavigateToHome()
                viewModel.onNavigationHandled()
            }
            ClassScheduleNavigationEvent.NavigateToClassDetail -> {
                onNavigateToClassDetail()
                viewModel.onNavigationHandled()
            }
            ClassScheduleNavigationEvent.None -> {}
        }
    }

    ClassScheduleContent(
        uiState = uiState,
        onToggleCheckItem = viewModel::toggleCheckItem,
        onTabSelect = { tab ->
            when (tab) {
                HomeTab.HOME -> onNavigateToHome()
                HomeTab.SCHEDULE -> viewModel.onTabSelected(tab)
                HomeTab.PRACTICE -> onNavigateToPractice()
                HomeTab.PROGRESS -> onNavigateToProgress()
            }
        }
    )
}

@Composable
fun ClassScheduleContent(
    uiState: ClassScheduleUiState,
    onToggleCheckItem: (Int) -> Unit,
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
            ClassScheduleBottomBar(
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
            // Top Utility Row matching Student Dashboard
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NrityaTempleCrestBadge(label = "NRITYAHUB")
            }

            Spacer(modifier = Modifier.height(spacing.sm))

            // Heritage Schedule Header Banner with Small Calendar Illustration & Subtle Gopuram
            ScheduleHeritageHeaderBanner(
                title = uiState.title,
                subtitle = uiState.batchSummarySubtitle,
                isLightTheme = isLightTheme
            )

            Spacer(modifier = Modifier.height(spacing.sectionGap))

            // Weekly Schedule Card (Dynamic per enrolled student's batches)
            NrityaCard(
                borderColor = extended.goldAccent.copy(alpha = if (isLightTheme) 0.45f else 0.30f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(NrityaShapeTokens.Badge)
                            .background(extended.goldContainer)
                            .border(
                                spacing.borderThin,
                                extended.goldAccent.copy(alpha = if (isLightTheme) 0.75f else 0.50f),
                                NrityaShapeTokens.Badge
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "WEEKLY TIMETABLE",
                            style = MaterialTheme.typography.labelSmall,
                            color = extended.onGoldContainer
                        )
                    }

                    if (uiState.scheduleItems.isNotEmpty()) {
                        Text(
                            text = if (uiState.scheduleItems.size == 1) {
                                "1 Batch"
                            } else {
                                "${uiState.scheduleItems.size} Batches"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spacing.md))

                when {
                    uiState.isLoading && uiState.scheduleItems.isEmpty() -> {
                        NrityaLoadingIndicator(
                            message = "Loading your class timetable...",
                            inline = true
                        )
                    }
                    uiState.scheduleItems.isEmpty() -> {
                        NrityaEmptyState(
                            eyebrow = "Schedule",
                            title = "No active class schedule yet",
                            description = "No active class schedule assigned yet. Contact your academy administrator for batch timing details."
                        )
                    }
                    else -> {
                        uiState.scheduleItems.forEachIndexed { index, item ->
                            ScheduleSessionRow(
                                item = item,
                                isLightTheme = isLightTheme
                            )

                            if (index < uiState.scheduleItems.lastIndex) {
                                Spacer(modifier = Modifier.height(spacing.md))
                                HorizontalDivider(
                                    color = extended.cardBorder,
                                    thickness = spacing.borderThin
                                )
                                Spacer(modifier = Modifier.height(spacing.md))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            // Nattuvangam & Tala Rhythmic Divider matching Student Dashboard
            NrityaTalaRhythmLine()

            Spacer(modifier = Modifier.height(spacing.lg))

            // Location Section (Soft Lavender Card + Bharatanatyam Stage / Theatre Illustration)
            NrityaSectionHeader(
                eyebrow = "Mandapam & Studio",
                title = "Location",
                useEditorialSerif = true
            )

            Spacer(modifier = Modifier.height(spacing.md))

            NrityaCard(
                containerColor = scheme.surfaceVariant,
                borderColor = extended.goldAccent.copy(alpha = if (isLightTheme) 0.45f else 0.30f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NrityaStageTheatreBadge(size = 54.dp)

                    Spacer(modifier = Modifier.width(spacing.md))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.primaryLocationTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = scheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(spacing.xs))
                        Text(
                            text = uiState.primaryLocationSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.secondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            // Kolam Divider framing Preparation Checklist
            NrityaKolamDivider()

            Spacer(modifier = Modifier.height(spacing.lg))

            // "Things to bring" Section
            NrityaSectionHeader(
                eyebrow = "Class Preparation",
                title = "Things to bring",
                useEditorialSerif = true
            )

            Spacer(modifier = Modifier.height(spacing.md))

            NrityaTintedCard(
                useWarmAlternate = true,
                contentPadding = PaddingValues(horizontal = spacing.cardPadding, vertical = spacing.sm)
            ) {
                uiState.checklistItems.forEachIndexed { index, item ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = spacing.minTouchTarget)
                            .clip(MaterialTheme.shapes.small)
                            .clickable { onToggleCheckItem(index) }
                            .padding(vertical = spacing.xs)
                    ) {
                        ChecklistStatusCircle(checked = item.isChecked)

                        Spacer(modifier = Modifier.width(spacing.md))

                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = scheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (index < uiState.checklistItems.lastIndex) {
                        HorizontalDivider(
                            color = extended.cardBorder,
                            thickness = spacing.borderThin
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.sm))
        }
    }
}

@Composable
private fun ScheduleHeritageHeaderBanner(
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
                    text = "ACADEMY SCHEDULE",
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
            NrityaScheduleCalendarBadge(size = 54.dp)
        }

        if (subtitle.isNotBlank()) {
            Spacer(modifier = Modifier.height(spacing.md))
            HorizontalDivider(
                color = extended.cardBorder,
                thickness = spacing.borderThin
            )
            Spacer(modifier = Modifier.height(spacing.sm))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = scheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ScheduleSessionRow(
    item: BatchScheduleItem,
    isLightTheme: Boolean
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing

    Column(modifier = Modifier.fillMaxWidth()) {
        NrityaStatusBadge(
            text = formatBalancedBatchLabel(item.batchName),
            tone = NrityaStatusTone.Plum,
            bordered = true
        )

        Spacer(modifier = Modifier.height(spacing.xs))

        Text(
            text = item.days,
            style = MaterialTheme.typography.titleMedium,
            color = scheme.onSurface
        )

        Spacer(modifier = Modifier.height(spacing.xxs))

        Text(
            text = item.timing,
            style = MaterialTheme.typography.titleSmall,
            color = if (isLightTheme) scheme.primary else scheme.onPrimaryContainer
        )

        val details = listOf(item.danceStyle, item.studio, item.instructorName)
            .filter { it.isNotBlank() }
            .joinToString(" \u00B7 ")
        if (details.isNotBlank()) {
            Spacer(modifier = Modifier.height(spacing.xs))
            Text(
                text = details,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ChecklistStatusCircle(checked: Boolean) {
    val extended = NrityaTheme.colors
    Canvas(modifier = Modifier.size(22.dp)) {
        val r = size.width / 2f
        if (checked) {
            drawCircle(color = extended.success, radius = r)
            drawPath(
                path = Path().apply {
                    moveTo(r * 0.52f, r)
                    lineTo(r * 0.86f, r * 1.34f)
                    lineTo(r * 1.48f, r * 0.66f)
                },
                color = extended.onSuccess,
                style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round)
            )
        } else {
            drawCircle(
                color = extended.cardBorder,
                radius = r,
                style = Stroke(width = 1.6.dp.toPx())
            )
        }
    }
}

@Composable
private fun ClassScheduleBottomBar(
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
fun ClassScheduleScreenPreview() {
    NritahubTheme {
        ClassScheduleContent(
            uiState = ClassScheduleUiState(),
            onToggleCheckItem = {},
            onTabSelect = {}
        )
    }
}
