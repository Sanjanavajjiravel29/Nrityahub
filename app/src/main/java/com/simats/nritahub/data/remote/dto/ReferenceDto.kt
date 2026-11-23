package com.simats.nritahub.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO representing an Instructor-approved Bharatanatyam Reference Video.
 * Used for Admin-managed Foundation libraries and Instructor Dance Dynamos batch libraries.
 */
data class ReferenceVideoDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("category")
    val category: String,

    @SerializedName("description")
    val description: String? = null,

    @SerializedName("sollukattu")
    val sollukattu: String? = null,

    @SerializedName("difficulty_level")
    val difficultyLevel: String? = "Beginner",

    @SerializedName("video_path")
    val videoPath: String? = null,

    @SerializedName("video_full_url")
    val videoFullUrl: String? = null,

    @SerializedName("video_filename")
    val videoFilename: String? = null,

    @SerializedName("file_size")
    val fileSize: Long? = 0L,

    @SerializedName("file_size_formatted")
    val fileSizeFormatted: String? = null,

    @SerializedName("mime_type")
    val mimeType: String? = "video/mp4",

    @SerializedName("reference_type")
    val referenceType: String = "ADMIN_COMMON", // ADMIN_COMMON or INSTRUCTOR_BATCH

    @SerializedName("batch_id")
    val batchId: Int? = null,

    @SerializedName("batch_name")
    val batchName: String? = null,

    @SerializedName("batch_type")
    val batchType: String? = null,

    @SerializedName("created_by")
    val createdBy: Int? = null,

    @SerializedName("creator_name")
    val creatorName: String? = null,

    @SerializedName("status")
    val status: String = "Active",

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("updated_at")
    val updatedAt: String? = null
)

data class ReferenceVideosListResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("count")
    val count: Int = 0,

    @SerializedName("references")
    val references: List<ReferenceVideoDto> = emptyList()
)

data class ReferenceVideoResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("reference")
    val reference: ReferenceVideoDto? = null
)

data class UpdateReferenceRequest(
    @SerializedName("id")
    val id: Int,

    @SerializedName("title")
    val title: String? = null,

    @SerializedName("category")
    val category: String? = null,

    @SerializedName("description")
    val description: String? = null,

    @SerializedName("sollukattu")
    val sollukattu: String? = null,

    @SerializedName("difficulty_level")
    val difficultyLevel: String? = null,

    @SerializedName("status")
    val status: String? = null
)

data class DeleteReferenceRequest(
    @SerializedName("id")
    val id: Int
)
