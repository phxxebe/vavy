package com.vavy.domain.repository

import com.vavy.data.local.entity.DailyLog
import kotlinx.coroutines.flow.Flow

interface DailyLogRepository {
    fun getAllLogs(): Flow<List<DailyLog>>
    fun getLogsInRange(startDate: Long, endDate: Long): Flow<List<DailyLog>>
    suspend fun getLogByDate(date: Long): DailyLog?
    fun getLogByDateFlow(date: Long): Flow<DailyLog?>
    suspend fun insertLog(log: DailyLog): Long
    suspend fun updateLog(log: DailyLog)
    suspend fun deleteLog(log: DailyLog)
    suspend fun deleteAllLogs()
}
