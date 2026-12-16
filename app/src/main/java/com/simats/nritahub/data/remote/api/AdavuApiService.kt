package com.simats.nritahub.data.remote.api

import com.simats.nritahub.data.remote.dto.AdavuAttemptsListResponse
import com.simats.nritahub.data.remote.dto.AdavuCriteriaResponse
import com.simats.nritahub.data.remote.dto.AdavuDetailResponse
import com.simats.nritahub.data.remote.dto.AdavuListResponse
import com.simats.nritahub.data.remote.dto.RecordAdavuAttemptRequest
import com.simats.nritahub.data.remote.dto.RecordAdavuAttemptResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface AdavuApiService {

    @GET("adavus/list_adavus.php")
    suspend fun listAdavus(
        @Query("include_inactive") includeInactive: Int? = null
    ): Response<AdavuListResponse>

    @GET("adavus/get_adavu_detail.php")
    suspend fun getAdavuDetail(
        @Query("adavu_id") adavuId: Int
    ): Response<AdavuDetailResponse>

    @GET("adavus/get_adavu_criteria.php")
    suspend fun getAdavuCriteria(
        @Query("adavu_id") adavuId: Int
    ): Response<AdavuCriteriaResponse>

    @POST("adavus/record_attempt.php")
    suspend fun recordAttempt(
        @Body request: RecordAdavuAttemptRequest
    ): Response<RecordAdavuAttemptResponse>

    @GET("adavus/list_attempts.php")
    suspend fun listAttempts(
        @Query("adavu_id") adavuId: Int? = null
    ): Response<AdavuAttemptsListResponse>
}
