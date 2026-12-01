package com.simats.nritahub.data.repository

import com.google.gson.Gson
import com.simats.nritahub.data.remote.RetrofitClient
import com.simats.nritahub.data.remote.api.AnnouncementApiService
import com.simats.nritahub.data.remote.dto.AnnouncementItemDto
import com.simats.nritahub.data.remote.dto.AnnouncementsListResponse
import com.simats.nritahub.data.remote.dto.CreateAnnouncementRequest
import com.simats.nritahub.data.remote.dto.GenericApiResponse
import com.simats.nritahub.data.remote.dto.UpdateAnnouncementRequest
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class AnnouncementRepository(
    private val apiService: AnnouncementApiService = RetrofitClient.createService()
) {
    private val gson = Gson()

    suspend fun listAnnouncements(status: String? = null): Result<AnnouncementsListResponse> {
        return try {
            val response = apiService.listAnnouncements(status = status)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success) {
                    Result.success(body)
                } else {
                    Result.failure(Exception(body?.message ?: "Failed to load academy programs."))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                    ?: when (response.code()) {
                        401 -> "Session expired. Please log in again."
                        403 -> "Access denied. Please sign in to view academy events."
                        else -> "Failed to load academy events (HTTP ${response.code()})."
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

    suspend fun createAnnouncement(request: CreateAnnouncementRequest): Result<AnnouncementItemDto> {
        return try {
            val response = apiService.createAnnouncement(request)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success && body.announcement != null) {
                    Result.success(body.announcement)
                } else {
                    Result.failure(Exception(body?.message ?: "Failed to publish program announcement."))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                    ?: when (response.code()) {
                        401 -> "Session expired. Please log in again."
                        403 -> "Access denied. Only an administrator can publish programs."
                        else -> "Failed to publish program (HTTP ${response.code()})."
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

    suspend fun updateAnnouncement(request: UpdateAnnouncementRequest): Result<AnnouncementItemDto> {
        return try {
            val response = apiService.updateAnnouncement(request)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success && body.announcement != null) {
                    Result.success(body.announcement)
                } else {
                    Result.failure(Exception(body?.message ?: "Failed to update program."))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                    ?: when (response.code()) {
                        401 -> "Session expired. Please log in again."
                        403 -> "Access denied. Only an administrator can update programs."
                        404 -> "Program announcement not found."
                        else -> "Failed to update program (HTTP ${response.code()})."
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

    private fun parseErrorMessage(errorJson: String?): String? {
        if (errorJson.isNullOrBlank()) return null
        return try {
            gson.fromJson(errorJson, GenericApiResponse::class.java)?.message?.takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }
}
