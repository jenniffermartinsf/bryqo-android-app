package com.jenniffermartinsf.bryqo.domain.repository

import com.jenniffermartinsf.bryqo.domain.challenge.Challenge
import kotlinx.coroutines.flow.Flow

/** Os desafios da Oficina, offline-first como o catálogo de lições e com versão própria. */
interface ChallengeRepository {
    val challenges: Flow<List<Challenge>>

    suspend fun refresh(): ContentRefreshResult
}
