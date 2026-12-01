package com.simats.nritahub.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.repository.AdminRepository
import com.simats.nritahub.data.repository.AdminStatsResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal fun resolveAdminAttentionEvent(actionType: String): AdministratorDashboardNavigationEvent {
    return when (actionType) {
        "add_announcement", "announcement" -> AdministratorDashboardNavigationEvent.PublishProgramClicked
        "nav_schedule", "schedule" -> AdministratorDashboardNavigationEvent.TimetableClicked
        else -> AdministratorDashboardNavigationEvent.AttentionItemClicked(actionType)
    }
}

class AdministratorDashboardViewModel(
    private val adminRepository: AdminRepository = AdminRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdministratorDashboardUiState())
    val uiState: StateFlow<AdministratorDashboardUiState> = _uiState.asStateFlow()

    init {
        fetchDashboardStats()
    }

    fun fetchDashboardStats() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            when (val result = adminRepository.getDashboardStats()) {
                is AdminStatsResult.Success -> {
                    val stats = result.stats
                    val fee = stats.feeCollection

                    _uiState.update { current ->
                        current.copy(
                            isLoading = false,
                            errorMessage = null,
                            enrolledStudentsCount = stats.enrolledStudentsCount ?: current.enrolledStudentsCount,
                            batchEnrollmentsCount = stats.batchEnrollmentsCount ?: current.batchEnrollmentsCount,
                            activeInstructorsCount = stats.activeInstructorsCount ?: current.activeInstructorsCount,
                            activeStaffCount = stats.activeStaffCount ?: current.activeStaffCount,
                            activeBatchesCount = stats.activeBatchesCount ?: current.activeBatchesCount,
                            calculatedSalaryTotal = formatRupeeDisplay(stats.calculatedSalaryTotal, null)
                                .ifBlank { current.calculatedSalaryTotal },
                            payrollPeriodLabel = stats.periodLabel?.takeIf { it.isNotBlank() } ?: current.payrollPeriodLabel,
                            feeCollectionTitle = fee?.title ?: current.feeCollectionTitle,
                            feePercentageText = fee?.feePercentageText ?: current.feePercentageText,
                            totalCollectedAmount = formatRupeeDisplay(fee?.totalCollectedAmount)
                                .ifBlank { current.totalCollectedAmount },
                            totalBilledText = formatRupeeDisplay(fee?.totalBilledText)
                                .ifBlank { current.totalBilledText },
                            collectionProgress = (fee?.collectionProgress ?: current.collectionProgress).coerceIn(0f, 1f),
                            pendingAmountText = formatRupeeDisplay(fee?.pendingAmountText)
                                .ifBlank { current.pendingAmountText },
                            overdueAmountText = formatRupeeDisplay(fee?.overdueAmountText)
                                .ifBlank { current.overdueAmountText },
                            recitalNotice = stats.recitalNotice ?: current.recitalNotice
                        )
                    }
                }
                is AdminStatsResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun onTabSelected(tab: AdminTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun onManageCollectionsClicked() {
        _uiState.update { it.copy(navigationEvent = AdministratorDashboardNavigationEvent.ManageCollections) }
    }

    fun onManageSchedulesClicked() {
        _uiState.update { it.copy(navigationEvent = AdministratorDashboardNavigationEvent.ManageSchedules) }
    }

    fun onAttentionItemClicked(actionType: String) {
        _uiState.update { it.copy(navigationEvent = resolveAdminAttentionEvent(actionType)) }
    }

    fun onBackClicked() {
        _uiState.update { it.copy(navigationEvent = AdministratorDashboardNavigationEvent.NavigateBack) }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigationEvent = AdministratorDashboardNavigationEvent.None) }
    }
}
