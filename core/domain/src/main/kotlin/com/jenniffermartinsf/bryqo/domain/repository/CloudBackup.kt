package com.jenniffermartinsf.bryqo.domain.repository

import com.jenniffermartinsf.bryqo.domain.model.UserState

/**
 * Backup na nuvem (Firestore, no mesmo documento `users/{uid}` do app iOS).
 * A implementação com Firebase entra na Fase 5 do planejamento; até lá o app usa uma que não faz nada.
 */
interface CloudBackup {
    suspend fun load(): CloudLoadResult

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
