package com.simats.nritahub.ui.feemanagement

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.simats.nritahub.ui.admin.AdminBottomNavigationBar
import com.simats.nritahub.ui.admin.AdminTab
import com.simats.nritahub.ui.components.NrityaCard
import com.simats.nritahub.ui.components.NrityaEmptyState
import com.simats.nritahub.ui.components.NrityaFeedbackBanner
import com.simats.nritahub.ui.components.NrityaLoadingIndicator
import com.simats.nritahub.ui.components.NrityaPrimaryButton
import com.simats.nritahub.ui.components.NrityaProgressGraphBadge
import com.simats.nritahub.ui.components.NrityaRefreshIconButton
import com.simats.nritahub.ui.components.NrityaSecondaryButton
import com.simats.nritahub.ui.components.NrityaSectionHeader
import com.simats.nritahub.ui.components.NrityaStatusBadge
import com.simats.nritahub.ui.components.NrityaStatusTone
import com.simats.nritahub.ui.components.NrityaTalaRhythmLine
import com.simats.nritahub.ui.components.NrityaTintedCard
import com.simats.nritahub.ui.components.NrityaTopBar
import com.simats.nritahub.ui.theme.NrityaShapeTokens
import com.simats.nritahub.ui.theme.NrityaSpacing
import com.simats.nritahub.ui.theme.NrityaTheme
import com.simats.nritahub.ui.theme.NritahubTheme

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
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing
    val layoutDirection = LocalLayoutDirection.current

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
            // Heritage Top Bar
            NrityaTopBar(
                onBackClick = onBackClick,
                trailingContent = {
                    NrityaRefreshIconButton(
                        onClick = onRefreshFees,
                        contentDescriptionText = "Refresh fees and payroll"
                    )
                }
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            // Heritage Title Header Card
            NrityaTintedCard(
                useWarmAlternate = true,
                contentPadding = PaddingValues(spacing.cardPadding)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ACADEMY FINANCE & PAYROLL",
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
                    NrityaProgressGraphBadge(size = 50.dp)
                }

                Spacer(modifier = Modifier.height(spacing.md))
                NrityaTalaRhythmLine()
                Spacer(modifier = Modifier.height(spacing.sm))

                Text(
                    text = uiState.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(spacing.md))

            if (uiState.isLoading) {
                NrityaLoadingIndicator(
                    message = "Loading financial records...",
                    inline = true
                )
                Spacer(modifier = Modifier.height(spacing.md))
            }

            if (uiState.errorMessage != null) {
                NrityaFeedbackBanner(
                    message = uiState.errorMessage,
                    tone = NrityaStatusTone.Error,
                    actionLabel = "Retry",
                    onActionClick = onRefreshFees
                )
                Spacer(modifier = Modifier.height(spacing.md))
            }

            // Billing Period Selector + Sync Monthly Cycle Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                uiState.availablePeriods.forEach { option ->
                    val isPeriodSelected = uiState.selectedPeriod == option.period
                    Surface(
                        shape = NrityaShapeTokens.Pill,
                        color = if (isPeriodSelected) scheme.onBackground else scheme.surface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isPeriodSelected) scheme.onBackground else extended.cardBorder
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 38.dp)
                            .clip(NrityaShapeTokens.Pill)
                            .clickable { onSelectPeriod(option.period) }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isPeriodSelected) scheme.background else scheme.onSurface,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
                Surface(
                    shape = NrityaShapeTokens.Pill,
                    color = scheme.primaryContainer,
                    border = BorderStroke(1.dp, scheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 38.dp)
                        .clip(NrityaShapeTokens.Pill)
                        .clickable(enabled = !uiState.isGeneratingCycle) { onSyncMonthlyCycle() }
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (uiState.isGeneratingCycle) "Syncing..." else "Sync Current Cycle",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = scheme.primary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.sm))

            // Mode Toggle Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                FeeViewMode.entries.forEach { mode ->
                    val isSelected = uiState.activeViewMode == mode
                    val label = if (mode == FeeViewMode.STUDENT_FEES) "Student Fees" else "Staff Salary"

                    Surface(
                        shape = NrityaShapeTokens.CardNested,
                        color = if (isSelected) scheme.primary else scheme.surface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) scheme.primary else extended.cardBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(NrityaShapeTokens.CardNested)
                            .clickable { onFeeViewModeSelect(mode) }
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                softWrap = false,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) scheme.onPrimary else scheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.md))

            when (uiState.activeViewMode) {
                FeeViewMode.STUDENT_FEES -> {
                    FeeSummaryBanner(
                        summary = uiState.feeSummary,
                        batchSummaries = uiState.batchSummaries
                    )

                    Spacer(modifier = Modifier.height(spacing.md))

                    if (uiState.createdFeeSuccessName != null) {
                        NrityaFeedbackBanner(
                            message = "Fee invoice issued for ${uiState.createdFeeSuccessName}.",
                            tone = NrityaStatusTone.Success
                        )
                        Spacer(modifier = Modifier.height(spacing.md))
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
                        Spacer(modifier = Modifier.height(spacing.md))
                    }

                    NrityaSectionHeader(
                        title = "Student Invoices (${uiState.studentFeeRecords.size})",
                        useEditorialSerif = true
                    )
                    Spacer(modifier = Modifier.height(spacing.sm))

                    if (uiState.studentFeeRecords.isEmpty() && !uiState.isLoading) {
                        NrityaEmptyState(
                            eyebrow = "FEE LEDGER",
                            title = "No fee invoices yet",
                            description = "No student fee invoices recorded for this billing period."
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                            uiState.studentFeeRecords.forEach { record ->
                                StudentFeeItemCard(
                                    record = record,
                                    onTogglePaymentStatus = onTogglePaymentStatus
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.md))

                    NrityaSecondaryButton(
                        text = if (uiState.showAddFeeStructureForm) "Close Fee Form" else "+ Add Program Fee Invoice",
                        onClick = onToggleAddFeeStructureForm
                    )
                }

                FeeViewMode.STAFF_SALARY -> {
                    SalarySummaryBanner(summary = uiState.salarySummary)

                    Spacer(modifier = Modifier.height(spacing.md))

                    if (uiState.processedPayoutSuccessName != null) {
                        NrityaFeedbackBanner(
                            message = "Salary payout recorded as Paid for ${uiState.processedPayoutSuccessName}.",
                            tone = NrityaStatusTone.Success
                        )
                        Spacer(modifier = Modifier.height(spacing.md))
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
                        Spacer(modifier = Modifier.height(spacing.md))
                    }

                    NrityaSectionHeader(
                        title = "Instructor & Staff Payroll (${uiState.staffSalaryRecords.size})",
                        useEditorialSerif = true
                    )
                    Spacer(modifier = Modifier.height(spacing.sm))

                    if (!uiState.payrollGenerated && !uiState.isLoading) {
                        NrityaEmptyState(
                            eyebrow = "PAYROLL",
                            title = "Payroll pending generation",
                            description = "Payroll for ${uiState.activePeriodLabel} has not been generated yet. Tap Sync Current Cycle above to generate pending instructor salary stubs."
                        )
                    } else if (uiState.staffSalaryRecords.isEmpty() && !uiState.isLoading) {
                        NrityaEmptyState(
                            eyebrow = "PAYROLL",
                            title = "No salary records found",
                            description = "No active instructor salary records found for ${uiState.activePeriodLabel}."
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                            uiState.staffSalaryRecords.forEach { record ->
                                StaffSalaryItemCard(
                                    record = record,
                                    onToggleSalaryStatus = onToggleSalaryStatus
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.md))

                    NrityaSecondaryButton(
                        text = if (uiState.showStaffPayoutForm) "Close Payout Form" else "Record / Process Salary Payout",
                        onClick = onToggleStaffPayoutForm
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FeeSummaryBanner(
    summary: FeeTotalsSummary,
    batchSummaries: List<BatchFeeBreakdownItem>
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing

    NrityaTintedCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Fee Collection · ${summary.periodLabel}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = scheme.onPrimaryContainer,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(spacing.xs))
            NrityaStatusBadge(
                text = "${summary.collectionPct}% collected",
                tone = NrityaStatusTone.Plum,
                bordered = true
            )
        }

        Spacer(modifier = Modifier.height(spacing.sm))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs)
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
                valueColor = extended.success,
                modifier = Modifier.weight(1f)
            )
            SummaryMetricTile(
                label = "Outstanding",
                value = summary.outstandingAmountText,
                sub = "${summary.pendingCount + summary.overdueCount} due",
                valueColor = extended.error,
                modifier = Modifier.weight(1f)
            )
        }

        if (summary.totalInvoices > 0) {
            Spacer(modifier = Modifier.height(spacing.sm))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(spacing.xxs),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Paid Students: ${summary.paidStudentsCount} · Unpaid: ${summary.unpaidStudentsCount}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.primary
                )
                Text(
                    text = "Overdue: ${summary.overdueAmountText} (${summary.overdueCount})",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = extended.error,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        if (batchSummaries.isNotEmpty()) {
            Spacer(modifier = Modifier.height(spacing.sm))
            HorizontalDivider(color = extended.cardBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(spacing.sm))
            Text(
                text = "Batch-wise Fee Breakdown",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = scheme.primary
            )
            Spacer(modifier = Modifier.height(spacing.xs))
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
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onPrimaryContainer
                        )
                        Text(
                            text = "${batch.paidCount}/${batch.invoiceCount} paid · Collected ${batch.totalCollectedText}",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(spacing.sm))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = batch.totalBilledText,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onPrimaryContainer,
                            maxLines = 1,
                            softWrap = false
                        )
                        if (batch.unpaidCount > 0) {
                            Text(
                                text = "Due ${batch.outstandingText}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = extended.error,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
                if (idx < batchSummaries.size - 1) {
                    HorizontalDivider(color = extended.cardBorder.copy(alpha = 0.55f), thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
private fun SalarySummaryBanner(summary: SalaryTotalsSummary) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing

    NrityaTintedCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Payroll · ${summary.periodLabel}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = scheme.onPrimaryContainer,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(spacing.xs))
            NrityaStatusBadge(
                text = "${summary.staffCount} instructors",
                tone = NrityaStatusTone.Plum,
                bordered = true
            )
        }

        Spacer(modifier = Modifier.height(spacing.sm))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs)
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
                valueColor = extended.success,
                modifier = Modifier.weight(1f)
            )
            SummaryMetricTile(
                label = "Outstanding",
                value = summary.outstandingSalaryText,
                sub = "${summary.pendingCount} pending",
                valueColor = extended.error,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SummaryMetricTile(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing

    NrityaCard(
        modifier = modifier,
        shape = NrityaShapeTokens.Badge,
        contentPadding = PaddingValues(spacing.sm)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = sub,
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StudentFeeItemCard(
    record: StudentFeeRecord,
    onTogglePaymentStatus: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing

    NrityaCard(
        containerColor = extended.warmSurface,
        shape = NrityaShapeTokens.CardNested,
        contentPadding = PaddingValues(spacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.studentName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = record.batchName,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
                if (!record.dueDate.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Due: ${record.dueDate} · Invoice #${record.studentId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(spacing.sm))

            val (badgeTone, badgeText) = when {
                record.isPaid || record.status.equals("Paid", ignoreCase = true) ->
                    NrityaStatusTone.Success to "Paid"
                record.status.equals("Overdue", ignoreCase = true) ->
                    NrityaStatusTone.Error to "Overdue"
                else ->
                    NrityaStatusTone.Warning to "Pending"
            }

            NrityaStatusBadge(
                text = badgeText,
                tone = badgeTone,
                bordered = true
            )
        }

        Spacer(modifier = Modifier.height(spacing.sm))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Fee amount",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = record.feeAmount,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
            }

            Spacer(modifier = Modifier.width(spacing.sm))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (record.isPaid) "Mark Pending" else "Mark Paid",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.primary,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(modifier = Modifier.width(spacing.xs))
                Switch(
                    checked = record.isPaid,
                    onCheckedChange = { onTogglePaymentStatus(record.studentId) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = extended.onSuccess,
                        checkedTrackColor = extended.success,
                        uncheckedThumbColor = scheme.surface,
                        uncheckedTrackColor = scheme.outline
                    )
                )
            }
        }
    }
}

@Composable
private fun StaffSalaryItemCard(
    record: StaffSalaryRecord,
    onToggleSalaryStatus: (StaffSalaryRecord) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing

    NrityaCard(
        containerColor = extended.warmSurface,
        shape = NrityaShapeTokens.CardNested,
        contentPadding = PaddingValues(spacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.staffName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = record.role,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = scheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Batches: ${record.activeBatches}",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant
                )
                Text(
                    text = "Period: ${record.periodLabel ?: record.dueDate ?: "Current Cycle"}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.primary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Basic: ${record.basicSalaryText} · Allowance: ${record.allowanceText} · Ded: ${record.deductionText}",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (record.isPaid && !record.paymentDate.isNullOrBlank()) {
                        "Payment Date: ${record.paymentDate}"
                    } else {
                        "Payment Date: Pending disbursement${record.dueDate?.let { " · Cycle $it" } ?: ""}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(spacing.sm))

            NrityaStatusBadge(
                text = record.payoutStatus,
                tone = if (record.isPaid) NrityaStatusTone.Success else NrityaStatusTone.Plum,
                bordered = true
            )
        }

        Spacer(modifier = Modifier.height(spacing.sm))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Net salary payable",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = record.netSalaryText,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
            }

            Spacer(modifier = Modifier.width(spacing.sm))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (record.isPaid) "Paid" else "Mark Paid",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.primary,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(modifier = Modifier.width(spacing.xs))
                Switch(
                    checked = record.isPaid,
                    onCheckedChange = { onToggleSalaryStatus(record) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = extended.onSuccess,
                        checkedTrackColor = extended.success,
                        uncheckedThumbColor = scheme.surface,
                        uncheckedTrackColor = scheme.outline
                    )
                )
            }
        }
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
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing

    NrityaCard(
        borderColor = scheme.primary,
        borderWidth = 1.5.dp,
        contentPadding = PaddingValues(spacing.md)
    ) {
        Text(
            text = "Create Student Fee Invoice",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = scheme.onSurface
        )
        Spacer(modifier = Modifier.height(spacing.sm))

        FeeFormInputField("Fee title (e.g. Monthly Tuition)", uiState.newFeeProgramNameInput, onNewFeeProgramNameChange)
        FeeFormInputField("Amount (e.g. ₹2,400)", uiState.newFeeAmountInput, onNewFeeAmountChange)
        FeeFormInputField("Student full name", uiState.newFeeStudentNameInput, onNewFeeStudentNameChange)
        FeeFormInputField("Student email / username (optional)", uiState.newFeeStudentIdInput, onNewFeeStudentIdChange)
        FeeFormInputField("Due date (e.g. 10 Dec 2026)", uiState.newFeeDueDateInput, onNewFeeDueDateChange)

        Spacer(modifier = Modifier.height(spacing.xs))

        NrityaPrimaryButton(
            text = if (uiState.isSubmitting) "Saving..." else "Issue Fee Invoice",
            onClick = onAddFeeStructureSubmit,
            enabled = !uiState.isSubmitting,
            isLoading = uiState.isSubmitting,
            minHeight = NrityaSpacing.compactButtonHeight,
            shape = NrityaShapeTokens.ButtonCompact
        )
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
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing

    NrityaCard(
        borderColor = scheme.primary,
        borderWidth = 1.5.dp,
        contentPadding = PaddingValues(spacing.md)
    ) {
        Text(
            text = "Record Instructor Salary Payout",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = scheme.onSurface
        )
        Spacer(modifier = Modifier.height(spacing.sm))

        FeeFormInputField("Instructor full name", uiState.payoutStaffNameInput, onPayoutStaffNameChange)
        FeeFormInputField("Payout title / designation", uiState.payoutStaffRoleInput, onPayoutStaffRoleChange)
        FeeFormInputField("Salary amount (e.g. ₹45,000)", uiState.payoutStaffSalaryInput, onPayoutStaffSalaryChange)
        FeeFormInputField("Instructor email / username (optional)", uiState.payoutStaffUsernameInput, onPayoutStaffUsernameChange)

        Spacer(modifier = Modifier.height(spacing.xs))

        NrityaPrimaryButton(
            text = if (uiState.isSubmitting) "Processing..." else "Confirm Salary Payout",
            onClick = onConfirmStaffPayoutSubmit,
            enabled = !uiState.isSubmitting,
            isLoading = uiState.isSubmitting,
            minHeight = NrityaSpacing.compactButtonHeight,
            shape = NrityaShapeTokens.ButtonCompact
        )
    }
}

@Composable
private fun FeeFormInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing

    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = scheme.onSurface
    )
    Spacer(modifier = Modifier.height(spacing.xxs))
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        shape = NrityaShapeTokens.Badge,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = scheme.surface,
            unfocusedContainerColor = scheme.surface,
            focusedTextColor = scheme.onSurface,
            unfocusedTextColor = scheme.onSurface,
            focusedBorderColor = scheme.primary,
            unfocusedBorderColor = extended.cardBorder,
            cursorColor = scheme.primary
        ),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(spacing.sm))
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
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
