package com.simats.nritahub.data.remote.api

import com.simats.nritahub.data.remote.dto.MarkAllReadResponse
import com.simats.nritahub.data.remote.dto.MarkNotificationReadRequest
import com.simats.nritahub.data.remote.dto.MarkNotificationReadResponse
import com.simats.nritahub.data.remote.dto.NotificationsListResponse
import com.simats.nritahub.data.remote.dto.RegisterDeviceRequest
import com.simats.nritahub.data.remote.dto.RegisterDeviceResponse
import com.simats.nritahub.data.remote.dto.UnreadCountResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Retrofit service for persistent, role-based NrityaHub notification APIs.
 */
interface NotificationApiService {

    @GET("notifications/list_notifications.php")
    suspend fun listNotifications(
        @Query("category") category: String? = null,
        @Query("unread_only") unreadOnly: Int? = null
    ): Response<NotificationsListResponse>

    @GET("notifications/unread_count.php")
    suspend fun getUnreadCount(
        @Query("since_id") sinceId: Int? = null
    ): Response<UnreadCountResponse>

    @POST("notifications/mark_read.php")
    suspend fun markRead(
        @Body request: MarkNotificationReadRequest
    ): Response<MarkNotificationReadResponse>

    @POST("notifications/mark_all_read.php")
    suspend fun markAllRead(): Response<MarkAllReadResponse>

    @POST("notifications/register_device.php")
    suspend fun registerDevice(
        @Body request: RegisterDeviceRequest
    ): Response<RegisterDeviceResponse>
}
