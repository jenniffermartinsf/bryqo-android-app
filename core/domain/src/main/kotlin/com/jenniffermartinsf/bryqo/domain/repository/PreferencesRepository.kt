package com.jenniffermartinsf.bryqo.domain.repository

import com.jenniffermartinsf.bryqo.domain.age.AgeCheck
import com.jenniffermartinsf.bryqo.domain.auth.SignInMethod
import com.jenniffermartinsf.bryqo.domain.model.LearningObstacle
import kotlinx.coroutines.flow.Flow

/** Preferências do aparelho, que não vão para a nuvem. */
interface PreferencesRepository {
    /** Se a pessoa já disse ser maior de idade neste aparelho. */
    val ageCheck: Flow<AgeCheck>

    suspend fun setAgeCheck(check: AgeCheck)

    val dailyReminderEnabled: Flow<Boolean>

    suspend fun setDailyReminderEnabled(enabled: Boolean)

    /** O convite para ligar o lembrete, no fim de uma lição, aparece uma vez só. */
    val reminderOffered: Flow<Boolean>

    suspend fun setReminderOffered(offered: Boolean)

    /**
     * A conta dona do progresso salvo no aparelho, gravada na primeira sincronização. Com outra
     * conta entrando, o progresso de quem saiu não vai para a nuvem dela.
     */
    val syncedAccountId: Flow<String?>

    suspend fun setSyncedAccountId(uid: String?)

    /** A última versão da política de privacidade que a pessoa viu; nula se nenhuma foi mostrada. */
    val seenPolicyVersion: Flow<String?>

    suspend fun setSeenPolicyVersion(version: String)

    /** Resposta do onboarding, para o paywall falar do que importa para a pessoa. */
    val learningObstacle: Flow<LearningObstacle?>

    suspend fun setLearningObstacle(obstacle: LearningObstacle?)

    /** Como a pessoa entrou da última vez neste aparelho; nulo se nunca entrou. */
    val lastSignInMethod: Flow<SignInMethod?>

    suspend fun setLastSignInMethod(method: SignInMethod)

    /** A última trilha escolhida em Aprender; nula até a primeira troca. */
    val selectedTrackId: Flow<String?>

    suspend fun setSelectedTrackId(id: String)
}
