package com.simats.nritahub.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Academy announcement / program item returned by `announcements/list_announcements.php`.
 */
data class AnnouncementItemDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("body")
    val body: String,

    @SerializedName("category")
    val category: String? = null,

    @SerializedName("event_date")
    val eventDate: String? = null,

    @SerializedName("start_time")
    val startTime: String? = null,

    @SerializedName("end_time")
    val endTime: String? = null,

    @SerializedName("venue")
    val venue: String? = null,

    @SerializedName("target_batches")
    val targetBatches: String? = null,

    @SerializedName("additional_info")
    val additionalInfo: String? = null,

    @SerializedName("created_by")
    val createdBy: Int? = null,

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("author_name")
    val authorName: String? = null,

    @SerializedName("author_role")
    val authorRole: String? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("is_published")
    val isPublished: Boolean? = null,

    @SerializedName("registration_info")
    val registrationInfo: String? = null
)

/**
 * Response returned by `announcements/list_announcements.php`.
 */
data class AnnouncementsListResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("count")
    val count: Int? = 0,

    @SerializedName("announcements")
    val announcements: List<AnnouncementItemDto> = emptyList()
)

data class CreateAnnouncementRequest(
    @SerializedName("title")
    val title: String,

    @SerializedName("body")
    val body: String,

    @SerializedName("category")
    val category: String = "Program",

    @SerializedName("event_date")
    val eventDate: String,

    @SerializedName("start_time")
    val startTime: String? = null,

    @SerializedName("end_time")
    val endTime: String? = null,

    @SerializedName("venue")
    val venue: String? = null,

    @SerializedName("target_batches")
    val targetBatches: String? = "All Batches",

    @SerializedName("additional_info")
    val additionalInfo: String? = null,

    @SerializedName("status")
    val status: String = "Published"
)

data class UpdateAnnouncementRequest(
    @SerializedName("id")
    val id: Int,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("title")
    val title: String? = null,

    @SerializedName("body")
    val body: String? = null
)

data class AnnouncementMutationResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("announcement")
    val announcement: AnnouncementItemDto? = null
)
