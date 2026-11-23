package com.simats.nritahub.ui.instructor

enum class InstructorTab { TODAY, BATCHES, REVIEWS, PROFILE }

data class PracticeReviewItem(
    val id: Int? = null,
    val studentNameAndTopic: String,
    val submissionDetail: String,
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
    val classesTodayCount: String = "2",
    val toReviewCount: String = "0",
    val totalStudentsCount: String = "38",
    val class1Time: String = "4:30–5:30 PM",
    val class1Title: String = "Bharatanatyam Foundation F2",
    val class1Detail: String = "18 students · Studio 1 · Hasta basics",
    val class1Status: String = "Attendance not marked",
    val class1Badge: String = "To do",
    val class2Time: String = "6:00–7:00 PM",
    val class2Title: String = "Bharatanatyam Foundation F1",
    val class2Detail: String = "20 students · Studio 2 · Tatta Adavu & posture",
    val reviewItems: List<PracticeReviewItem> = emptyList(),
    val encouragementNotice: String = "A little encouragement goes a long way. Share one strength and one next step in every review.",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedReviewSubmissionId: Int? = null,
    val navigationEvent: InstructorDashboardNavigationEvent = InstructorDashboardNavigationEvent.None
)
