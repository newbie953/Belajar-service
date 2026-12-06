package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.servisLabDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "servislab_offline_prefs"
)

data class OfflineAndReminderPrefs(
    val technicianName: String = "Teknisi ServisLab",
    val offlineModeEnabled: Boolean = false,
    val downloadedModuleIds: Set<String> = emptySet(),
    val localCompletedModules: Set<String> = emptySet(),
    val localCompletedSims: Set<String> = emptySet(),
    val localEarnedBadges: Set<String> = emptySet(),
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 19,
    val reminderMinute: Int = 0,
    val darkThemeEnabled: Boolean = true,
)

class OfflinePreferencesRepository(context: Context) {
    private val dataStore = context.applicationContext.servisLabDataStore

    private object Keys {
        val TECHNICIAN_NAME = stringPreferencesKey("technician_name")
        val OFFLINE_MODE = booleanPreferencesKey("offline_mode_enabled")
        val DOWNLOADED_MODULES = stringSetPreferencesKey("downloaded_module_ids")
        val LOCAL_COMPLETED_MODULES = stringSetPreferencesKey("local_completed_modules")
        val LOCAL_COMPLETED_SIMS = stringSetPreferencesKey("local_completed_sims")
        val LOCAL_EARNED_BADGES = stringSetPreferencesKey("local_earned_badges")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val DARK_THEME = booleanPreferencesKey("dark_theme_enabled")
    }

    val preferences: Flow<OfflineAndReminderPrefs> = dataStore.data.map { prefs ->
        OfflineAndReminderPrefs(
            technicianName = prefs[Keys.TECHNICIAN_NAME]?.takeIf { it.isNotBlank() } ?: "Teknisi ServisLab",
            offlineModeEnabled = prefs[Keys.OFFLINE_MODE] ?: false,
            downloadedModuleIds = prefs[Keys.DOWNLOADED_MODULES] ?: emptySet(),
            localCompletedModules = prefs[Keys.LOCAL_COMPLETED_MODULES] ?: emptySet(),
            localCompletedSims = prefs[Keys.LOCAL_COMPLETED_SIMS] ?: emptySet(),
            localEarnedBadges = prefs[Keys.LOCAL_EARNED_BADGES] ?: emptySet(),
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 19,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0,
            darkThemeEnabled = prefs[Keys.DARK_THEME] ?: true,
        )
    }

    suspend fun setTechnicianName(name: String) {
        val clean = name.trim().ifBlank { "Teknisi ServisLab" }.take(60)
        dataStore.edit { it[Keys.TECHNICIAN_NAME] = clean }
    }

    suspend fun setOfflineMode(enabled: Boolean) {
        dataStore.edit { it[Keys.OFFLINE_MODE] = enabled }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun toggleModuleDownload(moduleId: String) {
        dataStore.edit { prefs ->
            val current = prefs[Keys.DOWNLOADED_MODULES]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(moduleId)) current.remove(moduleId) else current.add(moduleId)
            prefs[Keys.DOWNLOADED_MODULES] = current
        }
    }

    suspend fun downloadAllModules(allIds: List<String>) {
        dataStore.edit { prefs ->
            prefs[Keys.DOWNLOADED_MODULES] = allIds.toSet()
        }
    }

    suspend fun addLocalCompletedModule(moduleId: String) {
        dataStore.edit { prefs ->
            val current = prefs[Keys.LOCAL_COMPLETED_MODULES]?.toMutableSet() ?: mutableSetOf()
            current.add(moduleId)
            prefs[Keys.LOCAL_COMPLETED_MODULES] = current
        }
    }

    suspend fun addLocalCompletedSim(simId: String) {
        dataStore.edit { prefs ->
            val current = prefs[Keys.LOCAL_COMPLETED_SIMS]?.toMutableSet() ?: mutableSetOf()
            current.add(simId)
            prefs[Keys.LOCAL_COMPLETED_SIMS] = current
        }
    }

    suspend fun addLocalBadges(badgeIds: Collection<String>) {
        if (badgeIds.isEmpty()) return
        dataStore.edit { prefs ->
            val current = prefs[Keys.LOCAL_EARNED_BADGES]?.toMutableSet() ?: mutableSetOf()
            current.addAll(badgeIds)
            prefs[Keys.LOCAL_EARNED_BADGES] = current
        }
    }

    suspend fun updateReminder(enabled: Boolean, hour: Int, minute: Int) {
        dataStore.edit { prefs ->
            prefs[Keys.REMINDER_ENABLED] = enabled
            prefs[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }
}
