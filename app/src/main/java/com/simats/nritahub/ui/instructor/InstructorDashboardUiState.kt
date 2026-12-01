package com.simats.nritahub.ui.instructor

enum class InstructorTab { TODAY, BATCHES, REVIEWS, PROFILE }

data class PracticeReviewItem(
    val id: Int? = null,
    val studentNameAndTopic: String,
    val submissionDetail: String,
    val isHighlighted: Boolean = false
)

data class InstructorBatchCardItem(
    val id: Int,
    val timeText: String,
    val title: String,
    val detailText: String,
    val scheduleText: String,
    val isHighlighted: Boolean = false
)

sealed interface InstructorDashboardNavigationEvent {
    data object None : InstructorDashboardNavigationEvent
    data object NavigateBack : InstructorDashboardNavigationEvent
    data object MarkAttendance : InstructorDashboardNavigationEvent
    data class OpenReviewDetail(val submissionId: Int? = null) : InstructorDashboardNavigationEvent
    data object NotificationsClicked : InstructorDashboardNavigationEvent
}

data class InstructorDashboardUiState(
    val headerNumber: String = "24",
    val title: String = "Namaste",
    val selectedTab: InstructorTab = InstructorTab.TODAY,
    val instructorInitials: String = "MI",
    val dateAndAcademyText: String = "Sri Kanchi Shethira Kala Mandir",
    val classesTodayCount: String = "0",
    val toReviewCount: String = "0",
    val totalStudentsCount: String = "0",
    val teachingBatches: List<InstructorBatchCardItem> = emptyList(),
    val reviewItems: List<PracticeReviewItem> = emptyList(),
    val encouragementNotice: String = "A little encouragement goes a long way. Share one strength and one next step in every review.",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedReviewSubmissionId: Int? = null,
    val navigationEvent: InstructorDashboardNavigationEvent = InstructorDashboardNavigationEvent.None
)
