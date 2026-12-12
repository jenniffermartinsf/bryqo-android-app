package com.jenniffermartinsf.bryqo.core.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.jenniffermartinsf.bryqo.domain.model.AppearancePreference
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStorePreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : PreferencesRepository {
    override val appearance: Flow<AppearancePreference> = dataStore.data
        .map { prefs ->
            prefs[APPEARANCE]?.let { stored -> AppearancePreference.entries.firstOrNull { it.name == stored } }
                ?: AppearancePreference.SYSTEM
        }
        .distinctUntilChanged()

    override val dailyReminderEnabled: Flow<Boolean> = dataStore.data
        .map { it[DAILY_REMINDER] ?: false }
        .distinctUntilChanged()

    override suspend fun setAppearance(preference: AppearancePreference) {
        dataStore.edit { it[APPEARANCE] = preference.name }
    }

    override suspend fun setDailyReminderEnabled(enabled: Boolean) {
        dataStore.edit { it[DAILY_REMINDER] = enabled }
    }

    private companion object {
        val APPEARANCE = stringPreferencesKey("appearance")
        val DAILY_REMINDER = booleanPreferencesKey("daily_reminder_enabled")
    }
}
