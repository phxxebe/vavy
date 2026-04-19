package com.vavy.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vavy.data.local.entity.DailyLog
import com.vavy.data.local.entity.PeriodEntry
import com.vavy.domain.model.CycleData
import com.vavy.domain.model.Prediction
import com.vavy.domain.repository.DailyLogRepository
import com.vavy.domain.repository.PeriodRepository
import com.vavy.domain.usecase.CalculateCycleUseCase
import com.vavy.domain.usecase.PredictPeriodUseCase
import com.vavy.util.DateUtils
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class HomeUiState(
    val cycleData: CycleData = CycleData(0, 0, null, null, false, null),
    val prediction: Prediction? = null,
    val recentPeriods: List<PeriodEntry> = emptyList(),
    val showLogSheet: Boolean = false,
    val selectedLogDate: Long = System.currentTimeMillis()
)

class HomeViewModel(
    private val periodRepository: PeriodRepository,
    private val dailyLogRepository: DailyLogRepository,
    private val calculateCycleUseCase: CalculateCycleUseCase,
    private val predictPeriodUseCase: PredictPeriodUseCase,
    private val settingsDataStore: com.vavy.data.datastore.SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                calculateCycleUseCase.getCycleData(),
                settingsDataStore.pcosMode,
                periodRepository.getAllPeriods(),
                dailyLogRepository.getAllLogs()
            ) { cycleData, pcosMode, periods, logs ->
                val prediction = predictPeriodUseCase.getPrediction(pcosMode).first()
                HomeUiState(
                    cycleData = cycleData,
                    prediction = prediction,
                    recentPeriods = periods.take(3)
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun startPeriod(date: Long = System.currentTimeMillis()) {
        viewModelScope.launch {
            val currentPeriod = periodRepository.getCurrentPeriod().first()
            if (currentPeriod == null) {
                val newPeriod = PeriodEntry(
                    startDate = DateUtils.getStartOfDay(date)
                )
                periodRepository.insertPeriod(newPeriod)
                loadData()
            }
        }
    }

    fun endPeriod() {
        viewModelScope.launch {
            val currentPeriod = periodRepository.getCurrentPeriod().first()
            if (currentPeriod != null) {
                val today = DateUtils.getStartOfDay(System.currentTimeMillis())
                val duration = ((today - currentPeriod.startDate) / DateUtils.DAY_IN_MILLIS).toInt() + 1
                periodRepository.updatePeriod(
                    currentPeriod.copy(
                        endDate = today,
                        duration = duration
                    )
                )
                loadData()
            }
        }
    }

    fun togglePeriod(date: Long = System.currentTimeMillis()) {
        viewModelScope.launch {
            val currentPeriod = periodRepository.getCurrentPeriod().first()
            val today = DateUtils.getStartOfDay(date)
            if (currentPeriod != null) {
                val duration = ((today - currentPeriod.startDate) / DateUtils.DAY_IN_MILLIS).toInt() + 1
                periodRepository.updatePeriod(currentPeriod.copy(endDate = today, duration = duration))
            } else {
                val period = PeriodEntry(startDate = today)
                periodRepository.insertPeriod(period)
            }
            loadData()
        }
    }

    fun showLogSheet(date: Long = System.currentTimeMillis()) {
        _uiState.update { it.copy(showLogSheet = true, selectedLogDate = date) }
    }

    fun hideLogSheet() {
        _uiState.update { it.copy(showLogSheet = false) }
    }

    fun saveLog(log: DailyLog) {
        viewModelScope.launch {
            val dateOnly = DateUtils.getStartOfDay(log.date)
            val existingLog = dailyLogRepository.getLogByDate(dateOnly)
            if (existingLog != null) {
                dailyLogRepository.updateLog(log.copy(id = existingLog.id, date = dateOnly))
            } else {
                dailyLogRepository.insertLog(log.copy(date = dateOnly))
            }
            hideLogSheet()
        }
    }

    fun deleteLog(date: Long) {
        viewModelScope.launch {
            val dateOnly = DateUtils.getStartOfDay(date)
            val existingLog = dailyLogRepository.getLogByDate(dateOnly)
            existingLog?.let { dailyLogRepository.deleteLog(it) }
            hideLogSheet()
        }
    }

    class Factory(
        private val periodRepository: PeriodRepository,
        private val dailyLogRepository: DailyLogRepository,
        private val calculateCycleUseCase: CalculateCycleUseCase,
        private val predictPeriodUseCase: PredictPeriodUseCase,
        private val settingsDataStore: com.vavy.data.datastore.SettingsDataStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(
                periodRepository, dailyLogRepository, calculateCycleUseCase, predictPeriodUseCase, settingsDataStore
            ) as T
        }
    }
}
