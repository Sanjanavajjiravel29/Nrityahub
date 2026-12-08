package com.simats.nritahub.ui.instructor

import android.content.res.Configuration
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.simats.nritahub.ui.components.NrityaCard
import com.simats.nritahub.ui.components.NrityaKolamDivider
import com.simats.nritahub.ui.components.NrityaMiniTalaAccent
import com.simats.nritahub.ui.components.NrityaMudraBadge
import com.simats.nritahub.ui.components.NrityaMudraKind
import com.simats.nritahub.ui.components.NrityaPrimaryButton
import com.simats.nritahub.ui.components.NrityaScheduleCalendarBadge
import com.simats.nritahub.ui.components.NrityaSectionHeader
import com.simats.nritahub.ui.components.NrityaStageTheatreBadge
import com.simats.nritahub.ui.components.NrityaStatusBadge
import com.simats.nritahub.ui.components.NrityaStatusTone
import com.simats.nritahub.ui.components.NrityaTalaRhythmLine
import com.simats.nritahub.ui.components.NrityaTempleCrestBadge
import com.simats.nritahub.ui.components.NrityaTempleGopuramSilhouette
import com.simats.nritahub.ui.components.NrityaTintedCard
import com.simats.nritahub.ui.notifications.NotificationBellButton
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.NrityaShapeTokens
import com.simats.nritahub.ui.theme.NrityaTheme

@Composable
fun InstructorDashboardScreen(
    viewModel: InstructorDashboardViewModel = remember { InstructorDashboardViewModel() },
    onNavigateToNotifications: () -> Unit = {},
    onMarkAttendanceClicked: () -> Unit = {},
    onReviewClicked: (Int?) -> Unit = {},
    onNavigateToBatches: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToReferenceLibrary: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.navigationEvent) {
        when (val event = uiState.navigationEvent) {
            InstructorDashboardNavigationEvent.MarkAttendance -> {
                onMarkAttendanceClicked()
                viewModel.onNavigationHandled()
            }
            is InstructorDashboardNavigationEvent.OpenReviewDetail -> {
                onReviewClicked(event.submissionId)
                viewModel.onNavigationHandled()
            }
            InstructorDashboardNavigationEvent.NotificationsClicked -> {
                onNavigateToNotifications()
                viewModel.onNavigationHandled()
            }
            InstructorDashboardNavigationEvent.NavigateBack -> {
                viewModel.onNavigationHandled()
            }
            InstructorDashboardNavigationEvent.None -> {}
        }
    }

    InstructorDashboardContent(
        uiState = uiState,
        onTabSelect = { tab ->
            when (tab) {
                InstructorTab.BATCHES -> onNavigateToBatches()
                InstructorTab.REVIEWS -> onReviewClicked(null)
                InstructorTab.PROFILE -> onNavigateToProfile()
                InstructorTab.TODAY -> viewModel.onTabSelected(tab)
            }
        },
        onMarkAttendanceClick = viewModel::onMarkAttendanceClicked,
        onReviewClick = { subId -> viewModel.onReviewClicked(subId) },
        onNotificationsClick = viewModel::onNotificationsClicked,
        onReferenceLibraryClick = onNavigateToReferenceLibrary
    )
}

@Composable
fun InstructorBottomNavigationBar(
    selectedTab: InstructorTab,
    onTabSelect: (InstructorTab) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing

    Surface(
        shape = NrityaShapeTokens.BottomNavSurface,
        color = scheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = extended.cardBorder, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = spacing.xs, vertical = spacing.xs),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InstructorTab.entries.forEach { tab ->
                    val isSelected = selectedTab == tab
                    val contentColor = if (isSelected) scheme.primary else scheme.onSurfaceVariant

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(NrityaShapeTokens.Badge)
                            .background(
                                if (isSelected) scheme.primaryContainer.copy(alpha = 0.72f) else Color.Transparent
                            )
                            .clickable {
                                if (!isSelected) {
                                    onTabSelect(tab)
                                }
                            }
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                    ) {
                        InstructorTabIcon(tab = tab, color = contentColor)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tab.name.lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InstructorDashboardContent(
    uiState: InstructorDashboardUiState,
    onTabSelect: (InstructorTab) -> Unit,
    onMarkAttendanceClick: () -> Unit,
    onReviewClick: (Int?) -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onReferenceLibraryClick: () -> Unit = {}
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing
    val layoutDirection = LocalLayoutDirection.current
    val isLightTheme = scheme.background.luminance() > 0.5f

    Scaffold(
        containerColor = scheme.background,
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
            // Top Utility Row: Temple Crest Branding + Notification Bell
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NrityaTempleCrestBadge(label = "NRITYAHUB GURU")
                NotificationBellButton(onClick = onNotificationsClick)
            }

            Spacer(modifier = Modifier.height(spacing.sm))

            // Heritage Greeting Card with Subtle Temple Architecture Backdrop & Pataka Mudra Emblem
            NrityaTintedCard(
                useWarmAlternate = true,
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    NrityaTempleGopuramSilhouette(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .width(120.dp)
                            .height(82.dp),
                        tint = extended.goldAccent.copy(alpha = if (isLightTheme) 0.14f else 0.12f)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(spacing.cardPadding)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "TEACHING SANCTUM · TODAY",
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
                                kind = NrityaMudraKind.PATAKA,
                                size = 50.dp
                            )
                        }

                        Spacer(modifier = Modifier.height(spacing.md))

                        // Instructor Identity Pill Row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(scheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = uiState.instructorInitials,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.primary
                                )
                            }

                            Spacer(modifier = Modifier.width(spacing.sm))

                            Text(
                                text = uiState.dateAndAcademyText,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = extended.onGoldContainer,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(spacing.sm))
                        NrityaTalaRhythmLine()
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.md))

            // Summary Stats Grid Row (3 Cards)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                NrityaCard(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(spacing.md)
                ) {
                    Text(
                        text = uiState.classesTodayCount,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(spacing.xxs))
                    Text(
                        text = "Teaching batches",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant
                    )
                }

                val pendingReviewsPositive = (uiState.toReviewCount.toIntOrNull() ?: 0) > 0
                NrityaCard(
                    modifier = Modifier.weight(1f),
                    onClick = { onReviewClick(null) },
                    containerColor = if (pendingReviewsPositive) scheme.primaryContainer else scheme.surface,
                    borderColor = if (pendingReviewsPositive) scheme.primary.copy(alpha = 0.35f) else extended.cardBorder,
                    contentPadding = PaddingValues(spacing.md)
                ) {
                    Text(
                        text = uiState.toReviewCount,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (pendingReviewsPositive) scheme.primary else scheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(spacing.xxs))
                    Text(
                        text = "To review",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (pendingReviewsPositive) scheme.onPrimaryContainer else scheme.onSurfaceVariant
                    )
                }

                NrityaCard(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(spacing.md)
                ) {
                    Text(
                        text = uiState.totalStudentsCount,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(spacing.xxs))
                    Text(
                        text = "Your students",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            // Homework & Assignments Quick Action Entry Card
            NrityaTintedCard(
                onClick = { onReviewClick(null) },
                contentPadding = PaddingValues(spacing.md)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(scheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(18.dp)) {
                                val w = size.width
                                val h = size.height
                                drawRect(
                                    color = scheme.onPrimary,
                                    size = Size(w * 0.7f, h * 0.85f),
                                    topLeft = Offset(w * 0.15f, h * 0.08f),
                                    style = Stroke(width = 1.6.dp.toPx())
                                )
                                drawLine(
                                    color = scheme.onPrimary,
                                    start = Offset(w * 0.3f, h * 0.35f),
                                    end = Offset(w * 0.7f, h * 0.35f),
                                    strokeWidth = 1.3.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = scheme.onPrimary,
                                    start = Offset(w * 0.3f, h * 0.55f),
                                    end = Offset(w * 0.7f, h * 0.55f),
                                    strokeWidth = 1.3.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(spacing.sm))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Homework & Assignments",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Create, assign & review practice",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(spacing.xs))

                    Surface(
                        shape = NrityaShapeTokens.Pill,
                        color = scheme.primary
                    ) {
                        Text(
                            text = "Review",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.sm))

            // Reference Video Library Quick Action Card
            NrityaCard(
                onClick = onReferenceLibraryClick,
                contentPadding = PaddingValues(spacing.md)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        NrityaStageTheatreBadge(size = 42.dp)

                        Spacer(modifier = Modifier.width(spacing.sm))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Reference Video Library",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Dance Dynamos choreography & Adavu demos",
                                style = MaterialTheme.typography.bodySmall,
                                color = extended.onGoldContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(spacing.xs))

                    NrityaStatusBadge(
                        text = "Library",
                        tone = NrityaStatusTone.Plum,
                        bordered = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.xl))

            // "Your teaching day" Section
            NrityaSectionHeader(
                title = "Your teaching day",
                useEditorialSerif = true,
                trailingContent = { NrityaMiniTalaAccent() }
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            if (uiState.teachingBatches.isEmpty()) {
                NrityaCard {
                    Text(
                        text = "No assigned batches loaded yet.",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(spacing.xxs))
                    Text(
                        text = "Your active teaching batches will appear here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    uiState.teachingBatches.forEach { batch ->
                        if (batch.isHighlighted) {
                            NrityaTintedCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    NrityaStatusBadge(
                                        text = batch.timeText,
                                        tone = NrityaStatusTone.Plum,
                                        bordered = true
                                    )
                                    NrityaScheduleCalendarBadge(size = 36.dp)
                                }

                                Spacer(modifier = Modifier.height(spacing.sm))

                                Text(
                                    text = batch.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = scheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(spacing.xxs))

                                Text(
                                    text = batch.detailText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = scheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(spacing.md))

                                NrityaPrimaryButton(
                                    text = "Mark attendance",
                                    onClick = onMarkAttendanceClick,
                                    containerColor = scheme.primary,
                                    contentColor = scheme.onPrimary,
                                    leadingContent = {
                                        Canvas(modifier = Modifier.size(16.dp)) {
                                            val w = size.width
                                            val h = size.height
                                            drawPath(
                                                path = Path().apply {
                                                    addRoundRect(
                                                        RoundRect(
                                                            rect = Rect(0f, h * 0.15f, w, h * 0.85f),
                                                            cornerRadius = CornerRadius(4f, 4f)
                                                        )
                                                    )
                                                },
                                                color = scheme.onPrimary,
                                                style = Stroke(width = 1.6.dp.toPx())
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(spacing.xs))
                                    }
                                )
                            }
                        } else {
                            NrityaCard {
                                NrityaStatusBadge(
                                    text = batch.timeText,
                                    tone = NrityaStatusTone.Plum
                                )

                                Spacer(modifier = Modifier.height(spacing.sm))

                                Text(
                                    text = batch.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = batch.detailText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(spacing.sm))
                                NrityaKolamDivider()
                                Spacer(modifier = Modifier.height(spacing.xs))

                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalArrangement = Arrangement.spacedBy(spacing.xs),
                                    itemVerticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = batch.scheduleText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = scheme.onSurfaceVariant
                                    )

                                    Surface(
                                        shape = NrityaShapeTokens.Pill,
                                        color = extended.goldContainer,
                                        border = BorderStroke(1.dp, extended.goldAccent.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 36.dp)
                                            .clip(NrityaShapeTokens.Pill)
                                            .clickable { onMarkAttendanceClick() }
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Attendance",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = extended.onGoldContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.xl))

            // "Practice waiting for you" Section
            NrityaSectionHeader(
                title = "Practice waiting for you",
                useEditorialSerif = true,
                trailingContent = {
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .clip(NrityaShapeTokens.Pill)
                            .clickable { onReviewClick(null) }
                            .padding(horizontal = spacing.sm),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Review All →",
                            style = MaterialTheme.typography.labelLarge,
                            color = scheme.primary
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            NrityaCard(contentPadding = PaddingValues(0.dp)) {
                if (uiState.reviewItems.isEmpty()) {
                    Text(
                        text = "No student practice submissions awaiting review.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(spacing.cardPadding)
                    )
                } else {
                    uiState.reviewItems.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 56.dp)
                                .clickable { onReviewClick(item.id) }
                                .padding(spacing.md),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.studentNameAndTopic,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = item.submissionDetail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.width(spacing.xs))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (item.isHighlighted) {
                                    NrityaStatusBadge(
                                        text = "Review",
                                        tone = NrityaStatusTone.Plum
                                    )
                                    Spacer(modifier = Modifier.width(spacing.xs))
                                }

                                Canvas(modifier = Modifier.size(12.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    val stroke = 1.6.dp.toPx()
                                    drawLine(
                                        color = scheme.primary,
                                        start = Offset(0f, 0f),
                                        end = Offset(w, h / 2),
                                        strokeWidth = stroke,
                                        cap = StrokeCap.Round
                                    )
                                    drawLine(
                                        color = scheme.primary,
                                        start = Offset(w, h / 2),
                                        end = Offset(0f, h),
                                        strokeWidth = stroke,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }

                        if (index < uiState.reviewItems.size - 1) {
                            HorizontalDivider(
                                color = extended.cardBorder,
                                thickness = 1.dp,
                                modifier = Modifier.padding(horizontal = spacing.md)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.md))

            // Encouragement Notice Box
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
                        Canvas(modifier = Modifier.size(15.dp)) {
                            val w = size.width
                            val h = size.height
                            drawPath(
                                path = Path().apply {
                                    moveTo(w * 0.5f, h * 0.85f)
                                    cubicTo(0f, h * 0.5f, 0f, h * 0.15f, w * 0.5f, h * 0.35f)
                                    cubicTo(w, h * 0.15f, w, h * 0.5f, w * 0.5f, h * 0.85f)
                                },
                                color = scheme.primary,
                                style = Stroke(width = 1.6.dp.toPx())
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(spacing.sm))

                    Text(
                        text = uiState.encouragementNotice,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun InstructorTabIcon(tab: InstructorTab, color: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.7.dp.toPx()

        when (tab) {
            InstructorTab.TODAY -> {
                drawPath(
                    path = Path().apply {
                        addRoundRect(
                            RoundRect(
                                rect = Rect(w * 0.08f, h * 0.18f, w * 0.92f, h * 0.92f),
                                cornerRadius = CornerRadius(4f, 4f)
                            )
                        )
                    },
                    color = color,
                    style = Stroke(width = stroke)
                )
                drawLine(
                    color = color,
                    start = Offset(w * 0.08f, h * 0.42f),
                    end = Offset(w * 0.92f, h * 0.42f),
                    strokeWidth = stroke
                )
            }
            InstructorTab.BATCHES -> {
                drawCircle(
                    color = color,
                    radius = w * 0.2f,
                    center = Offset(w * 0.34f, h * 0.34f),
                    style = Stroke(width = stroke)
                )
                drawCircle(
                    color = color,
                    radius = w * 0.2f,
                    center = Offset(w * 0.68f, h * 0.34f),
                    style = Stroke(width = stroke)
                )
                drawArc(
                    color = color,
                    startAngle = 190f,
                    sweepAngle = 160f,
                    useCenter = false,
                    topLeft = Offset(w * 0.12f, h * 0.58f),
                    size = Size(w * 0.76f, h * 0.36f),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
            InstructorTab.REVIEWS -> {
                drawPath(
                    path = Path().apply {
                        addRoundRect(
                            RoundRect(
                                rect = Rect(w * 0.12f, h * 0.08f, w * 0.88f, h * 0.88f),
                                cornerRadius = CornerRadius(4f, 4f)
                            )
                        )
                    },
                    color = color,
                    style = Stroke(width = stroke)
                )
                drawLine(
                    color = color,
                    start = Offset(w * 0.3f, h * 0.36f),
                    end = Offset(w * 0.7f, h * 0.36f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = color,
                    start = Offset(w * 0.3f, h * 0.58f),
                    end = Offset(w * 0.6f, h * 0.58f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
            InstructorTab.PROFILE -> {
                drawCircle(
                    color = color,
                    radius = w * 0.22f,
                    center = Offset(w * 0.5f, h * 0.32f),
                    style = Stroke(width = stroke)
                )
                drawArc(
                    color = color,
                    startAngle = 190f,
                    sweepAngle = 160f,
                    useCenter = false,
                    topLeft = Offset(w * 0.16f, h * 0.58f),
                    size = Size(w * 0.68f, h * 0.36f),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun InstructorDashboardScreenPreview() {
    NritahubTheme {
        InstructorDashboardContent(
            uiState = InstructorDashboardUiState(),
            onTabSelect = {},
            onMarkAttendanceClick = {},
            onReviewClick = {},
            onNotificationsClick = {}
        )
    }
}
