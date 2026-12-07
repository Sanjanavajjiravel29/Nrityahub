package com.simats.nritahub.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.nritahub.ui.notifications.NotificationBellButton
import com.simats.nritahub.ui.theme.CardBackground
import com.simats.nritahub.ui.theme.CardBorder
import com.simats.nritahub.ui.theme.CreamBackground
import com.simats.nritahub.ui.theme.DarkMaroonText
import com.simats.nritahub.ui.theme.DeepPlum
import com.simats.nritahub.ui.theme.MediumMaroonText
import com.simats.nritahub.ui.theme.MutedBodyText
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.SoftLavenderBadge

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
    Scaffold(
        containerColor = CreamBackground,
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
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            // Academy Overview Header (consistent typography, no squeezed badge or "Admin Control Panel")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uiState.title,
                        style = adminTextStyle(
                            fontSize = 28.sp,
                            lineHeight = 34.sp,
                            color = DarkMaroonText,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = uiState.academyAndDateText,
                        style = adminTextStyle(
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = MediumMaroonText,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    NotificationBellButton(onClick = onNotificationsClick)

                    Spacer(modifier = Modifier.width(4.dp))

                    IconButton(
                        onClick = onRefreshClick,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Text(
                            text = "↻",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepPlum
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (uiState.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = DeepPlum,
                    trackColor = SoftLavenderBadge
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (uiState.errorMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFBEBEB)),
                    border = BorderStroke(1.dp, Color(0xFFE57373))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            style = adminTextStyle(
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = Color(0xFFB71C1C)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Retry",
                            style = adminTextStyle(
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = DeepPlum,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.clickable { onRefreshClick() }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Summary Stats Grid (2x2 uniform cards)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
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

            Spacer(modifier = Modifier.height(18.dp))

            // Fee Collection Summary Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SoftLavenderBadge),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.feeCollectionTitle,
                            style = adminTextStyle(
                                fontSize = 14.sp,
                                lineHeight = 19.sp,
                                color = DarkMaroonText,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = uiState.feePercentageText,
                            style = adminTextStyle(
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = DeepPlum,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = uiState.totalCollectedAmount,
                        style = adminTextStyle(
                            fontSize = 28.sp,
                            lineHeight = 34.sp,
                            color = DarkMaroonText,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = uiState.totalBilledText,
                        style = adminTextStyle(
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MutedBodyText
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Progress Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFE8DDE3))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(uiState.collectionProgress)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(DeepPlum)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.pendingAmountText,
                            style = adminTextStyle(
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = DarkMaroonText,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = uiState.overdueAmountText,
                            style = adminTextStyle(
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = Color(0xFF944242),
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onManageCollectionsClick() }
                    ) {
                        Text(
                            text = "Manage collections",
                            style = adminTextStyle(
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = DeepPlum,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Canvas(modifier = Modifier.size(12.dp)) {
                            val w = size.width
                            val h = size.height
                            val stroke = 1.5.dp.toPx()
                            drawLine(color = DeepPlum, start = Offset(0f, h / 2), end = Offset(w, h / 2), strokeWidth = stroke, cap = StrokeCap.Round)
                            drawLine(color = DeepPlum, start = Offset(w * 0.6f, h * 0.2f), end = Offset(w, h / 2), strokeWidth = stroke, cap = StrokeCap.Round)
                            drawLine(color = DeepPlum, start = Offset(w * 0.6f, h * 0.8f), end = Offset(w, h / 2), strokeWidth = stroke, cap = StrokeCap.Round)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Quick Controls Section
            Text(
                text = uiState.attentionTitle,
                style = adminTextStyle(
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
                    color = DarkMaroonText,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    uiState.attentionItems.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onAttentionItemClick(item.actionType) }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = adminTextStyle(
                                        fontSize = 14.sp,
                                        lineHeight = 19.sp,
                                        color = DarkMaroonText,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = item.subtitle,
                                    style = adminTextStyle(
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        color = MutedBodyText
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Canvas(modifier = Modifier.size(12.dp)) {
                                val w = size.width
                                val h = size.height
                                val stroke = 1.5.dp.toPx()
                                drawLine(color = DeepPlum, start = Offset(0f, 0f), end = Offset(w, h / 2), strokeWidth = stroke, cap = StrokeCap.Round)
                                drawLine(color = DeepPlum, start = Offset(w, h / 2), end = Offset(0f, h), strokeWidth = stroke, cap = StrokeCap.Round)
                            }
                        }

                        if (index < uiState.attentionItems.size - 1) {
                            HorizontalDivider(
                                color = CardBorder,
                                thickness = 1.dp,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Manage batches & schedules button
            OutlinedButton(
                onClick = onManageSchedulesClick,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CardBackground,
                    contentColor = DeepPlum
                ),
                border = BorderStroke(1.dp, CardBorder),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Manage batches & rosters",
                        style = adminTextStyle(
                            fontSize = 14.sp,
                            lineHeight = 18.sp,
                            color = DeepPlum,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Canvas(modifier = Modifier.size(14.dp)) {
                        val w = size.width
                        val h = size.height
                        drawPath(
                            path = Path().apply {
                                addRoundRect(
                                    RoundRect(
                                        rect = Rect(0f, h * 0.2f, w, h),
                                        cornerRadius = CornerRadius(3f, 3f)
                                    )
                                )
                            },
                            color = DeepPlum,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                        drawLine(color = DeepPlum, start = Offset(w * 0.3f, 0f), end = Offset(w * 0.3f, h * 0.3f), strokeWidth = 1.5.dp.toPx())
                        drawLine(color = DeepPlum, start = Offset(w * 0.7f, 0f), end = Offset(w * 0.7f, h * 0.3f), strokeWidth = 1.5.dp.toPx())
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Latest Program Notice Box (clickable to manage/publish programs)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SoftLavenderBadge),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAttentionItemClick("add_announcement") }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(CardBackground),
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
                                color = DeepPlum
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = uiState.recitalNotice,
                        style = adminTextStyle(
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = DeepPlum,
                            fontWeight = FontWeight.Medium
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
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
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, CardBorder),
        modifier = modifier
            .defaultMinSize(minHeight = 104.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = value,
                style = adminTextStyle(
                    fontSize = 23.sp,
                    lineHeight = 28.sp,
                    color = DarkMaroonText,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = adminTextStyle(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = DarkMaroonText,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = helper,
                style = adminTextStyle(
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    color = MutedBodyText
                )
            )
        }
    }
}

@Composable
fun AdminTabIcon(tab: AdminTab, color: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height

        when (tab) {
            AdminTab.OVERVIEW -> {
                drawRect(color = color, topLeft = Offset(0f, 0f), size = Size(w * 0.42f, h * 0.42f), style = Stroke(width = 1.5.dp.toPx()))
                drawRect(color = color, topLeft = Offset(w * 0.58f, 0f), size = Size(w * 0.42f, h * 0.42f), style = Stroke(width = 1.5.dp.toPx()))
                drawRect(color = color, topLeft = Offset(0f, h * 0.58f), size = Size(w * 0.42f, h * 0.42f), style = Stroke(width = 1.5.dp.toPx()))
                drawRect(color = color, topLeft = Offset(w * 0.58f, h * 0.58f), size = Size(w * 0.42f, h * 0.42f), style = Stroke(width = 1.5.dp.toPx()))
            }
            AdminTab.BATCHES -> {
                drawCircle(color = color, radius = w * 0.2f, center = Offset(w * 0.35f, h * 0.3f), style = Stroke(width = 1.5.dp.toPx()))
                drawCircle(color = color, radius = w * 0.2f, center = Offset(w * 0.7f, h * 0.3f), style = Stroke(width = 1.5.dp.toPx()))
            }
            AdminTab.FEES -> {
                drawPath(
                    path = Path().apply {
                        addRoundRect(
                            RoundRect(
                                rect = Rect(0f, h * 0.15f, w, h * 0.85f),
                                cornerRadius = CornerRadius(4f, 4f)
                            )
                        )
                    },
                    color = color,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
            AdminTab.PROFILE -> {
                drawCircle(color = color, radius = w * 0.25f, center = Offset(w * 0.5f, h * 0.3f), style = Stroke(width = 1.5.dp.toPx()))
            }
        }
    }
}

@Preview(showBackground = true)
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
