package com.vavy.data.local.dao

import androidx.room.*
import com.vavy.data.local.entity.PeriodEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface PeriodDao {
    @Query("SELECT * FROM period_entries ORDER BY startDate DESC")
    fun getAllPeriods(): Flow<List<PeriodEntry>>

    @Query("SELECT * FROM period_entries ORDER BY startDate DESC LIMIT 1")
    fun getLatestPeriod(): Flow<PeriodEntry?>

    @Query("SELECT * FROM period_entries WHERE id = :id")
    suspend fun getPeriodById(id: Long): PeriodEntry?

    @Query("SELECT * FROM period_entries WHERE endDate IS NULL ORDER BY startDate DESC LIMIT 1")
    fun getCurrentPeriod(): Flow<PeriodEntry?>

    @Query("SELECT * FROM period_entries WHERE endDate IS NOT NULL ORDER BY endDate DESC LIMIT 1")
    fun getLastEndedPeriod(): Flow<PeriodEntry?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPeriod(period: PeriodEntry): Long

    @Update
    suspend fun updatePeriod(period: PeriodEntry)

    @Delete
    suspend fun deletePeriod(period: PeriodEntry)

    @Query("DELETE FROM period_entries")
    suspend fun deleteAllPeriods()

    @Query("SELECT * FROM period_entries WHERE startDate >= :startDate AND startDate <= :endDate ORDER BY startDate ASC")
    fun getPeriodsInRange(startDate: Long, endDate: Long): Flow<List<PeriodEntry>>
}
