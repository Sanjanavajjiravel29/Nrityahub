package com.simats.nritahub.ui.fees

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.repository.AuthRepository
import com.simats.nritahub.data.repository.FeeRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FeesInvoicesViewModel(
    private val feeRepository: FeeRepository = FeeRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeesInvoicesUiState())
    val uiState: StateFlow<FeesInvoicesUiState> = _uiState.asStateFlow()

    init {
        fetchStudentFees()
    }

    fun fetchStudentFees() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            coroutineScope {
                val feesDeferred = async { feeRepository.listFees(type = "student_fee") }
                val profileDeferred = async { authRepository.fetchProfile() }
                val result = feesDeferred.await()
                val profile = profileDeferred.await().getOrNull()

                result.onSuccess { response ->
                    val allFees = response.studentFees.ifEmpty { response.records }
                    val currentPeriod = response.billingPeriod?.takeIf { it.isNotBlank() } ?: "2026-12"
                    val currentPeriodLabel = response.periodLabel?.takeIf { it.isNotBlank() } ?: "December 2026"

                    val currentFees = allFees.filter {
                        it.billingPeriod.equals(currentPeriod, ignoreCase = true) ||
                            it.title.contains(currentPeriodLabel, ignoreCase = true)
                    }
                    val pastFees = allFees.filterNot { it in currentFees }

                    val primaryList = if (currentFees.isNotEmpty()) currentFees else allFees
                    val paidRecord = primaryList.firstOrNull { it.isPaid || it.status.equals("paid", ignoreCase = true) }
                    val unpaidRecord = primaryList.firstOrNull { !it.isPaid && !it.status.equals("paid", ignoreCase = true) }
                    val primaryRecord = unpaidRecord ?: paidRecord ?: primaryList.firstOrNull()

                    val profileBatches = profile?.enrolledBatches
                        ?.mapNotNull { it.batchName?.takeIf { n -> n.isNotBlank() } }
                        ?.joinToString(", ")
                        ?.ifBlank { profile.batchName }
                        ?: profile?.batchName

                    fun com.simats.nritahub.data.remote.dto.FeeRecordDto.toHistoryItem(): StudentFeeHistoryItem {
                        val paidFlag = isPaid || status.equals("paid", ignoreCase = true)
                        return StudentFeeHistoryItem(
                            id = id,
                            title = title,
                            batchName = batchName,
                            periodLabel = periodLabel ?: currentPeriodLabel,
                            amountText = amount,
                            dueDate = dueDate ?: "Due upon receipt",
                            status = status,
                            isPaid = paidFlag,
                            paymentDate = paymentDate
                        )
                    }

                    _uiState.update { current ->
                        val studentName = primaryRecord?.userName
                            ?: profile?.fullName
                            ?: "Student"
                        val studentInitials = profile?.initials?.takeIf { it.isNotBlank() }
                            ?: studentName.trim().split("\\s+".toRegex())
                                .filter { it.isNotBlank() }
                                .let { parts ->
                                    when {
                                        parts.size >= 2 -> "${parts[0].first().uppercase()}${parts[1].first().uppercase()}"
                                        parts.isNotEmpty() -> parts[0].take(2).uppercase()
                                        else -> "ST"
                                    }
                                }
                        val studentClass = primaryRecord?.batchName
                            ?: profileBatches
                            ?: "Enrolled Student"
                        val resolvedUserId = primaryRecord?.userId ?: profile?.id
                        val studentIdStr = if (resolvedUserId != null) "STU${resolvedUserId.toString().padStart(3, '0')}" else "--"

                        val paidTotalNumeric = primaryList.sumOf { rec ->
                            when {
                                rec.paidAmount != null && rec.paidAmount > 0 -> rec.paidAmount
                                rec.isPaid || rec.status.equals("paid", ignoreCase = true) -> rec.amountNumeric ?: 0
                                else -> 0
                            }
                        }
                        val outstandingTotalNumeric = primaryList.sumOf { rec ->
                            when {
                                rec.outstandingAmount != null -> rec.outstandingAmount
                                rec.isPaid || rec.status.equals("paid", ignoreCase = true) -> 0
                                else -> rec.amountNumeric ?: 0
                            }
                        }
                        val totalNumeric = primaryList.sumOf { it.amountNumeric ?: 0 }

                        val displayFeeAmount = when {
                            primaryRecord != null -> "₹" + java.text.NumberFormat.getNumberInstance(java.util.Locale("en", "IN")).format(totalNumeric.takeIf { it > 0 } ?: (primaryRecord.amountNumeric ?: 0))
                            else -> "₹0"
                        }
                        val outstandingAmount = if (outstandingTotalNumeric > 0) {
                            "₹" + java.text.NumberFormat.getNumberInstance(java.util.Locale("en", "IN")).format(outstandingTotalNumeric)
                        } else {
                            unpaidRecord?.amount ?: "₹0"
                        }
                        val paidAmount = if (paidTotalNumeric > 0) {
                            "₹" + java.text.NumberFormat.getNumberInstance(java.util.Locale("en", "IN")).format(paidTotalNumeric)
                        } else {
                            paidRecord?.amount ?: displayFeeAmount
                        }

                        val paymentOrDueDate = primaryRecord?.paymentDate?.takeIf { it.isNotBlank() }
                            ?: primaryRecord?.dueDate
                            ?: "--"
                        val invoiceNo = primaryRecord?.let { "NH${it.id.toString().padStart(4, '0')}" } ?: "--"
                        val feePeriod = primaryRecord?.title ?: "$currentPeriodLabel Tuition"

                        val hasAnyPaid = primaryList.any { it.isPaid || it.status.equals("paid", ignoreCase = true) }
                        val hasUnpaid = primaryList.any { !it.isPaid && !it.status.equals("paid", ignoreCase = true) }
                        val hasPartiallyPaid = primaryList.any { it.status.equals("partially paid", ignoreCase = true) } || (hasAnyPaid && hasUnpaid)

                        val feeStatusLabel: String
                        val feeStatusSubtitle: String
                        val clearDuesTitle: String
                        val clearDuesNotice: String

                        when {
                            primaryList.isEmpty() -> {
                                feeStatusLabel = "No Invoices"
                                feeStatusSubtitle = "No fee invoices have been assigned for $currentPeriodLabel yet."
                                clearDuesTitle = "No Fee Invoices Yet"
                                clearDuesNotice = "No fee invoices have been recorded for your account yet."
                            }
                            hasPartiallyPaid -> {
                                feeStatusLabel = "Partially Paid"
                                feeStatusSubtitle = "Part of your $currentPeriodLabel fee is settled; remaining balance is due."
                                clearDuesTitle = "Balance Fee Due ($currentPeriodLabel)"
                                clearDuesNotice = "Remaining balance of $outstandingAmount is due on ${unpaidRecord?.dueDate ?: "scheduled date"}."
                            }
                            hasUnpaid -> {
                                val isOverdue = unpaidRecord?.status.equals("overdue", ignoreCase = true)
                                feeStatusLabel = if (isOverdue) "Overdue" else "Unpaid / Pending"
                                feeStatusSubtitle = if (isOverdue) {
                                    "Payment for $currentPeriodLabel was due on ${unpaidRecord?.dueDate ?: "prior date"}."
                                } else {
                                    "Tuition due by ${unpaidRecord?.dueDate ?: "scheduled date"}."
                                }
                                clearDuesTitle = if (isOverdue) "Overdue Fee Notice" else "Pending Fee Due ($currentPeriodLabel)"
                                clearDuesNotice = if (isOverdue) {
                                    "Your fee payment of $outstandingAmount was due on ${unpaidRecord?.dueDate ?: "prior date"}. Please clear your dues promptly."
                                } else {
                                    "Your $currentPeriodLabel fee payment of $outstandingAmount is pending. Due date: ${unpaidRecord?.dueDate ?: "10 Dec 2026"}."
                                }
                            }
                            else -> {
                                feeStatusLabel = "Paid"
                                feeStatusSubtitle = "Your $currentPeriodLabel fee has been paid in full."
                                clearDuesTitle = "All Dues Cleared"
                                clearDuesNotice = "All academy fee dues for $currentPeriodLabel are settled."
                            }
                        }

                        current.copy(
                            isLoading = false,
                            studentName = studentName,
                            studentInitials = studentInitials,
                            studentId = studentIdStr,
                            studentClass = studentClass,
                            currentPeriodLabel = currentPeriodLabel,
                            feeStatusLabel = feeStatusLabel,
                            feeStatusSubtitle = feeStatusSubtitle,
                            feePeriod = feePeriod,
                            paymentDate = paymentOrDueDate,
                            invoiceNo = invoiceNo,
                            paidFeeAmount = if (hasAnyPaid) paidAmount else displayFeeAmount,
                            outstandingFeeAmount = outstandingAmount,
                            hasPaidFee = !hasUnpaid && hasAnyPaid,
                            hasOutstandingFee = hasUnpaid,
                            clearDuesTitle = clearDuesTitle,
                            clearDuesNotice = clearDuesNotice,
                            currentMonthInvoices = currentFees.map { it.toHistoryItem() },
                            pastInvoices = pastFees.map { it.toHistoryItem() }
                        )
                    }
                }.onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Failed to load fee information."
                        )
                    }
                }
            }
        }
    }

    fun onGenerateInvoiceClicked() {
        _uiState.update { it.copy(isInvoiceGenerated = true) }
    }

    fun onBackClicked() {
        _uiState.update { it.copy(navigationEvent = FeesInvoicesNavigationEvent.NavigateBack) }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigationEvent = FeesInvoicesNavigationEvent.None) }
    }
}
