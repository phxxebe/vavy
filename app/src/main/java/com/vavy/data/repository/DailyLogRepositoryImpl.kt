package com.vavy.data.repository

import com.vavy.data.local.dao.DailyLogDao
import com.vavy.data.local.entity.DailyLog
import com.vavy.domain.repository.DailyLogRepository
import kotlinx.coroutines.flow.Flow

class DailyLogRepositoryImpl(private val dailyLogDao: DailyLogDao) : DailyLogRepository {

    override fun getAllLogs(): Flow<List<DailyLog>> = dailyLogDao.getAllLogs()

    override fun getLogsInRange(startDate: Long, endDate: Long): Flow<List<DailyLog>> =
        dailyLogDao.getLogsInRange(startDate, endDate)

    override suspend fun getLogByDate(date: Long): DailyLog? = dailyLogDao.getLogByDate(date)

    override fun getLogByDateFlow(date: Long): Flow<DailyLog?> = dailyLogDao.getLogByDateFlow(date)

    override suspend fun insertLog(log: DailyLog): Long = dailyLogDao.insertLog(log)

    override suspend fun updateLog(log: DailyLog) = dailyLogDao.updateLog(log)

    override suspend fun deleteLog(log: DailyLog) = dailyLogDao.deleteLog(log)

    override suspend fun deleteAllLogs() = dailyLogDao.deleteAllLogs()
}
