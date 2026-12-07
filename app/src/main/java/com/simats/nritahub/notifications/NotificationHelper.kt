package com.simats.nritahub.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.simats.nritahub.MainActivity
import com.simats.nritahub.R
import com.simats.nritahub.data.remote.dto.NotificationDto

/**
 * Manages Android Notification Channels, runtime permission checks,
 * local system notification display, and deep-navigation PendingIntents.
 */
object NotificationHelper {

    const val CHANNEL_CLASSES = "nrityahub_classes"
    const val CHANNEL_PRACTICE = "nrityahub_practice"
    const val CHANNEL_FEES = "nrityahub_fees"
    const val CHANNEL_PROGRAMS = "nrityahub_programs"
    const val CHANNEL_SYSTEM = "nrityahub_system"

    const val EXTRA_FROM_NOTIFICATION = "extra_from_notification"
    const val EXTRA_NOTIF_ID = "extra_notif_id"
    const val EXTRA_NOTIF_TYPE = "extra_notif_type"
    const val EXTRA_NOTIF_CATEGORY = "extra_notif_category"
    const val EXTRA_REF_TYPE = "extra_ref_type"
    const val EXTRA_REF_ID = "extra_ref_id"
    const val EXTRA_BATCH_ID = "extra_batch_id"
    const val EXTRA_RECIPIENT_ROLE = "extra_recipient_role"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        val channels = listOf(
            NotificationChannel(
                CHANNEL_CLASSES,
                "Classes & Attendance",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Class schedules, batch assignments, and attendance alerts."
            },
            NotificationChannel(
                CHANNEL_PRACTICE,
                "Practice, Homework & AI Reviews",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Practice assignments, video uploads, AI posture analysis, and instructor feedback."
            },
            NotificationChannel(
                CHANNEL_FEES,
                "Fees & Payments",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Tuition invoices, payment confirmations, and overdue alerts."
            },
            NotificationChannel(
                CHANNEL_PROGRAMS,
                "Academy Programmes",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Recitals, workshops, and academy announcements."
            },
            NotificationChannel(
                CHANNEL_SYSTEM,
                "Academy Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "General academy updates and account notices."
            }
        )

        channels.forEach { manager.createNotificationChannel(it) }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun channelForCategory(category: String?): String {
        return when (category?.uppercase()?.trim()) {
            "CLASSES" -> CHANNEL_CLASSES
            "PRACTICE" -> CHANNEL_PRACTICE
            "FEES" -> CHANNEL_FEES
            "PROGRAMS" -> CHANNEL_PROGRAMS
            else -> CHANNEL_SYSTEM
        }
    }

    fun showNotification(context: Context, item: NotificationDto) {
        createNotificationChannels(context)
        if (!hasNotificationPermission(context)) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_FROM_NOTIFICATION, true)
            putExtra(EXTRA_NOTIF_ID, item.id)
            putExtra(EXTRA_NOTIF_TYPE, item.type)
            putExtra(EXTRA_NOTIF_CATEGORY, item.category)
            putExtra(EXTRA_REF_TYPE, item.referenceType ?: "")
            putExtra(EXTRA_REF_ID, item.referenceId ?: -1)
            putExtra(EXTRA_BATCH_ID, item.batchId ?: -1)
            putExtra(EXTRA_RECIPIENT_ROLE, item.recipientRole)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            item.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = channelForCategory(item.category)
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.logo1)
            .setContentTitle(item.title)
            .setContentText(item.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(item.body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(item.id, notification)
        } catch (_: SecurityException) {
            // Permission revoked mid-flight; safe no-op
        }
    }

    fun cancelAllNotifications(context: Context) {
        try {
            NotificationManagerCompat.from(context).cancelAll()
        } catch (_: Exception) {
        }
    }
}
