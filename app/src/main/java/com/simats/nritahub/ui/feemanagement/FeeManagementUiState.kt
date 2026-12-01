package com.simats.nritahub.ui.feemanagement

import com.simats.nritahub.ui.admin.AdminTab
import com.simats.nritahub.ui.admin.RUPEE_SYMBOL

enum class FeeViewMode { STUDENT_FEES, STAFF_SALARY }

data class StudentFeeRecord(
    val studentId: String,
    val studentName: String,
    val batchName: String,
    val feeAmount: String,
    val isPaid: Boolean,
    val numericId: Int? = null,
    val userId: Int? = null,
    val status: String = if (isPaid) "Paid" else "Pending",
    val dueDate: String? = null,
    val periodLabel: String? = null,
    val paymentDate: String? = null,
    val outstandingAmountText: String? = null
)

data class StaffSalaryRecord(
    val staffId: String,
    val staffName: String,
    val role: String,
    val activeBatches: String,
    val calculatedSalary: String,
    val payoutStatus: String = "Pending",
    val isPaid: Boolean = false,
    val numericId: Int? = null,
    val userId: Int? = null,
    val dueDate: String? = null,
    val periodLabel: String? = null,
    val basicSalaryText: String = calculatedSalary,
    val allowanceText: String = "${RUPEE_SYMBOL}0",
    val deductionText: String = "${RUPEE_SYMBOL}0",
    val netSalaryText: String = calculatedSalary,
    val paymentDate: String? = null
)

data class BatchFeeBreakdownItem(
    val batchId: Int?,
    val batchName: String,
    val totalBilledText: String,
    val totalCollectedText: String,
    val outstandingText: String,
    val invoiceCount: Int,
    val paidCount: Int,
    val unpaidCount: Int
)

data class FeeTotalsSummary(
    val periodLabel: String = "December 2026",
    val totalBilledText: String = "${RUPEE_SYMBOL}0",
    val totalCollectedText: String = "${RUPEE_SYMBOL}0",
    val pendingAmountText: String = "${RUPEE_SYMBOL}0",
    val overdueAmountText: String = "${RUPEE_SYMBOL}0",
    val outstandingAmountText: String = "${RUPEE_SYMBOL}0",
    val totalInvoices: Int = 0,
    val paidCount: Int = 0,
    val pendingCount: Int = 0,
    val overdueCount: Int = 0,
    val paidStudentsCount: Int = 0,
    val unpaidStudentsCount: Int = 0,
    val collectionPct: Int = 0,
    val collectionProgress: Float = 0f
)

data class SalaryTotalsSummary(
    val periodLabel: String = "December 2026",
    val payrollGenerated: Boolean = true,
    val totalPayableText: String = "${RUPEE_SYMBOL}0",
    val totalPaidText: String = "${RUPEE_SYMBOL}0",
    val outstandingSalaryText: String = "${RUPEE_SYMBOL}0",
    val staffCount: Int = 0,
    val paidCount: Int = 0,
    val pendingCount: Int = 0
)

data class BillingPeriodOption(
    val period: String,
    val label: String
)

sealed interface FeeManagementNavigationEvent {
    data object None : FeeManagementNavigationEvent
    data object NavigateToOverview : FeeManagementNavigationEvent
    data object NavigateToBatches : FeeManagementNavigationEvent
    data object NavigateToProfile : FeeManagementNavigationEvent
    data object NavigateBack : FeeManagementNavigationEvent
}

data class FeeManagementUiState(
    val headerNumber: String = "31",
    val title: String = "Fees & Staff Salary",
    val subtitle: String = "Student tuition collections & instructor payroll",
    val activeViewMode: FeeViewMode = FeeViewMode.STUDENT_FEES,
    val showAddFeeStructureForm: Boolean = false,
    val newFeeProgramNameInput: String = "",
    val newFeeAmountInput: String = RUPEE_SYMBOL,
    val newFeeStudentNameInput: String = "",
    val newFeeStudentIdInput: String = "",
    val newFeeDueDateInput: String = "",
    val createdFeeSuccessName: String? = null,
    val showStaffPayoutForm: Boolean = false,
    val payoutStaffNameInput: String = "",
    val payoutStaffRoleInput: String = "",
    val payoutStaffSalaryInput: String = RUPEE_SYMBOL,
    val payoutStaffUsernameInput: String = "",
    val processedPayoutSuccessName: String? = null,
    val studentFeeRecords: List<StudentFeeRecord> = emptyList(),
    val staffSalaryRecords: List<StaffSalaryRecord> = emptyList(),
    val feeSummary: FeeTotalsSummary = FeeTotalsSummary(),
    val batchSummaries: List<BatchFeeBreakdownItem> = emptyList(),
    val salarySummary: SalaryTotalsSummary = SalaryTotalsSummary(),
    val selectedTab: AdminTab = AdminTab.FEES,
    val selectedPeriod: String = "2026-12",
    val activePeriodLabel: String = "December 2026",
    val availablePeriods: List<BillingPeriodOption> = listOf(
        BillingPeriodOption("2026-12", "December 2026"),
        BillingPeriodOption("2026-10", "October 2026"),
        BillingPeriodOption("all", "All History")
    ),
    val payrollGenerated: Boolean = true,
    val isGeneratingCycle: Boolean = false,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val navigationEvent: FeeManagementNavigationEvent = FeeManagementNavigationEvent.None
)
