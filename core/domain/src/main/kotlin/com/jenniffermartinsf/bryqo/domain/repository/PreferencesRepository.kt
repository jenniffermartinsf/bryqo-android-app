package com.jenniffermartinsf.bryqo.domain.repository

import com.jenniffermartinsf.bryqo.domain.model.LearningObstacle
import kotlinx.coroutines.flow.Flow

/** Preferências do aparelho, que não vão para a nuvem. */
interface PreferencesRepository {
    val dailyReminderEnabled: Flow<Boolean>

    suspend fun setDailyReminderEnabled(enabled: Boolean)

    /**
     * A conta dona do progresso salvo no aparelho, gravada na primeira sincronização. Com outra
     * conta entrando, o progresso de quem saiu não vai para a nuvem dela.
     */
    val syncedAccountId: Flow<String?>

    suspend fun setSyncedAccountId(uid: String?)

    /** Resposta do onboarding, para o paywall falar do que importa para a pessoa. */
    val learningObstacle: Flow<LearningObstacle?>

    suspend fun setLearningObstacle(obstacle: LearningObstacle?)

    /** A última trilha escolhida em Aprender; nula até a primeira troca. */
    val selectedTrackId: Flow<String?>

    suspend fun setSelectedTrackId(id: String)
}
