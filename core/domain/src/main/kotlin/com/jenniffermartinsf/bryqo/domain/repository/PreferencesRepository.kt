package com.jenniffermartinsf.bryqo.domain.repository

import kotlinx.coroutines.flow.Flow

/** Preferências do aparelho, que não vão para a nuvem. */
interface PreferencesRepository {
    val dailyReminderEnabled: Flow<Boolean>

    suspend fun setDailyReminderEnabled(enabled: Boolean)
}
