package com.simats.nritahub.ui.reference

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.remote.dto.ReferenceVideoDto
import com.simats.nritahub.data.repository.AdminRepository
import com.simats.nritahub.data.repository.ReferenceRepository
import com.simats.nritahub.data.session.UserSessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ReferenceLibraryViewModel(
    private val referenceRepository: ReferenceRepository = ReferenceRepository(),
    private val adminRepository: AdminRepository = AdminRepository(),
    private val roleProvider: () -> String? = { UserSessionManager.getActiveRole() }
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReferenceLibraryUiState())
    val uiState: StateFlow<ReferenceLibraryUiState> = _uiState.asStateFlow()

    init {
        val role = roleProvider()?.lowercase()?.trim() ?: "admin"
        val subtitle = when (role) {
            "instructor" -> "Dance Dynamos Choreography & Foundation Adavu Library"
            "student" -> "Instructor Bharatanatyam Reference Demonstrations"
            else -> "Foundation Bharatanatyam Reference Library · Chief Admin Managed"
        }
        _uiState.update {
            it.copy(
                userRole = role,
                subtitle = subtitle
            )
        }
        loadReferences()
        loadAuthorizedBatches()
    }

    fun loadReferences(category: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val catParam = if (category == null || category.equals("All", ignoreCase = true)) null else category

            val result = referenceRepository.listReferences(category = catParam)
            result.onSuccess { response ->
                val list = response.references
                val currentSelectedId = _uiState.value.selectedReferenceId
                val selected = if (currentSelectedId != null) {
                    list.find { it.id == currentSelectedId } ?: list.firstOrNull()
                } else {
                    list.firstOrNull()
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        referencesList = list,
                        selectedReference = selected,
                        selectedReferenceId = selected?.id
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.localizedMessage ?: "Failed to load reference library."
                    )
                }
            }
        }
    }

    fun loadAuthorizedBatches() {
        viewModelScope.launch {
            val result = adminRepository.listBatches()
            result.onSuccess { batches ->
                _uiState.update { current ->
                    current.copy(
                        authorizedBatches = batches,
                        formBatchId = current.formBatchId ?: batches.firstOrNull()?.id
                    )
                }
            }
        }
    }

    fun selectReference(id: Int) {
        val item = _uiState.value.referencesList.find { it.id == id } ?: return
        _uiState.update {
            it.copy(
                selectedReference = item,
                selectedReferenceId = item.id
            )
        }
    }

    fun setCategoryFilter(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
        loadReferences(category)
    }

    fun openUploadDialog() {
        val role = _uiState.value.userRole
        val defaultCategory = if (role == "instructor") "Song Choreography" else "Tatta Adavu"
        _uiState.update {
            it.copy(
                showUploadDialog = true,
                formTitle = "",
                formCategory = defaultCategory,
                formDescription = "",
                formSollukattu = "",
                formDifficulty = "Beginner",
                formStatus = "Active",
                formFileUri = null,
                formFileName = null,
                formFileLength = 0L,
                formFileMimeType = null,
                formError = null
            )
        }
    }

    fun dismissUploadDialog() {
        _uiState.update { it.copy(showUploadDialog = false, formError = null) }
    }

    fun onFormTitleChange(title: String) {
        _uiState.update { it.copy(formTitle = title) }
    }

    fun onFormCategoryChange(category: String) {
        _uiState.update { it.copy(formCategory = category) }
    }

    fun onFormDescriptionChange(description: String) {
        _uiState.update { it.copy(formDescription = description) }
    }

    fun onFormSollukattuChange(sollukattu: String) {
        _uiState.update { it.copy(formSollukattu = sollukattu) }
    }

    fun onFormDifficultyChange(diff: String) {
        _uiState.update { it.copy(formDifficulty = diff) }
    }

    fun onFormBatchChange(batchId: Int) {
        _uiState.update { it.copy(formBatchId = batchId) }
    }

    fun onFormStatusChange(status: String) {
        _uiState.update { it.copy(formStatus = status) }
    }

    fun onFilePicked(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val fileData = withContext(Dispatchers.IO) {
                    var name = "demonstration_video.mp4"
                    var size: Long = -1L

                    try {
                        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                            if (cursor.moveToFirst()) {
                                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                                if (nameIdx != -1) name = cursor.getString(nameIdx) ?: name
                                if (sizeIdx != -1 && !cursor.isNull(sizeIdx)) size = cursor.getLong(sizeIdx)
                            }
                        }
                    } catch (_: Exception) {}

                    if (size <= 0L) {
                        try {
                            context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                                size = pfd.statSize
                            }
                        } catch (_: Exception) {}
                    }

                    val rawMime = context.contentResolver.getType(uri)
                    val mime = rawMime ?: when {
                        name.endsWith(".mp4", ignoreCase = true) -> "video/mp4"
                        name.endsWith(".mov", ignoreCase = true) -> "video/quicktime"
                        name.endsWith(".mkv", ignoreCase = true) -> "video/x-matroska"
                        name.endsWith(".webm", ignoreCase = true) -> "video/webm"
                        name.endsWith(".avi", ignoreCase = true) -> "video/x-msvideo"
                        else -> "video/mp4"
                    }

                    Triple(name, size, mime)
                }

                _uiState.update {
                    it.copy(
                        formFileUri = uri,
                        formFileName = fileData.first,
                        formFileLength = fileData.second,
                        formFileMimeType = fileData.third,
                        formError = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(formError = "Could not access selected video: ${e.localizedMessage}")
                }
            }
        }
    }

    fun uploadReference(context: Context) {
        val state = _uiState.value
        val title = state.formTitle.trim()
        val category = state.formCategory.trim()

        if (title.isBlank()) {
            _uiState.update { it.copy(formError = "Please enter demonstration / Adavu name.") }
            return
        }
        if (category.isBlank()) {
            _uiState.update { it.copy(formError = "Please enter reference category.") }
            return
        }
        if (state.formFileUri == null) {
            _uiState.update { it.copy(formError = "Please select a demonstration video file.") }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isUploading = true,
                    uploadProgress = 0.05f,
                    uploadProgressText = "Preparing upload...",
                    formError = null
                )
            }

            val result = referenceRepository.uploadReference(
                title = title,
                category = category,
                description = state.formDescription.trim().takeIf { it.isNotBlank() },
                sollukattu = state.formSollukattu.trim().takeIf { it.isNotBlank() },
                difficultyLevel = state.formDifficulty,
                batchId = if (state.userRole == "instructor") state.formBatchId else null,
                fileName = state.formFileName,
                contentResolver = context.applicationContext.contentResolver,
                contentUri = state.formFileUri,
                fileLength = state.formFileLength,
                mimeType = state.formFileMimeType,
                onProgress = { progress ->
                    viewModelScope.launch(Dispatchers.Main) {
                        if (progress in 0f..1f) {
                            val percent = (progress * 100).toInt()
                            _uiState.update {
                                it.copy(
                                    uploadProgress = progress,
                                    uploadProgressText = if (percent >= 100) "Processing on server..." else "Uploading $percent%"
                                )
                            }
                        }
                    }
                }
            )

            result.onSuccess { response ->
                _uiState.update {
                    it.copy(
                        isUploading = false,
                        showUploadDialog = false,
                        uploadProgress = 1f,
                        uploadProgressText = null,
                        successMessage = "Reference video '${response.reference?.title}' added to library successfully!"
                    )
                }
                loadReferences(state.selectedCategory)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isUploading = false,
                        uploadProgress = 0f,
                        uploadProgressText = null,
                        formError = error.localizedMessage ?: "Failed to upload reference video."
                    )
                }
            }
        }
    }

    fun openEditDialog(reference: ReferenceVideoDto) {
        _uiState.update {
            it.copy(
                showEditDialog = true,
                referenceToEdit = reference,
                formTitle = reference.title,
                formCategory = reference.category,
                formDescription = reference.description ?: "",
                formSollukattu = reference.sollukattu ?: "",
                formDifficulty = reference.difficultyLevel ?: "Beginner",
                formStatus = reference.status,
                formError = null
            )
        }
    }

    fun dismissEditDialog() {
        _uiState.update { it.copy(showEditDialog = false, referenceToEdit = null, formError = null) }
    }

    fun updateReference() {
        val target = _uiState.value.referenceToEdit ?: return
        val state = _uiState.value
        val title = state.formTitle.trim()
        val category = state.formCategory.trim()

        if (title.isBlank() || category.isBlank()) {
            _uiState.update { it.copy(formError = "Title and Category cannot be blank.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isUploading = true, formError = null) }

            val result = referenceRepository.updateReference(
                id = target.id,
                title = title,
                category = category,
                description = state.formDescription.trim().takeIf { it.isNotBlank() },
                sollukattu = state.formSollukattu.trim().takeIf { it.isNotBlank() },
                difficultyLevel = state.formDifficulty,
                status = state.formStatus
            )

            result.onSuccess { response ->
                _uiState.update {
                    it.copy(
                        isUploading = false,
                        showEditDialog = false,
                        referenceToEdit = null,
                        successMessage = "Reference video '${response.reference?.title}' updated successfully!"
                    )
                }
                loadReferences(state.selectedCategory)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isUploading = false,
                        formError = error.localizedMessage ?: "Failed to update reference video."
                    )
                }
            }
        }
    }

    fun toggleReferenceActiveStatus(reference: ReferenceVideoDto) {
        val newStatus = if (reference.status.equals("Active", ignoreCase = true)) "Inactive" else "Active"
        viewModelScope.launch {
            val result = referenceRepository.updateReference(id = reference.id, status = newStatus)
            result.onSuccess {
                _uiState.update { current ->
                    current.copy(successMessage = "Reference video status changed to $newStatus.")
                }
                loadReferences(_uiState.value.selectedCategory)
            }.onFailure { error ->
                _uiState.update { it.copy(errorMessage = error.localizedMessage ?: "Failed to update status.") }
            }
        }
    }

    fun deleteReference(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = referenceRepository.deleteReference(id)
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, successMessage = "Reference video removed successfully.") }
                loadReferences(_uiState.value.selectedCategory)
            }.onFailure { error ->
                _uiState.update { it.copy(isLoading = false, errorMessage = error.localizedMessage ?: "Failed to remove reference.") }
            }
        }
    }

    fun onBackClicked() {
        _uiState.update { it.copy(navigationEvent = ReferenceLibraryNavigationEvent.NavigateBack) }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigationEvent = ReferenceLibraryNavigationEvent.None) }
    }
}
