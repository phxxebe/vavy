package com.vavy.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "period_entries")
data class PeriodEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startDate: Long,
    val endDate: Long? = null,
    val duration: Int = 0,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
