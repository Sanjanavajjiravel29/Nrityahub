package com.simats.nritahub.data.remote.api

import com.simats.nritahub.data.remote.dto.AnnouncementMutationResponse
import com.simats.nritahub.data.remote.dto.AnnouncementsListResponse
import com.simats.nritahub.data.remote.dto.CreateAnnouncementRequest
import com.simats.nritahub.data.remote.dto.UpdateAnnouncementRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Retrofit service for academy announcements / published event notices.
 */
interface AnnouncementApiService {

    @GET("announcements/list_announcements.php")
    suspend fun listAnnouncements(
        @Query("status") status: String? = null
    ): Response<AnnouncementsListResponse>

    @POST("announcements/create_announcement.php")
    suspend fun createAnnouncement(
        @Body request: CreateAnnouncementRequest
    ): Response<AnnouncementMutationResponse>

    @POST("announcements/update_announcement.php")
    suspend fun updateAnnouncement(
        @Body request: UpdateAnnouncementRequest
    ): Response<AnnouncementMutationResponse>
}
