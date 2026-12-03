package com.example.mihrab.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import com.example.mihrab.MainActivity
import com.example.mihrab.R
import com.example.mihrab.ui.screens.athkar.AthkarMode

private const val ReminderAction = "com.example.mihrab.OPEN_ATHKAR_REMINDER"
private const val ReminderMode = "athkar_reminder_mode"
private const val ReminderChannel = "smart_athkar_reminders"
private const val ReminderCooldownMs = 60_000L

internal fun reminderMode(intent: Intent): AthkarMode? =
    if (intent.action == ReminderAction) {
        AthkarMode.entries.firstOrNull { it.name == intent.getStringExtra(ReminderMode) }
    } else {
        null
    }

internal object AthkarReminders {
    private var lastPostedAt: Long? = null

    fun canPost(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return false
        val manager = context.getSystemService(NotificationManager::class.java) ?: return false
        if (!manager.areNotificationsEnabled()) return false
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            manager.getNotificationChannel(ReminderChannel)?.importance != NotificationManager.IMPORTANCE_NONE
    }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    fun post(context: Context, mode: AthkarMode) {
        val now = SystemClock.elapsedRealtime()
        val previous = lastPostedAt
        if ((previous != null && now - previous < ReminderCooldownMs) || !canPost(context)) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(
                    ReminderChannel,
                    context.getString(R.string.settings_reminders),
                    NotificationManager.IMPORTANCE_DEFAULT
                )
            )
            Notification.Builder(context, ReminderChannel)
        } else {
            Notification.Builder(context).setDefaults(Notification.DEFAULT_SOUND)
        }

        val morning = mode == AthkarMode.Morning
        val notificationId = if (morning) 31021 else 31022
        val intent = Intent(context, MainActivity::class.java)
            .setAction(ReminderAction)
            .putExtra(ReminderMode, mode.name)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val target = PendingIntent.getActivity(
            context, notificationId, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val reminder = builder
            .setSmallIcon(R.drawable.ic_athkar_reminder)
            .setContentTitle(context.getString(if (morning) R.string.notification_morning_title else R.string.notification_evening_title))
            .setContentText(context.getString(if (morning) R.string.notification_morning_body else R.string.notification_evening_body))
            .setContentIntent(target)
            .setCategory(Notification.CATEGORY_REMINDER)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .build()
        try {
            manager.notify(notificationId, reminder)
            lastPostedAt = now
        } catch (_: SecurityException) {
            // Android can revoke notification permission between the check and posting.
        }
    }
}
