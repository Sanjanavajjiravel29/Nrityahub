package com.simats.nritahub.ui.admin

import android.content.res.Configuration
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
import com.simats.nritahub.ui.components.NrityaFeedbackBanner
import com.simats.nritahub.ui.components.NrityaMiniTalaAccent
import com.simats.nritahub.ui.components.NrityaMudraBadge
import com.simats.nritahub.ui.components.NrityaMudraKind
import com.simats.nritahub.ui.components.NrityaRefreshIconButton
import com.simats.nritahub.ui.components.NrityaSecondaryButton
import com.simats.nritahub.ui.components.NrityaSectionHeader
import com.simats.nritahub.ui.components.NrityaStatusBadge
import com.simats.nritahub.ui.components.NrityaStatusTone
import com.simats.nritahub.ui.components.NrityaTalaRhythmLine
import com.simats.nritahub.ui.components.NrityaTempleCrestBadge
import com.simats.nritahub.ui.components.NrityaTempleGopuramSilhouette
import com.simats.nritahub.ui.components.NrityaTintedCard
import com.simats.nritahub.ui.notifications.NotificationBellButton
import com.simats.nritahub.ui.theme.NrityaShapeTokens
import com.simats.nritahub.ui.theme.NrityaTheme
import com.simats.nritahub.ui.theme.NritahubTheme

@Composable
fun AdministratorDashboardScreen(
    viewModel: AdministratorDashboardViewModel = remember { AdministratorDashboardViewModel() },
    onNavigateToPrograms: () -> Unit = {},
    onNavigateToFees: () -> Unit = {},
    onNavigateToSchedule: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToBatches: () -> Unit = {},
    onNavigateToAttendance: () -> Unit = {},
    onNavigateToReferenceLibrary: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchDashboardStats()
    }

    LaunchedEffect(uiState.navigationEvent) {
        when (val event = uiState.navigationEvent) {
            AdministratorDashboardNavigationEvent.ManageCollections -> {
                onNavigateToFees()
                viewModel.onNavigationHandled()
            }
            AdministratorDashboardNavigationEvent.ManageSchedules -> {
                onNavigateToBatches()
                viewModel.onNavigationHandled()
            }
            AdministratorDashboardNavigationEvent.PublishProgramClicked -> {
                onNavigateToPrograms()
                viewModel.onNavigationHandled()
            }
            AdministratorDashboardNavigationEvent.TimetableClicked -> {
                onNavigateToSchedule()
                viewModel.onNavigationHandled()
            }
            is AdministratorDashboardNavigationEvent.AttentionItemClicked -> {
                when (event.actionType) {
                    "reference_library", "nav_references" -> onNavigateToReferenceLibrary()
                    "credentials", "nav_page_30", "batches", "create_student", "create_staff", "manage_rosters" -> onNavigateToBatches()
                    "nav_page_31", "fees", "calculate_salary", "overdue_fees" -> onNavigateToFees()
                    "nav_page_32", "admin_profile" -> onNavigateToProfile()
                    "nav_schedule", "schedule" -> onNavigateToSchedule()
                    "attendance" -> onNavigateToAttendance()
                    "add_announcement", "announcement" -> onNavigateToPrograms()
                    else -> {}
                }
                viewModel.onNavigationHandled()
            }
            AdministratorDashboardNavigationEvent.NavigateBack -> {
                viewModel.onNavigationHandled()
            }
            AdministratorDashboardNavigationEvent.None -> {}
        }
    }

    AdministratorDashboardContent(
        uiState = uiState,
        onTabSelect = { tab ->
            when (tab) {
                AdminTab.OVERVIEW -> viewModel.onTabSelected(tab)
                AdminTab.BATCHES -> onNavigateToBatches()
                AdminTab.FEES -> onNavigateToFees()
                AdminTab.PROFILE -> onNavigateToProfile()
            }
        },
        onManageCollectionsClick = viewModel::onManageCollectionsClicked,
        onManageSchedulesClick = viewModel::onManageSchedulesClicked,
        onAttentionItemClick = viewModel::onAttentionItemClicked,
        onRefreshClick = viewModel::fetchDashboardStats,
        onNotificationsClick = onNavigateToNotifications
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdministratorDashboardContent(
    uiState: AdministratorDashboardUiState,
    onTabSelect: (AdminTab) -> Unit,
    onManageCollectionsClick: () -> Unit,
    onManageSchedulesClick: () -> Unit,
    onAttentionItemClick: (String) -> Unit,
    onRefreshClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {}
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing
    val layoutDirection = LocalLayoutDirection.current
    val isLightTheme = scheme.background.luminance() > 0.5f

    Scaffold(
        containerColor = scheme.background,
        bottomBar = {
            AdminBottomNavigationBar(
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
            // Top Utility Row: Temple Crest Branding, Notification Bell, Refresh
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NrityaTempleCrestBadge(label = "NRITYAHUB ADMIN")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NotificationBellButton(onClick = onNotificationsClick)
                    NrityaRefreshIconButton(
                        onClick = onRefreshClick,
                        contentDescriptionText = "Refresh overview"
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.sm))

            // Heritage Academy Overview Header Card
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
                                    text = "ACADEMY GOVERNANCE · OVERVIEW",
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
                                kind = NrityaMudraKind.ALAPADMA,
                                size = 50.dp
                            )
                        }

                        Spacer(modifier = Modifier.height(spacing.sm))

                        Text(
                            text = uiState.academyAndDateText,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = extended.onGoldContainer
                        )

                        Spacer(modifier = Modifier.height(spacing.sm))
                        NrityaTalaRhythmLine()
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.md))

            if (uiState.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = scheme.primary,
                    trackColor = scheme.primaryContainer
                )
                Spacer(modifier = Modifier.height(spacing.sm))
            }

            if (uiState.errorMessage != null) {
                NrityaFeedbackBanner(
                    message = uiState.errorMessage,
                    tone = NrityaStatusTone.Error,
                    actionLabel = "Retry",
                    onActionClick = onRefreshClick
                )
                Spacer(modifier = Modifier.height(spacing.md))
            }

            // Summary Stats Grid (2x2 uniform cards)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                val enrollmentSubtitle = if (uiState.batchEnrollmentsCount != "--") {
                    "${uiState.batchEnrollmentsCount} batch enrollments"
                } else {
                    "Active accounts"
                }
                val staffSubtitle = if (uiState.activeInstructorsCount != "--") {
                    "${uiState.activeInstructorsCount} instructors"
                } else {
                    "Active staff"
                }

                // Row 1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    DashboardStatCard(
                        value = uiState.enrolledStudentsCount,
                        label = "Enrolled students",
                        helper = enrollmentSubtitle,
                        modifier = Modifier.weight(1f),
                        onClick = { onAttentionItemClick("nav_page_30") }
                    )
                    DashboardStatCard(
                        value = uiState.activeBatchesCount,
                        label = "Active batches",
                        helper = "Academy timetable",
                        modifier = Modifier.weight(1f),
                        onClick = onManageSchedulesClick
                    )
                }

                // Row 2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    DashboardStatCard(
                        value = uiState.activeStaffCount,
                        label = "Active staff",
                        helper = staffSubtitle,
                        modifier = Modifier.weight(1f),
                        onClick = { onAttentionItemClick("nav_page_30") }
                    )
                    DashboardStatCard(
                        value = uiState.calculatedSalaryTotal,
                        label = "Staff salary payroll",
                        helper = "${uiState.payrollPeriodLabel} · Instructor payroll",
                        modifier = Modifier.weight(1f),
                        onClick = onManageCollectionsClick
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            // Fee Collection Summary Card
            NrityaTintedCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.feeCollectionTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(spacing.xs))
                    NrityaStatusBadge(
                        text = uiState.feePercentageText,
                        tone = NrityaStatusTone.Plum,
                        bordered = true
                    )
                }

                Spacer(modifier = Modifier.height(spacing.xs))

                Text(
                    text = uiState.totalCollectedAmount,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onPrimaryContainer
                )

                Spacer(modifier = Modifier.height(spacing.xxs))

                Text(
                    text = uiState.totalBilledText,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(spacing.md))

                LinearProgressIndicator(
                    progress = { uiState.collectionProgress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = scheme.primary,
                    trackColor = extended.warmSurface
                )

                Spacer(modifier = Modifier.height(spacing.sm))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(spacing.xxs),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.pendingAmountText,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onPrimaryContainer
                    )
                    Text(
                        text = uiState.overdueAmountText,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = extended.error,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Spacer(modifier = Modifier.height(spacing.md))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .clip(NrityaShapeTokens.Pill)
                        .clickable { onManageCollectionsClick() }
                        .padding(end = spacing.sm)
                ) {
                    Text(
                        text = "Manage collections",
                        style = MaterialTheme.typography.labelLarge,
                        color = scheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Canvas(modifier = Modifier.size(12.dp)) {
                        val w = size.width
                        val h = size.height
                        val stroke = 1.6.dp.toPx()
                        drawLine(color = scheme.primary, start = Offset(0f, h / 2), end = Offset(w, h / 2), strokeWidth = stroke, cap = StrokeCap.Round)
                        drawLine(color = scheme.primary, start = Offset(w * 0.6f, h * 0.2f), end = Offset(w, h / 2), strokeWidth = stroke, cap = StrokeCap.Round)
                        drawLine(color = scheme.primary, start = Offset(w * 0.6f, h * 0.8f), end = Offset(w, h / 2), strokeWidth = stroke, cap = StrokeCap.Round)
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.xl))

            // Quick Controls Section
            NrityaSectionHeader(
                title = uiState.attentionTitle,
                useEditorialSerif = true,
                trailingContent = { NrityaMiniTalaAccent() }
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            NrityaCard(contentPadding = PaddingValues(0.dp)) {
                uiState.attentionItems.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                            .clickable { onAttentionItemClick(item.actionType) }
                            .padding(horizontal = spacing.md, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.width(spacing.sm))

                        Canvas(modifier = Modifier.size(12.dp)) {
                            val w = size.width
                            val h = size.height
                            val stroke = 1.6.dp.toPx()
                            drawLine(color = scheme.primary, start = Offset(0f, 0f), end = Offset(w, h / 2), strokeWidth = stroke, cap = StrokeCap.Round)
                            drawLine(color = scheme.primary, start = Offset(w, h / 2), end = Offset(0f, h), strokeWidth = stroke, cap = StrokeCap.Round)
                        }
                    }

                    if (index < uiState.attentionItems.size - 1) {
                        HorizontalDivider(
                            color = extended.cardBorder,
                            thickness = 1.dp,
                            modifier = Modifier.padding(horizontal = spacing.md)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.md))

            // Manage batches & schedules button
            NrityaSecondaryButton(
                text = "Manage batches & rosters",
                onClick = onManageSchedulesClick
            )

            Spacer(modifier = Modifier.height(spacing.md))

            // Latest Program Notice Box (clickable to manage/publish programs)
            NrityaTintedCard(
                onClick = { onAttentionItemClick("add_announcement") },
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
                        Canvas(modifier = Modifier.size(14.dp)) {
                            val w = size.width
                            val h = size.height
                            drawPath(
                                path = Path().apply {
                                    moveTo(0f, h * 0.35f)
                                    lineTo(w * 0.4f, h * 0.35f)
                                    lineTo(w * 0.85f, 0f)
                                    lineTo(w * 0.85f, h)
                                    lineTo(w * 0.4f, h * 0.65f)
                                    lineTo(0f, h * 0.65f)
                                    close()
                                },
                                color = scheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(spacing.sm))

                    Text(
                        text = uiState.recitalNotice,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = scheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardStatCard(
    value: String,
    label: String,
    helper: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing

    NrityaCard(
        onClick = onClick,
        shape = NrityaShapeTokens.CardNested,
        contentPadding = PaddingValues(spacing.md),
        modifier = modifier.defaultMinSize(minHeight = 104.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = scheme.onSurface,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = scheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = helper,
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant
        )
    }
}

@Composable
fun AdminTabIcon(tab: AdminTab, color: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.6.dp.toPx()

        when (tab) {
            AdminTab.OVERVIEW -> {
                drawRect(color = color, topLeft = Offset(0f, 0f), size = Size(w * 0.42f, h * 0.42f), style = Stroke(width = stroke))
                drawRect(color = color, topLeft = Offset(w * 0.58f, 0f), size = Size(w * 0.42f, h * 0.42f), style = Stroke(width = stroke))
                drawRect(color = color, topLeft = Offset(0f, h * 0.58f), size = Size(w * 0.42f, h * 0.42f), style = Stroke(width = stroke))
                drawRect(color = color, topLeft = Offset(w * 0.58f, h * 0.58f), size = Size(w * 0.42f, h * 0.42f), style = Stroke(width = stroke))
            }
            AdminTab.BATCHES -> {
                drawCircle(color = color, radius = w * 0.2f, center = Offset(w * 0.34f, h * 0.34f), style = Stroke(width = stroke))
                drawCircle(color = color, radius = w * 0.2f, center = Offset(w * 0.68f, h * 0.34f), style = Stroke(width = stroke))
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
            AdminTab.FEES -> {
                drawPath(
                    path = Path().apply {
                        addRoundRect(
                            RoundRect(
                                rect = Rect(w * 0.06f, h * 0.16f, w * 0.94f, h * 0.84f),
                                cornerRadius = CornerRadius(4f, 4f)
                            )
                        )
                    },
                    color = color,
                    style = Stroke(width = stroke)
                )
                drawLine(color = color, start = Offset(w * 0.06f, h * 0.42f), end = Offset(w * 0.94f, h * 0.42f), strokeWidth = stroke)
            }
            AdminTab.PROFILE -> {
                drawCircle(color = color, radius = w * 0.22f, center = Offset(w * 0.5f, h * 0.32f), style = Stroke(width = stroke))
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
fun AdministratorDashboardScreenPreview() {
    NritahubTheme {
        AdministratorDashboardContent(
            uiState = AdministratorDashboardUiState(),
            onTabSelect = {},
            onManageCollectionsClick = {},
            onManageSchedulesClick = {},
            onAttentionItemClick = {}
        )
    }
}
