package com.vavy.data.repository

import com.vavy.data.local.dao.PeriodDao
import com.vavy.data.local.entity.PeriodEntry
import com.vavy.domain.repository.PeriodRepository
import kotlinx.coroutines.flow.Flow

class PeriodRepositoryImpl(private val periodDao: PeriodDao) : PeriodRepository {

    override fun getAllPeriods(): Flow<List<PeriodEntry>> = periodDao.getAllPeriods()

    override fun getLatestPeriod(): Flow<PeriodEntry?> = periodDao.getLatestPeriod()

    override fun getCurrentPeriod(): Flow<PeriodEntry?> = periodDao.getCurrentPeriod()

    override fun getLastEndedPeriod(): Flow<PeriodEntry?> = periodDao.getLastEndedPeriod()

    override suspend fun getPeriodById(id: Long): PeriodEntry? = periodDao.getPeriodById(id)

    override suspend fun insertPeriod(period: PeriodEntry): Long = periodDao.insertPeriod(period)

    override suspend fun updatePeriod(period: PeriodEntry) = periodDao.updatePeriod(period)

    override suspend fun deletePeriod(period: PeriodEntry) = periodDao.deletePeriod(period)

    override suspend fun deleteAllPeriods() = periodDao.deleteAllPeriods()
}
