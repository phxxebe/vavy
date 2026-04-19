package com.vavy

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.vavy.domain.repository.ReminderRepository
import com.vavy.util.ReminderNotificationScheduler

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Reschedule reminders after boot - would need repository access
            // For now, this is a placeholder
            // User must open app to reschedule
        }
    }
}