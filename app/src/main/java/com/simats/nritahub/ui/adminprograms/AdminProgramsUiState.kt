package com.simats.nritahub.ui.adminprograms

data class AdminProgramItem(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val eventDate: String,
    val startTime: String?,
    val endTime: String?,
    val venue: String?,
    val targetBatches: String?,
    val additionalInfo: String?,
    val status: String,
    val authorName: String?
)

enum class AdminProgramFilter { ALL, PUBLISHED, DRAFT }

sealed interface AdminProgramsNavigationEvent {
    data object None : AdminProgramsNavigationEvent
    data object NavigateBack : AdminProgramsNavigationEvent
}

data class AdminProgramsUiState(
    val title: String = "Academy Programs & Notices",
    val subtitle: String = "Create, schedule, and publish academy programs for students",
    val showCreateForm: Boolean = true,
    val titleInput: String = "",
    val descriptionInput: String = "",
    val selectedCategory: String = "Recital",
    val categoryOptions: List<String> = listOf("Recital", "Workshop", "Masterclass", "Exam", "Arangetram", "Program"),
    val eventDateInput: String = "",
    val startTimeInput: String = "",
    val endTimeInput: String = "",
    val venueInput: String = "",
    val availableBatchNames: List<String> = emptyList(),
    val allBatchesSelected: Boolean = true,
    val selectedBatchNames: List<String> = emptyList(),
    val additionalInfoInput: String = "",
    val publishToStudentsImmediately: Boolean = true,
    val programs: List<AdminProgramItem> = emptyList(),
    val selectedFilter: AdminProgramFilter = AdminProgramFilter.ALL,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val updatingProgramId: Int? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val navigationEvent: AdminProgramsNavigationEvent = AdminProgramsNavigationEvent.None
)
