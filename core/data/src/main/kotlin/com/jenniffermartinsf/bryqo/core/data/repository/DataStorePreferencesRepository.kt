package com.jenniffermartinsf.bryqo.core.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.jenniffermartinsf.bryqo.domain.age.AgeCheck
import com.jenniffermartinsf.bryqo.domain.auth.SignInMethod
import com.jenniffermartinsf.bryqo.domain.model.LearningObstacle
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Singleton
class DataStorePreferencesRepository @Inject constructor(private val dataStore: DataStore<Preferences>) :
    PreferencesRepository {
    override val ageCheck: Flow<AgeCheck> = dataStore.data
        .map { data -> AgeCheck.entries.find { it.name == data[AGE_CHECK] } ?: AgeCheck.PENDING }
        .distinctUntilChanged()

    override suspend fun setAgeCheck(check: AgeCheck) {
        dataStore.edit { it[AGE_CHECK] = check.name }
    }

    override val dailyReminderEnabled: Flow<Boolean> = dataStore.data
        .map { it[DAILY_REMINDER] ?: false }
        .distinctUntilChanged()

    override suspend fun setDailyReminderEnabled(enabled: Boolean) {
        dataStore.edit { it[DAILY_REMINDER] = enabled }
    }

    override val reminderOffered: Flow<Boolean> = dataStore.data
        .map { it[REMINDER_OFFERED] ?: false }
        .distinctUntilChanged()

    override suspend fun setReminderOffered(offered: Boolean) {
        dataStore.edit { it[REMINDER_OFFERED] = offered }
    }

    override val syncedAccountId: Flow<String?> = dataStore.data
        .map { it[SYNCED_ACCOUNT] }
        .distinctUntilChanged()

    override suspend fun setSyncedAccountId(uid: String?) {
        dataStore.edit { if (uid == null) it.remove(SYNCED_ACCOUNT) else it[SYNCED_ACCOUNT] = uid }
    }

    override val seenPolicyVersion: Flow<String?> = dataStore.data
        .map { it[SEEN_POLICY] }
        .distinctUntilChanged()

    override suspend fun setSeenPolicyVersion(version: String) {
        dataStore.edit { it[SEEN_POLICY] = version }
    }

    override val learningObstacle: Flow<LearningObstacle?> = dataStore.data
        .map { LearningObstacle.fromKey(it[LEARNING_OBSTACLE]) }
        .distinctUntilChanged()

    override suspend fun setLearningObstacle(obstacle: LearningObstacle?) {
        dataStore.edit { if (obstacle == null) it.remove(LEARNING_OBSTACLE) else it[LEARNING_OBSTACLE] = obstacle.key }
    }

    override val lastSignInMethod: Flow<SignInMethod?> = dataStore.data
        .map { data -> SignInMethod.entries.find { it.name == data[LAST_SIGN_IN_METHOD] } }
        .distinctUntilChanged()

    override suspend fun setLastSignInMethod(method: SignInMethod) {
        dataStore.edit { it[LAST_SIGN_IN_METHOD] = method.name }
    }

    override val selectedTrackId: Flow<String?> = dataStore.data
        .map { it[SELECTED_TRACK] }
        .distinctUntilChanged()

    override suspend fun setSelectedTrackId(id: String) {
        dataStore.edit { it[SELECTED_TRACK] = id }
    }

    private companion object {
        val AGE_CHECK = stringPreferencesKey("age_check")
        val DAILY_REMINDER = booleanPreferencesKey("daily_reminder_enabled")
        val REMINDER_OFFERED = booleanPreferencesKey("reminder_offered")
        val SYNCED_ACCOUNT = stringPreferencesKey("synced_account_id")
        val SEEN_POLICY = stringPreferencesKey("seen_policy_version")
        val LEARNING_OBSTACLE = stringPreferencesKey("learning_obstacle")
        val LAST_SIGN_IN_METHOD = stringPreferencesKey("last_sign_in_method")
        val SELECTED_TRACK = stringPreferencesKey("selected_track_id")
    }
}
