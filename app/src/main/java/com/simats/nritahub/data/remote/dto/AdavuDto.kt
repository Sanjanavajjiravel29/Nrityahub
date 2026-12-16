package com.simats.nritahub.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AdavuListResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("count")
    val count: Int = 0,

    @SerializedName("summary")
    val summary: AdavuCurriculumSummaryDto? = null,

    @SerializedName("adavus")
    val adavus: List<AdavuItemDto> = emptyList()
)

data class AdavuCurriculumSummaryDto(
    @SerializedName("total_active")
    val totalActive: Int = 0,

    @SerializedName("unlocked_count")
    val unlockedCount: Int = 0,

    @SerializedName("mastered_count")
    val masteredCount: Int = 0,

    @SerializedName("total_stars_earned")
    val totalStarsEarned: Int = 0,

    @SerializedName("max_possible_stars")
    val maxPossibleStars: Int = 0,

    @SerializedName("awaiting_activation_count")
    val awaitingActivationCount: Int = 0,

    @SerializedName("curriculum_notice")
    val curriculumNotice: String? = null
)

data class AdavuItemDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("sequence_order")
    val sequenceOrder: Int,

    @SerializedName("slug")
    val slug: String = "",

    @SerializedName("name")
    val name: String,

    @SerializedName("description")
    val description: String? = null,

    @SerializedName("min_stars_to_unlock")
    val minStarsToUnlock: Int = 4,

    @SerializedName("is_active")
    val isActive: Boolean = false,

    @SerializedName("activation_status")
    val activationStatus: String = "DRAFT",

    @SerializedName("is_unlocked")
    val isUnlocked: Boolean = false,

    @SerializedName("unlock_reason")
    val unlockReason: String = "",

    @SerializedName("best_stars")
    val bestStars: Int = 0,

    @SerializedName("latest_stars")
    val latestStars: Int? = null,

    @SerializedName("attempts_count")
    val attemptsCount: Int = 0,

    @SerializedName("is_mastered")
    val isMastered: Boolean = false,

    @SerializedName("last_assessment_status")
    val lastAssessmentStatus: String = "NOT_STARTED",

    @SerializedName("last_practiced_at")
    val lastPracticedAt: String? = null,

    @SerializedName("steps_count")
    val stepsCount: Int = 0,

    @SerializedName("approved_criteria_count")
    val approvedCriteriaCount: Int = 0,

    @SerializedName("reference")
    val reference: ReferenceVideoDto? = null
)

data class AdavuStepDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("adavu_id")
    val adavuId: Int,

    @SerializedName("step_number")
    val stepNumber: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("instruction")
    val instruction: String,

    @SerializedName("sollukattu")
    val sollukattu: String? = null,

    @SerializedName("ref_start_sec")
    val refStartSec: Double? = null,

    @SerializedName("ref_end_sec")
    val refEndSec: Double? = null,

    @SerializedName("practice_guidance")
    val practiceGuidance: String? = null
)

data class AdavuCriterionDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("adavu_id")
    val adavuId: Int,

    @SerializedName("criterion_key")
    val criterionKey: String,

    @SerializedName("criterion_name")
    val criterionName: String,

    @SerializedName("metric_unit")
    val metricUnit: String? = null,

    @SerializedName("min_value")
    val minValue: Double? = null,

    @SerializedName("max_value")
    val maxValue: Double? = null,

    @SerializedName("target_value")
    val targetValue: Double? = null,

    @SerializedName("weight")
    val weight: Double = 1.0,

    @SerializedName("display_order")
    val displayOrder: Int = 1,

    @SerializedName("positive_feedback")
    val positiveFeedback: String,

    @SerializedName("corrective_feedback")
    val correctiveFeedback: String,

    @SerializedName("suggested_next_action")
    val suggestedNextAction: String? = null,

    @SerializedName("uncertain_feedback")
    val uncertainFeedback: String? = null,

    @SerializedName("approval_status")
    val approvalStatus: String = "APPROVED"
)

data class AdavuCriterionResultDto(
    @SerializedName("criterion_id")
    val criterionId: Int,

    @SerializedName("criterion_name")
    val criterionName: String,

    @SerializedName("meets_criterion")
    val meetsCriterion: Boolean? = null,

    @SerializedName("detection_status")
    val detectionStatus: String = "UNCERTAIN",

    @SerializedName("confidence_score")
    val confidenceScore: Double? = null,

    @SerializedName("observed_value")
    val observedValue: Double? = null,

    @SerializedName("feedback_type")
    val feedbackType: String = "UNCERTAIN",

    @SerializedName("positive_comment")
    val positiveComment: String? = null,

    @SerializedName("corrective_comment")
    val correctiveComment: String? = null,

    @SerializedName("feedback_comment")
    val feedbackComment: String = "",

    @SerializedName("suggested_next_action")
    val suggestedNextAction: String? = null
)

data class AdavuAttemptDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("adavu_id")
    val adavuId: Int = 0,

    @SerializedName("adavu_name")
    val adavuName: String? = null,

    @SerializedName("attempt_number")
    val attemptNumber: Int = 1,

    @SerializedName("source_mode")
    val sourceMode: String = "GUIDED_CAMERA",

    @SerializedName("assessment_status")
    val assessmentStatus: String = "EVALUATED",

    @SerializedName("stars_awarded")
    val starsAwarded: Int? = null,

    @SerializedName("overall_score")
    val overallScore: Double? = null,

    @SerializedName("detection_confidence")
    val detectionConfidence: Double? = null,

    @SerializedName("confidence_status")
    val confidenceStatus: String = "UNCERTAIN",

    @SerializedName("overall_feedback")
    val overallFeedback: String = "",

    @SerializedName("suggested_next_action")
    val suggestedNextAction: String? = null,

    @SerializedName("unlocked_next_adavu")
    val unlockedNextAdavu: Boolean = false,

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("positive_comments")
    val positiveComments: List<String> = emptyList(),

    @SerializedName("corrective_comments")
    val correctiveComments: List<String> = emptyList(),

    @SerializedName("criteria_results")
    val criteriaResults: List<AdavuCriterionResultDto> = emptyList()
)

data class AdavuDetailResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("adavu")
    val adavu: AdavuItemDto? = null,

    @SerializedName("steps")
    val steps: List<AdavuStepDto> = emptyList(),

    @SerializedName("criteria")
    val criteria: List<AdavuCriterionDto> = emptyList(),

    @SerializedName("recent_attempts")
    val recentAttempts: List<AdavuAttemptDto> = emptyList()
)

data class AdavuCriteriaResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("adavu_id")
    val adavuId: Int = 0,

    @SerializedName("count")
    val count: Int = 0,

    @SerializedName("criteria")
    val criteria: List<AdavuCriterionDto> = emptyList()
)

data class CriterionObservationRequest(
    @SerializedName("criterion_key")
    val criterionKey: String,

    @SerializedName("observed_value")
    val observedValue: Double? = null,

    @SerializedName("meets_criterion")
    val meetsCriterion: Boolean? = null,

    @SerializedName("confidence_score")
    val confidenceScore: Double? = null,

    @SerializedName("detection_status")
    val detectionStatus: String? = null
)

data class RecordAdavuAttemptRequest(
    @SerializedName("adavu_id")
    val adavuId: Int,

    @SerializedName("source_mode")
    val sourceMode: String = "GUIDED_CAMERA",

    @SerializedName("detection_confidence")
    val detectionConfidence: Double? = null,

    @SerializedName("confidence_status")
    val confidenceStatus: String? = null,

    @SerializedName("observations")
    val observations: List<CriterionObservationRequest> = emptyList()
)

data class RecordAdavuAttemptResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("attempt")
    val attempt: AdavuAttemptDto? = null,

    @SerializedName("progress")
    val progress: AdavuItemDto? = null,

    @SerializedName("next_unlocked_adavu")
    val nextUnlockedAdavu: AdavuItemDto? = null
)

data class AdavuAttemptsListResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("count")
    val count: Int = 0,

    @SerializedName("best_stars")
    val bestStars: Int? = null,

    @SerializedName("attempts")
    val attempts: List<AdavuAttemptDto> = emptyList()
)
