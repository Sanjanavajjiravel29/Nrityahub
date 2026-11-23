package com.simats.nritahub.ui.instructor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.repository.HomeworkRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class InstructorDashboardViewModel(
    private val homeworkRepository: HomeworkRepository = HomeworkRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(InstructorDashboardUiState())
    val uiState: StateFlow<InstructorDashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardSubmissions()
    }

    fun loadDashboardSubmissions() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = homeworkRepository.listSubmissions()
            result.onSuccess { response ->
                val submissions = response.submissions
                val pendingCount = submissions.count { it.status.equals("Pending", ignoreCase = true) }
                val mappedItems = submissions.take(5).mapIndexed { index, sub ->
                    PracticeReviewItem(
                        id = sub.id,
                        studentNameAndTopic = "${sub.studentName ?: "Student"} · ${sub.topic}",
                        submissionDetail = "Submitted ${sub.submittedTimeFormatted ?: sub.submittedAt} · ${sub.fileDetails ?: "Recording"}",
                        isHighlighted = (index == 0 && sub.status.equals("Pending", ignoreCase = true))
                    )
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        toReviewCount = pendingCount.toString(),
                        reviewItems = mappedItems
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

    fun onTabSelected(tab: InstructorTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun onMarkAttendanceClicked() {
        _uiState.update { it.copy(navigationEvent = InstructorDashboardNavigationEvent.MarkAttendance) }
    }

    fun onReviewClicked(submissionId: Int? = null) {
        _uiState.update {
            it.copy(
                selectedReviewSubmissionId = submissionId,
                navigationEvent = InstructorDashboardNavigationEvent.OpenReviewDetail(submissionId)
            )
        }
    }

    fun onNotificationsClicked() {
        _uiState.update { it.copy(navigationEvent = InstructorDashboardNavigationEvent.NotificationsClicked) }
    }

    fun onBackClicked() {
        _uiState.update { it.copy(navigationEvent = InstructorDashboardNavigationEvent.NavigateBack) }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigationEvent = InstructorDashboardNavigationEvent.None) }
    }
}
