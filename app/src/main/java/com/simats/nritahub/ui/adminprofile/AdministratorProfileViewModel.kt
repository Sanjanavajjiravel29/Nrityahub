package com.simats.nritahub.ui.adminprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.repository.AdminRepository
import com.simats.nritahub.data.repository.AdminStatsResult
import com.simats.nritahub.data.session.UserSessionManager
import com.simats.nritahub.ui.admin.AdminTab
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal fun resolveAdminProfileTabEvent(tab: AdminTab): AdministratorProfileNavigationEvent {
    return when (tab) {
        AdminTab.OVERVIEW -> AdministratorProfileNavigationEvent.NavigateToOverview
        AdminTab.BATCHES -> AdministratorProfileNavigationEvent.NavigateToBatches
        AdminTab.FEES -> AdministratorProfileNavigationEvent.NavigateToFees
        AdminTab.PROFILE -> AdministratorProfileNavigationEvent.None
    }
}

class AdministratorProfileViewModel(
    private val adminRepository: AdminRepository = AdminRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdministratorProfileUiState())
    val uiState: StateFlow<AdministratorProfileUiState> = _uiState.asStateFlow()

    init {
        loadAdminProfileAndSummary()
    }

    fun loadAdminProfileAndSummary() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val activeUserId = UserSessionManager.getActiveUserId()

            val statsDeferred = async { adminRepository.getDashboardStats() }
            val userDeferred = activeUserId?.let { async { adminRepository.getUser(it) } }

            val statsResult = statsDeferred.await()
            val userResult = userDeferred?.await()

            var summaryText = _uiState.value.academySummaryBadge
            if (statsResult is AdminStatsResult.Success) {
                val s = statsResult.stats
                val students = s.enrolledStudentsCount ?: "0"
                val staff = s.activeStaffCount ?: "0"
                val batches = s.activeBatchesCount ?: "0"
                summaryText = "$students enrolled students · $staff staff · $batches active batches"
            }

            userResult?.onSuccess { user ->
                val parts = user.fullName.trim().split("\\s+".toRegex()).filter { it.isNotBlank() }
                val computedInitials = user.initials?.takeIf { it.isNotBlank() } ?: when {
                    parts.isEmpty() -> "AD"
                    parts.size == 1 -> parts[0].take(2).uppercase()
                    else -> "${parts[0].first()}${parts[1].first()}".uppercase()
                }
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        userInitials = computedInitials,
                        adminName = user.fullName,
                        adminTitle = user.staffRole?.takeIf { it.isNotBlank() } ?: current.adminTitle,
                        emailAddress = user.email,
                        mobileNumber = user.mobile?.takeIf { it.isNotBlank() } ?: "Not provided",
                        academySummaryBadge = summaryText
                    )
                }
            }?.onFailure {
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        academySummaryBadge = summaryText
                    )
                }
            } ?: run {
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        academySummaryBadge = summaryText
                    )
                }
            }
        }
    }

    fun onEditProfileClicked() {
        _uiState.update { it.copy(navigationEvent = AdministratorProfileNavigationEvent.EditProfileClicked) }
    }

    fun onSignOutClicked() {
        _uiState.update { it.copy(navigationEvent = AdministratorProfileNavigationEvent.SignOutClicked) }
    }

    fun onTabSelected(tab: AdminTab) {
        val navEvent = resolveAdminProfileTabEvent(tab)
        if (navEvent != AdministratorProfileNavigationEvent.None) {
            _uiState.update { it.copy(navigationEvent = navEvent) }
        }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigationEvent = AdministratorProfileNavigationEvent.None) }
    }
}
