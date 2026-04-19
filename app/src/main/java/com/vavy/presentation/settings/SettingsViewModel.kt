package com.vavy.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vavy.data.datastore.SettingsDataStore
import com.vavy.domain.repository.DailyLogRepository
import com.vavy.domain.repository.PeriodRepository
import com.vavy.presentation.home.VavyApp
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SettingsUiState(
    val darkMode: Boolean = false,
    val themeColor: String = "pink",
    val notificationsEnabled: Boolean = true,
    val pcosMode: Boolean = false,
    val spottingAsPeriod: Boolean = false,
    val userName: String = ""
)

class SettingsViewModel(
    private val settingsDataStore: SettingsDataStore,
    private val periodRepository: PeriodRepository,
    private val dailyLogRepository: DailyLogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsDataStore.darkMode.collect { value -> _uiState.update { it.copy(darkMode = value) } }
        }
        viewModelScope.launch {
            settingsDataStore.themeColor.collect { value -> _uiState.update { it.copy(themeColor = value) } }
        }
        viewModelScope.launch {
            settingsDataStore.notificationsEnabled.collect { value -> _uiState.update { it.copy(notificationsEnabled = value) } }
        }
        viewModelScope.launch {
            settingsDataStore.pcosMode.collect { value -> _uiState.update { it.copy(pcosMode = value) } }
        }
        viewModelScope.launch {
            settingsDataStore.spottingAsPeriod.collect { value -> _uiState.update { it.copy(spottingAsPeriod = value) } }
        }
        viewModelScope.launch {
            settingsDataStore.userName.collect { value -> _uiState.update { it.copy(userName = value) } }
        }
    }

    fun setUserName(name: String) {
        viewModelScope.launch { settingsDataStore.setUserName(name) }
    }

    fun setDarkMode(value: Boolean) {
        viewModelScope.launch { settingsDataStore.setDarkMode(value) }
    }

    fun setThemeColor(value: String) {
        viewModelScope.launch { settingsDataStore.setThemeColor(value) }
    }

    fun setNotificationsEnabled(value: Boolean) {
        viewModelScope.launch { settingsDataStore.setNotificationsEnabled(value) }
    }

    fun setPcosMode(value: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setPcosMode(value)
        }
    }

    fun setSpottingAsPeriod(value: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setSpottingAsPeriod(value)
        }
    }

    fun exportData(
        selectedFields: Set<String> = emptySet(),
        startDate: Long? = null,
        endDate: Long? = null
    ) {
        viewModelScope.launch {
            var periods = periodRepository.getAllPeriods().first()
            var logs = dailyLogRepository.getAllLogs().first()

            startDate?.let { start ->
                periods = periods.filter { it.startDate >= start }
                logs = logs.filter { it.date >= start }
            }
            endDate?.let { end ->
                periods = periods.filter { (it.startDate ?: Long.MAX_VALUE) <= end }
                logs = logs.filter { it.date <= end }
            }

            VavyApp.exportCallback?.invoke(periods, logs, selectedFields)
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            periodRepository.deleteAllPeriods()
            dailyLogRepository.deleteAllLogs()
            settingsDataStore.clearAll()
        }
    }

    class Factory(
        private val settingsDataStore: SettingsDataStore,
        private val periodRepository: PeriodRepository,
        private val dailyLogRepository: DailyLogRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(settingsDataStore, periodRepository, dailyLogRepository) as T
        }
    }
}
