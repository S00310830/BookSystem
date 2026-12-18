package com.example.booksystem.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Simple SharedPreferences-backed state holder for user settings and WorkManager sync info.
 */
data class UserPreferences(
    val darkModeEnabled: Boolean = false,
    val autoThemeByLightSensor: Boolean = false,
    val locationServicesEnabled: Boolean = true,
    val lastSyncSummary: String = "Not synced yet"
)

class UserPreferencesRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _preferences = MutableStateFlow(loadPreferences())
    val preferences: StateFlow<UserPreferences> = _preferences.asStateFlow()

    private fun loadPreferences(): UserPreferences {
        return UserPreferences(
            darkModeEnabled = prefs.getBoolean(KEY_DARK_MODE, false),
            autoThemeByLightSensor = prefs.getBoolean(KEY_AUTO_LIGHT_THEME, false),
            locationServicesEnabled = prefs.getBoolean(KEY_LOCATION_ENABLED, true),
            lastSyncSummary = prefs.getString(KEY_LAST_SYNC_SUMMARY, "Not synced yet")
                ?: "Not synced yet"
        )
    }

    fun setDarkModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
        _preferences.update { it.copy(darkModeEnabled = enabled) }
    }

    fun setAutoThemeByLightSensor(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_LIGHT_THEME, enabled).apply()
        _preferences.update { it.copy(autoThemeByLightSensor = enabled) }
    }

    fun setLocationServicesEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LOCATION_ENABLED, enabled).apply()
        _preferences.update { it.copy(locationServicesEnabled = enabled) }
    }

    fun recordSyncResult(summary: String) {
        prefs.edit()
            .putString(KEY_LAST_SYNC_SUMMARY, summary)
            .apply()
        _preferences.update {
            it.copy(lastSyncSummary = summary)
        }
    }

    companion object {
        private const val PREFS_NAME = "book_system_prefs"
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_AUTO_LIGHT_THEME = "auto_light_theme"
        private const val KEY_LOCATION_ENABLED = "location_enabled"
        private const val KEY_LAST_SYNC_SUMMARY = "last_sync_summary"
    }
}
