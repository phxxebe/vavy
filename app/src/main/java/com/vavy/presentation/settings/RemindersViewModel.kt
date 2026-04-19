package com.vavy.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vavy.data.local.entity.Reminder
import com.vavy.domain.repository.ReminderRepository
import android.content.Context
import com.vavy.util.ReminderNotificationScheduler
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class RemindersUiState(
    val reminders: List<Reminder> = emptyList()
)

class RemindersViewModel(
    private val reminderRepository: ReminderRepository,
    private val context: Context? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(RemindersUiState())
    val uiState: StateFlow<RemindersUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            reminderRepository.getAllReminders().collect { reminders ->
                _uiState.value = RemindersUiState(reminders)
            }
        }
    }

    fun addReminder(title: String, description: String, hour: Int, minute: Int, repeatType: String, weekDays: String? = null, startDate: Long? = null, endDate: Long? = null) {
        viewModelScope.launch {
            val reminder = Reminder(
                title = title,
                description = description,
                timeHour = hour,
                timeMinute = minute,
                repeatType = repeatType,
                weekDays = if (repeatType == "weekly") weekDays else null,
                startDate = startDate,
                endDate = endDate,
                isEnabled = true
            )
            val id = reminderRepository.insertReminder(reminder)
            val savedReminder = reminder.copy(id = id)
            context?.let { ctx ->
                ReminderNotificationScheduler.scheduleReminder(ctx, savedReminder)
            }
        }
    }

    fun toggleReminder(reminder: Reminder) {
        viewModelScope.launch {
            val updated = reminder.copy(isEnabled = !reminder.isEnabled)
            reminderRepository.updateReminder(updated)
            context?.let { ctx ->
                if (updated.isEnabled) {
                    com.vavy.util.ReminderNotificationScheduler.scheduleReminder(ctx, updated)
                } else {
                    com.vavy.util.ReminderNotificationScheduler.cancelReminder(ctx, updated.id)
                }
            }
        }
    }

    fun updateReminder(reminder: Reminder) {
        viewModelScope.launch {
            reminderRepository.updateReminder(reminder)
        }
    }

    fun deleteReminder(reminder: Reminder) {
        viewModelScope.launch {
            reminderRepository.deleteReminder(reminder)
        }
    }

    class Factory(
        private val reminderRepository: ReminderRepository,
        private val context: Context? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RemindersViewModel(reminderRepository, context) as T
        }
    }
}