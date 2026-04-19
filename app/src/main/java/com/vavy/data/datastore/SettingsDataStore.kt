package com.vavy.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "vavy_settings")

class SettingsDataStore(private val context: Context) {

    companion object {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val THEME_COLOR = stringPreferencesKey("theme_color")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val PCOS_MODE = booleanPreferencesKey("pcos_mode")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val LAST_PERIOD_ID = longPreferencesKey("last_period_id")
        val HISTORY_FIELDS = stringPreferencesKey("history_fields")
        val USER_NAME = stringPreferencesKey("user_name")
        val SPOTTING_AS_PERIOD = booleanPreferencesKey("spotting_as_period")
    }

    val darkMode: Flow<Boolean> = context.dataStore.data.map { it[DARK_MODE] ?: false }
    val themeColor: Flow<String> = context.dataStore.data.map { it[THEME_COLOR] ?: "pink" }
    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { it[NOTIFICATIONS_ENABLED] ?: true }
    val pcosMode: Flow<Boolean> = context.dataStore.data.map { it[PCOS_MODE] ?: false }
    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { it[ONBOARDING_COMPLETED] ?: false }
    val lastPeriodId: Flow<Long?> = context.dataStore.data.map { it[LAST_PERIOD_ID] }
    val historyFields: Flow<Set<String>> = context.dataStore.data.map {
        (it[HISTORY_FIELDS] ?: "flow,bloodColor,consistency,mood,pain,cravings,energy,sleep,symptoms").split(",").toSet()
    }
    val userName: Flow<String> = context.dataStore.data.map { it[USER_NAME] ?: "" }
    val spottingAsPeriod: Flow<Boolean> = context.dataStore.data.map { it[SPOTTING_AS_PERIOD] ?: true }

    suspend fun setDarkMode(value: Boolean) { context.dataStore.edit { it[DARK_MODE] = value } }
    suspend fun setThemeColor(value: String) { context.dataStore.edit { it[THEME_COLOR] = value } }
    suspend fun setNotificationsEnabled(value: Boolean) { context.dataStore.edit { it[NOTIFICATIONS_ENABLED] = value } }
    suspend fun setPcosMode(value: Boolean) { context.dataStore.edit { it[PCOS_MODE] = value } }
    suspend fun setOnboardingCompleted(value: Boolean) { context.dataStore.edit { it[ONBOARDING_COMPLETED] = value } }
    suspend fun setLastPeriodId(value: Long?) { context.dataStore.edit { if (value != null) it[LAST_PERIOD_ID] = value else it.remove(LAST_PERIOD_ID) } }
    suspend fun setHistoryFields(fields: Set<String>) { context.dataStore.edit { it[HISTORY_FIELDS] = fields.joinToString(",") } }
    suspend fun setUserName(name: String) { context.dataStore.edit { it[USER_NAME] = name } }
    suspend fun setSpottingAsPeriod(value: Boolean) { context.dataStore.edit { it[SPOTTING_AS_PERIOD] = value } }

    suspend fun clearAll() { context.dataStore.edit { it.clear() } }
}
