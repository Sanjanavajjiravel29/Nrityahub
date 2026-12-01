package com.simats.nritahub.ui.roster

import com.simats.nritahub.ui.instructor.InstructorTab

data class BatchInfo(
    val id: String,
    val title: String,
    val schedule: String,
    val studentCountBadge: String,
    val studioBadge: String,
    val numericId: Int? = null
)

data class StudentRosterItem(
    val initials: String,
    val name: String,
    val levelAndAttendance: String,
    val numericId: Int? = null,
    val email: String? = null
)

sealed interface BatchStudentRosterNavigationEvent {
    data object None : BatchStudentRosterNavigationEvent
    data object NavigateToToday : BatchStudentRosterNavigationEvent
    data object NavigateToReviews : BatchStudentRosterNavigationEvent
    data object NavigateToProfile : BatchStudentRosterNavigationEvent
    data object NavigateBack : BatchStudentRosterNavigationEvent
    data class StudentClicked(val studentId: Int, val studentName: String, val batchName: String?) : BatchStudentRosterNavigationEvent
    data object OpenBatchAttendanceClicked : BatchStudentRosterNavigationEvent
}

data class BatchStudentRosterUiState(
    val headerNumber: String = "25",
    val title: String = "Your learners",
    val selectedBatchId: String = "",
    val batches: List<BatchInfo> = emptyList(),
    val batchStudents: List<StudentRosterItem> = emptyList(),
    val guidanceNotice: String = "Select a learner to view practice recordings, attendance, and feedback.",
    val selectedTab: InstructorTab = InstructorTab.BATCHES,
    val isLoading: Boolean = false,
    val isLoadingStudents: Boolean = false,
    val errorMessage: String? = null,
    val navigationEvent: BatchStudentRosterNavigationEvent = BatchStudentRosterNavigationEvent.None
)
