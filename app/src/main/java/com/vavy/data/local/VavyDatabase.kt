package com.vavy.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.vavy.data.local.dao.DailyLogDao
import com.vavy.data.local.dao.PeriodDao
import com.vavy.data.local.dao.ReminderDao
import com.vavy.data.local.entity.DailyLog
import com.vavy.data.local.entity.PeriodEntry
import com.vavy.data.local.entity.Reminder

@Database(
    entities = [PeriodEntry::class, DailyLog::class, Reminder::class],
    version = 4,
    exportSchema = false
)
abstract class VavyDatabase : RoomDatabase() {
    abstract fun periodDao(): PeriodDao
    abstract fun dailyLogDao(): DailyLogDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        @Volatile
        private var INSTANCE: VavyDatabase? = null

        fun getDatabase(context: Context): VavyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    VavyDatabase::class.java,
                    "vavy_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
