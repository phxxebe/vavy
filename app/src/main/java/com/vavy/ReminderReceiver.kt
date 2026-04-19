package com.vavy

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.vavy.data.local.entity.Reminder
import com.vavy.domain.repository.ReminderRepository
import com.vavy.util.ReminderNotificationScheduler
import kotlinx.coroutines.runBlocking

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("reminder_title") ?: "Reminder"
        val description = intent.getStringExtra("reminder_description") ?: ""
        val reminderId = intent.getLongExtra("reminder_id", 0)

        // Show notification
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannel(context)

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            android.app.Notification.Builder(context, "vavy_reminders")
        } else {
            @Suppress("DEPRECATION")
            android.app.Notification.Builder(context)
        }
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(description)
            .setPriority(android.app.Notification.PRIORITY_HIGH)
            .setAutoCancel(true)

        notificationManager.notify(reminderId.toInt(), builder.build())

        // Reschedule for next day if reminder is still enabled
        if (reminderId > 0) {
            try {
                val app = context.applicationContext as? VavyApp
                val repository = app?.reminderRepository
                if (repository != null) {
                    runBlocking {
                        val reminder = repository.getReminderById(reminderId)
                        if (reminder != null && reminder.isEnabled) {
                            ReminderNotificationScheduler.scheduleReminder(context, reminder)
                        }
                    }
                }
            } catch (e: Exception) {
                // Ignore errors during reschedule
            }
        }
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "vavy_reminders",
                "Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminders for period tracking"
                enableVibration(true)
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}