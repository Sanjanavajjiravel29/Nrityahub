package com.simats.nritahub.ui.feemanagement

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.remote.dto.CreateFeeRequest
import com.simats.nritahub.data.remote.dto.FeeRecordDto
import com.simats.nritahub.data.remote.dto.FeeSummaryDto
import com.simats.nritahub.data.remote.dto.SalarySummaryDto
import com.simats.nritahub.data.repository.FeeRepository
import com.simats.nritahub.ui.admin.AdminTab
import com.simats.nritahub.ui.admin.RUPEE_SYMBOL
import com.simats.nritahub.ui.admin.formatRupeeDisplay
import com.simats.nritahub.ui.admin.formatRupeeInt
import com.simats.nritahub.ui.admin.parseMoneyDigits
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal fun resolveFeeManagementTabEvent(tab: AdminTab): FeeManagementNavigationEvent {
    return when (tab) {
        AdminTab.OVERVIEW -> FeeManagementNavigationEvent.NavigateToOverview
        AdminTab.BATCHES -> FeeManagementNavigationEvent.NavigateToBatches
        AdminTab.PROFILE -> FeeManagementNavigationEvent.NavigateToProfile
        AdminTab.FEES -> FeeManagementNavigationEvent.None
    }
}

class FeeManagementViewModel(
    private val feeRepository: FeeRepository = FeeRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeeManagementUiState())
    val uiState: StateFlow<FeeManagementUiState> = _uiState.asStateFlow()

    init {
        fetchFees()
    }

    fun fetchFees(period: String = _uiState.value.selectedPeriod) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, selectedPeriod = period) }
            val result = feeRepository.listFees(period = period)
            result.onSuccess { response ->
                val studentRecords = response.studentFees.map { it.toStudentFeeRecord() }
                val staffRecords = response.staffSalaries.map { it.toStaffSalaryRecord() }
                val activeLabel = response.periodLabel?.takeIf { it.isNotBlank() } ?: "December 2026"
                val feeSummary = computeFeeTotals(response.feeSummary, studentRecords, activeLabel)
                val salarySummary = computeSalaryTotals(response.salarySummary, staffRecords, activeLabel, response.payrollGenerated)
                val batchBreakdown = response.feeSummary?.batchSummaries?.map { bs ->
                    BatchFeeBreakdownItem(
                        batchId = bs.batchId,
                        batchName = bs.batchName,
                        totalBilledText = formatRupeeDisplay(bs.totalBilledText, bs.totalBilled),
                        totalCollectedText = formatRupeeDisplay(bs.totalCollectedText, bs.totalCollected),
                        outstandingText = formatRupeeDisplay(bs.outstandingAmountText, bs.outstandingAmount),
                        invoiceCount = bs.invoiceCount,
                        paidCount = bs.paidCount,
                        unpaidCount = bs.unpaidCount
                    )
                }.orEmpty()

                val periodOptions = buildList {
                    response.availablePeriods.forEach { opt ->
                        add(BillingPeriodOption(opt.period, opt.label))
                    }
                    if (none { it.period == "2026-12" }) add(0, BillingPeriodOption("2026-12", "December 2026"))
                    if (none { it.period == "all" }) add(BillingPeriodOption("all", "All History"))
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        selectedPeriod = response.billingPeriod ?: period,
                        activePeriodLabel = activeLabel,
                        availablePeriods = periodOptions,
                        payrollGenerated = response.salarySummary?.payrollGenerated ?: response.payrollGenerated,
                        studentFeeRecords = studentRecords,
                        staffSalaryRecords = staffRecords,
                        feeSummary = feeSummary,
                        batchSummaries = batchBreakdown,
                        salarySummary = salarySummary
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.localizedMessage ?: "Failed to load fee records."
                    )
                }
            }
        }
    }

    fun selectBillingPeriod(period: String) {
        if (period == _uiState.value.selectedPeriod && !_uiState.value.isLoading) return
        fetchFees(period)
    }

    fun syncMonthlyCycle() {
        if (_uiState.value.isGeneratingCycle) return
        val targetPeriod = if (_uiState.value.selectedPeriod == "all") "2026-12" else _uiState.value.selectedPeriod
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingCycle = true, errorMessage = null, successMessage = null) }
            feeRepository.generateMonthlyCycle(targetPeriod)
                .onSuccess { res ->
                    _uiState.update {
                        it.copy(
                            isGeneratingCycle = false,
                            successMessage = res.message ?: "Monthly cycle synchronized."
                        )
                    }
                    fetchFees(targetPeriod)
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isGeneratingCycle = false,
                            errorMessage = error.localizedMessage ?: "Failed to synchronize monthly cycle."
                        )
                    }
                }
        }
    }

    private fun computeFeeTotals(
        dto: FeeSummaryDto?,
        records: List<StudentFeeRecord>,
        fallbackPeriodLabel: String
    ): FeeTotalsSummary {
        if (dto != null) {
            return FeeTotalsSummary(
                periodLabel = dto.periodLabel?.takeIf { it.isNotBlank() } ?: fallbackPeriodLabel,
                totalBilledText = formatRupeeDisplay(dto.totalBilledDisplay, dto.totalBilled),
                totalCollectedText = formatRupeeDisplay(dto.totalCollectedDisplay, dto.totalCollected),
                pendingAmountText = formatRupeeDisplay(dto.pendingAmountDisplay, dto.pendingAmount),
                overdueAmountText = formatRupeeDisplay(dto.overdueAmountDisplay, dto.overdueAmount),
                outstandingAmountText = formatRupeeDisplay(dto.outstandingAmountDisplay, dto.outstandingAmount),
                totalInvoices = dto.totalInvoices,
                paidCount = dto.paidCount,
                pendingCount = dto.pendingCount,
                overdueCount = dto.overdueCount,
                paidStudentsCount = dto.paidStudentsCount,
                unpaidStudentsCount = dto.unpaidStudentsCount,
                collectionPct = dto.collectionPct,
                collectionProgress = dto.collectionProgress.coerceIn(0f, 1f)
            )
        }
        var totalBilled = 0
        var collected = 0
        var pending = 0
        var overdue = 0
        var paidCount = 0
        var pendingCount = 0
        var overdueCount = 0
        records.forEach { rec ->
            val amt = parseMoneyDigits(rec.feeAmount)
            totalBilled += amt
            when {
                rec.isPaid || rec.status.equals("Paid", ignoreCase = true) -> {
                    collected += amt
                    paidCount++
                }
                rec.status.equals("Overdue", ignoreCase = true) -> {
                    overdue += amt
                    overdueCount++
                }
                else -> {
                    pending += amt
                    pendingCount++
                }
            }
        }
        val pct = if (totalBilled > 0) ((collected * 100.0) / totalBilled).toInt() else 0
        val progress = if (totalBilled > 0) (collected.toFloat() / totalBilled.toFloat()).coerceIn(0f, 1f) else 0f
        return FeeTotalsSummary(
            periodLabel = fallbackPeriodLabel,
            totalBilledText = formatRupeeInt(totalBilled),
            totalCollectedText = formatRupeeInt(collected),
            pendingAmountText = formatRupeeInt(pending),
            overdueAmountText = formatRupeeInt(overdue),
            outstandingAmountText = formatRupeeInt(pending + overdue),
            totalInvoices = records.size,
            paidCount = paidCount,
            pendingCount = pendingCount,
            overdueCount = overdueCount,
            paidStudentsCount = paidCount,
            unpaidStudentsCount = pendingCount + overdueCount,
            collectionPct = pct,
            collectionProgress = progress
        )
    }

    private fun computeSalaryTotals(
        dto: SalarySummaryDto?,
        records: List<StaffSalaryRecord>,
        fallbackPeriodLabel: String,
        fallbackGenerated: Boolean
    ): SalaryTotalsSummary {
        if (dto != null) {
            return SalaryTotalsSummary(
                periodLabel = dto.periodLabel?.takeIf { it.isNotBlank() } ?: fallbackPeriodLabel,
                payrollGenerated = dto.payrollGenerated,
                totalPayableText = formatRupeeDisplay(dto.totalPayableDisplay, dto.totalPayable),
                totalPaidText = formatRupeeDisplay(dto.totalPaidDisplay, dto.totalPaid),
                outstandingSalaryText = formatRupeeDisplay(dto.outstandingSalaryDisplay, dto.outstandingSalary),
                staffCount = dto.staffCount,
                paidCount = dto.paidCount,
                pendingCount = dto.pendingCount
            )
        }
        var payable = 0
        var paid = 0
        var paidCount = 0
        var pendingCount = 0
        records.forEach { rec ->
            val amt = parseMoneyDigits(rec.netSalaryText)
            payable += amt
            if (rec.isPaid || rec.payoutStatus.equals("Paid", ignoreCase = true)) {
                paid += amt
                paidCount++
            } else {
                pendingCount++
            }
        }
        return SalaryTotalsSummary(
            periodLabel = fallbackPeriodLabel,
            payrollGenerated = fallbackGenerated && records.isNotEmpty(),
            totalPayableText = formatRupeeInt(payable),
            totalPaidText = formatRupeeInt(paid),
            outstandingSalaryText = formatRupeeInt((payable - paid).coerceAtLeast(0)),
            staffCount = records.size,
            paidCount = paidCount,
            pendingCount = pendingCount
        )
    }

    fun onFeeViewModeSelected(mode: FeeViewMode) {
        _uiState.update { it.copy(activeViewMode = mode, errorMessage = null) }
    }

    fun toggleAddFeeStructureForm() {
        _uiState.update { it.copy(showAddFeeStructureForm = !it.showAddFeeStructureForm, errorMessage = null) }
    }

    fun onNewFeeProgramNameChanged(name: String) {
        _uiState.update { it.copy(newFeeProgramNameInput = name) }
    }

    fun onNewFeeAmountChanged(amount: String) {
        _uiState.update { it.copy(newFeeAmountInput = amount) }
    }

    fun onNewFeeStudentNameChanged(name: String) {
        _uiState.update { it.copy(newFeeStudentNameInput = name) }
    }

    fun onNewFeeStudentIdChanged(studentId: String) {
        _uiState.update { it.copy(newFeeStudentIdInput = studentId) }
    }

    fun onNewFeeDueDateChanged(dueDate: String) {
        _uiState.update { it.copy(newFeeDueDateInput = dueDate) }
    }

    fun onAddFeeStructureSubmit() {
        val currentState = _uiState.value
        val studentName = currentState.newFeeStudentNameInput.trim()
        val studentIdentifier = currentState.newFeeStudentIdInput.trim()
        val programName = currentState.newFeeProgramNameInput.trim().ifBlank { "Academy Tuition Fee" }
        val amountDigits = parseMoneyDigits(currentState.newFeeAmountInput)
        val dueDate = currentState.newFeeDueDateInput.trim().ifBlank { null }

        if (studentName.isBlank() && studentIdentifier.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Student name or email/username is required.") }
            return
        }
        if (amountDigits <= 0) {
            _uiState.update { it.copy(errorMessage = "Enter a valid positive fee amount.") }
            return
        }

        val normalizedAmount = formatRupeeInt(amountDigits)

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val request = CreateFeeRequest(
                recordType = "student_fee",
                userName = studentName.ifBlank { null },
                userIdentifier = studentIdentifier.ifBlank { null },
                title = programName,
                amount = normalizedAmount,
                dueDate = dueDate,
                status = "Pending"
            )

            val result = feeRepository.createFee(request)
            result.onSuccess { createdFee ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        showAddFeeStructureForm = false,
                        newFeeProgramNameInput = "",
                        newFeeAmountInput = RUPEE_SYMBOL,
                        newFeeStudentNameInput = "",
                        newFeeStudentIdInput = "",
                        newFeeDueDateInput = "",
                        createdFeeSuccessName = createdFee.userName ?: studentName.ifBlank { studentIdentifier },
                        successMessage = "Fee invoice created for ${createdFee.userName ?: studentName}."
                    )
                }
                fetchFees()
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = error.localizedMessage ?: "Failed to create fee invoice."
                    )
                }
            }
        }
    }

    fun toggleStaffPayoutForm() {
        _uiState.update { it.copy(showStaffPayoutForm = !it.showStaffPayoutForm, errorMessage = null) }
    }

    fun onPayoutStaffNameChanged(name: String) {
        _uiState.update { it.copy(payoutStaffNameInput = name) }
    }

    fun onPayoutStaffRoleChanged(role: String) {
        _uiState.update { it.copy(payoutStaffRoleInput = role) }
    }

    fun onPayoutStaffSalaryChanged(salary: String) {
        _uiState.update { it.copy(payoutStaffSalaryInput = salary) }
    }

    fun onPayoutStaffUsernameChanged(username: String) {
        _uiState.update { it.copy(payoutStaffUsernameInput = username) }
    }

    fun onConfirmStaffPayoutSubmit() {
        val currentState = _uiState.value
        val staffName = currentState.payoutStaffNameInput.trim()
        val staffIdentifier = currentState.payoutStaffUsernameInput.trim()
        val amountDigits = parseMoneyDigits(currentState.payoutStaffSalaryInput)

        if (staffName.isBlank() && staffIdentifier.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Staff name or email/username is required.") }
            return
        }

        val matchedRecord = currentState.staffSalaryRecords.find {
            (staffName.isNotBlank() && it.staffName.contains(staffName, ignoreCase = true))
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }

            val result: Result<String> = when {
                matchedRecord?.numericId != null && matchedRecord.numericId > 0 -> {
                    feeRepository.updateFeeStatus(matchedRecord.numericId, "Paid")
                }
                else -> {
                    val finalAmount = when {
                        amountDigits > 0 -> formatRupeeInt(amountDigits)
                        matchedRecord != null -> matchedRecord.calculatedSalary
                        else -> {
                            _uiState.update { it.copy(isSubmitting = false, errorMessage = "Enter a valid positive salary amount.") }
                            return@launch
                        }
                    }
                    feeRepository.createFee(
                        CreateFeeRequest(
                            recordType = "staff_salary",
                            userId = matchedRecord?.userId,
                            userName = staffName.ifBlank { null },
                            userIdentifier = staffIdentifier.ifBlank { null },
                            title = currentState.payoutStaffRoleInput.trim().ifBlank { "Monthly Instructor Payout" },
                            amount = finalAmount,
                            status = "Paid"
                        )
                    ).map { "Salary payout recorded as Paid." }
                }
            }

            result.onSuccess {
                val resolvedName = matchedRecord?.staffName ?: staffName.ifBlank { staffIdentifier }
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        showStaffPayoutForm = false,
                        processedPayoutSuccessName = resolvedName,
                        successMessage = "Salary payout marked Paid for $resolvedName."
                    )
                }
                fetchFees()
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = error.localizedMessage ?: "Failed to record staff payout."
                    )
                }
            }
        }
    }

    fun toggleSalaryStatus(staffRecord: StaffSalaryRecord) {
        val nextStatus = if (staffRecord.isPaid) "Calculated" else "Paid"
        viewModelScope.launch {
            _uiState.update { it.copy(errorMessage = null) }
            val result: Result<String> = if (staffRecord.numericId != null && staffRecord.numericId > 0) {
                feeRepository.updateFeeStatus(staffRecord.numericId, nextStatus)
            } else {
                feeRepository.createFee(
                    CreateFeeRequest(
                        recordType = "staff_salary",
                        userId = staffRecord.userId ?: staffRecord.numericId?.let { kotlin.math.abs(it) },
                        userName = staffRecord.staffName,
                        title = "Monthly Instructor Salary",
                        amount = staffRecord.calculatedSalary,
                        dueDate = staffRecord.dueDate,
                        status = nextStatus
                    )
                ).map { "Salary payout updated." }
            }

            result.onSuccess {
                _uiState.update {
                    it.copy(processedPayoutSuccessName = if (nextStatus == "Paid") staffRecord.staffName else null)
                }
                fetchFees()
            }.onFailure { error ->
                _uiState.update {
                    it.copy(errorMessage = error.localizedMessage ?: "Failed to update salary status.")
                }
            }
        }
    }

    fun togglePaymentStatus(studentId: String) {
        val currentState = _uiState.value
        val record = currentState.studentFeeRecords.find { it.studentId == studentId }
        val recordId = record?.numericId ?: studentId.toIntOrNull()

        if (recordId == null || recordId <= 0) return

        val newStatus = if (record?.isPaid == true) "Pending" else "Paid"

        viewModelScope.launch {
            val result = feeRepository.updateFeeStatus(recordId, newStatus)
            result.onSuccess {
                fetchFees()
            }.onFailure { error ->
                _uiState.update {
                    it.copy(errorMessage = error.localizedMessage ?: "Failed to update payment status.")
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun onTabSelected(tab: AdminTab) {
        val event = resolveFeeManagementTabEvent(tab)
        if (event != FeeManagementNavigationEvent.None) {
            _uiState.update { it.copy(navigationEvent = event) }
        }
    }

    fun onBackClicked() {
        _uiState.update { it.copy(navigationEvent = FeeManagementNavigationEvent.NavigateBack) }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigationEvent = FeeManagementNavigationEvent.None) }
    }

    private fun FeeRecordDto.toStudentFeeRecord(): StudentFeeRecord {
        val paid = isPaid || status.equals("paid", ignoreCase = true)
        val subtitle = if (!batchName.isNullOrBlank()) "$title · $batchName" else title
        return StudentFeeRecord(
            studentId = id.toString(),
            studentName = userName ?: "Student #$userId",
            batchName = subtitle,
            feeAmount = formatRupeeDisplay(amount, amountNumeric),
            isPaid = paid,
            numericId = id,
            userId = userId,
            status = status,
            dueDate = dueDate,
            periodLabel = periodLabel,
            paymentDate = paymentDate,
            outstandingAmountText = outstandingAmount?.let { formatRupeeInt(it) }
        )
    }

    private fun FeeRecordDto.toStaffSalaryRecord(): StaffSalaryRecord {
        val paid = isPaid || status.equals("paid", ignoreCase = true)
        val netText = formatRupeeDisplay(netSalaryDisplay ?: amount, netSalary ?: amountNumeric)
        val basicText = formatRupeeDisplay(basicSalaryDisplay ?: amount, baseAmount ?: amountNumeric)
        return StaffSalaryRecord(
            staffId = if (id > 0) id.toString() else "staff_$userId",
            staffName = userName ?: "Instructor #$userId",
            role = staffRole?.takeIf { it.isNotBlank() } ?: userRole?.replaceFirstChar { it.uppercase() } ?: "Instructor",
            activeBatches = batchName?.takeIf { it.isNotBlank() } ?: title,
            calculatedSalary = netText,
            payoutStatus = status,
            isPaid = paid,
            numericId = id,
            userId = userId,
            dueDate = dueDate,
            periodLabel = periodLabel,
            basicSalaryText = basicText,
            allowanceText = formatRupeeDisplay(allowanceDisplay, allowanceAmount ?: 0),
            deductionText = formatRupeeDisplay(deductionDisplay, deductionAmount ?: discountAmount ?: 0),
            netSalaryText = netText,
            paymentDate = paymentDate
        )
    }
}
