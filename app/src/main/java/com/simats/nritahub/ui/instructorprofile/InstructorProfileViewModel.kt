package com.simats.nritahub.ui.instructorprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.repository.AdminRepository
import com.simats.nritahub.ui.instructor.InstructorBatchCardItem
import com.simats.nritahub.ui.instructor.InstructorTab
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class InstructorProfileViewModel(
    private val adminRepository: AdminRepository = AdminRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(InstructorProfileUiState())
    val uiState: StateFlow<InstructorProfileUiState> = _uiState.asStateFlow()

    init {
        loadTeachingBatches()
    }

    fun loadTeachingBatches() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = adminRepository.listBatches()
            result.onSuccess { batches ->
                val activeBatches = batches.filter {
                    it.status.isNullOrBlank() || it.status.equals("Active", ignoreCase = true)
                }
                val totalStudents = activeBatches.sumOf { it.enrolledCount ?: 0 }
                val batchWord = if (activeBatches.size == 1) "active batch" else "active batches"
                val studentWord = if (totalStudents == 1) "student" else "students"

                val mappedBatches = activeBatches.map { batch ->
                    val count = batch.enrolledCount ?: 0
                    val countWord = if (count == 1) "student" else "students"
                    val timeLabel = listOfNotNull(
                        batch.startTime?.takeIf { it.isNotBlank() },
                        batch.endTime?.takeIf { it.isNotBlank() }
                    ).joinToString("–").ifBlank { batch.days ?: "Scheduled" }
                    val detail = listOfNotNull(
                        "$count $countWord",
                        batch.studio?.takeIf { it.isNotBlank() },
                        batch.danceStyle?.takeIf { it.isNotBlank() }
                    ).joinToString(" · ")
                    InstructorBatchCardItem(
                        id = batch.id,
                        timeText = timeLabel,
                        title = batch.batchName,
                        detailText = detail,
                        scheduleText = batch.schedule ?: "${batch.days ?: ""} · $timeLabel".trim(' ', '·')
                    )
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        activeBatchesSummary = "${activeBatches.size} $batchWord · $totalStudents $studentWord",
                        teachingBatches = mappedBatches
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.localizedMessage
                    )
                }
            }
        }
    }

    fun onEditProfileClicked() {
        _uiState.update { it.copy(navigationEvent = InstructorProfileNavigationEvent.EditProfileClicked) }
    }

    fun onSignOutClicked() {
        _uiState.update { it.copy(navigationEvent = InstructorProfileNavigationEvent.SignOutClicked) }
    }

    fun onTabSelected(tab: InstructorTab) {
        val navEvent = when (tab) {
            InstructorTab.TODAY -> InstructorProfileNavigationEvent.NavigateToToday
            InstructorTab.BATCHES -> InstructorProfileNavigationEvent.NavigateToBatches(null)
            InstructorTab.REVIEWS -> InstructorProfileNavigationEvent.NavigateToReviews
            InstructorTab.PROFILE -> InstructorProfileNavigationEvent.None
        }
        if (navEvent != InstructorProfileNavigationEvent.None) {
            _uiState.update { it.copy(navigationEvent = navEvent) }
        }
    }

    fun onViewAllBatchesClicked(batchId: Int? = null) {
        _uiState.update { it.copy(navigationEvent = InstructorProfileNavigationEvent.NavigateToBatches(batchId)) }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigationEvent = InstructorProfileNavigationEvent.None) }
    }
}
