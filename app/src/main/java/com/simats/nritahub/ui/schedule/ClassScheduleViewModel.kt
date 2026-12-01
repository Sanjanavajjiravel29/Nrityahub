package com.simats.nritahub.ui.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.repository.AuthRepository
import com.simats.nritahub.ui.home.HomeTab
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ClassScheduleViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClassScheduleUiState())
    val uiState: StateFlow<ClassScheduleUiState> = _uiState.asStateFlow()

    init {
        loadSchedule()
    }

    fun loadSchedule() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.fetchProfile().onSuccess { profile ->
                val items = if (profile.enrolledBatches.isNotEmpty()) {
                    profile.enrolledBatches.map { b ->
                        val timing = listOfNotNull(
                            b.startTime?.takeIf { it.isNotBlank() },
                            b.endTime?.takeIf { it.isNotBlank() }
                        ).joinToString(" – ").ifBlank { "Timing to be announced" }
                        BatchScheduleItem(
                            batchName = b.batchName ?: "Enrolled Batch",
                            danceStyle = b.danceStyle ?: "Dance",
                            days = formatDaysFull(b.days) ?: "Schedule active",
                            timing = timing,
                            studio = b.studio?.takeIf { it.isNotBlank() } ?: "Academy Studio",
                            instructorName = b.instructorName?.takeIf { it.isNotBlank() } ?: "Instructor"
                        )
                    }
                } else if (!profile.batchName.isNullOrBlank()) {
                    val timing = listOfNotNull(
                        profile.startTime?.takeIf { it.isNotBlank() },
                        profile.endTime?.takeIf { it.isNotBlank() }
                    ).joinToString(" – ").ifBlank { "Timing to be announced" }
                    listOf(
                        BatchScheduleItem(
                            batchName = profile.batchName,
                            danceStyle = profile.danceStyle ?: "Dance",
                            days = formatDaysFull(profile.days) ?: "Schedule active",
                            timing = timing,
                            studio = profile.studio?.takeIf { it.isNotBlank() } ?: "Academy Studio",
                            instructorName = profile.instructorName?.takeIf { it.isNotBlank() } ?: "Instructor"
                        )
                    )
                } else {
                    emptyList()
                }

                val primary = items.firstOrNull()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        batchSummarySubtitle = if (items.isNotEmpty()) {
                            items.joinToString(", ") { b -> b.batchName }
                        } else {
                            "No batch enrolled yet"
                        },
                        scheduleItems = items,
                        primaryLocationTitle = primary?.studio ?: "No studio assigned yet",
                        primaryLocationSubtitle = if (primary != null) {
                            "${primary.batchName} · Instructor: ${primary.instructorName}"
                        } else {
                            "Contact administrator to enroll in a batch."
                        }
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        batchSummarySubtitle = "Unable to load schedule"
                    )
                }
            }
        }
    }

    fun toggleCheckItem(index: Int) {
        _uiState.update { currentState ->
            val updated = currentState.checklistItems.mapIndexed { i, item ->
                if (i == index) item.copy(isChecked = !item.isChecked) else item
            }
            currentState.copy(checklistItems = updated)
        }
    }

    fun onTabSelected(tab: HomeTab) {
        if (tab == HomeTab.HOME) {
            _uiState.update { it.copy(navigationEvent = ClassScheduleNavigationEvent.NavigateToHome) }
        } else {
            _uiState.update { it.copy(selectedTab = tab) }
        }
    }

    fun onClassClicked() {
        _uiState.update { it.copy(navigationEvent = ClassScheduleNavigationEvent.NavigateToClassDetail) }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigationEvent = ClassScheduleNavigationEvent.None) }
    }

    private fun formatDaysFull(rawDays: String?): String? {
        val cleaned = rawDays?.trim().orEmpty()
        if (cleaned.isEmpty()) return null
        val dayMap = mapOf(
            "mon" to "Monday", "monday" to "Monday",
            "tue" to "Tuesday", "tues" to "Tuesday", "tuesday" to "Tuesday",
            "wed" to "Wednesday", "wednesday" to "Wednesday",
            "thu" to "Thursday", "thur" to "Thursday", "thurs" to "Thursday", "thursday" to "Thursday",
            "fri" to "Friday", "friday" to "Friday",
            "sat" to "Saturday", "saturday" to "Saturday",
            "sun" to "Sunday", "sunday" to "Sunday"
        )
        return cleaned.split(",", "·", "&", "/")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(" · ") { token ->
                dayMap[token.lowercase()] ?: token
            }
            .takeIf { it.isNotBlank() }
    }
}
