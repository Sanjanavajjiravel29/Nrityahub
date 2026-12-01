package com.simats.nritahub.ui.review

import com.simats.nritahub.data.remote.dto.AiMovementAnalysisDto
import com.simats.nritahub.data.remote.dto.BatchDto
import com.simats.nritahub.data.remote.dto.ReferenceVideoDto
import com.simats.nritahub.data.remote.dto.SubmissionItemDto

data class ChecklistItem(
    val id: String,
    val title: String,
    val description: String,
    val isChecked: Boolean = false
)

sealed interface ReviewPracticeNavigationEvent {
    data object None : ReviewPracticeNavigationEvent
    data object NavigateBack : ReviewPracticeNavigationEvent
    data object PublishFeedbackSuccess : ReviewPracticeNavigationEvent
    data object SaveDraftSuccess : ReviewPracticeNavigationEvent
    data object CreateHomeworkSuccess : ReviewPracticeNavigationEvent
}

data class ReviewPracticeUiState(
    val headerNumber: String = "27",
    val title: String = "Review practice",
    val studentInitials: String = "ST",
    val studentNameAndBatch: String = "Select a submission",
    val statusBadge: String = "Submitted Video",
    val submissionDetails: String = "Practice submission",
    val studentNoteTitle: String = "STUDENT SUBMISSION NOTE",
    val studentNoteText: String = "",
    val checklistTitle: String = "Instructor Evaluation Checklist",
    val checklistSubtitle: String = "",
    val checklistItems: List<ChecklistItem> = listOf(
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
    ),
    val commentBoxTitle: String = "Instructor Comments",
    val commentBoxSubtitle: String = "",
    val feedbackText: String = "",
    val nextStepText: String = "",
    val privacyNotice: String = "Comments and checklist feedback will be saved for student.",
    val isPublished: Boolean = false,
    val isDraftSaved: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val navigationEvent: ReviewPracticeNavigationEvent = ReviewPracticeNavigationEvent.None,

    // Live Submissions List & Active Selection
    val submissionsList: List<SubmissionItemDto> = emptyList(),
    val selectedSubmissionId: Int? = null,
    val selectedFilter: String = "All", // "All", "Pending", "Reviewed"
    val videoUrl: String? = null,
    val videoFullUrl: String? = null,
    val fileName: String? = null,
    val aiAnalysis: AiMovementAnalysisDto? = null,
    val isRetryingAi: Boolean = false,
    val showAiSnapshotModal: Boolean = false,

    // Create Homework Dialog State
    val showCreateHomeworkDialog: Boolean = false,
    val authorizedBatches: List<BatchDto> = emptyList(),
    val newHomeworkBatchId: Int? = null,
    val newHomeworkTitle: String = "",
    val newHomeworkTopic: String = "",
    val newHomeworkDescription: String = "",
    val newHomeworkDueDate: String = "",
    val availableReferenceVideos: List<ReferenceVideoDto> = emptyList(),
    val selectedReferenceId: Int? = null,
    val isAiEvaluable: Boolean = false,
    val isLoadingReferences: Boolean = false,
    val isCreatingHomework: Boolean = false,
    val createHomeworkError: String? = null,
    val createHomeworkSuccessMessage: String? = null
)
