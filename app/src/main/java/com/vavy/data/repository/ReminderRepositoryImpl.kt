package com.vavy.data.repository

import com.vavy.data.local.dao.ReminderDao
import com.vavy.data.local.entity.Reminder
import com.vavy.domain.repository.ReminderRepository
import kotlinx.coroutines.flow.Flow

class ReminderRepositoryImpl(
    private val reminderDao: ReminderDao
) : ReminderRepository {

    override fun getAllReminders(): Flow<List<Reminder>> = reminderDao.getAllReminders()

    override fun getEnabledReminders(): Flow<List<Reminder>> = reminderDao.getEnabledReminders()

    override suspend fun getReminderById(id: Long): Reminder? = reminderDao.getReminderById(id)

    override suspend fun insertReminder(reminder: Reminder): Long = reminderDao.insertReminder(reminder)

    override suspend fun updateReminder(reminder: Reminder) = reminderDao.updateReminder(reminder)

    override suspend fun deleteReminder(reminder: Reminder) = reminderDao.deleteReminder(reminder)
}