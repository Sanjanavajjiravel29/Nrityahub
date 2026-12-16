package com.simats.nritahub.data.repository

import com.google.gson.Gson
import com.simats.nritahub.data.remote.RetrofitClient
import com.simats.nritahub.data.remote.api.AdavuApiService
import com.simats.nritahub.data.remote.dto.AdavuAttemptsListResponse
import com.simats.nritahub.data.remote.dto.AdavuCriteriaResponse
import com.simats.nritahub.data.remote.dto.AdavuDetailResponse
import com.simats.nritahub.data.remote.dto.AdavuListResponse
import com.simats.nritahub.data.remote.dto.GenericApiResponse
import com.simats.nritahub.data.remote.dto.RecordAdavuAttemptRequest
import com.simats.nritahub.data.remote.dto.RecordAdavuAttemptResponse
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class AdavuRepository(
    private val apiService: AdavuApiService = RetrofitClient.createService<AdavuApiService>()
) {
    private val gson = Gson()

    suspend fun listAdavus(includeInactive: Boolean = false): Result<AdavuListResponse> {
        return try {
            val response = apiService.listAdavus(if (includeInactive) 1 else null)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success) {
                    Result.success(body)
                } else {
                    Result.failure(Exception(body?.message ?: "Failed to retrieve guided Adavu curriculum."))
                }
            } else {
                Result.failure(Exception(parseErrorMessage(response.errorBody()?.string()) ?: defaultHttpError(response.code())))
            }
        } catch (e: UnknownHostException) {
            Result.failure(Exception("Cannot connect to server. Please check your internet connection."))
        } catch (e: SocketTimeoutException) {
            Result.failure(Exception("Connection timed out. Please try again."))
        } catch (e: IOException) {
            Result.failure(Exception("Network error: ${e.localizedMessage ?: "Failed to communicate with server."}"))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Unexpected error loading Adavus."))
        }
    }

    suspend fun getAdavuDetail(adavuId: Int): Result<AdavuDetailResponse> {
        return try {
            val response = apiService.getAdavuDetail(adavuId)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success) {
                    Result.success(body)
                } else {
                    Result.failure(Exception(body?.message ?: "Failed to retrieve Adavu details."))
                }
            } else {
                Result.failure(Exception(parseErrorMessage(response.errorBody()?.string()) ?: defaultHttpError(response.code())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Failed to load Adavu details."))
        }
    }

    suspend fun getAdavuCriteria(adavuId: Int): Result<AdavuCriteriaResponse> {
        return try {
            val response = apiService.getAdavuCriteria(adavuId)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success) {
                    Result.success(body)
                } else {
                    Result.failure(Exception(body?.message ?: "Failed to load evaluation criteria."))
                }
            } else {
                Result.failure(Exception(parseErrorMessage(response.errorBody()?.string()) ?: defaultHttpError(response.code())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Failed to load evaluation criteria."))
        }
    }

    suspend fun recordAttempt(request: RecordAdavuAttemptRequest): Result<RecordAdavuAttemptResponse> {
        return try {
            val response = apiService.recordAttempt(request)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success) {
                    Result.success(body)
                } else {
                    Result.failure(Exception(body?.message ?: "Failed to record practice attempt."))
                }
            } else {
                Result.failure(Exception(parseErrorMessage(response.errorBody()?.string()) ?: defaultHttpError(response.code())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Failed to record practice attempt."))
        }
    }

    suspend fun listAttempts(adavuId: Int? = null): Result<AdavuAttemptsListResponse> {
        return try {
            val response = apiService.listAttempts(adavuId)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success) {
                    Result.success(body)
                } else {
                    Result.failure(Exception(body?.message ?: "Failed to load practice attempt history."))
                }
            } else {
                Result.failure(Exception(parseErrorMessage(response.errorBody()?.string()) ?: defaultHttpError(response.code())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Failed to load practice attempts."))
        }
    }

    private fun parseErrorMessage(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        return try {
            gson.fromJson(raw, GenericApiResponse::class.java)?.message?.takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }

    private fun defaultHttpError(code: Int): String = when (code) {
        401 -> "Session expired. Please log in again."
        403 -> "This Adavu is locked. Earn at least 4 stars on the previous Adavu to unlock it."
        404 -> "Adavu not found or not yet activated."
        422 -> "This Adavu is awaiting teacher-approved criteria or a valid reference video."
        else -> "Request failed (HTTP $code)."
    }
}
