package com.simats.nritahub.ui.feemanagement

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.nritahub.ui.admin.AdminBackButton
import com.simats.nritahub.ui.admin.AdminBottomNavigationBar
import com.simats.nritahub.ui.admin.AdminTab
import com.simats.nritahub.ui.admin.adminTextStyle
import com.simats.nritahub.ui.theme.CardBackground
import com.simats.nritahub.ui.theme.CardBorder
import com.simats.nritahub.ui.theme.CreamBackground
import com.simats.nritahub.ui.theme.DarkMaroonText
import com.simats.nritahub.ui.theme.DeepPlum
import com.simats.nritahub.ui.theme.MutedBodyText
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.SoftLavenderBadge

@Composable
fun FeeManagementScreen(
    viewModel: FeeManagementViewModel = remember { FeeManagementViewModel() },
    onNavigateToOverview: () -> Unit,
    onNavigateToBatches: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchFees()
    }

    LaunchedEffect(uiState.navigationEvent) {
        when (uiState.navigationEvent) {
            FeeManagementNavigationEvent.NavigateToOverview,
            FeeManagementNavigationEvent.NavigateBack -> {
                onNavigateToOverview()
                viewModel.onNavigationHandled()
            }
            FeeManagementNavigationEvent.NavigateToBatches -> {
                onNavigateToBatches()
                viewModel.onNavigationHandled()
            }
            FeeManagementNavigationEvent.NavigateToProfile -> {
                onNavigateToProfile()
                viewModel.onNavigationHandled()
            }
            FeeManagementNavigationEvent.None -> {}
        }
    }

    FeeManagementContent(
        uiState = uiState,
        onFeeViewModeSelect = viewModel::onFeeViewModeSelected,
        onTogglePaymentStatus = viewModel::togglePaymentStatus,
        onToggleSalaryStatus = viewModel::toggleSalaryStatus,
        onToggleAddFeeStructureForm = viewModel::toggleAddFeeStructureForm,
        onNewFeeProgramNameChange = viewModel::onNewFeeProgramNameChanged,
        onNewFeeAmountChange = viewModel::onNewFeeAmountChanged,
        onNewFeeStudentNameChange = viewModel::onNewFeeStudentNameChanged,
        onNewFeeStudentIdChange = viewModel::onNewFeeStudentIdChanged,
        onNewFeeDueDateChange = viewModel::onNewFeeDueDateChanged,
        onAddFeeStructureSubmit = viewModel::onAddFeeStructureSubmit,
        onToggleStaffPayoutForm = viewModel::toggleStaffPayoutForm,
        onPayoutStaffNameChange = viewModel::onPayoutStaffNameChanged,
        onPayoutStaffRoleChange = viewModel::onPayoutStaffRoleChanged,
        onPayoutStaffSalaryChange = viewModel::onPayoutStaffSalaryChanged,
        onPayoutStaffUsernameChange = viewModel::onPayoutStaffUsernameChanged,
        onConfirmStaffPayoutSubmit = viewModel::onConfirmStaffPayoutSubmit,
        onTabSelect = viewModel::onTabSelected,
        onBackClick = viewModel::onBackClicked,
        onRefreshFees = viewModel::fetchFees,
        onSelectPeriod = viewModel::selectBillingPeriod,
        onSyncMonthlyCycle = viewModel::syncMonthlyCycle
    )
}

@Composable
fun FeeManagementContent(
    uiState: FeeManagementUiState,
    onFeeViewModeSelect: (FeeViewMode) -> Unit = {},
    onTogglePaymentStatus: (String) -> Unit = {},
    onToggleSalaryStatus: (StaffSalaryRecord) -> Unit = {},
    onToggleAddFeeStructureForm: () -> Unit = {},
    onNewFeeProgramNameChange: (String) -> Unit = {},
    onNewFeeAmountChange: (String) -> Unit = {},
    onNewFeeStudentNameChange: (String) -> Unit = {},
    onNewFeeStudentIdChange: (String) -> Unit = {},
    onNewFeeDueDateChange: (String) -> Unit = {},
    onAddFeeStructureSubmit: () -> Unit = {},
    onToggleStaffPayoutForm: () -> Unit = {},
    onPayoutStaffNameChange: (String) -> Unit = {},
    onPayoutStaffRoleChange: (String) -> Unit = {},
    onPayoutStaffSalaryChange: (String) -> Unit = {},
    onPayoutStaffUsernameChange: (String) -> Unit = {},
    onConfirmStaffPayoutSubmit: () -> Unit = {},
    onTabSelect: (AdminTab) -> Unit = {},
    onBackClick: () -> Unit = {},
    onRefreshFees: () -> Unit = {},
    onSelectPeriod: (String) -> Unit = {},
    onSyncMonthlyCycle: () -> Unit = {}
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
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AdminBackButton(onClick = onBackClick)

                IconButton(
                    onClick = onRefreshFees,
                    modifier = Modifier.size(34.dp)
                ) {
                    Text(text = "↻", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DeepPlum)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Container Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Text(
                        text = uiState.title,
                        style = adminTextStyle(
                            fontSize = 24.sp,
                            lineHeight = 30.sp,
                            color = DarkMaroonText,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = uiState.subtitle,
                        style = adminTextStyle(
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MutedBodyText
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    if (uiState.isLoading) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = DeepPlum, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Loading financial records...", fontSize = 12.sp, color = MutedBodyText)
                        }
                    }

                    if (uiState.errorMessage != null) {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                        ) {
                            Text(
                                text = uiState.errorMessage,
                                color = Color(0xFFC62828),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // Billing Period Selector + Sync Monthly Cycle Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        uiState.availablePeriods.forEach { option ->
                            val isPeriodSelected = uiState.selectedPeriod == option.period
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isPeriodSelected) DarkMaroonText else Color(0xFFF3ECE5))
                                    .clickable { onSelectPeriod(option.period) }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = option.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPeriodSelected) Color.White else DarkMaroonText,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(SoftLavenderBadge)
                                .clickable(enabled = !uiState.isGeneratingCycle) { onSyncMonthlyCycle() }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = if (uiState.isGeneratingCycle) "Syncing..." else "Sync Current Cycle",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepPlum,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Mode Toggle Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FeeViewMode.entries.forEach { mode ->
                            val isSelected = uiState.activeViewMode == mode
                            val chipBg = if (isSelected) DeepPlum else Color(0xFFF3ECE5)
                            val chipTextColor = if (isSelected) Color.White else DarkMaroonText
                            val label = if (mode == FeeViewMode.STUDENT_FEES) "Student Fees" else "Staff Salary"

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(chipBg)
                                    .clickable { onFeeViewModeSelect(mode) }
                                    .padding(vertical = 10.dp, horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                    fontWeight = FontWeight.Bold,
                                    color = chipTextColor
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    when (uiState.activeViewMode) {
                        FeeViewMode.STUDENT_FEES -> {
                            FeeSummaryBanner(
                                summary = uiState.feeSummary,
                                batchSummaries = uiState.batchSummaries
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            if (uiState.createdFeeSuccessName != null) {
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                                    border = BorderStroke(1.dp, Color(0xFFC8E6C9)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                ) {
                                    Text(
                                        text = "✓ Fee invoice issued for ${uiState.createdFeeSuccessName}.",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2E7D32),
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            if (uiState.showAddFeeStructureForm) {
                                AddFeeFormCard(
                                    uiState = uiState,
                                    onNewFeeProgramNameChange = onNewFeeProgramNameChange,
                                    onNewFeeAmountChange = onNewFeeAmountChange,
                                    onNewFeeStudentNameChange = onNewFeeStudentNameChange,
                                    onNewFeeStudentIdChange = onNewFeeStudentIdChange,
                                    onNewFeeDueDateChange = onNewFeeDueDateChange,
                                    onAddFeeStructureSubmit = onAddFeeStructureSubmit
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                            }

                            Text(
                                text = "Student Invoices (${uiState.studentFeeRecords.size})",
                                style = adminTextStyle(
                                    fontSize = 15.sp,
                                    lineHeight = 20.sp,
                                    color = DarkMaroonText,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            if (uiState.studentFeeRecords.isEmpty() && !uiState.isLoading) {
                                EmptyFinanceCard(message = "No student fee invoices recorded yet.")
                            } else {
                                uiState.studentFeeRecords.forEachIndexed { index, record ->
                                    StudentFeeItemCard(
                                        record = record,
                                        onTogglePaymentStatus = onTogglePaymentStatus
                                    )
                                    if (index < uiState.studentFeeRecords.size - 1) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedButton(
                                onClick = onToggleAddFeeStructureForm,
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = SoftLavenderBadge, contentColor = DeepPlum),
                                border = BorderStroke(1.dp, CardBorder),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = if (uiState.showAddFeeStructureForm) "Close Fee Form" else "+ Add Program Fee Invoice",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepPlum,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        FeeViewMode.STAFF_SALARY -> {
                            SalarySummaryBanner(summary = uiState.salarySummary)

                            Spacer(modifier = Modifier.height(14.dp))

                            if (uiState.processedPayoutSuccessName != null) {
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                                    border = BorderStroke(1.dp, Color(0xFFC8E6C9)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                ) {
                                    Text(
                                        text = "✓ Salary payout recorded as Paid for ${uiState.processedPayoutSuccessName}.",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2E7D32),
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            if (uiState.showStaffPayoutForm) {
                                StaffPayoutFormCard(
                                    uiState = uiState,
                                    onPayoutStaffNameChange = onPayoutStaffNameChange,
                                    onPayoutStaffRoleChange = onPayoutStaffRoleChange,
                                    onPayoutStaffSalaryChange = onPayoutStaffSalaryChange,
                                    onPayoutStaffUsernameChange = onPayoutStaffUsernameChange,
                                    onConfirmStaffPayoutSubmit = onConfirmStaffPayoutSubmit
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                            }

                            Text(
                                text = "Instructor & Staff Payroll (${uiState.staffSalaryRecords.size})",
                                style = adminTextStyle(
                                    fontSize = 15.sp,
                                    lineHeight = 20.sp,
                                    color = DarkMaroonText,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            if (!uiState.payrollGenerated && !uiState.isLoading) {
                                EmptyFinanceCard(
                                    message = "Payroll for ${uiState.activePeriodLabel} has not been generated yet. Tap Sync Current Cycle to generate pending instructor salary stubs."
                                )
                            } else if (uiState.staffSalaryRecords.isEmpty() && !uiState.isLoading) {
                                EmptyFinanceCard(message = "No active instructor salary records found for ${uiState.activePeriodLabel}.")
                            } else {
                                uiState.staffSalaryRecords.forEachIndexed { index, record ->
                                    StaffSalaryItemCard(
                                        record = record,
                                        onToggleSalaryStatus = onToggleSalaryStatus
                                    )
                                    if (index < uiState.staffSalaryRecords.size - 1) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedButton(
                                onClick = onToggleStaffPayoutForm,
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = SoftLavenderBadge, contentColor = DeepPlum),
                                border = BorderStroke(1.dp, CardBorder),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = if (uiState.showStaffPayoutForm) "Close Payout Form" else "Record / Process Salary Payout",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepPlum,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun FeeSummaryBanner(
    summary: FeeTotalsSummary,
    batchSummaries: List<BatchFeeBreakdownItem>
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SoftLavenderBadge),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Fee Collection · ${summary.periodLabel}",
                    style = adminTextStyle(
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        color = DarkMaroonText,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${summary.collectionPct}% collected",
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

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryMetricTile(
                    label = "Total Billed",
                    value = summary.totalBilledText,
                    sub = "${summary.totalInvoices} invoices",
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricTile(
                    label = "Collected",
                    value = summary.totalCollectedText,
                    sub = "${summary.paidCount} paid",
                    valueColor = Color(0xFF2E7D32),
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricTile(
                    label = "Outstanding",
                    value = summary.outstandingAmountText,
                    sub = "${summary.pendingCount + summary.overdueCount} due",
                    valueColor = Color(0xFFC62828),
                    modifier = Modifier.weight(1f)
                )
            }

            if (summary.totalInvoices > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Paid Students: ${summary.paidStudentsCount} · Unpaid: ${summary.unpaidStudentsCount}",
                        style = adminTextStyle(fontSize = 11.sp, lineHeight = 15.sp, color = DeepPlum, fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Overdue: ${summary.overdueAmountText} (${summary.overdueCount})",
                        style = adminTextStyle(fontSize = 11.sp, lineHeight = 15.sp, color = Color(0xFFC62828), fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            if (batchSummaries.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = CardBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Batch-wise Fee Breakdown",
                    style = adminTextStyle(fontSize = 12.sp, lineHeight = 16.sp, color = DeepPlum, fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(6.dp))
                batchSummaries.forEachIndexed { idx, batch ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = batch.batchName,
                                style = adminTextStyle(fontSize = 12.sp, lineHeight = 16.sp, color = DarkMaroonText, fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = "${batch.paidCount}/${batch.invoiceCount} paid · Collected ${batch.totalCollectedText}",
                                style = adminTextStyle(fontSize = 11.sp, lineHeight = 15.sp, color = MutedBodyText)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = batch.totalBilledText,
                                style = adminTextStyle(fontSize = 12.sp, lineHeight = 16.sp, color = DarkMaroonText, fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                softWrap = false
                            )
                            if (batch.unpaidCount > 0) {
                                Text(
                                    text = "Due ${batch.outstandingText}",
                                    style = adminTextStyle(fontSize = 10.sp, lineHeight = 14.sp, color = Color(0xFFC62828), fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                    if (idx < batchSummaries.size - 1) {
                        HorizontalDivider(color = CardBorder.copy(alpha = 0.5f), thickness = 1.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SalarySummaryBanner(summary: SalaryTotalsSummary) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SoftLavenderBadge),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Payroll · ${summary.periodLabel}",
                    style = adminTextStyle(
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        color = DarkMaroonText,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${summary.staffCount} instructors",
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

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryMetricTile(
                    label = "Total Payable",
                    value = summary.totalPayableText,
                    sub = "${summary.staffCount} staff",
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricTile(
                    label = "Total Paid",
                    value = summary.totalPaidText,
                    sub = "${summary.paidCount} paid",
                    valueColor = Color(0xFF2E7D32),
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricTile(
                    label = "Outstanding",
                    value = summary.outstandingSalaryText,
                    sub = "${summary.pendingCount} pending",
                    valueColor = Color(0xFFC62828),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SummaryMetricTile(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier,
    valueColor: Color = DarkMaroonText
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, CardBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = adminTextStyle(fontSize = 10.sp, lineHeight = 14.sp, color = MutedBodyText, fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = adminTextStyle(
                    fontSize = 15.sp,
                    lineHeight = 19.sp,
                    color = valueColor,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = sub,
                style = adminTextStyle(fontSize = 10.sp, lineHeight = 13.sp, color = MutedBodyText),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StudentFeeItemCard(
    record: StudentFeeRecord,
    onTogglePaymentStatus: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF6F2)),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = record.studentName,
                        style = adminTextStyle(
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                            color = DarkMaroonText,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = record.batchName,
                        style = adminTextStyle(
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MutedBodyText
                        )
                    )
                    if (!record.dueDate.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Due: ${record.dueDate} · Invoice #${record.studentId}",
                            style = adminTextStyle(
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                color = MutedBodyText
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                val (badgeBg, badgeText, badgeColor) = when {
                    record.isPaid || record.status.equals("Paid", ignoreCase = true) ->
                        Triple(Color(0xFFE8F5E9), "Paid", Color(0xFF2E7D32))
                    record.status.equals("Overdue", ignoreCase = true) ->
                        Triple(Color(0xFFFFEBEE), "Overdue", Color(0xFFC62828))
                    else ->
                        Triple(Color(0xFFFFF8E1), "Pending", Color(0xFFB26A00))
                }

                Box(
                    modifier = Modifier
                        .background(badgeBg, shape = RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 11.sp,
                        maxLines = 1,
                        softWrap = false,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Fee amount",
                        style = adminTextStyle(fontSize = 11.sp, lineHeight = 14.sp, color = MutedBodyText)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = record.feeAmount,
                        style = adminTextStyle(
                            fontSize = 20.sp,
                            lineHeight = 24.sp,
                            color = DarkMaroonText,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif
                        )
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (record.isPaid) "Mark Pending" else "Mark Paid",
                        style = adminTextStyle(fontSize = 11.sp, lineHeight = 14.sp, color = DeepPlum, fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        softWrap = false
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = record.isPaid,
                        onCheckedChange = { onTogglePaymentStatus(record.studentId) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF2E7D32),
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color(0xFFB0BEC5)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun StaffSalaryItemCard(
    record: StaffSalaryRecord,
    onToggleSalaryStatus: (StaffSalaryRecord) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF6F2)),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = record.staffName,
                        style = adminTextStyle(
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                            color = DarkMaroonText,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = record.role,
                        style = adminTextStyle(
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MutedBodyText,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Batches: ${record.activeBatches}",
                        style = adminTextStyle(
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = MutedBodyText
                        )
                    )
                    Text(
                        text = "Period: ${record.periodLabel ?: record.dueDate ?: "Current Cycle"}",
                        style = adminTextStyle(
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = DeepPlum,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Basic: ${record.basicSalaryText} · Allowance: ${record.allowanceText} · Ded: ${record.deductionText}",
                        style = adminTextStyle(
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = MutedBodyText
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (record.isPaid && !record.paymentDate.isNullOrBlank()) {
                            "Payment Date: ${record.paymentDate}"
                        } else {
                            "Payment Date: Pending disbursement${record.dueDate?.let { " · Cycle $it" } ?: ""}"
                        },
                        style = adminTextStyle(
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = MutedBodyText
                        )
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                val pillBg = if (record.isPaid) Color(0xFFE8F5E9) else SoftLavenderBadge
                val pillColor = if (record.isPaid) Color(0xFF2E7D32) else DeepPlum
                Box(
                    modifier = Modifier
                        .background(pillBg, shape = RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = record.payoutStatus,
                        fontSize = 11.sp,
                        maxLines = 1,
                        softWrap = false,
                        fontWeight = FontWeight.Bold,
                        color = pillColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Net salary payable",
                        style = adminTextStyle(fontSize = 11.sp, lineHeight = 14.sp, color = MutedBodyText)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = record.netSalaryText,
                        style = adminTextStyle(
                            fontSize = 20.sp,
                            lineHeight = 24.sp,
                            color = DarkMaroonText,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif
                        )
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (record.isPaid) "Paid" else "Mark Paid",
                        style = adminTextStyle(fontSize = 11.sp, lineHeight = 14.sp, color = DeepPlum, fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        softWrap = false
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = record.isPaid,
                        onCheckedChange = { onToggleSalaryStatus(record) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF2E7D32),
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color(0xFFB0BEC5)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyFinanceCard(message: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF6F2)),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = adminTextStyle(fontSize = 13.sp, lineHeight = 18.sp, color = MutedBodyText),
            modifier = Modifier.padding(18.dp)
        )
    }
}

@Composable
private fun AddFeeFormCard(
    uiState: FeeManagementUiState,
    onNewFeeProgramNameChange: (String) -> Unit,
    onNewFeeAmountChange: (String) -> Unit,
    onNewFeeStudentNameChange: (String) -> Unit,
    onNewFeeStudentIdChange: (String) -> Unit,
    onNewFeeDueDateChange: (String) -> Unit,
    onAddFeeStructureSubmit: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.5.dp, DeepPlum),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Create Student Fee Invoice",
                style = adminTextStyle(fontSize = 15.sp, lineHeight = 20.sp, color = DarkMaroonText, fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(12.dp))

            FeeFormInputField("Fee title (e.g. Monthly Tuition)", uiState.newFeeProgramNameInput, onNewFeeProgramNameChange)
            FeeFormInputField("Amount (e.g. ₹2,400)", uiState.newFeeAmountInput, onNewFeeAmountChange)
            FeeFormInputField("Student full name", uiState.newFeeStudentNameInput, onNewFeeStudentNameChange)
            FeeFormInputField("Student email / username (optional)", uiState.newFeeStudentIdInput, onNewFeeStudentIdChange)
            FeeFormInputField("Due date (e.g. 10 Dec 2026)", uiState.newFeeDueDateInput, onNewFeeDueDateChange)

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = onAddFeeStructureSubmit,
                enabled = !uiState.isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = SoftLavenderBadge, contentColor = DeepPlum),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text(
                    text = if (uiState.isSubmitting) "Saving..." else "Issue Fee Invoice",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepPlum
                )
            }
        }
    }
}

@Composable
private fun StaffPayoutFormCard(
    uiState: FeeManagementUiState,
    onPayoutStaffNameChange: (String) -> Unit,
    onPayoutStaffRoleChange: (String) -> Unit,
    onPayoutStaffSalaryChange: (String) -> Unit,
    onPayoutStaffUsernameChange: (String) -> Unit,
    onConfirmStaffPayoutSubmit: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.5.dp, DeepPlum),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Record Instructor Salary Payout",
                style = adminTextStyle(fontSize = 15.sp, lineHeight = 20.sp, color = DarkMaroonText, fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(12.dp))

            FeeFormInputField("Instructor full name", uiState.payoutStaffNameInput, onPayoutStaffNameChange)
            FeeFormInputField("Payout title / designation", uiState.payoutStaffRoleInput, onPayoutStaffRoleChange)
            FeeFormInputField("Salary amount (e.g. ₹45,000)", uiState.payoutStaffSalaryInput, onPayoutStaffSalaryChange)
            FeeFormInputField("Instructor email / username (optional)", uiState.payoutStaffUsernameInput, onPayoutStaffUsernameChange)

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = onConfirmStaffPayoutSubmit,
                enabled = !uiState.isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = SoftLavenderBadge, contentColor = DeepPlum),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text(
                    text = if (uiState.isSubmitting) "Processing..." else "Confirm Salary Payout",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepPlum
                )
            }
        }
    }
}

@Composable
private fun FeeFormInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    Text(
        text = label,
        style = adminTextStyle(fontSize = 11.sp, lineHeight = 15.sp, color = DarkMaroonText, fontWeight = FontWeight.Bold)
    )
    Spacer(modifier = Modifier.height(4.dp))
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.padding(12.dp)) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
    Spacer(modifier = Modifier.height(10.dp))
}

@Preview(showBackground = true)
@Composable
fun FeeManagementScreenPreview() {
    NritahubTheme {
        FeeManagementContent(
            uiState = FeeManagementUiState(),
            onTogglePaymentStatus = {},
            onTabSelect = {},
            onBackClick = {}
        )
    }
}
