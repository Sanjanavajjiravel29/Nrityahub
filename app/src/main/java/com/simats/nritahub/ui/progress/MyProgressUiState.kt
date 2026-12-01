package com.simats.nritahub.ui.progress

import com.simats.nritahub.ui.home.HomeTab

sealed interface MyProgressNavigationEvent {
    data object None : MyProgressNavigationEvent
    data object NavigateToHome : MyProgressNavigationEvent
    data object ViewAttendanceHistory : MyProgressNavigationEvent
}

data class MyProgressUiState(
    val headerNumber: String = "14",
    val title: String = "Monthly progress report",
    val subtitle: String = "Monthly report & feedback curated by your instructor",
    val instructorName: String = "Instructor",
    val instructorInitials: String = "IN",
    val monthLabel: String = "Current Term",
    val totalClassesAttended: String = "0",
    val totalSessionsInMonth: String = "0",
    val attendancePercentage: String = "--",
    val attendanceBadgeLabel: String = "No Classes Yet",
    val practiceWeeklyScore: String = "0 / 0",
    val totalPracticeTime: String = "--",
    val assignmentsSubmitted: String = "0 / 0 submitted",
    val instructorComment: String = "No instructor feedback yet. Submit your practice recording to receive feedback.",
    val selectedTab: HomeTab = HomeTab.PROGRESS,
    val navigationEvent: MyProgressNavigationEvent = MyProgressNavigationEvent.None
)
