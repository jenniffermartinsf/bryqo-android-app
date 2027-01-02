package com.jenniffermartinsf.bryqo.domain.repository

import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
import com.jenniffermartinsf.bryqo.domain.review.ReviewState
import java.time.Instant

/**
 * Backup na nuvem (Firestore, no mesmo documento `users/{uid}` do app iOS), sempre da conta
 * conectada. Nada é gravado antes de [saveReconciled]: um aparelho com progresso antigo nunca
 * sobrescreve a nuvem antes de juntar os dois lados.
 */
interface CloudBackup {
    suspend fun load(): CloudLoadResult

    /** Grava o resultado da sincronização e libera as gravações seguintes desta conta. */
    suspend fun saveReconciled(
        state: UserState,
        reviews: List<ReviewState>,
        mastery: Map<String, MasteryLevel>,
        solvedChallengeIds: Set<String>,
    )

    /** Espelha uma mudança local; não faz nada enquanto a conta não foi sincronizada. */
    suspend fun save(state: UserState)

    /** O mesmo que [save], para as revisões agendadas. */
    suspend fun saveReviews(reviews: List<ReviewState>)

    /** Apaga as revisões agendadas da nuvem: só as do aparelho voltariam na próxima sincronização. */
    suspend fun deleteReviews()

    /** O mesmo que [save], para a firmeza de cada conceito. */
    suspend fun saveMastery(mastery: Map<String, MasteryLevel>)

    /** O mesmo que [save], para os desafios resolvidos. */
    suspend fun saveSolvedChallenges(ids: Set<String>)

    /**
     * Guarda a foto de perfil na conta [uid], ou a apaga se [image] for `null`. Ao contrário das
     * outras gravações, espera o servidor: `true` só quando ele aceitou.
     */
    suspend fun savePhoto(image: ByteArray?, uid: String): Boolean

    suspend fun saveLessonProgress(lessonId: String, mistakes: Int)

    /** O registro de cada lição concluída, lido do servidor. `null` se não deu para ler. */
    suspend fun loadLessonRecords(): List<LessonRecord>?

    /**
     * Apaga tudo da conta conectada e espera o servidor confirmar. `false` se não deu: a conta não
     * pode ser excluída antes, porque depois dela ninguém mais alcança esses dados.
     */
    suspend fun deleteAll(): Boolean
}

data class LessonRecord(val lessonId: String, val completedAt: Instant?, val mistakes: Int)

/**
 * Só um [NotFound] confirmado pelo servidor autoriza criar o backup a partir do aparelho: um app
 * reinstalado e aberto sem internet ([Unavailable]) nunca sobrescreve a nuvem com progresso vazio.
 */
sealed interface CloudLoadResult {
    /** [photo] é a imagem de perfil em JPEG; `null` se a conta não tem uma. */
    data class Found(
        val state: UserState,
        val reviews: List<ReviewState> = emptyList(),
        val mastery: Map<String, MasteryLevel> = emptyMap(),
        val solvedChallengeIds: Set<String> = emptySet(),
        val photo: ByteArray? = null,
    ) : CloudLoadResult

    data object NotFound : CloudLoadResult

    data object Unavailable : CloudLoadResult
}
