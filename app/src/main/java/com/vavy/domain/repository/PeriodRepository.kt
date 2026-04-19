package com.vavy.domain.repository

import com.vavy.data.local.entity.PeriodEntry
import kotlinx.coroutines.flow.Flow

interface PeriodRepository {
    fun getAllPeriods(): Flow<List<PeriodEntry>>
    fun getLatestPeriod(): Flow<PeriodEntry?>
    fun getCurrentPeriod(): Flow<PeriodEntry?>
    fun getLastEndedPeriod(): Flow<PeriodEntry?>
    suspend fun getPeriodById(id: Long): PeriodEntry?
    suspend fun insertPeriod(period: PeriodEntry): Long
    suspend fun updatePeriod(period: PeriodEntry)
    suspend fun deletePeriod(period: PeriodEntry)
    suspend fun deleteAllPeriods()
}
