package com.simats.nritahub.ui.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.remote.ApiConfig
import com.simats.nritahub.data.remote.dto.ChecklistItemDto
import com.simats.nritahub.data.remote.dto.SubmissionItemDto
import com.simats.nritahub.data.repository.AdminRepository
import com.simats.nritahub.data.repository.HomeworkRepository
import com.simats.nritahub.data.repository.ReferenceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ReviewPracticeViewModel(
    private val homeworkRepository: HomeworkRepository = HomeworkRepository(),
    private val adminRepository: AdminRepository = AdminRepository(),
    private val referenceRepository: ReferenceRepository = ReferenceRepository(),
    initialSubmissionId: Int? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReviewPracticeUiState(selectedSubmissionId = initialSubmissionId))
    val uiState: StateFlow<ReviewPracticeUiState> = _uiState.asStateFlow()

    private val defaultChecklist = listOf(
        ChecklistItem("1", "Anga Shuddham", "Body posture and clarity of form", false),
        ChecklistItem("2", "Aramandi", "Proper half-sitting stance maintenance", false),
        ChecklistItem("3", "Mudras Clarity", "Hand gesture accuracy and precision", false),
        ChecklistItem("4", "Bhavam", "Expressive facial and emotional engagement", false),
        ChecklistItem("5", "Steps", "Correct execution of adavu steps", false),
        ChecklistItem("6", "Tala", "Rhythm and time cycle synchronization", false),
        ChecklistItem("7", "Leg Posture", "Foot placement and leg positioning", false),
        ChecklistItem("8", "Neatness", "Cleanliness of movements and execution", false),
        ChecklistItem("9", "Body Stiffness", "Flexibility and absence of unwanted tension", false),
        ChecklistItem("10", "Back Position", "Straight spine and torso alignment", false)
    )

    init {
        loadSubmissions(initialSubmissionId = initialSubmissionId)
        loadAuthorizedBatches()
    }

    private fun resolvePlayableUrl(videoFullUrl: String?, videoUrl: String?): String? {
        val raw = videoFullUrl?.takeIf { it.isNotBlank() } ?: videoUrl?.takeIf { it.isNotBlank() } ?: return null

        // Check if raw points to localhost or 127.0.0.1 (rewrite to active reachable BASE_URL)
        if (raw.contains("localhost/nrityahub_backend/") || raw.contains("127.0.0.1/nrityahub_backend/")) {
            val relativePart = raw.substringAfter("nrityahub_backend/").trimStart('/')
            return ApiConfig.BASE_URL.trimEnd('/') + "/" + relativePart
        }

        // Check if raw is a relative path
        if (!raw.startsWith("http://", ignoreCase = true) && !raw.startsWith("https://", ignoreCase = true)) {
            return ApiConfig.BASE_URL.trimEnd('/') + "/" + raw.trimStart('/')
        }

        return raw
    }

    fun loadSubmissions(status: String? = null, initialSubmissionId: Int? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val filterParam = when (status ?: _uiState.value.selectedFilter) {
                "Pending" -> "Pending"
                "Reviewed" -> "Reviewed"
                else -> null
            }

            val result = homeworkRepository.listSubmissions(status = filterParam)
            result.onSuccess { response ->
                val submissions = response.submissions
                if (submissions.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            submissionsList = emptyList(),
                            selectedSubmissionId = null,
                            studentNameAndBatch = "No Submissions Found",
                            studentInitials = "--",
                            statusBadge = "Empty",
                            submissionDetails = "No student practice recordings have been submitted yet.",
                            studentNoteText = "No notes available.",
                            videoUrl = null,
                            videoFullUrl = null,
                            fileName = null,
                            feedbackText = "",
                            nextStepText = "",
                            isPublished = false,
                            isDraftSaved = false
                        )
                    }
                } else {
                    val targetId = initialSubmissionId ?: _uiState.value.selectedSubmissionId
                    val itemToSelect = if (targetId != null) {
                        submissions.find { it.id == targetId } ?: submissions.first()
                    } else {
                        submissions.first()
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            submissionsList = submissions,
                            selectedSubmissionId = itemToSelect.id
                        )
                    }
                    selectSubmission(itemToSelect.id)
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.localizedMessage ?: "Failed to load submissions."
                    )
                }
            }
        }
    }

    fun selectSubmission(submissionId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, selectedSubmissionId = submissionId, errorMessage = null) }
            val result = homeworkRepository.getSubmission(submissionId)
            result.onSuccess { response ->
                val sub = response.submission ?: return@onSuccess
                val isReviewed = sub.status.equals("Reviewed", ignoreCase = true)

                // Map checklist items
                val checklist = if (!sub.checklistItems.isNullOrEmpty()) {
                    sub.checklistItems.map { dto ->
                        ChecklistItem(
                            id = dto.id,
                            title = dto.title,
                            description = dto.description,
                            isChecked = dto.isChecked
                        )
                    }
                } else {
                    defaultChecklist
                }

                val playableVideoUrl = resolvePlayableUrl(sub.videoFullUrl, sub.videoUrl)
                val resolvedFileName = sub.fileName?.takeIf { it.isNotBlank() } ?: sub.videoUrl?.substringAfterLast('/') ?: "practice_video.mp4"

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        selectedSubmissionId = sub.id,
                        studentInitials = sub.studentInitials ?: getInitials(sub.studentName ?: "Student"),
                        studentNameAndBatch = sub.studentNameAndBatch ?: "${sub.studentName ?: "Student"} · ${sub.batchName ?: "Batch"}",
                        statusBadge = if (isReviewed) "Reviewed" else "Submitted Video",
                        submissionDetails = "${sub.topic} · Submitted ${sub.submittedTimeFormatted ?: sub.submittedAt} · ${sub.fileDetails ?: "Recording"}",
                        studentNoteText = if (!sub.studentNote.isNullOrBlank()) "\"${sub.studentNote}\"" else "\"No student submission note provided.\"",
                        checklistItems = checklist,
                        feedbackText = sub.feedback ?: "",
                        nextStepText = sub.nextStep ?: "",
                        videoUrl = sub.videoUrl,
                        videoFullUrl = playableVideoUrl,
                        fileName = resolvedFileName,
                        aiAnalysis = sub.aiAnalysis,
                        isPublished = isReviewed,
                        isDraftSaved = false,
                        privacyNotice = "Comments and checklist feedback will be saved for student ${sub.studentName ?: ""}."
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.localizedMessage ?: "Failed to load submission details."
                    )
                }
            }
        }
    }

    fun setFilter(filter: String) {
        _uiState.update { it.copy(selectedFilter = filter) }
        loadSubmissions(filter)
    }

    fun onFeedbackChanged(text: String) {
        _uiState.update { it.copy(feedbackText = text) }
    }

    fun onNextStepChanged(text: String) {
        _uiState.update { it.copy(nextStepText = text) }
    }

    fun onChecklistItemToggled(itemId: String) {
        _uiState.update { state ->
            val updatedList = state.checklistItems.map { item ->
                if (item.id == itemId) item.copy(isChecked = !item.isChecked) else item
            }
            state.copy(checklistItems = updatedList)
        }
    }

    fun onPublishFeedbackClicked() {
        val submissionId = _uiState.value.selectedSubmissionId
        if (submissionId == null) {
            _uiState.update { it.copy(errorMessage = "Please select a student submission first.") }
            return
        }

        val feedback = _uiState.value.feedbackText.trim()
        val nextStep = _uiState.value.nextStepText.trim()

        if (feedback.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please provide detailed feedback for the student.") }
            return
        }

        if (nextStep.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please provide an actionable next step for the student.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null, successMessage = null) }

            val checklistDtos = _uiState.value.checklistItems.map {
                ChecklistItemDto(
                    id = it.id,
                    title = it.title,
                    description = it.description,
                    isChecked = it.isChecked
                )
            }

            val result = homeworkRepository.reviewSubmission(
                submissionId = submissionId,
                feedback = feedback,
                nextStep = nextStep,
                checklist = checklistDtos,
                status = "Published"
            )

            result.onSuccess {
                _uiState.update { current ->
                    // Update in submission list
                    val updatedList = current.submissionsList.map { s ->
                        if (s.id == submissionId) s.copy(status = "Reviewed") else s
                    }
                    current.copy(
                        isSaving = false,
                        isPublished = true,
                        statusBadge = "Reviewed",
                        submissionsList = updatedList,
                        successMessage = "Feedback published successfully!",
                        navigationEvent = ReviewPracticeNavigationEvent.PublishFeedbackSuccess
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = error.localizedMessage ?: "Failed to publish feedback."
                    )
                }
            }
        }
    }

    fun onSaveDraftClicked() {
        val submissionId = _uiState.value.selectedSubmissionId
        if (submissionId == null) {
            _uiState.update { it.copy(errorMessage = "Please select a student submission first.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null, successMessage = null) }

            val checklistDtos = _uiState.value.checklistItems.map {
                ChecklistItemDto(
                    id = it.id,
                    title = it.title,
                    description = it.description,
                    isChecked = it.isChecked
                )
            }

            val result = homeworkRepository.reviewSubmission(
                submissionId = submissionId,
                feedback = _uiState.value.feedbackText.trim(),
                nextStep = _uiState.value.nextStepText.trim(),
                checklist = checklistDtos,
                status = "Draft"
            )

            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        isDraftSaved = true,
                        successMessage = "Review saved as draft successfully!",
                        navigationEvent = ReviewPracticeNavigationEvent.SaveDraftSuccess
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = error.localizedMessage ?: "Failed to save draft."
                    )
                }
            }
        }
    }

    fun loadAuthorizedBatches() {
        viewModelScope.launch {
            val result = adminRepository.listBatches()
            result.onSuccess { batches ->
                _uiState.update {
                    it.copy(
                        authorizedBatches = batches,
                        newHomeworkBatchId = it.newHomeworkBatchId ?: batches.firstOrNull()?.id
                    )
                }
            }
        }
    }

    fun openCreateHomeworkDialog() {
        val initialBatchId = _uiState.value.authorizedBatches.firstOrNull()?.id
        _uiState.update {
            it.copy(
                showCreateHomeworkDialog = true,
                createHomeworkError = null,
                createHomeworkSuccessMessage = null,
                newHomeworkBatchId = initialBatchId,
                newHomeworkTitle = "",
                newHomeworkTopic = "",
                newHomeworkDescription = "",
                newHomeworkDueDate = "",
                selectedReferenceId = null,
                isAiEvaluable = false
            )
        }
        if (initialBatchId != null) {
            loadReferencesForBatch(initialBatchId)
        }
    }

    fun dismissCreateHomeworkDialog() {
        _uiState.update { it.copy(showCreateHomeworkDialog = false) }
    }

    fun onNewBatchSelected(batchId: Int) {
        _uiState.update { it.copy(newHomeworkBatchId = batchId, selectedReferenceId = null) }
        loadReferencesForBatch(batchId)
    }

    private fun loadReferencesForBatch(batchId: Int) {
        val batch = _uiState.value.authorizedBatches.find { it.id == batchId }
        val isDanceDynamos = batch?.batchType.equals("DANCE_DYNAMOS", ignoreCase = true)
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingReferences = true) }
            val result = if (isDanceDynamos) {
                referenceRepository.listReferences(batchId = batchId, type = "INSTRUCTOR_BATCH")
            } else {
                referenceRepository.listReferences(type = "ADMIN_COMMON")
            }
            result.onSuccess { response ->
                _uiState.update {
                    it.copy(
                        availableReferenceVideos = response.references.filter { r -> r.status.equals("Active", ignoreCase = true) },
                        isLoadingReferences = false
                    )
                }
            }.onFailure {
                _uiState.update { it.copy(availableReferenceVideos = emptyList(), isLoadingReferences = false) }
            }
        }
    }

    fun onReferenceVideoSelected(referenceId: Int?) {
        _uiState.update { it.copy(selectedReferenceId = referenceId) }
    }

    fun onAiEvaluableToggled(checked: Boolean) {
        _uiState.update { it.copy(isAiEvaluable = checked) }
    }

    fun onNewTitleChanged(title: String) {
        _uiState.update { it.copy(newHomeworkTitle = title) }
    }

    fun onNewTopicChanged(topic: String) {
        _uiState.update { it.copy(newHomeworkTopic = topic) }
    }

    fun onNewDescriptionChanged(desc: String) {
        _uiState.update { it.copy(newHomeworkDescription = desc) }
    }

    fun onNewDueDateChanged(dueDate: String) {
        _uiState.update { it.copy(newHomeworkDueDate = dueDate) }
    }

    fun createHomework() {
        val state = _uiState.value
        val batchId = state.newHomeworkBatchId
        if (batchId == null) {
            _uiState.update { it.copy(createHomeworkError = "Please select an authorized batch.") }
            return
        }

        val title = state.newHomeworkTitle.trim()
        if (title.isBlank()) {
            _uiState.update { it.copy(createHomeworkError = "Please enter homework title.") }
            return
        }

        if (state.isAiEvaluable && state.selectedReferenceId == null) {
            _uiState.update { it.copy(createHomeworkError = "Please select a reference demonstration video for AI-evaluable assignments.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isCreatingHomework = true, createHomeworkError = null) }

            val result = homeworkRepository.createHomework(
                batchId = batchId,
                title = title,
                topic = state.newHomeworkTopic.trim().takeIf { it.isNotBlank() },
                description = state.newHomeworkDescription.trim().takeIf { it.isNotBlank() },
                dueDate = state.newHomeworkDueDate.trim().takeIf { it.isNotBlank() },
                referenceId = state.selectedReferenceId,
                isAiEvaluable = state.isAiEvaluable
            )

            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isCreatingHomework = false,
                        showCreateHomeworkDialog = false,
                        successMessage = "Homework '$title' assigned successfully!",
                        navigationEvent = ReviewPracticeNavigationEvent.CreateHomeworkSuccess
                    )
                }
                loadSubmissions()
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isCreatingHomework = false,
                        createHomeworkError = error.localizedMessage ?: "Failed to create homework."
                    )
                }
            }
        }
    }

    fun onBackClicked() {
        _uiState.update { it.copy(navigationEvent = ReviewPracticeNavigationEvent.NavigateBack) }
    }

    fun applyAiSuggestionsToChecklist() {
        val ai = _uiState.value.aiAnalysis ?: return
        if (!ai.status.equals("COMPLETED", ignoreCase = true)) {
            _uiState.update { it.copy(errorMessage = "AI movement analysis has not completed yet.") }
            return
        }
        val currentChecklist = _uiState.value.checklistItems

        val updatedChecklist = currentChecklist.map { item ->
            val checked = when (item.id) {
                "1" -> (ai.postureScore ?: 0f) >= 65f   // Anga Shuddham
                "2" -> (ai.aramandiScore ?: 0f) >= 65f  // Aramandi
                "3" -> (ai.armAlignmentScore ?: 0f) >= 70f // Mudras Clarity
                "5" -> (ai.timingSyncScore ?: 0f) >= 70f // Steps
                "6" -> (ai.timingSyncScore ?: 0f) >= 75f // Tala
                "7" -> (ai.aramandiScore ?: 0f) >= 60f  // Leg Posture
                "8" -> (ai.overallScore ?: 0f) >= 70f   // Neatness
                "9" -> (ai.stabilityScore ?: 0f) < 50f  // Body Stiffness
                "10" -> (ai.postureScore ?: 0f) >= 70f  // Back Position
                else -> item.isChecked
            }
            item.copy(isChecked = checked)
        }

        val suggestedFeedback = buildString {
            if (ai.strengths.isNotEmpty()) {
                append("AI Strengths: ")
                append(ai.strengths.joinToString(". "))
                append(".\n")
            }
            if (_uiState.value.feedbackText.isNotBlank()) {
                append(_uiState.value.feedbackText)
            }
        }.trim()

        val suggestedNextStep = buildString {
            if (ai.areasForImprovement.isNotEmpty()) {
                append("Focus on: ")
                append(ai.areasForImprovement.joinToString("; "))
                append(".")
            } else if (_uiState.value.nextStepText.isNotBlank()) {
                append(_uiState.value.nextStepText)
            }
        }.trim()

        _uiState.update {
            it.copy(
                checklistItems = updatedChecklist,
                feedbackText = if (it.feedbackText.isBlank()) suggestedFeedback else it.feedbackText,
                nextStepText = if (it.nextStepText.isBlank()) suggestedNextStep else it.nextStepText,
                successMessage = "AI suggestions applied to checklist and comments!"
            )
        }
    }

    fun onToggleAiSnapshotModal(show: Boolean) {
        _uiState.update { it.copy(showAiSnapshotModal = show) }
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
                        aiAnalysis = response.aiAnalysis ?: it.aiAnalysis,
                        successMessage = response.message ?: "AI analysis refreshed."
                    )
                }
                selectSubmission(submissionId)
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

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigationEvent = ReviewPracticeNavigationEvent.None) }
    }

    private fun getInitials(name: String): String {
        val parts = name.trim().split("\\s+".toRegex())
        return when {
            parts.size >= 2 -> "${parts[0].firstOrNull()?.uppercase() ?: ""}${parts[1].firstOrNull()?.uppercase() ?: ""}"
            parts.isNotEmpty() -> parts[0].take(2).uppercase()
            else -> "ST"
        }
    }
}
