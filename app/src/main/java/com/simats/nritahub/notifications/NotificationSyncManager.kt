package com.simats.nritahub.notifications

import android.content.Context
import com.simats.nritahub.data.repository.HttpErrorException
import com.simats.nritahub.data.repository.NotificationBadgeStore
import com.simats.nritahub.data.repository.NotificationRepository
import com.simats.nritahub.data.session.UserSessionManager
import java.util.UUID

data class NotificationNavigationPayload(
    val notificationId: Int,
    val type: String,
    val category: String,
    val referenceType: String?,
    val referenceId: Int?,
    val batchId: Int?,
    val recipientRole: String?
)

/**
 * Handles device registration lifecycle, de-duplicated local notification triggering,
 * and automatic cleanup when users log out or sessions expire.
 */
object NotificationSyncManager {

    private const val PREFS_NAME = "nrityahub_notification_prefs"
    private const val KEY_DEVICE_TOKEN = "local_device_token"
    private const val KEY_LAST_ID_PREFIX = "last_seen_notif_id_u_"

    fun getOrCreateDeviceToken(context: Context): String {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_DEVICE_TOKEN, null)
        if (!existing.isNullOrBlank()) return existing
        val generated = "android-" + UUID.randomUUID().toString()
        prefs.edit().putString(KEY_DEVICE_TOKEN, generated).apply()
        return generated
    }

    private fun getLastSeenId(context: Context, userId: Int): Int {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_LAST_ID_PREFIX + userId, -1)
    }

    private fun setLastSeenId(context: Context, userId: Int, id: Int) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(KEY_LAST_ID_PREFIX + userId, id).apply()
    }

    suspend fun registerDevice(
        context: Context,
        repository: NotificationRepository = NotificationRepository()
    ) {
        val sessionManager = UserSessionManager.getInstance(context)
        if (!sessionManager.isLoggedIn()) return
        val token = getOrCreateDeviceToken(context)
        repository.registerDevice(token, action = "register")
    }

    suspend fun unregisterAndClear(
        context: Context,
        repository: NotificationRepository = NotificationRepository()
    ) {
        NotificationHelper.cancelAllNotifications(context)
        NotificationBadgeStore.reset()
        val token = getOrCreateDeviceToken(context)
        try {
            repository.registerDevice(token, action = "unregister")
        } catch (_: Exception) {
        }
    }

    /**
     * Fetches unread count and displays local system tray notifications for brand-new alerts.
     * Returns false if the server rejected the token with HTTP 401 (expired/revoked).
     */
    suspend fun syncOnce(
        context: Context,
        repository: NotificationRepository = NotificationRepository()
    ): Boolean {
        val sessionManager = UserSessionManager.getInstance(context)
        if (!sessionManager.isLoggedIn()) {
            NotificationBadgeStore.reset()
            return true
        }
        val activeUserId = sessionManager.getUserId()
        if (activeUserId <= 0) return true

        val prevLastId = getLastSeenId(context, activeUserId)
        val sinceParam = if (prevLastId >= 0) prevLastId else 0

        val result = repository.getUnreadCount(sinceId = sinceParam)
        result.onSuccess { resp ->
            val maxId = maxOf(resp.latestId, resp.recentUnread.maxOfOrNull { it.id } ?: 0)
            if (prevLastId < 0) {
                // First initialization for this user on this device: seed cursor cleanly without flooding historical alerts
                setLastSeenId(context, activeUserId, maxId)
            } else if (maxId > prevLastId) {
                // Deliver system notifications strictly for newly arrived unread items
                resp.recentUnread
                    .filter { it.id > prevLastId }
                    .sortedBy { it.id }
                    .forEach { NotificationHelper.showNotification(context, it) }
                setLastSeenId(context, activeUserId, maxId)
            }
            return true
        }.onFailure { err ->
            if (err is HttpErrorException && err.code == 401) {
                NotificationHelper.cancelAllNotifications(context)
                NotificationBadgeStore.reset()
                return false
            }
        }
        return true
    }
}
