package com.simats.nritahub.ui.reference

import android.net.Uri
import com.simats.nritahub.data.remote.dto.BatchDto
import com.simats.nritahub.data.remote.dto.ReferenceVideoDto

sealed interface ReferenceLibraryNavigationEvent {
    data object None : ReferenceLibraryNavigationEvent
    data object NavigateBack : ReferenceLibraryNavigationEvent
}

data class ReferenceLibraryUiState(
    val userRole: String = "admin", // "admin", "instructor", "student"
    val title: String = "Reference Video Library",
    val subtitle: String = "Instructor-approved Bharatanatyam demonstration recordings",
    val categories: List<String> = listOf("All", "Tatta Adavu", "Natta Adavu", "Visharu Adavu", "Hand Mudras", "Araimandi", "Song Choreography"),
    val selectedCategory: String = "All",
    val referencesList: List<ReferenceVideoDto> = emptyList(),
    val selectedReference: ReferenceVideoDto? = null,
    val selectedReferenceId: Int? = null,
    val authorizedBatches: List<BatchDto> = emptyList(),

    // Loading and messaging
    val isLoading: Boolean = false,
    val isUploading: Boolean = false,
    val uploadProgress: Float = 0f,
    val uploadProgressText: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,

    // Dialogs
    val showUploadDialog: Boolean = false,
    val showEditDialog: Boolean = false,
    val referenceToEdit: ReferenceVideoDto? = null,

    // Upload & Edit Form States
    val formTitle: String = "",
    val formCategory: String = "Tatta Adavu",
    val formDescription: String = "",
    val formSollukattu: String = "",
    val formDifficulty: String = "Beginner",
    val formBatchId: Int? = null,
    val formStatus: String = "Active",
    val formFileUri: Uri? = null,
    val formFileName: String? = null,
    val formFileLength: Long = 0L,
    val formFileMimeType: String? = null,
    val formError: String? = null,

    val navigationEvent: ReferenceLibraryNavigationEvent = ReferenceLibraryNavigationEvent.None
)
