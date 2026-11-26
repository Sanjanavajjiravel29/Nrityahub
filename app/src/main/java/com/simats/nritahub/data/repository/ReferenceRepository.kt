package com.simats.nritahub.data.repository

import android.content.ContentResolver
import android.net.Uri
import com.google.gson.Gson
import com.simats.nritahub.data.remote.RetrofitClient
import com.simats.nritahub.data.remote.UriRequestBody
import com.simats.nritahub.data.remote.api.ReferenceApiService
import com.simats.nritahub.data.remote.dto.DeleteReferenceRequest
import com.simats.nritahub.data.remote.dto.GenericApiResponse
import com.simats.nritahub.data.remote.dto.ReferenceVideoResponse
import com.simats.nritahub.data.remote.dto.ReferenceVideosListResponse
import com.simats.nritahub.data.remote.dto.UpdateReferenceRequest
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class ReferenceRepository(
    private val apiService: ReferenceApiService = RetrofitClient.createService<ReferenceApiService>()
) {
    private val gson = Gson()

    suspend fun listReferences(
        type: String? = null,
        batchId: Int? = null,
        category: String? = null,
        status: String? = null
    ): Result<ReferenceVideosListResponse> {
        return try {
            val response = apiService.listReferences(type, batchId, category, status)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success) {
                    Result.success(body)
                } else {
                    Result.failure(Exception(body?.message ?: "Failed to retrieve reference library items."))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                    ?: when (response.code()) {
                        401 -> "Session expired. Please log in again."
                        403 -> "Access denied. You do not have permission to view these reference videos."
                        else -> "Failed to load references (HTTP ${response.code()})."
                    }
                Result.failure(Exception(errorMsg))
            }
        } catch (e: UnknownHostException) {
            Result.failure(Exception("Cannot connect to server. Please check your internet connection."))
        } catch (e: SocketTimeoutException) {
            Result.failure(Exception("Connection timed out. Server took too long to respond."))
        } catch (e: IOException) {
            Result.failure(Exception("Network error: ${e.localizedMessage ?: "Failed to communicate with server."}"))
        } catch (e: Exception) {
            Result.failure(Exception("An unexpected error occurred: ${e.localizedMessage ?: "Please try again."}"))
        }
    }

    suspend fun getReference(id: Int): Result<ReferenceVideoResponse> {
        return try {
            val response = apiService.getReference(id)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success) {
                    Result.success(body)
                } else {
                    Result.failure(Exception(body?.message ?: "Failed to retrieve reference video details."))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                    ?: when (response.code()) {
                        401 -> "Session expired. Please log in again."
                        403 -> "Access denied. You are not authorized to view this reference video."
                        404 -> "Reference video not found."
                        else -> "Failed to load reference video (HTTP ${response.code()})."
                    }
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Failed to retrieve reference video."))
        }
    }

    suspend fun uploadReference(
        title: String,
        category: String,
        description: String? = null,
        sollukattu: String? = null,
        difficultyLevel: String? = null,
        batchId: Int? = null,
        fileName: String? = null,
        contentResolver: ContentResolver? = null,
        contentUri: Uri? = null,
        fileLength: Long = -1L,
        mimeType: String? = null,
        onProgress: ((Float) -> Unit)? = null
    ): Result<ReferenceVideoResponse> {
        return try {
            val textMediaType = "text/plain".toMediaTypeOrNull()
            val titlePart = title.toRequestBody(textMediaType)
            val categoryPart = category.toRequestBody(textMediaType)
            val descPart = description?.toRequestBody(textMediaType)
            val rhythmPart = sollukattu?.toRequestBody(textMediaType)
            val diffPart = difficultyLevel?.toRequestBody(textMediaType)
            val batchPart = batchId?.toString()?.toRequestBody(textMediaType)

            val filePart: MultipartBody.Part? = if (contentResolver != null && contentUri != null && !fileName.isNullOrBlank()) {
                val streamingBody = UriRequestBody(
                    contentResolver = contentResolver,
                    uri = contentUri,
                    contentTypeString = mimeType ?: "video/mp4",
                    declaredLength = fileLength,
                    onProgressUpdate = { written, total ->
                        if (total > 0L) {
                            val frac = (written.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                            onProgress?.invoke(frac)
                        } else if (written > 0L) {
                            onProgress?.invoke(-1f)
                        }
                    }
                )
                MultipartBody.Part.createFormData("video_file", fileName, streamingBody)
            } else {
                null
            }

            val response = apiService.uploadReferenceMultipart(
                title = titlePart,
                category = categoryPart,
                description = descPart,
                sollukattu = rhythmPart,
                difficultyLevel = diffPart,
                batchId = batchPart,
                file = filePart
            )

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success) {
                    Result.success(body)
                } else {
                    Result.failure(Exception(body?.message ?: "Failed to upload reference video."))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                    ?: "Failed to upload reference video (HTTP ${response.code()})."
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "An error occurred during reference video upload."))
        }
    }

    suspend fun updateReference(
        id: Int,
        title: String? = null,
        category: String? = null,
        description: String? = null,
        sollukattu: String? = null,
        difficultyLevel: String? = null,
        status: String? = null
    ): Result<ReferenceVideoResponse> {
        return try {
            val request = UpdateReferenceRequest(
                id = id,
                title = title,
                category = category,
                description = description,
                sollukattu = sollukattu,
                difficultyLevel = difficultyLevel,
                status = status
            )
            val response = apiService.updateReference(request)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success) {
                    Result.success(body)
                } else {
                    Result.failure(Exception(body?.message ?: "Failed to update reference video."))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                    ?: "Failed to update reference video (HTTP ${response.code()})."
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Failed to update reference video."))
        }
    }

    suspend fun deleteReference(id: Int): Result<GenericApiResponse> {
        return try {
            val response = apiService.deleteReference(DeleteReferenceRequest(id = id))
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success) {
                    Result.success(body)
                } else {
                    Result.failure(Exception(body?.message ?: "Failed to delete reference video."))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                    ?: "Failed to delete reference video (HTTP ${response.code()})."
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Failed to delete reference video."))
        }
    }

    private fun parseErrorMessage(errorBody: String?): String? {
        if (errorBody.isNullOrBlank()) return null
        val trimmed = errorBody.trim()
        if (trimmed.startsWith("<") || trimmed.contains("<html", ignoreCase = true)) {
            return "Server returned an HTML response instead of JSON. The endpoint or network tunnel may be unavailable."
        }
        return try {
            val parsed = gson.fromJson(errorBody, GenericApiResponse::class.java)
            parsed?.message
        } catch (_: Exception) {
            null
        }
    }
}
