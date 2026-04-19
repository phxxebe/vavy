package com.vavy

import android.app.Application
import com.vavy.data.datastore.SettingsDataStore
import com.vavy.data.local.VavyDatabase
import com.vavy.data.repository.DailyLogRepositoryImpl
import com.vavy.data.repository.PeriodRepositoryImpl
import com.vavy.data.repository.ReminderRepositoryImpl
import com.vavy.domain.repository.DailyLogRepository
import com.vavy.domain.repository.PeriodRepository
import com.vavy.domain.repository.ReminderRepository
import com.vavy.domain.usecase.CalculateCycleUseCase
import com.vavy.domain.usecase.GenerateInsightsUseCase
import com.vavy.util.ReminderNotificationScheduler
import com.vavy.domain.usecase.PredictPeriodUseCase
import com.vavy.presentation.home.VavyApp

class VavyApp : Application() {

    lateinit var database: VavyDatabase
        private set

    lateinit var periodRepository: PeriodRepository
        private set

    lateinit var dailyLogRepository: DailyLogRepository
        private set

    lateinit var reminderRepository: ReminderRepository
        private set

    lateinit var settingsDataStore: SettingsDataStore
        private set

    lateinit var calculateCycleUseCase: CalculateCycleUseCase
        private set

    lateinit var predictPeriodUseCase: PredictPeriodUseCase
        private set

    lateinit var generateInsightsUseCase: GenerateInsightsUseCase
        private set

    override fun onCreate() {
        super.onCreate()

        database = VavyDatabase.getDatabase(this)

        periodRepository = PeriodRepositoryImpl(database.periodDao())
        dailyLogRepository = DailyLogRepositoryImpl(database.dailyLogDao())
        reminderRepository = ReminderRepositoryImpl(database.reminderDao())
        settingsDataStore = SettingsDataStore(this)

        com.vavy.util.ReminderNotificationScheduler.createNotificationChannel(this)

        calculateCycleUseCase = CalculateCycleUseCase(periodRepository, dailyLogRepository)
        predictPeriodUseCase = PredictPeriodUseCase(periodRepository, dailyLogRepository)
        generateInsightsUseCase = GenerateInsightsUseCase(periodRepository, dailyLogRepository)

        VavyApp.periodRepository = periodRepository
        VavyApp.dailyLogRepository = dailyLogRepository
        VavyApp.reminderRepository = reminderRepository
        VavyApp.calculateCycleUseCase = calculateCycleUseCase
        VavyApp.predictPeriodUseCase = predictPeriodUseCase
        VavyApp.generateInsightsUseCase = generateInsightsUseCase
        VavyApp.settingsDataStore = settingsDataStore
    }
}