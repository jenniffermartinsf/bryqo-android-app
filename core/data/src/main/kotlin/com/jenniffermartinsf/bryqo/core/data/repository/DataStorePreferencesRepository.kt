package com.jenniffermartinsf.bryqo.core.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Singleton
class DataStorePreferencesRepository @Inject constructor(private val dataStore: DataStore<Preferences>) :
    PreferencesRepository {
    override val dailyReminderEnabled: Flow<Boolean> = dataStore.data
        .map { it[DAILY_REMINDER] ?: false }
        .distinctUntilChanged()

    override suspend fun setDailyReminderEnabled(enabled: Boolean) {
        dataStore.edit { it[DAILY_REMINDER] = enabled }
    }

    override val syncedAccountId: Flow<String?> = dataStore.data
        .map { it[SYNCED_ACCOUNT] }
        .distinctUntilChanged()

    override suspend fun setSyncedAccountId(uid: String?) {
        dataStore.edit { if (uid == null) it.remove(SYNCED_ACCOUNT) else it[SYNCED_ACCOUNT] = uid }
    }

    private companion object {
        val DAILY_REMINDER = booleanPreferencesKey("daily_reminder_enabled")
        val SYNCED_ACCOUNT = stringPreferencesKey("synced_account_id")
    }
}
