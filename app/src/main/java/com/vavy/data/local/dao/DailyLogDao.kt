package com.vavy.data.local.dao

import androidx.room.*
import com.vavy.data.local.entity.DailyLog
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyLogDao {
    @Query("SELECT * FROM daily_logs ORDER BY date DESC")
    fun getAllLogs(): Flow<List<DailyLog>>

    @Query("SELECT * FROM daily_logs WHERE date = :date")
    suspend fun getLogByDate(date: Long): DailyLog?

    @Query("SELECT * FROM daily_logs WHERE date = :date")
    fun getLogByDateFlow(date: Long): Flow<DailyLog?>

    @Query("SELECT * FROM daily_logs WHERE date >= :startDate AND date <= :endDate ORDER BY date ASC")
    fun getLogsInRange(startDate: Long, endDate: Long): Flow<List<DailyLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: DailyLog): Long

    @Update
    suspend fun updateLog(log: DailyLog)

    @Delete
    suspend fun deleteLog(log: DailyLog)

    @Query("DELETE FROM daily_logs")
    suspend fun deleteAllLogs()
}
