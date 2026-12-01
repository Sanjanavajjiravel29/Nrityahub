package com.simats.nritahub.ui.admintimetable

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.remote.dto.BatchDto
import com.simats.nritahub.data.repository.AdminRepository
import com.simats.nritahub.ui.admin.computeClassDurationText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal fun BatchDto.toAdminTimetableBatchItem(): AdminTimetableBatchItem {
    val cleanDays = days?.trim().orEmpty()
    val cleanStart = startTime?.trim().orEmpty()
    val cleanEnd = endTime?.trim().orEmpty()
    val parsedDays = (daysList?.map { it.trim() }?.filter { it.isNotEmpty() }
        ?: cleanDays.split(",").map { it.trim() }.filter { it.isNotEmpty() })

    val hasSchedule = parsedDays.isNotEmpty() && cleanStart.isNotEmpty() && cleanEnd.isNotEmpty()
    val duration = if (hasSchedule) {
        computeClassDurationText(cleanStart, cleanEnd)
    } else {
        "Schedule not assigned"
    }

    return AdminTimetableBatchItem(
        id = id,
        batchName = batchName,
        danceStyle = danceStyle?.takeIf { it.isNotBlank() } ?: "Bharatanatyam",
        level = level?.takeIf { it.isNotBlank() } ?: "General",
        instructorName = instructorName?.takeIf { it.isNotBlank() } ?: "Unassigned",
        daysText = if (parsedDays.isNotEmpty()) parsedDays.joinToString(", ") else "No days assigned",
        daysList = parsedDays,
        startTimeText = cleanStart.ifBlank { "Not assigned" },
        endTimeText = cleanEnd.ifBlank { "Not assigned" },
        durationText = duration,
        venue = studio?.takeIf { it.isNotBlank() } ?: "Studio not assigned",
        status = status?.takeIf { it.isNotBlank() } ?: "Active",
        enrolledCount = enrolledCount ?: 0,
        capacity = capacity ?: 24,
        hasSchedule = hasSchedule
    )
}

class AdminTimetableViewModel(
    private val adminRepository: AdminRepository = AdminRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminTimetableUiState())
    val uiState: StateFlow<AdminTimetableUiState> = _uiState.asStateFlow()

    init {
        loadTimetable()
    }

    fun loadTimetable() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = adminRepository.listBatches()
            result.onSuccess { batches ->
                val mapped = batches
                    .distinctBy { it.id }
                    .map { it.toAdminTimetableBatchItem() }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        batches = mapped
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.localizedMessage ?: "Failed to load academy timetable."
                    )
                }
            }
        }
    }

    fun onViewModeSelected(mode: TimetableViewMode) {
        _uiState.update { it.copy(viewMode = mode) }
    }

    fun onDayFilterSelected(day: String) {
        _uiState.update { it.copy(selectedDayFilter = day) }
    }

    fun onToggleActiveOnly() {
        _uiState.update { it.copy(showActiveOnly = !it.showActiveOnly) }
    }

    fun onBackClicked() {
        _uiState.update { it.copy(navigationEvent = AdminTimetableNavigationEvent.NavigateBack) }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigationEvent = AdminTimetableNavigationEvent.None) }
    }
}
