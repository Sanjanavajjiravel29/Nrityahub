package com.simats.nritahub.ui.admintimetable

data class AdminTimetableBatchItem(
    val id: Int,
    val batchName: String,
    val danceStyle: String,
    val level: String,
    val instructorName: String,
    val daysText: String,
    val daysList: List<String>,
    val startTimeText: String,
    val endTimeText: String,
    val durationText: String,
    val venue: String,
    val status: String,
    val enrolledCount: Int,
    val capacity: Int,
    val hasSchedule: Boolean
)

enum class TimetableViewMode { BY_BATCH, BY_DAY }

sealed interface AdminTimetableNavigationEvent {
    data object None : AdminTimetableNavigationEvent
    data object NavigateBack : AdminTimetableNavigationEvent
}

data class AdminTimetableUiState(
    val title: String = "Academy Class Schedule & Timetable",
    val subtitle: String = "All academy batches, instructor assignments, timings, and studio rooms",
    val viewMode: TimetableViewMode = TimetableViewMode.BY_BATCH,
    val selectedDayFilter: String = "All",
    val dayFilters: List<String> = listOf("All", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
    val showActiveOnly: Boolean = false,
    val batches: List<AdminTimetableBatchItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val navigationEvent: AdminTimetableNavigationEvent = AdminTimetableNavigationEvent.None
)
