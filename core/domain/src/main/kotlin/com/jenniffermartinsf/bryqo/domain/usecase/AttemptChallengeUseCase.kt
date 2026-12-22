package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeProgress
import com.jenniffermartinsf.bryqo.domain.gamification.GamificationRules
import com.jenniffermartinsf.bryqo.domain.repository.PracticeRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** O que cada execução de um desafio muda. Tentar é livre: só o que passou rende XP, e uma vez só. */
class AttemptChallengeUseCase @Inject constructor(
    private val progressRepository: ProgressRepository,
    private val practiceRepository: PracticeRepository,
    private val clock: Clock,
) {
    suspend fun failed(challengeId: String): ChallengeProgress {
        val current = progressOf(challengeId)
        return current.copy(failures = current.failures + 1).also { practiceRepository.saveChallenge(it) }
    }

    /** Mostrar a solução recomeça a contagem de tentativas para a próxima vez. */
    suspend fun reveal(challengeId: String) = practiceRepository.saveChallenge(
        progressOf(challengeId).copy(failures = 0, revealedAt = clock.instant()),
    )

    suspend fun solved(challengeId: String): ChallengeCompletion {
        val current = progressOf(challengeId)
        val today = LocalDate.now(clock)
        // Montar a solução que acabou de ver não resolve o desafio: ele volta amanhã.
        if (current.isResting(today, clock.zone)) return ChallengeCompletion(xpEarned = 0, comesBackTomorrow = true)
        val xp = if (current.isSolved) 0 else GamificationRules.CHALLENGE_XP
        practiceRepository.saveChallenge(
            current.copy(failures = 0, solvedAt = current.solvedAt ?: clock.instant()),
        )
        progressRepository.update { state ->
            state.copy(progress = GamificationRules.completePractice(state.progress, xp, today).progress)
        }
        return ChallengeCompletion(xp)
    }

    private suspend fun progressOf(challengeId: String): ChallengeProgress =
        practiceRepository.challenges.first()[challengeId] ?: ChallengeProgress(challengeId)
}

data class ChallengeCompletion(val xpEarned: Int, val comesBackTomorrow: Boolean = false)
