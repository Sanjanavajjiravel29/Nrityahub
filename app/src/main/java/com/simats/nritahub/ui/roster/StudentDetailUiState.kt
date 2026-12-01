package com.simats.nritahub.ui.roster

data class StudentAttendanceRecordSummary(
    val date: String,
    val status: String,
    val batchName: String
)

data class StudentSubmissionSummaryItem(
    val id: Int,
    val topic: String,
    val status: String,
    val submittedAt: String,
    val feedbackPreview: String? = null
)

sealed interface StudentDetailNavigationEvent {
    data object None : StudentDetailNavigationEvent
    data object NavigateBack : StudentDetailNavigationEvent
    data class OpenSubmissionReview(val submissionId: Int) : StudentDetailNavigationEvent
}

data class StudentDetailUiState(
    val studentId: Int = 0,
    val initials: String = "NH",
    val fullName: String = "",
    val email: String = "",
    val mobile: String = "",
    val username: String = "",
    val status: String = "Active",
    val batchName: String = "",
    val danceStyle: String = "",
    val level: String = "",
    val studio: String = "",
    val scheduleText: String = "",
    val attendancePercentageText: String = "--",
    val attendanceClassesText: String = "No attendance recorded",
    val presentCount: Int = 0,
    val absentCount: Int = 0,
    val excusedCount: Int = 0,
    val recentAttendance: List<StudentAttendanceRecordSummary> = emptyList(),
    val submissionsCount: Int = 0,
    val submissions: List<StudentSubmissionSummaryItem> = emptyList(),
    val isLoading: Boolean = false,
    val isAccessDenied: Boolean = false,
    val errorMessage: String? = null,
    val navigationEvent: StudentDetailNavigationEvent = StudentDetailNavigationEvent.None
)
