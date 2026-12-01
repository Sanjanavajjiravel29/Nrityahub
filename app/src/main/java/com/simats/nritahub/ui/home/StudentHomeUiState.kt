package com.simats.nritahub.ui.home

enum class HomeTab {
    HOME, SCHEDULE, PRACTICE, PROGRESS
}

sealed interface StudentHomeNavigationEvent {
    data object None : StudentHomeNavigationEvent
    data object ViewClassDetails : StudentHomeNavigationEvent
    data class OpenSadhana(val homeworkId: Int?) : StudentHomeNavigationEvent
    data object ExploreEvents : StudentHomeNavigationEvent
    data object NotificationsClicked : StudentHomeNavigationEvent
}

data class StudentScheduleCardItem(
    val batchName: String,
    val classDaysText: String,
    val timingText: String,
    val studioText: String,
    val instructorText: String
)

data class StudentHomeUiState(
    val headerNumber: String = "07",
    val title: String = "Namaskaram",
    val selectedTab: HomeTab = HomeTab.HOME,
    val studentInitials: String = "ST",
    val studentTagline: String = "Loading batch details...",
    val nextClassBadge: String = "CLASS SCHEDULE",
    val nextClassDate: String = "",
    val nextClassTitle: String = "Loading class schedule...",
    val nextClassReminderText: String = "",
    val nextClassNoteText: String = "",
    val scheduleCards: List<StudentScheduleCardItem> = emptyList(),
    val scheduleEmptyMessage: String = "Checking enrolled batch schedule...",
    val feeSummaryText: String = "Loading fee summary...",
    val attendanceSummaryText: String = "Loading attendance...",
    val sadhanaHomeworkId: Int? = null,
    val sadhanaTitle: String = "No practice tasks assigned yet.",
    val sadhanaSubtitle: String = "Your instructor's assigned practice will appear here.",
    val sadhanaStatus: String? = null,
    val isSadhanaLoading: Boolean = false,
    val attendancePercentage: String = "--",
    val attendanceRatio: String = "No classes yet",
    val practiceWeeklyScore: String = "0/0",
    val practiceWeeklyLabel: String = "Practice completed",
    val instructorFeedback: String = "No instructor feedback yet. Submit your practice video to receive guidance.",
    val upcomingEventsHeading: String = "UPCOMING EVENTS",
    val upcomingEventsDescription: String = "Stay updated with upcoming academy programmes, performances, workshops and registrations.",
    val navigationEvent: StudentHomeNavigationEvent = StudentHomeNavigationEvent.None
)
