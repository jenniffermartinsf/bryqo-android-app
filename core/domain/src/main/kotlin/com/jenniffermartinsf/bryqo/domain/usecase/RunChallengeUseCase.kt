package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.domain.challenge.Challenge
import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeRunner
import com.jenniffermartinsf.bryqo.domain.challenge.PlacedBlock
import com.jenniffermartinsf.bryqo.domain.challenge.RunResult
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Executa o código montado fora da thread da tela. */
class RunChallengeUseCase(private val dispatcher: CoroutineDispatcher) {
    @Inject
    constructor() : this(Dispatchers.Default)

    suspend operator fun invoke(challenge: Challenge, placed: List<PlacedBlock>): RunResult =
        withContext(dispatcher) { ChallengeRunner.run(challenge, placed) }
}
