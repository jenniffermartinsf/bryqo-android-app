package com.jenniffermartinsf.bryqo.domain.repository

import com.jenniffermartinsf.bryqo.domain.model.UserState
import kotlinx.coroutines.flow.Flow

/** Perfil e progresso da pessoa. O banco local é a fonte da verdade. */
interface ProgressRepository {
    val userState: Flow<UserState>

    /** Lê, transforma e grava numa operação só, sem corrida entre duas atualizações. */
    suspend fun update(transform: (UserState) -> UserState): UserState
}
