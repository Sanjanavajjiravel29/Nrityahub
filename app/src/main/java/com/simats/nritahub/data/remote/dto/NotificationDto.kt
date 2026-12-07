package com.simats.nritahub.data.remote.dto

import com.google.gson.annotations.SerializedName

data class NotificationDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("recipient_user_id") val recipientUserId: Int = 0,
    @SerializedName("recipient_role") val recipientRole: String = "",
    @SerializedName("batch_id") val batchId: Int? = null,
    @SerializedName("type") val type: String = "",
    @SerializedName("category") val category: String = "SYSTEM",
    @SerializedName("title") val title: String = "",
    @SerializedName("body") val body: String = "",
    @SerializedName("reference_type") val referenceType: String? = null,
    @SerializedName("reference_id") val referenceId: Int? = null,
    @SerializedName("is_read") val isRead: Boolean = false,
    @SerializedName("is_unread") val isUnread: Boolean = true,
    @SerializedName("read_at") val readAt: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("timestamp_text") val timestampText: String? = null
)

data class NotificationsListResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("unread_count") val unreadCount: Int = 0,
    @SerializedName("count") val count: Int = 0,
    @SerializedName("notifications") val notifications: List<NotificationDto> = emptyList()
)

data class UnreadCountResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("unread_count") val unreadCount: Int = 0,
    @SerializedName("latest_id") val latestId: Int = 0,
    @SerializedName("recent_unread") val recentUnread: List<NotificationDto> = emptyList()
)

data class MarkNotificationReadRequest(
    @SerializedName("id") val id: Int
)

data class MarkNotificationReadResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("id") val id: Int = 0,
    @SerializedName("unread_count") val unreadCount: Int = 0
)

data class MarkAllReadResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("updated_count") val updatedCount: Int = 0,
    @SerializedName("unread_count") val unreadCount: Int = 0
)

data class RegisterDeviceRequest(
    @SerializedName("device_token") val deviceToken: String,
    @SerializedName("platform") val platform: String = "android",
    @SerializedName("action") val action: String = "register"
)

data class RegisterDeviceResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("registered") val registered: Boolean = false
)
