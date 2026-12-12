package com.jenniffermartinsf.bryqo.domain.repository

import com.jenniffermartinsf.bryqo.domain.model.AppearancePreference
import kotlinx.coroutines.flow.Flow

/** Preferências do aparelho, que não vão para a nuvem. */
interface PreferencesRepository {
    val appearance: Flow<AppearancePreference>
    val dailyReminderEnabled: Flow<Boolean>

    suspend fun setAppearance(preference: AppearancePreference)

    suspend fun setDailyReminderEnabled(enabled: Boolean)
}
