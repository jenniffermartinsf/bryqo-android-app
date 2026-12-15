package com.jenniffermartinsf.bryqo.domain.repository

import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.review.ReviewState

/**
 * Backup na nuvem (Firestore, no mesmo documento `users/{uid}` do app iOS), sempre da conta
 * conectada. Nada é gravado antes de [saveReconciled]: um aparelho com progresso antigo nunca
 * sobrescreve a nuvem antes de juntar os dois lados.
 */
interface CloudBackup {
    suspend fun load(): CloudLoadResult

    /** Grava o resultado da sincronização e libera as gravações seguintes desta conta. */
    suspend fun saveReconciled(state: UserState, reviews: List<ReviewState>)

    /** Espelha uma mudança local; não faz nada enquanto a conta não foi sincronizada. */
    suspend fun save(state: UserState)

    /** O mesmo que [save], para as revisões agendadas. */
    suspend fun saveReviews(reviews: List<ReviewState>)

    suspend fun saveLessonProgress(lessonId: String, mistakes: Int)

    /**
     * Apaga tudo da conta conectada e espera o servidor confirmar. `false` se não deu: a conta não
     * pode ser excluída antes, porque depois dela ninguém mais alcança esses dados.
     */
    suspend fun deleteAll(): Boolean
}

/**
 * Só um [NotFound] confirmado pelo servidor autoriza criar o backup a partir do aparelho: um app
 * reinstalado e aberto sem internet ([Unavailable]) nunca sobrescreve a nuvem com progresso vazio.
 */
sealed interface CloudLoadResult {
    data class Found(val state: UserState, val reviews: List<ReviewState> = emptyList()) : CloudLoadResult

    data object NotFound : CloudLoadResult

    data object Unavailable : CloudLoadResult
}
