package com.simats.nritahub.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.simats.nritahub.ui.components.NrityaCard
import com.simats.nritahub.ui.components.NrityaCarvedPillarRule
import com.simats.nritahub.ui.components.NrityaDancerSilhouette
import com.simats.nritahub.ui.components.NrityaKolamDivider
import com.simats.nritahub.ui.components.NrityaLoadingIndicator
import com.simats.nritahub.ui.components.NrityaMiniTalaAccent
import com.simats.nritahub.ui.components.NrityaMudraBadge
import com.simats.nritahub.ui.components.NrityaPrimaryButton
import com.simats.nritahub.ui.components.NrityaSalangaiBadge
import com.simats.nritahub.ui.components.NrityaSecondaryButton
import com.simats.nritahub.ui.components.NrityaSectionHeader
import com.simats.nritahub.ui.components.NrityaStatusBadge
import com.simats.nritahub.ui.components.NrityaStatusTone
import com.simats.nritahub.ui.components.NrityaTalaRhythmLine
import com.simats.nritahub.ui.components.NrityaTempleCrestBadge
import com.simats.nritahub.ui.components.NrityaTempleGopuramSilhouette
import com.simats.nritahub.ui.components.NrityaTintedCard
import com.simats.nritahub.ui.notifications.NotificationBellButton
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.NrityaShapeTokens
import com.simats.nritahub.ui.theme.NrityaSpacing
import com.simats.nritahub.ui.theme.NrityaTheme

@Composable
fun StudentHomeScreen(
    viewModel: StudentHomeViewModel = remember { StudentHomeViewModel() },
    onNavigateToClassDetails: () -> Unit,
    onNavigateToSadhana: (Int?) -> Unit,
    onNavigateToEvents: () -> Unit,
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToFees: () -> Unit = {},
    onNavigateToAttendance: () -> Unit = {},
    onNavigateToSchedule: () -> Unit = {},
    onNavigateToPractice: () -> Unit = {},
    onNavigateToProgress: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadStudentDashboard()
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text(
                    text = "Log out",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to log out?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                NrityaPrimaryButton(
                    text = "Logout",
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    fillMaxWidth = false,
                    containerColor = NrityaTheme.colors.darkMaroonAccent,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = MaterialTheme.shapes.small,
                    minHeight = NrityaSpacing.compactButtonHeight
                )
            },
            dismissButton = {
                NrityaSecondaryButton(
                    text = "Cancel",
                    onClick = { showLogoutDialog = false },
                    fillMaxWidth = false,
                    shape = MaterialTheme.shapes.small,
                    minHeight = NrityaSpacing.compactButtonHeight
                )
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.medium
        )
    }

    LaunchedEffect(uiState.navigationEvent) {
        when (val event = uiState.navigationEvent) {
            StudentHomeNavigationEvent.ViewClassDetails -> {
                onNavigateToClassDetails()
                viewModel.onNavigationHandled()
            }
            is StudentHomeNavigationEvent.OpenSadhana -> {
                onNavigateToSadhana(event.homeworkId)
                viewModel.onNavigationHandled()
            }
            StudentHomeNavigationEvent.ExploreEvents -> {
                onNavigateToEvents()
                viewModel.onNavigationHandled()
            }
            StudentHomeNavigationEvent.NotificationsClicked -> {
                onNavigateToNotifications()
                viewModel.onNavigationHandled()
            }
            StudentHomeNavigationEvent.None -> {}
        }
    }

    StudentHomeContent(
        uiState = uiState,
        onTabSelect = { tab ->
            when (tab) {
                HomeTab.HOME -> viewModel.onTabSelected(tab)
                HomeTab.SCHEDULE -> onNavigateToSchedule()
                HomeTab.PRACTICE -> onNavigateToPractice()
                HomeTab.PROGRESS -> onNavigateToProgress()
            }
        },
        onViewClassDetailsClick = viewModel::onViewClassDetailsClicked,
        onOpenSadhanaClick = viewModel::onOpenSadhanaClicked,
        onExploreEventsClick = viewModel::onExploreEventsClicked,
        onNotificationsClick = viewModel::onNotificationsClicked,
        onFeesClick = onNavigateToFees,
        onAttendanceClick = onNavigateToAttendance,
        onLogoutClick = { showLogoutDialog = true }
    )
}

@Composable
fun StudentHomeContent(
    uiState: StudentHomeUiState,
    onTabSelect: (HomeTab) -> Unit,
    onViewClassDetailsClick: () -> Unit,
    onOpenSadhanaClick: () -> Unit,
    onExploreEventsClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onFeesClick: () -> Unit,
    onAttendanceClick: () -> Unit,
    onLogoutClick: () -> Unit = {}
) {
    val spacing = NrityaTheme.spacing
    val scheme = MaterialTheme.colorScheme
    val layoutDirection = LocalLayoutDirection.current
    val isLightTheme = scheme.background.luminance() > 0.5f

    Scaffold(
        containerColor = scheme.background,
        bottomBar = {
            StudentHomeBottomBar(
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
            // Top Utility Row: Temple Crest Branding, Notification Bell, Logout
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                NrityaTempleCrestBadge(label = "NRITYAHUB")

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(spacing.minTouchTarget),
                        contentAlignment = Alignment.Center
                    ) {
                        NotificationBellButton(onClick = onNotificationsClick)
                    }

                    Spacer(modifier = Modifier.width(spacing.xs))

                    IconButton(
                        onClick = onLogoutClick,
                        modifier = Modifier
                            .size(spacing.minTouchTarget)
                            .semantics { contentDescription = "Log out" }
                    ) {
                        LogoutGlyph(color = scheme.primary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.sm))

            // Selective Temple Heritage Welcome Area (Bronze Nataraja Emblem + Gopuram Silhouette + Generic Greeting)
            StudentHeritageWelcomeBanner(
                greetingTitle = uiState.title,
                studentInitials = uiState.studentInitials,
                studentTagline = uiState.studentTagline,
                isLightTheme = isLightTheme
            )

            if (uiState.isSadhanaLoading && uiState.scheduleCards.isEmpty()) {
                Spacer(modifier = Modifier.height(spacing.sm))
                NrityaLoadingIndicator(
                    message = "Refreshing dashboard details...",
                    inline = true
                )
            }

            Spacer(modifier = Modifier.height(spacing.sectionGap))

            // Primary Class Schedule Card with Carved-Pillar Rule & Ardhamandi Dancer Silhouette
            StudentScheduleHeroCard(
                badge = uiState.nextClassBadge,
                scheduleCards = uiState.scheduleCards,
                emptyTitle = uiState.nextClassTitle,
                emptyMessage = uiState.scheduleEmptyMessage,
                onViewClassDetailsClick = onViewClassDetailsClick
            )

            Spacer(modifier = Modifier.height(spacing.sectionGap))

            // Quick Actions: Fee Details & Attendance Record
            StudentQuickActionCard(
                title = "Fee Details & Invoices",
                subtitle = uiState.feeSummaryText,
                onClick = onFeesClick,
                leadingIcon = { ReceiptGlyph(color = scheme.primary) }
            )

            Spacer(modifier = Modifier.height(spacing.itemGap))

            StudentQuickActionCard(
                title = "Attendance Record",
                subtitle = uiState.attendanceSummaryText,
                onClick = onAttendanceClick,
                leadingIcon = { AttendanceCalendarGlyph(color = scheme.primary) }
            )

            Spacer(modifier = Modifier.height(spacing.lg))

            // Nattuvangam & Tala Inspired Rhythmic Divider
            NrityaTalaRhythmLine()

            Spacer(modifier = Modifier.height(spacing.lg))

            // Daily Sadhana Section with subtle Salangai-on-relevé motif
            NrityaSectionHeader(
                eyebrow = "Daily Practice",
                title = "Your daily sadhana",
                useEditorialSerif = true,
                trailingContent = { NrityaSalangaiBadge(size = 52.dp) }
            )

            Spacer(modifier = Modifier.height(spacing.md))

            StudentSadhanaCard(
                title = uiState.sadhanaTitle,
                subtitle = uiState.sadhanaSubtitle,
                status = uiState.sadhanaStatus,
                hasHomework = uiState.sadhanaHomeworkId != null,
                onOpenClick = onOpenSadhanaClick
            )

            Spacer(modifier = Modifier.height(spacing.itemGap))

            // Equal-Height Attendance & Practice Stats Grid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(spacing.itemGap)
            ) {
                StudentStatTile(
                    metric = uiState.attendancePercentage,
                    label = uiState.attendanceRatio,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                StudentStatTile(
                    metric = uiState.practiceWeeklyScore,
                    label = uiState.practiceWeeklyLabel,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }

            Spacer(modifier = Modifier.height(spacing.itemGap))

            // Instructor Feedback Note Box
            NrityaTintedCard(
                useWarmAlternate = true,
                contentPadding = PaddingValues(spacing.cardPaddingCompact)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(scheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        FeedbackBubbleGlyph(color = scheme.primary)
                    }
                    Spacer(modifier = Modifier.width(spacing.md))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "INSTRUCTOR GUIDANCE",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.primary
                        )
                        Spacer(modifier = Modifier.height(spacing.xs))
                        Text(
                            text = uiState.instructorFeedback,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            // Kolam Divider framing Cultural Stage Announcements
            NrityaKolamDivider()

            Spacer(modifier = Modifier.height(spacing.lg))

            // Upcoming Events Card (Temple Gold Badge + Mudra Motif)
            NrityaCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StudentGoldPillBadge(
                        text = uiState.upcomingEventsHeading,
                        onTintedSurface = false,
                        isLightTheme = isLightTheme
                    )
                    NrityaMudraBadge()
                }
                Spacer(modifier = Modifier.height(spacing.sm))
                Text(
                    text = uiState.upcomingEventsDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(spacing.md))
                NrityaPrimaryButton(
                    text = "Explore Events",
                    onClick = onExploreEventsClick,
                    fillMaxWidth = false,
                    containerColor = scheme.primaryContainer,
                    contentColor = scheme.onPrimaryContainer,
                    shape = NrityaShapeTokens.ButtonCompact,
                    minHeight = spacing.compactButtonHeight,
                    modifier = Modifier.border(
                        spacing.borderThin,
                        scheme.primary.copy(alpha = if (isLightTheme) 0.35f else 0.45f),
                        NrityaShapeTokens.ButtonCompact
                    )
                )
            }

            Spacer(modifier = Modifier.height(spacing.xl))

            // Accessible Secondary Sign-Out Button
            NrityaSecondaryButton(
                text = "Log out",
                onClick = onLogoutClick,
                contentColor = scheme.onPrimaryContainer,
                borderColor = scheme.primary.copy(alpha = if (isLightTheme) 0.45f else 0.55f)
            )

            Spacer(modifier = Modifier.height(spacing.sm))
        }
    }
}

@Composable
private fun StudentHeritageWelcomeBanner(
    greetingTitle: String,
    studentInitials: String,
    studentTagline: String,
    isLightTheme: Boolean
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing
    val extended = NrityaTheme.colors
    val displayTagline = remember(studentTagline) { formatStudentIdentityTagline(studentTagline) }

    NrityaCard(
        containerColor = extended.warmSurface,
        borderColor = extended.goldAccent.copy(alpha = if (isLightTheme) 0.45f else 0.35f),
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Visible temple gopuram silhouette positioned delicately behind trailing edge
            NrityaTempleGopuramSilhouette(
                tint = extended.goldAccent.copy(alpha = if (isLightTheme) 0.21f else 0.24f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = spacing.md, top = spacing.xs)
                    .size(width = 86.dp, height = 92.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.lg)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "CLASSICAL ACADEMY",
                        style = MaterialTheme.typography.labelSmall,
                        color = extended.onGoldContainer
                    )
                    Spacer(modifier = Modifier.height(spacing.xs))
                    Text(
                        text = greetingTitle,
                        style = MaterialTheme.typography.displayMedium,
                        color = scheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(spacing.md))
                HorizontalDivider(
                    color = extended.cardBorder,
                    thickness = spacing.borderThin
                )
                Spacer(modifier = Modifier.height(spacing.md))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(scheme.primaryContainer)
                            .border(spacing.borderThin, extended.goldAccent.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = studentInitials,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.width(spacing.sm))
                    Text(
                        text = displayTagline,
                        style = MaterialTheme.typography.titleSmall,
                        color = scheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentHomeBottomBar(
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

/**
 * Removes duplicated dance-style prefixes when a batch name already embeds the style
 * (e.g. "Bharatanatyam · Bharatanatyam - Foundation F1" -> "Bharatanatyam · Foundation F1").
 */
private fun formatStudentIdentityTagline(rawTagline: String): String {
    val parts = rawTagline.split("·").map { it.trim() }.filter { it.isNotBlank() }
    if (parts.size < 2) return rawTagline
    val style = parts.first()
    val cleanedBatches = parts.drop(1).joinToString(" · ")
        .split(",")
        .map { item ->
            val trimmed = item.trim()
            if (trimmed.startsWith(style, ignoreCase = true) && trimmed.length > style.length) {
                val remainder = trimmed.drop(style.length).trimStart(' ', '-', '\u2013', ':', '\u00B7')
                remainder.ifBlank { trimmed }
            } else {
                trimmed
            }
        }
        .filter { it.isNotBlank() }
        .joinToString(", ")

    return if (cleanedBatches.isBlank() || cleanedBatches.equals(style, ignoreCase = true)) {
        style
    } else {
        "$style \u00B7 $cleanedBatches"
    }
}

/**
 * Prevents short trailing batch codes (e.g. "F1", "B2") from wrapping onto an orphan line.
 */
private fun formatBalancedBatchTitle(batchName: String): String {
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

@Composable
private fun StudentGoldPillBadge(
    text: String,
    onTintedSurface: Boolean,
    isLightTheme: Boolean
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val containerColor = if (isLightTheme && onTintedSurface) scheme.surface else extended.goldContainer
    val borderColor = extended.goldAccent.copy(alpha = if (isLightTheme) 0.75f else 0.5f)

    Box(
        modifier = Modifier
            .clip(NrityaShapeTokens.Badge)
            .background(containerColor)
            .border(NrityaSpacing.borderThin, borderColor, NrityaShapeTokens.Badge)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = extended.onGoldContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StudentScheduleHeroCard(
    badge: String,
    scheduleCards: List<StudentScheduleCardItem>,
    emptyTitle: String,
    emptyMessage: String,
    onViewClassDetailsClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing
    val extended = NrityaTheme.colors
    val isLightTheme = scheme.background.luminance() > 0.5f

    NrityaCard(
        containerColor = scheme.surfaceVariant,
        borderColor = extended.goldAccent.copy(alpha = if (isLightTheme) 0.45f else 0.3f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                StudentGoldPillBadge(
                    text = badge,
                    onTintedSurface = true,
                    isLightTheme = isLightTheme
                )
                if (scheduleCards.size > 1) {
                    Text(
                        text = "${scheduleCards.size} Batches",
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onPrimaryContainer
                    )
                }
            }

            // Lightweight Ardhamandi Bharatanatyam silhouette accent
            NrityaDancerSilhouette(
                color = scheme.onPrimaryContainer.copy(alpha = 0.72f),
                modifier = Modifier.size(38.dp)
            )
        }

        Spacer(modifier = Modifier.height(spacing.md))

        if (scheduleCards.isEmpty()) {
            Text(
                text = emptyTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = scheme.onPrimaryContainer
            )
            if (emptyMessage.isNotBlank()) {
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.secondary
                )
            }
        } else {
            scheduleCards.forEachIndexed { index, schedule ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    NrityaCarvedPillarRule(
                        modifier = Modifier.padding(top = spacing.xxs)
                    )
                    Spacer(modifier = Modifier.width(spacing.sm))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = formatBalancedBatchTitle(schedule.batchName),
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = scheme.onPrimaryContainer
                        )

                        if (schedule.classDaysText.isNotBlank()) {
                            Spacer(modifier = Modifier.height(spacing.xs))
                            Text(
                                text = schedule.classDaysText,
                                style = MaterialTheme.typography.titleSmall,
                                color = scheme.onPrimaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (schedule.timingText.isNotBlank()) {
                            Spacer(modifier = Modifier.height(spacing.xxs))
                            Text(
                                text = schedule.timingText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = scheme.onPrimaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        val metaParts = listOf(schedule.studioText, schedule.instructorText)
                            .filter { it.isNotBlank() }
                        if (metaParts.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(spacing.xs))
                            metaParts.forEach { detail ->
                                Text(
                                    text = detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.secondary
                                )
                            }
                        }
                    }
                }

                if (index < scheduleCards.size - 1) {
                    Spacer(modifier = Modifier.height(spacing.md))
                    HorizontalDivider(color = extended.cardBorder, thickness = spacing.borderThin)
                    Spacer(modifier = Modifier.height(spacing.md))
                }
            }
        }

        Spacer(modifier = Modifier.height(spacing.lg))

        NrityaPrimaryButton(
            text = "View class details",
            onClick = onViewClassDetailsClick,
            containerColor = extended.darkMaroonAccent,
            contentColor = scheme.onPrimary
        )
    }
}

@Composable
private fun StudentQuickActionCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    leadingIcon: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing
    val extended = NrityaTheme.colors

    NrityaCard(
        onClick = onClick,
        contentPadding = PaddingValues(spacing.cardPaddingCompact)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = spacing.minTouchTarget),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(scheme.primaryContainer)
                        .border(spacing.borderThin, extended.goldAccent.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    leadingIcon()
                }
                Spacer(modifier = Modifier.width(spacing.md))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = scheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(spacing.xxs))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(spacing.sm))
            ChevronRightGlyph(color = scheme.primary)
        }
    }
}

@Composable
private fun StudentSadhanaCard(
    title: String,
    subtitle: String,
    status: String?,
    hasHomework: Boolean,
    onOpenClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing

    val statusTone = when (status?.trim()?.lowercase()) {
        "reviewed", "completed", "approved" -> NrityaStatusTone.Success
        "submitted", "pending" -> NrityaStatusTone.Warning
        else -> NrityaStatusTone.Plum
    }

    NrityaCard(
        onClick = if (hasHomework) onOpenClick else null,
        contentPadding = PaddingValues(spacing.cardPaddingCompact)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (!status.isNullOrBlank()) {
                    NrityaStatusBadge(
                        text = status.replaceFirstChar { it.uppercase() },
                        tone = statusTone,
                        bordered = true
                    )
                    Spacer(modifier = Modifier.height(spacing.xs))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface
                )
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }

            if (hasHomework) {
                Spacer(modifier = Modifier.width(spacing.sm))
                val isLightTheme = scheme.background.luminance() > 0.5f
                NrityaPrimaryButton(
                    text = "Open",
                    onClick = onOpenClick,
                    fillMaxWidth = false,
                    containerColor = scheme.primaryContainer,
                    contentColor = scheme.onPrimaryContainer,
                    shape = NrityaShapeTokens.ButtonCompact,
                    minHeight = spacing.compactButtonHeight,
                    modifier = Modifier.border(
                        spacing.borderThin,
                        scheme.primary.copy(alpha = if (isLightTheme) 0.35f else 0.45f),
                        NrityaShapeTokens.ButtonCompact
                    )
                )
            }
        }
    }
}

@Composable
private fun StudentStatTile(
    metric: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing

    NrityaCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(spacing.cardPaddingCompact)
    ) {
        NrityaMiniTalaAccent()
        Spacer(modifier = Modifier.height(spacing.sm))
        Text(
            text = metric,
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
private fun LogoutGlyph(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.6.dp.toPx()
        drawPath(
            path = Path().apply {
                moveTo(w * 0.55f, h * 0.15f)
                lineTo(w * 0.15f, h * 0.15f)
                lineTo(w * 0.15f, h * 0.85f)
                lineTo(w * 0.55f, h * 0.85f)
            },
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        drawLine(color = color, start = Offset(w * 0.35f, h * 0.5f), end = Offset(w * 0.95f, h * 0.5f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color = color, start = Offset(w * 0.7f, h * 0.25f), end = Offset(w * 0.95f, h * 0.5f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color = color, start = Offset(w * 0.7f, h * 0.75f), end = Offset(w * 0.95f, h * 0.5f), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Composable
private fun ReceiptGlyph(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        drawPath(
            path = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(0f, h * 0.1f, w, h * 0.9f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                )
            },
            color = color,
            style = Stroke(width = 1.5.dp.toPx())
        )
        drawLine(color = color, start = Offset(w * 0.25f, h * 0.35f), end = Offset(w * 0.75f, h * 0.35f), strokeWidth = 1.5.dp.toPx())
        drawLine(color = color, start = Offset(w * 0.25f, h * 0.65f), end = Offset(w * 0.55f, h * 0.65f), strokeWidth = 1.5.dp.toPx())
    }
}

@Composable
private fun AttendanceCalendarGlyph(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        drawPath(
            path = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(0f, h * 0.2f, w, h),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                )
            },
            color = color,
            style = Stroke(width = 1.5.dp.toPx())
        )
        drawLine(color = color, start = Offset(w * 0.3f, 0f), end = Offset(w * 0.3f, h * 0.3f), strokeWidth = 1.5.dp.toPx())
        drawLine(color = color, start = Offset(w * 0.7f, 0f), end = Offset(w * 0.7f, h * 0.3f), strokeWidth = 1.5.dp.toPx())
    }
}

@Composable
private fun FeedbackBubbleGlyph(color: Color) {
    Canvas(modifier = Modifier.size(15.dp)) {
        val w = size.width
        val h = size.height
        drawPath(
            path = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(0f, 0f, w, h * 0.75f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                )
                moveTo(w * 0.2f, h * 0.75f)
                lineTo(w * 0.1f, h)
                lineTo(w * 0.4f, h * 0.75f)
            },
            color = color,
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}

@Composable
private fun ChevronRightGlyph(color: Color) {
    Canvas(modifier = Modifier.size(12.dp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.8.dp.toPx()
        drawLine(color = color, start = Offset(w * 0.25f, 0f), end = Offset(w * 0.75f, h / 2), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color = color, start = Offset(w * 0.75f, h / 2), end = Offset(w * 0.25f, h), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Composable
fun TabIcon(tab: HomeTab, color: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height

        when (tab) {
            HomeTab.HOME -> {
                drawPath(
                    path = Path().apply {
                        moveTo(w * 0.5f, 0f)
                        lineTo(w, h * 0.45f)
                        lineTo(w * 0.85f, h * 0.45f)
                        lineTo(w * 0.85f, h)
                        lineTo(w * 0.15f, h)
                        lineTo(w * 0.15f, h * 0.45f)
                        lineTo(0f, h * 0.45f)
                        close()
                    },
                    color = color,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
            HomeTab.SCHEDULE -> {
                drawPath(
                    path = Path().apply {
                        addRoundRect(
                            RoundRect(
                                rect = Rect(0f, h * 0.2f, w, h),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                        )
                    },
                    color = color,
                    style = Stroke(width = 1.5.dp.toPx())
                )
                drawLine(color = color, start = Offset(w * 0.3f, 0f), end = Offset(w * 0.3f, h * 0.3f), strokeWidth = 1.5.dp.toPx())
                drawLine(color = color, start = Offset(w * 0.7f, 0f), end = Offset(w * 0.7f, h * 0.3f), strokeWidth = 1.5.dp.toPx())
            }
            HomeTab.PRACTICE -> {
                drawCircle(color = color, radius = size.width / 2, style = Stroke(width = 1.5.dp.toPx()))
                drawPath(
                    path = Path().apply {
                        moveTo(w * 0.4f, h * 0.3f)
                        lineTo(w * 0.7f, h * 0.5f)
                        lineTo(w * 0.4f, h * 0.7f)
                        close()
                    },
                    color = color
                )
            }
            HomeTab.PROGRESS -> {
                drawLine(color = color, start = Offset(0f, h), end = Offset(w, h), strokeWidth = 1.5.dp.toPx())
                drawLine(color = color, start = Offset(w * 0.2f, h), end = Offset(w * 0.2f, h * 0.6f), strokeWidth = 2.5.dp.toPx())
                drawLine(color = color, start = Offset(w * 0.5f, h), end = Offset(w * 0.5f, h * 0.3f), strokeWidth = 2.5.dp.toPx())
                drawLine(color = color, start = Offset(w * 0.8f, h), end = Offset(w * 0.8f, h * 0.1f), strokeWidth = 2.5.dp.toPx())
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StudentHomeScreenPreview() {
    NritahubTheme {
        StudentHomeContent(
            uiState = StudentHomeUiState(),
            onTabSelect = {},
            onViewClassDetailsClick = {},
            onOpenSadhanaClick = {},
            onExploreEventsClick = {},
            onNotificationsClick = {},
            onFeesClick = {},
            onAttendanceClick = {},
            onLogoutClick = {}
        )
    }
}
