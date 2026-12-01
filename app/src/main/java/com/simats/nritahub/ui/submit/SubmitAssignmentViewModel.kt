package com.simats.nritahub.ui.submit

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.remote.dto.HomeworkItemDto
import com.simats.nritahub.data.repository.HomeworkRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val EXCLUDED_STUDENT_ASSIGNMENT_TITLES = setOf(
    "tatta adavu posture & rhythm",
    "tattadavu 1 practice"
)

/**
 * Filters the student's assignment list for the Student Practice Library / Select Assignment
 * screen so only the primary Tattadavu assignment is shown, without altering backend data.
 */
internal fun filterStudentPracticeAssignments(
    assignments: List<HomeworkItemDto>
): List<HomeworkItemDto> {
    val tattadavuOnly = assignments.filter {
        it.title.trim().equals("Tattadavu", ignoreCase = true)
    }
    if (tattadavuOnly.isNotEmpty()) {
        return tattadavuOnly.take(1)
    }
    return assignments.filterNot {
        it.title.trim().lowercase() in EXCLUDED_STUDENT_ASSIGNMENT_TITLES
    }
}

class SubmitAssignmentViewModel(
    private val homeworkRepository: HomeworkRepository = HomeworkRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubmitAssignmentUiState())
    val uiState: StateFlow<SubmitAssignmentUiState> = _uiState.asStateFlow()

    private var aiPollJob: Job? = null

    private var appContentResolver: android.content.ContentResolver? = null
    private var preferredHomeworkId: Int? = null

    init {
        loadAssignedHomework()
    }

    fun setPreferredHomeworkId(homeworkId: Int?) {
        if (homeworkId == null) return
        preferredHomeworkId = homeworkId
        val match = _uiState.value.homeworkList.find { it.id == homeworkId }
        if (match != null && _uiState.value.selectedHomeworkId != homeworkId) {
            selectHomeworkItem(match)
        }
    }

    fun loadAssignedHomework() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = homeworkRepository.listHomework()
            result.onSuccess { response ->
                val list = filterStudentPracticeAssignments(response.homework)
                if (list.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            homeworkList = emptyList(),
                            title = "No Homework Assigned",
                            badgeText = "UP TO DATE",
                            subtitle = "Your instructor has not assigned any homework for your batch yet.",
                            isFileAttached = false,
                            selectedHomeworkId = null,
                            selectedHomework = null
                        )
                    }
                } else {
                    val targetId = preferredHomeworkId ?: _uiState.value.selectedHomeworkId
                    val selectedItem = list.find { it.id == targetId } ?: list.first()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            homeworkList = list
                        )
                    }
                    selectHomeworkItem(selectedItem)
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.localizedMessage ?: "Failed to load homework assignments."
                    )
                }
            }
        }
    }

    fun onSelectHomework(homeworkId: Int) {
        val item = _uiState.value.homeworkList.find { it.id == homeworkId } ?: return
        _uiState.update { it.copy(successMessage = null, errorMessage = null) }
        selectHomeworkItem(item)
    }

    private fun selectHomeworkItem(item: HomeworkItemDto) {
        val instructorName = item.instructorName ?: "Instructor"
        val badge = buildString {
            append(item.topic ?: item.danceStyle ?: "PRACTICE")
            if (!item.dueDate.isNullOrBlank()) {
                append(" · DUE ")
                append(item.dueDate)
            }
        }
        val buttonText = "Submit to $instructorName"
        val subtitle = item.description?.takeIf { it.isNotBlank() }
            ?: "Let $instructorName see what you've been working on. This is a space for learning, not comparison."

        _uiState.update { current ->
            current.copy(
                selectedHomeworkId = item.id,
                selectedHomework = item,
                title = item.title,
                badgeText = badge,
                subtitle = subtitle,
                submitButtonText = buttonText,
                submissionStatus = if (item.isSubmitted == true) item.mySubmission?.status ?: "Submitted" else current.submissionStatus,
                errorMessage = null,
                successMessage = current.successMessage
            )
        }

        // If homework is already submitted, fetch the submission details to display reviews & feedback
        if (item.isSubmitted == true && item.mySubmission != null) {
            _uiState.update { it.copy(selectedSubmissionId = item.mySubmission.id) }
            fetchSubmissionDetails(item.mySubmission.id)
        } else {
            aiPollJob?.cancel()
            _uiState.update {
                it.copy(
                    selectedSubmissionId = null,
                    isFileAttached = false,
                    attachedFileName = "",
                    attachedFileDetails = "",
                    selectedFileUri = null,
                    selectedFileBytes = null,
                    reviewerName = null,
                    reviewedFeedback = null,
                    reviewedNextStep = null,
                    reviewedAt = null,
                    reviewedChecklist = emptyList(),
                    hasReview = false,
                    aiAnalysis = null,
                    isAiValidated = false,
                    isRetryingAi = false,
                    showAiSnapshotModal = false
                )
            }
        }
    }

    private fun fetchSubmissionDetails(submissionId: Int, startPolling: Boolean = true) {
        viewModelScope.launch {
            val result = homeworkRepository.getSubmission(submissionId)
            result.onSuccess { response ->
                val sub = response.submission ?: return@onSuccess
                val aiStatus = sub.aiAnalysis?.status?.trim()?.uppercase()
                _uiState.update { current ->
                    current.copy(
                        selectedSubmissionId = sub.id,
                        submissionStatus = sub.status,
                        reviewerName = sub.reviewerName,
                        reviewedFeedback = sub.feedback,
                        reviewedNextStep = sub.nextStep,
                        reviewedAt = sub.reviewedAt,
                        reviewedChecklist = sub.checklistItems ?: emptyList(),
                        hasReview = sub.hasReview == true || !sub.feedback.isNullOrBlank(),
                        instructorNote = sub.studentNote ?: current.instructorNote,
                        isFileAttached = !sub.fileName.isNullOrBlank() || !sub.videoUrl.isNullOrBlank(),
                        attachedFileName = sub.fileName ?: sub.videoUrl ?: current.attachedFileName,
                        attachedFileDetails = sub.fileDetails ?: "Submitted practice recording",
                        aiAnalysis = sub.aiAnalysis,
                        isAiValidated = sub.aiAnalysis != null &&
                            aiStatus == "COMPLETED" &&
                            (sub.hasReview == true || sub.status.equals("Reviewed", ignoreCase = true))
                    )
                }
                if (startPolling && (aiStatus == "QUEUED" || aiStatus == "PROCESSING")) {
                    pollAiAnalysisStatus(submissionId)
                }
            }
        }
    }

    private fun pollAiAnalysisStatus(submissionId: Int) {
        aiPollJob?.cancel()
        aiPollJob = viewModelScope.launch {
            repeat(5) {
                delay(3000L)
                if (_uiState.value.selectedSubmissionId != submissionId) return@launch
                val res = homeworkRepository.getSubmission(submissionId).getOrNull()?.submission ?: return@repeat
                val statusUpper = res.aiAnalysis?.status?.trim()?.uppercase()
                _uiState.update { current ->
                    if (current.selectedSubmissionId != submissionId) current
                    else current.copy(
                        aiAnalysis = res.aiAnalysis,
                        isAiValidated = res.aiAnalysis != null &&
                            statusUpper == "COMPLETED" &&
                            (res.hasReview == true || res.status.equals("Reviewed", ignoreCase = true))
                    )
                }
                if (statusUpper != "QUEUED" && statusUpper != "PROCESSING") {
                    return@launch
                }
            }
        }
    }

    fun retryAiAnalysis() {
        val submissionId = _uiState.value.selectedSubmissionId ?: return
        if (_uiState.value.isRetryingAi) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRetryingAi = true, errorMessage = null) }
            val result = homeworkRepository.retryAiAnalysis(submissionId)
            result.onSuccess { response ->
                _uiState.update {
                    it.copy(
                        isRetryingAi = false,
                        aiAnalysis = response.aiAnalysis ?: it.aiAnalysis
                    )
                }
                fetchSubmissionDetails(submissionId, startPolling = true)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isRetryingAi = false,
                        errorMessage = error.localizedMessage ?: "Failed to retry AI movement analysis."
                    )
                }
            }
        }
    }

    fun onToggleAiSnapshotModal(show: Boolean) {
        _uiState.update { it.copy(showAiSnapshotModal = show) }
    }

    fun onInstructorNoteChanged(note: String) {
        _uiState.update { it.copy(instructorNote = note) }
    }

    fun toggleConsent() {
        _uiState.update { it.copy(isConsentChecked = !it.isConsentChecked) }
    }

    fun onChooseFileClicked() {
        _uiState.update { it.copy(navigationEvent = SubmitAssignmentNavigationEvent.ChooseFileClicked) }
    }

    fun onFilePicked(context: Context, uri: Uri) {
        appContentResolver = context.applicationContext.contentResolver
        viewModelScope.launch {
            try {
                val fileData = withContext(Dispatchers.IO) {
                    var name = "practice_recording.mp4"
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
                        name.endsWith(".pdf", ignoreCase = true) -> "application/pdf"
                        name.endsWith(".mkv", ignoreCase = true) -> "video/x-matroska"
                        name.endsWith(".webm", ignoreCase = true) -> "video/webm"
                        name.endsWith(".avi", ignoreCase = true) -> "video/x-msvideo"
                        name.endsWith(".3gp", ignoreCase = true) -> "video/3gpp"
                        else -> "video/mp4"
                    }

                    Triple(name, size, mime)
                }

                val fileName = fileData.first
                val fileSize = fileData.second
                val mimeType = fileData.third

                // MIME type validation: video or PDF
                val isVideo = mimeType.startsWith("video/", ignoreCase = true) ||
                        fileName.endsWith(".mp4", ignoreCase = true) ||
                        fileName.endsWith(".mov", ignoreCase = true) ||
                        fileName.endsWith(".mkv", ignoreCase = true) ||
                        fileName.endsWith(".webm", ignoreCase = true) ||
                        fileName.endsWith(".avi", ignoreCase = true) ||
                        fileName.endsWith(".3gp", ignoreCase = true)

                val isDocument = mimeType.equals("application/pdf", ignoreCase = true) ||
                        fileName.endsWith(".pdf", ignoreCase = true)

                if (!isVideo && !isDocument) {
                    _uiState.update {
                        it.copy(
                            isFileAttached = false,
                            attachedFileName = "",
                            attachedFileDetails = "",
                            selectedFileUri = null,
                            selectedFileLength = 0L,
                            errorMessage = "Unsupported file format. Please select a video recording (MP4, MOV) or PDF document."
                        )
                    }
                    return@launch
                }

                // File size check: Maximum 100 MB
                val maxUploadSizeBytes = 100L * 1024L * 1024L
                if (fileSize > maxUploadSizeBytes) {
                    val sizeFormatted = "${fileSize / (1024 * 1024)} MB"
                    _uiState.update {
                        it.copy(
                            isFileAttached = false,
                            attachedFileName = "",
                            attachedFileDetails = "",
                            selectedFileUri = null,
                            selectedFileLength = 0L,
                            errorMessage = "Selected file ($sizeFormatted) exceeds the maximum upload limit of 100 MB. Please choose a smaller recording."
                        )
                    }
                    return@launch
                }

                val sizeFormatted = if (fileSize > 0L) {
                    "${fileSize / (1024 * 1024)} MB"
                } else {
                    "Ready to submit"
                }

                // Safely update state without loading any video bytes into RAM
                _uiState.update {
                    it.copy(
                        isFileAttached = true,
                        attachedFileName = fileName,
                        attachedFileDetails = "$sizeFormatted · Ready to submit",
                        selectedFileUri = uri,
                        selectedFileLength = fileSize,
                        selectedFileBytes = null,
                        selectedFileMimeType = mimeType,
                        errorMessage = null,
                        uploadProgress = 0f,
                        uploadProgressText = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isFileAttached = false,
                        errorMessage = "Failed to access selected file: ${e.localizedMessage ?: "File could not be opened."}"
                    )
                }
            }
        }
    }

    fun onRemoveFileClicked() {
        _uiState.update {
            it.copy(
                isFileAttached = false,
                attachedFileName = "",
                attachedFileDetails = "",
                selectedFileUri = null,
                selectedFileLength = 0L,
                selectedFileBytes = null,
                selectedFileMimeType = null,
                uploadProgress = 0f,
                uploadProgressText = null,
                navigationEvent = SubmitAssignmentNavigationEvent.RemoveFileClicked
            )
        }
    }

    fun onSubmitClicked(contentResolver: android.content.ContentResolver? = null) {
        val currentState = _uiState.value
        val homework = currentState.selectedHomework

        if (currentState.isSubmitting) return

        if (homework == null) {
            _uiState.update { it.copy(errorMessage = "Please select an assigned homework to submit.") }
            return
        }

        if (!currentState.isConsentChecked) {
            _uiState.update { it.copy(errorMessage = "Please accept the consent checkbox before submitting.") }
            return
        }

        if (!currentState.isFileAttached && currentState.instructorNote.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please attach a practice recording or provide a submission note.") }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    errorMessage = null,
                    successMessage = null,
                    uploadProgress = 0.05f,
                    uploadProgressText = "Preparing upload..."
                )
            }

            val topic = homework.topic ?: homework.title
            val resolver = contentResolver ?: appContentResolver

            val result = homeworkRepository.submitHomework(
                homeworkId = homework.id,
                batchId = homework.batchId,
                topic = topic,
                studentNote = currentState.instructorNote.takeIf { it.isNotBlank() },
                fileName = currentState.attachedFileName.takeIf { it.isNotBlank() },
                fileDetails = currentState.attachedFileDetails.takeIf { it.isNotBlank() },
                videoUrl = if (currentState.selectedFileUri == null) currentState.attachedFileName.takeIf { it.isNotBlank() } else null,
                contentResolver = resolver,
                contentUri = currentState.selectedFileUri,
                fileLength = currentState.selectedFileLength,
                mimeType = currentState.selectedFileMimeType,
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
                        } else {
                            _uiState.update {
                                it.copy(
                                    uploadProgress = 0.5f,
                                    uploadProgressText = "Uploading recording..."
                                )
                            }
                        }
                    }
                }
            )

            result.onSuccess { response ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        uploadProgress = 1f,
                        uploadProgressText = null,
                        submissionStatus = response.submission?.status ?: "Pending",
                        successMessage = "Your practice submission was sent to ${homework.instructorName ?: "your instructor"} successfully! Status: Submitted · Pending Review.",
                        navigationEvent = SubmitAssignmentNavigationEvent.SubmittedToInstructor
                    )
                }
                loadAssignedHomework()
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        uploadProgress = 0f,
                        uploadProgressText = null,
                        errorMessage = error.localizedMessage ?: "Failed to upload practice recording. Please check your connection and try again."
                    )
                }
            }
        }
    }

    fun onBackClicked() {
        _uiState.update { it.copy(navigationEvent = SubmitAssignmentNavigationEvent.NavigateBack) }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigationEvent = SubmitAssignmentNavigationEvent.None) }
    }
}
