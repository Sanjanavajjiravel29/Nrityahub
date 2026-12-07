package com.simats.nritahub.data.repository

import com.google.gson.Gson
import com.simats.nritahub.data.remote.RetrofitClient
import com.simats.nritahub.data.remote.api.NotificationApiService
import com.simats.nritahub.data.remote.dto.GenericApiResponse
import com.simats.nritahub.data.remote.dto.MarkAllReadResponse
import com.simats.nritahub.data.remote.dto.MarkNotificationReadRequest
import com.simats.nritahub.data.remote.dto.MarkNotificationReadResponse
import com.simats.nritahub.data.remote.dto.NotificationsListResponse
import com.simats.nritahub.data.remote.dto.RegisterDeviceRequest
import com.simats.nritahub.data.remote.dto.UnreadCountResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.IOException

/**
 * Shared live unread notification counter observed across Admin, Instructor, and Student dashboards.
 */
object NotificationBadgeStore {
    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

    fun update(count: Int) {
        _unreadCount.value = count.coerceAtLeast(0)
    }

    fun reset() {
        _unreadCount.value = 0
    }
}

class NotificationRepository(
    private val apiService: NotificationApiService = RetrofitClient.createService()
) {
    private val gson = Gson()

    suspend fun listNotifications(
        category: String? = null,
        unreadOnly: Int? = null
    ): Result<NotificationsListResponse> {
        return try {
            val response = apiService.listNotifications(category = category, unreadOnly = unreadOnly)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success) {
                    NotificationBadgeStore.update(body.unreadCount)
                    Result.success(body)
                } else {
                    Result.failure(Exception(body?.message ?: "Failed to load notifications."))
                }
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string())
                    ?: "Failed to load notifications (HTTP ${response.code()})."
                Result.failure(Exception(msg))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Network error: ${e.localizedMessage ?: "Unable to connect."}"))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Unexpected error loading notifications."))
        }
    }

    suspend fun getUnreadCount(sinceId: Int? = null): Result<UnreadCountResponse> {
        return try {
            val response = apiService.getUnreadCount(sinceId = sinceId)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success) {
                    NotificationBadgeStore.update(body.unreadCount)
                    Result.success(body)
                } else {
                    Result.failure(Exception(body?.message ?: "Failed to fetch unread count."))
                }
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string())
                    ?: "HTTP ${response.code()}"
                Result.failure(HttpErrorException(response.code(), msg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markRead(notificationId: Int): Result<MarkNotificationReadResponse> {
        return try {
            val response = apiService.markRead(MarkNotificationReadRequest(id = notificationId))
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success) {
                    NotificationBadgeStore.update(body.unreadCount)
                    Result.success(body)
                } else {
                    Result.failure(Exception(body?.message ?: "Could not mark notification as read."))
                }
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string())
                    ?: "HTTP ${response.code()}"
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markAllRead(): Result<MarkAllReadResponse> {
        return try {
            val response = apiService.markAllRead()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success) {
                    NotificationBadgeStore.update(0)
                    Result.success(body)
                } else {
                    Result.failure(Exception(body?.message ?: "Could not mark all notifications as read."))
                }
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string())
                    ?: "HTTP ${response.code()}"
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registerDevice(deviceToken: String, action: String = "register"): Result<Boolean> {
        return try {
            val response = apiService.registerDevice(
                RegisterDeviceRequest(
                    deviceToken = deviceToken,
                    platform = "android",
                    action = action
                )
            )
            Result.success(response.isSuccessful && response.body()?.success == true)
        } catch (_: Exception) {
            Result.success(false)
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
}

class HttpErrorException(val code: Int, message: String) : Exception(message)
