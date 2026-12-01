package com.simats.nritahub.ui.fees

sealed interface FeesInvoicesNavigationEvent {
    data object None : FeesInvoicesNavigationEvent
    data object NavigateBack : FeesInvoicesNavigationEvent
}

data class StudentFeeHistoryItem(
    val id: Int,
    val title: String,
    val batchName: String?,
    val periodLabel: String,
    val amountText: String,
    val dueDate: String,
    val status: String,
    val isPaid: Boolean,
    val paymentDate: String? = null
)

data class FeesInvoicesUiState(
    val title: String = "Fee Details",
    val subtitle: String = "STUDENT VIEW",
    val studentName: String = "Student",
    val studentInitials: String = "ST",
    val studentId: String = "--",
    val studentClass: String = "--",
    val currentPeriodLabel: String = "December 2026",
    val feeStatusLabel: String = "Pending",
    val feeStatusSubtitle: String = "Checking your December 2026 tuition status.",
    val feePeriod: String = "--",
    val paymentDate: String = "--",
    val invoiceNo: String = "--",
    val paidFeeAmount: String = "₹0",
    val outstandingFeeAmount: String = "₹0",
    val isInvoiceGenerated: Boolean = false,
    val hasPaidFee: Boolean = false,
    val hasOutstandingFee: Boolean = false,
    val clearDuesTitle: String = "No Fee Invoices",
    val clearDuesNotice: String = "No fee invoices have been recorded for your account yet.",
    val currentMonthInvoices: List<StudentFeeHistoryItem> = emptyList(),
    val pastInvoices: List<StudentFeeHistoryItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val navigationEvent: FeesInvoicesNavigationEvent = FeesInvoicesNavigationEvent.None
)
