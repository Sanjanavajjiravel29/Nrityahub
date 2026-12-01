package com.simats.nritahub.ui.schedule

import com.simats.nritahub.ui.home.HomeTab

data class ScheduleCheckItem(
    val title: String,
    val isChecked: Boolean = false
)

sealed interface ClassScheduleNavigationEvent {
    data object None : ClassScheduleNavigationEvent
    data object NavigateToHome : ClassScheduleNavigationEvent
    data object NavigateToClassDetail : ClassScheduleNavigationEvent
}

data class BatchScheduleItem(
    val batchName: String,
    val danceStyle: String,
    val days: String,
    val timing: String,
    val studio: String,
    val instructorName: String
)

data class ClassScheduleUiState(
    val headerNumber: String = "08",
    val title: String = "Class schedule",
    val batchSummarySubtitle: String = "Loading enrolled batches...",
    val scheduleItems: List<BatchScheduleItem> = emptyList(),
    val primaryLocationTitle: String = "Academy Studio",
    val primaryLocationSubtitle: String = "Studio assignment appears with your enrolled batch",
    val isLoading: Boolean = false,
    val checklistItems: List<ScheduleCheckItem> = listOf(
        ScheduleCheckItem("Dance Note", true),
        ScheduleCheckItem("Theory Book", false),
        ScheduleCheckItem("Water Bottle", true),
        ScheduleCheckItem("Salangai / Nattuvangam", false),
        ScheduleCheckItem("Practice Saree / Uniform", true)
    ),
    val selectedTab: HomeTab = HomeTab.SCHEDULE,
    val navigationEvent: ClassScheduleNavigationEvent = ClassScheduleNavigationEvent.None
)
