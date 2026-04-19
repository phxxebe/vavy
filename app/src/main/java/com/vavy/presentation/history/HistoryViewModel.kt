package com.vavy.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vavy.data.datastore.SettingsDataStore
import com.vavy.data.local.entity.DailyLog
import com.vavy.data.local.entity.PeriodEntry
import com.vavy.domain.repository.DailyLogRepository
import com.vavy.domain.repository.PeriodRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class HistoryUiState(
    val periods: List<PeriodEntry> = emptyList(),
    val logs: List<DailyLog> = emptyList(),
    val selectedFields: Set<String> = setOf("flow", "mood", "energy"),
    val spottingAsPeriod: Boolean = false
)

class HistoryViewModel(
    private val periodRepository: PeriodRepository,
    private val dailyLogRepository: DailyLogRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                periodRepository.getAllPeriods(),
                dailyLogRepository.getAllLogs(),
                settingsDataStore.historyFields,
                settingsDataStore.spottingAsPeriod
            ) { periods, logs, fields, spotting ->
                HistoryUiState(
                    periods = periods,
                    logs = logs.sortedByDescending { it.date },
                    selectedFields = fields,
                    spottingAsPeriod = spotting
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun deletePeriod(period: PeriodEntry) {
        viewModelScope.launch {
            periodRepository.deletePeriod(period)
        }
    }

    fun deleteLog(log: DailyLog) {
        viewModelScope.launch {
            dailyLogRepository.deleteLog(log)
        }
    }

    fun updateFields(fields: Set<String>) {
        viewModelScope.launch {
            settingsDataStore.setHistoryFields(fields)
        }
    }

    class Factory(
        private val periodRepository: PeriodRepository,
        private val dailyLogRepository: DailyLogRepository,
        private val settingsDataStore: SettingsDataStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HistoryViewModel(periodRepository, dailyLogRepository, settingsDataStore) as T
        }
    }
}