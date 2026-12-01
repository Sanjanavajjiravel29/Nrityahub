package com.simats.nritahub.ui.adminprograms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.remote.dto.AnnouncementItemDto
import com.simats.nritahub.data.remote.dto.CreateAnnouncementRequest
import com.simats.nritahub.data.remote.dto.UpdateAnnouncementRequest
import com.simats.nritahub.data.repository.AdminRepository
import com.simats.nritahub.data.repository.AnnouncementRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AdminProgramsViewModel(
    private val announcementRepository: AnnouncementRepository = AnnouncementRepository(),
    private val adminRepository: AdminRepository = AdminRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminProgramsUiState())
    val uiState: StateFlow<AdminProgramsUiState> = _uiState.asStateFlow()

    init {
        loadProgramsAndBatches()
    }

    fun loadProgramsAndBatches() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val programsDeferred = async { announcementRepository.listAnnouncements() }
            val batchesDeferred = async { adminRepository.listBatches() }

            val programsResult = programsDeferred.await()
            val batchesResult = batchesDeferred.await()

            val batchNames = batchesResult.getOrNull()?.map { it.batchName }?.distinct().orEmpty()

            programsResult.onSuccess { response ->
                val mapped = response.announcements.map { it.toAdminProgramItem() }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        programs = mapped,
                        availableBatchNames = if (batchNames.isNotEmpty()) batchNames else it.availableBatchNames
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        availableBatchNames = if (batchNames.isNotEmpty()) batchNames else it.availableBatchNames,
                        errorMessage = error.localizedMessage ?: "Failed to load academy programs."
                    )
                }
            }
        }
    }

    fun toggleCreateForm() {
        _uiState.update { it.copy(showCreateForm = !it.showCreateForm, errorMessage = null) }
    }

    fun onTitleChanged(value: String) {
        _uiState.update { it.copy(titleInput = value, errorMessage = null) }
    }

    fun onDescriptionChanged(value: String) {
        _uiState.update { it.copy(descriptionInput = value, errorMessage = null) }
    }

    fun onCategorySelected(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun onEventDateChanged(value: String) {
        _uiState.update { it.copy(eventDateInput = value, errorMessage = null) }
    }

    fun onStartTimeChanged(value: String) {
        _uiState.update { it.copy(startTimeInput = value) }
    }

    fun onEndTimeChanged(value: String) {
        _uiState.update { it.copy(endTimeInput = value) }
    }

    fun onVenueChanged(value: String) {
        _uiState.update { it.copy(venueInput = value) }
    }

    fun onToggleAllBatches() {
        _uiState.update { current ->
            val nextAll = !current.allBatchesSelected
            current.copy(
                allBatchesSelected = nextAll,
                selectedBatchNames = if (nextAll) emptyList() else current.selectedBatchNames
            )
        }
    }

    fun onToggleBatchSelection(batchName: String) {
        _uiState.update { current ->
            val updated = if (current.selectedBatchNames.contains(batchName)) {
                current.selectedBatchNames - batchName
            } else {
                current.selectedBatchNames + batchName
            }
            current.copy(
                allBatchesSelected = updated.isEmpty(),
                selectedBatchNames = updated
            )
        }
    }

    fun onAdditionalInfoChanged(value: String) {
        _uiState.update { it.copy(additionalInfoInput = value) }
    }

    fun onTogglePublishImmediately() {
        _uiState.update { it.copy(publishToStudentsImmediately = !it.publishToStudentsImmediately) }
    }

    fun onFilterSelected(filter: AdminProgramFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun submitProgram() {
        val current = _uiState.value
        val title = current.titleInput.trim()
        val description = current.descriptionInput.trim()
        val eventDate = current.eventDateInput.trim()

        if (title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Program name/title is required.") }
            return
        }
        if (description.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Program description is required.") }
            return
        }
        if (eventDate.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Program date is required (e.g. 20 Dec 2026).") }
            return
        }

        val targetBatches = if (current.allBatchesSelected || current.selectedBatchNames.isEmpty()) {
            "All Batches"
        } else {
            current.selectedBatchNames.joinToString(", ")
        }
        val status = if (current.publishToStudentsImmediately) "Published" else "Draft"

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            val result = announcementRepository.createAnnouncement(
                CreateAnnouncementRequest(
                    title = title,
                    body = description,
                    category = current.selectedCategory,
                    eventDate = eventDate,
                    startTime = current.startTimeInput.trim().ifBlank { null },
                    endTime = current.endTimeInput.trim().ifBlank { null },
                    venue = current.venueInput.trim().ifBlank { null },
                    targetBatches = targetBatches,
                    additionalInfo = current.additionalInfoInput.trim().ifBlank { null },
                    status = status
                )
            )
            result.onSuccess { created ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        showCreateForm = false,
                        titleInput = "",
                        descriptionInput = "",
                        eventDateInput = "",
                        startTimeInput = "",
                        endTimeInput = "",
                        venueInput = "",
                        additionalInfoInput = "",
                        allBatchesSelected = true,
                        selectedBatchNames = emptyList(),
                        successMessage = if (status == "Published") {
                            "Program \"${created.title}\" published and visible to students."
                        } else {
                            "Program \"${created.title}\" saved as Draft."
                        }
                    )
                }
                loadProgramsAndBatches()
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = error.localizedMessage ?: "Failed to save program."
                    )
                }
            }
        }
    }

    fun toggleProgramPublishStatus(item: AdminProgramItem) {
        val nextStatus = if (item.status.equals("Published", ignoreCase = true)) "Draft" else "Published"
        viewModelScope.launch {
            _uiState.update { it.copy(updatingProgramId = item.id, errorMessage = null, successMessage = null) }
            val result = announcementRepository.updateAnnouncement(
                UpdateAnnouncementRequest(id = item.id, status = nextStatus)
            )
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        updatingProgramId = null,
                        successMessage = "\"${item.title}\" updated to $nextStatus."
                    )
                }
                loadProgramsAndBatches()
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        updatingProgramId = null,
                        errorMessage = error.localizedMessage ?: "Failed to update program status."
                    )
                }
            }
        }
    }

    fun onBackClicked() {
        _uiState.update { it.copy(navigationEvent = AdminProgramsNavigationEvent.NavigateBack) }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigationEvent = AdminProgramsNavigationEvent.None) }
    }

    private fun AnnouncementItemDto.toAdminProgramItem(): AdminProgramItem {
        val resolvedStatus = status?.takeIf { it.isNotBlank() }
            ?: if (isPublished == false) "Draft" else "Published"
        return AdminProgramItem(
            id = id,
            title = title,
            description = body,
            category = category?.takeIf { it.isNotBlank() } ?: "Program",
            eventDate = eventDate?.takeIf { it.isNotBlank() } ?: "Date TBD",
            startTime = startTime?.takeIf { it.isNotBlank() },
            endTime = endTime?.takeIf { it.isNotBlank() },
            venue = venue?.takeIf { it.isNotBlank() },
            targetBatches = targetBatches?.takeIf { it.isNotBlank() },
            additionalInfo = additionalInfo?.takeIf { it.isNotBlank() } ?: registrationInfo?.takeIf { it.isNotBlank() },
            status = resolvedStatus,
            authorName = authorName?.takeIf { it.isNotBlank() }
        )
    }
}
