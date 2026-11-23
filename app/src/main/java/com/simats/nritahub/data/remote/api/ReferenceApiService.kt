package com.simats.nritahub.data.remote.api

import com.simats.nritahub.data.remote.dto.DeleteReferenceRequest
import com.simats.nritahub.data.remote.dto.GenericApiResponse
import com.simats.nritahub.data.remote.dto.ReferenceVideoResponse
import com.simats.nritahub.data.remote.dto.ReferenceVideosListResponse
import com.simats.nritahub.data.remote.dto.UpdateReferenceRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface ReferenceApiService {

    @GET("references/list_references.php")
    suspend fun listReferences(
        @Query("type") type: String? = null,
        @Query("batch_id") batchId: Int? = null,
        @Query("category") category: String? = null,
        @Query("status") status: String? = null
    ): Response<ReferenceVideosListResponse>

    @GET("references/get_reference.php")
    suspend fun getReference(
        @Query("id") id: Int
    ): Response<ReferenceVideoResponse>

    @Multipart
    @POST("references/upload_reference.php")
    suspend fun uploadReferenceMultipart(
        @Part("title") title: RequestBody,
        @Part("category") category: RequestBody,
        @Part("description") description: RequestBody?,
        @Part("sollukattu") sollukattu: RequestBody?,
        @Part("difficulty_level") difficultyLevel: RequestBody?,
        @Part("batch_id") batchId: RequestBody?,
        @Part file: MultipartBody.Part?
    ): Response<ReferenceVideoResponse>

    @POST("references/update_reference.php")
    suspend fun updateReference(
        @Body request: UpdateReferenceRequest
    ): Response<ReferenceVideoResponse>

    @Multipart
    @POST("references/update_reference.php")
    suspend fun updateReferenceWithVideo(
        @Part("id") id: RequestBody,
        @Part("title") title: RequestBody?,
        @Part("category") category: RequestBody?,
        @Part("description") description: RequestBody?,
        @Part("sollukattu") sollukattu: RequestBody?,
        @Part("difficulty_level") difficultyLevel: RequestBody?,
        @Part("status") status: RequestBody?,
        @Part file: MultipartBody.Part?
    ): Response<ReferenceVideoResponse>

    @POST("references/delete_reference.php")
    suspend fun deleteReference(
        @Body request: DeleteReferenceRequest
    ): Response<GenericApiResponse>
}
