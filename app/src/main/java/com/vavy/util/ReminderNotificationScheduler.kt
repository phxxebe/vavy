package com.vavy.util

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager as AndroidNotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.vavy.R
import com.vavy.ReminderReceiver
import com.vavy.data.local.entity.Reminder

object ReminderNotificationScheduler {
    private const val CHANNEL_ID = "vavy_reminders"
    private const val CHANNEL_NAME = "Reminders"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, AndroidNotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Reminders for period tracking"
                enableVibration(true)
            }
            val notificationManager = context.getSystemService(AndroidNotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun scheduleReminder(context: Context, reminder: Reminder) {
        if (!reminder.isEnabled) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val calendar = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, reminder.timeHour)
            set(java.util.Calendar.MINUTE, reminder.timeMinute)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }

        if (reminder.repeatType == "weekly" && reminder.weekDays != null) {
            val dayNums = reminder.weekDays.split(",").mapNotNull { it.trim().toIntOrNull() }
            val firstDay = dayNums.firstOrNull() ?: 1
            val targetDay = when (firstDay) {
                1 -> java.util.Calendar.MONDAY
                2 -> java.util.Calendar.TUESDAY
                3 -> java.util.Calendar.WEDNESDAY
                4 -> java.util.Calendar.THURSDAY
                5 -> java.util.Calendar.FRIDAY
                6 -> java.util.Calendar.SATURDAY
                7 -> java.util.Calendar.SUNDAY
                else -> java.util.Calendar.MONDAY
            }
            while (calendar.get(java.util.Calendar.DAY_OF_WEEK) != targetDay) {
                calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
            }
            if (calendar.timeInMillis <= System.currentTimeMillis()) {
                calendar.add(java.util.Calendar.WEEK_OF_YEAR, 1)
                while (calendar.get(java.util.Calendar.DAY_OF_WEEK) != targetDay) {
                    calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
                }
            }
        } else if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
        }

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("reminder_title", reminder.title)
            putExtra("reminder_description", reminder.description)
            putExtra("reminder_id", reminder.id)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // First cancel any existing alarm
        alarmManager.cancel(pendingIntent)

        // Use exact alarm for more reliable delivery
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }

    fun cancelReminder(context: Context, reminderId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}