package com.vavy.presentation.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vavy.data.local.entity.DailyLog
import com.vavy.data.local.entity.PeriodEntry
import com.vavy.domain.model.Prediction
import com.vavy.data.datastore.SettingsDataStore
import com.vavy.domain.repository.DailyLogRepository
import com.vavy.domain.repository.PeriodRepository
import com.vavy.domain.usecase.PredictPeriodUseCase
import com.vavy.util.DateUtils
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.launch

data class CalendarUiState(
    val currentMonth: Long = System.currentTimeMillis(),
    val calendarDays: List<Long?> = emptyList(),
    val periods: List<PeriodEntry> = emptyList(),
    val logs: List<DailyLog> = emptyList(),
    val predictionStart: Long? = null,
    val predictionEnd: Long? = null,
    val spottingAsPeriod: Boolean = false
)

class CalendarViewModel(
    private val periodRepository: PeriodRepository,
    private val dailyLogRepository: DailyLogRepository,
    private val predictPeriodUseCase: PredictPeriodUseCase? = null,
    private val settingsDataStore: SettingsDataStore? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val currentMonth = _uiState.value.currentMonth
            val monthStart = DateUtils.getStartOfMonth(currentMonth)

            val pcosFlow = settingsDataStore?.pcosMode ?: flowOf(false)
            val spottingFlow = settingsDataStore?.spottingAsPeriod ?: flowOf(false)

            combine(
                periodRepository.getAllPeriods(),
                dailyLogRepository.getAllLogs(),
                pcosFlow,
                spottingFlow
            ) { periods, logs, pcosMode, spotting ->
                runPrediction(pcosMode, periods, logs, currentMonth, monthStart, spotting)
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    private fun runPrediction(
        pcosMode: Boolean,
        periods: List<PeriodEntry>,
        logs: List<DailyLog>,
        currentMonth: Long,
        monthStart: Long,
        spotting: Boolean
    ): CalendarUiState {
        var pred: Prediction? = null
        if (predictPeriodUseCase != null) {
            try {
                pred = runBlocking {
                    predictPeriodUseCase.getPrediction(pcosMode).first()
                }
            } catch (e: Exception) {
                // ignore
            }
        }

        val daysInMonth = DateUtils.getDaysInMonth(currentMonth)
        val firstDayOfWeek = DateUtils.getFirstDayOfWeekInMonth(currentMonth)

        val days = mutableListOf<Long?>()
        repeat(firstDayOfWeek - 1) { days.add(null) }
        for (i in 1..daysInMonth) {
            val dayCalendar = java.util.Calendar.getInstance()
            dayCalendar.timeInMillis = monthStart
            dayCalendar.set(java.util.Calendar.DAY_OF_MONTH, i)
            val dayStart = DateUtils.getStartOfDay(dayCalendar.timeInMillis)
            days.add(dayStart)
        }

        return CalendarUiState(
            currentMonth = currentMonth,
            calendarDays = days,
            periods = periods,
            logs = logs,
            predictionStart = pred?.predictedStartDate,
            predictionEnd = pred?.predictedEndDate,
            spottingAsPeriod = spotting
        )
    }

    fun nextMonth() {
        val calendar = java.util.Calendar.getInstance()
        calendar.timeInMillis = _uiState.value.currentMonth
        calendar.add(java.util.Calendar.MONTH, 1)
        _uiState.update { it.copy(currentMonth = calendar.timeInMillis) }
        loadData()
    }

    fun previousMonth() {
        val calendar = java.util.Calendar.getInstance()
        calendar.timeInMillis = _uiState.value.currentMonth
        calendar.add(java.util.Calendar.MONTH, -1)
        _uiState.update { it.copy(currentMonth = calendar.timeInMillis) }
        loadData()
    }

    class Factory(
        private val periodRepository: PeriodRepository,
        private val dailyLogRepository: DailyLogRepository,
        private val predictPeriodUseCase: PredictPeriodUseCase? = null,
        private val settingsDataStore: SettingsDataStore? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CalendarViewModel(periodRepository, dailyLogRepository, predictPeriodUseCase, settingsDataStore) as T
        }
    }
}
