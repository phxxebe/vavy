package com.vavy.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "daily_logs",
    indices = [Index(value = ["date"], unique = true)]
)
data class DailyLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long,
    val flow: String? = null,
    val bloodColor: String? = null,
    val consistency: String? = null,
    val mood: String? = null,
    val pain: String? = null,
    val cravings: String? = null,
    val energy: String? = null,
    val sleep: String? = null,
    val symptoms: String? = null
)
