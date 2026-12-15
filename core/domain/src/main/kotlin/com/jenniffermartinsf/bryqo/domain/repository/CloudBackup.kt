package com.jenniffermartinsf.bryqo.domain.repository

import com.jenniffermartinsf.bryqo.domain.model.UserState

/**
 * Backup na nuvem (Firestore, no mesmo documento `users/{uid}` do app iOS), sempre da conta
 * conectada. Nada é gravado antes de [saveReconciled]: um aparelho com progresso antigo nunca
 * sobrescreve a nuvem antes de juntar os dois lados.
 */
interface CloudBackup {
    suspend fun load(): CloudLoadResult

    /** Grava o resultado da sincronização e libera as gravações seguintes desta conta. */
    suspend fun saveReconciled(state: UserState)

    /** Espelha uma mudança local; não faz nada enquanto a conta não foi sincronizada. */
    suspend fun save(state: UserState)

    suspend fun saveLessonProgress(lessonId: String, mistakes: Int)
}

/**
 * Só um [NotFound] confirmado pelo servidor autoriza criar o backup a partir do aparelho: um app
 * reinstalado e aberto sem internet ([Unavailable]) nunca sobrescreve a nuvem com progresso vazio.
 */
sealed interface CloudLoadResult {
    data class Found(val state: UserState) : CloudLoadResult

    data object NotFound : CloudLoadResult

    data object Unavailable : CloudLoadResult
}
