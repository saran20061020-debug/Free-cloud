package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "freecloud_prefs")

data class UserPreferences(
    val gridView: Boolean = true,
    val sortOption: SortOption = SortOption.RECENT,
    val notificationsEnabled: Boolean = true,
    val wifiOnlyBackup: Boolean = true
)

class PreferencesRepository(private val context: Context) {
    private val keyGridView = booleanPreferencesKey("grid_view")
    private val keySortOption = stringPreferencesKey("sort_option")
    private val keyNotifications = booleanPreferencesKey("notifications_enabled")
    private val keyWifiOnly = booleanPreferencesKey("wifi_only_backup")

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val rawSort = prefs[keySortOption]
        val sort = SortOption.entries.firstOrNull { it.name == rawSort } ?: SortOption.RECENT
        UserPreferences(
            gridView = prefs[keyGridView] ?: true,
            sortOption = sort,
            notificationsEnabled = prefs[keyNotifications] ?: true,
            wifiOnlyBackup = prefs[keyWifiOnly] ?: true
        )
    }

    suspend fun setGridView(enabled: Boolean) {
        context.dataStore.edit { it[keyGridView] = enabled }
    }

    suspend fun setSortOption(option: SortOption) {
        context.dataStore.edit { it[keySortOption] = option.name }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[keyNotifications] = enabled }
    }

    suspend fun setWifiOnlyBackup(enabled: Boolean) {
        context.dataStore.edit { it[keyWifiOnly] = enabled }
    }
}
