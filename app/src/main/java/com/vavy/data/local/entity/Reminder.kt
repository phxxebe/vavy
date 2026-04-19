package com.vavy.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val timeHour: Int = 9,
    val timeMinute: Int = 0,
    val repeatType: String = "daily", // "daily", "weekly", "period", "custom"
    val weekDays: String? = null, // comma-separated: "1,3,5" for Mon,Wed,Fri (1=Mon, 7=Sun)
    val startDate: Long? = null,
    val endDate: Long? = null,
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)