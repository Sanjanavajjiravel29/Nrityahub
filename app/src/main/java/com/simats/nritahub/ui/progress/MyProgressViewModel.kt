package com.simats.nritahub.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.repository.AttendanceRepository
import com.simats.nritahub.data.repository.AuthRepository
import com.simats.nritahub.data.repository.HomeworkRepository
import com.simats.nritahub.ui.home.HomeTab
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MyProgressViewModel(
    private val attendanceRepository: AttendanceRepository = AttendanceRepository(),
    private val homeworkRepository: HomeworkRepository = HomeworkRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyProgressUiState())
    val uiState: StateFlow<MyProgressUiState> = _uiState.asStateFlow()

    init {
        loadProgress()
    }

    fun loadProgress() {
        viewModelScope.launch {
            coroutineScope {
                val profileDeferred = async { authRepository.fetchProfile() }
                val attendanceDeferred = async { attendanceRepository.getStudentAttendance() }
                val homeworkDeferred = async { homeworkRepository.listHomework() }
                val submissionsDeferred = async { homeworkRepository.listSubmissions() }

                val profileRes = profileDeferred.await()
                val attendanceRes = attendanceDeferred.await()
                val homeworkRes = homeworkDeferred.await()
                val submissionsRes = submissionsDeferred.await()

                _uiState.update { current ->
                    var next = current

                    profileRes.onSuccess { profile ->
                        val batchTitle = profile.enrolledBatches
                            .mapNotNull { it.batchName?.takeIf { n -> n.isNotBlank() } }
                            .joinToString(", ")
                            .ifBlank { profile.batchName?.takeIf { it.isNotBlank() } ?: "Current Term" }
                        val batchInstructor = profile.enrolledBatches
                            .firstOrNull { !it.instructorName.isNullOrBlank() }?.instructorName
                            ?: profile.instructorName
                        next = next.copy(
                            monthLabel = batchTitle,
                            instructorName = batchInstructor ?: next.instructorName,
                            instructorInitials = computeInitials(batchInstructor ?: next.instructorName)
                        )
                    }

                    attendanceRes.onSuccess { att ->
                        if (att.totalClasses > 0) {
                            val pctText = att.percentageText.takeIf { it.isNotBlank() && it != "--" }
                                ?: "${att.percentage}%"
                            val badge = when {
                                att.percentage >= 85 -> "$pctText · Excellent"
                                att.percentage >= 70 -> "$pctText · Good"
                                else -> "$pctText · Needs Focus"
                            }
                            next = next.copy(
                                totalClassesAttended = att.presentClasses.toString(),
                                totalSessionsInMonth = att.totalClasses.toString(),
                                attendancePercentage = pctText,
                                attendanceBadgeLabel = badge
                            )
                        } else {
                            next = next.copy(
                                totalClassesAttended = "0",
                                totalSessionsInMonth = "0",
                                attendancePercentage = "--",
                                attendanceBadgeLabel = "No Classes Recorded"
                            )
                        }
                    }

                    homeworkRes.onSuccess { hw ->
                        val total = hw.homework.size
                        val submitted = hw.homework.count { it.isSubmitted == true }
                        next = next.copy(
                            assignmentsSubmitted = if (total > 0) "$submitted / $total submitted" else "0 / 0 submitted"
                        )
                    }

                    submissionsRes.onSuccess { subResp ->
                        val totalSubs = subResp.submissions.size
                        val reviewedSubs = subResp.submissions.filter {
                            it.hasReview == true || (!it.feedback.isNullOrBlank() && it.status.equals("Reviewed", ignoreCase = true))
                        }
                        val latestReviewed = reviewedSubs.firstOrNull()
                        val comment = if (latestReviewed != null && !latestReviewed.feedback.isNullOrBlank()) {
                            val clean = latestReviewed.feedback.substringBefore("[AI-Observed").trim()
                                .ifBlank { latestReviewed.feedback.trim() }
                            val reviewer = latestReviewed.reviewerName?.takeIf { it.isNotBlank() } ?: next.instructorName
                            "$reviewer: \"$clean\""
                        } else {
                            "No instructor feedback yet. Submit your practice recording to receive feedback."
                        }
                        val reviewerName = latestReviewed?.reviewerName?.takeIf { it.isNotBlank() } ?: next.instructorName
                        next = next.copy(
                            practiceWeeklyScore = "${reviewedSubs.size} / $totalSubs reviewed",
                            totalPracticeTime = "$totalSubs submission(s)",
                            instructorName = reviewerName,
                            instructorInitials = computeInitials(reviewerName),
                            instructorComment = comment
                        )
                    }

                    next
                }
            }
        }
    }

    private fun computeInitials(name: String): String {
        val parts = name.trim().split("\\s+".toRegex()).filter { it.isNotBlank() }
        return when {
            parts.size >= 2 -> "${parts[0].first().uppercase()}${parts[1].first().uppercase()}"
            parts.isNotEmpty() -> parts[0].take(2).uppercase()
            else -> "IN"
        }
    }

    fun onViewAttendanceHistoryClicked() {
        _uiState.update { it.copy(navigationEvent = MyProgressNavigationEvent.ViewAttendanceHistory) }
    }

    fun onTabSelected(tab: HomeTab) {
        if (tab == HomeTab.HOME) {
            _uiState.update { it.copy(navigationEvent = MyProgressNavigationEvent.NavigateToHome) }
        } else {
            _uiState.update { it.copy(selectedTab = tab) }
        }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigationEvent = MyProgressNavigationEvent.None) }
    }
}
