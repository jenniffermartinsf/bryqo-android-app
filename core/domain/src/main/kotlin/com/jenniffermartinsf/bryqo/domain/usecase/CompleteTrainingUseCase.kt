package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.domain.gamification.GamificationRules
import com.jenniffermartinsf.bryqo.domain.repository.PracticeRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

/** Concluir um treino conta para a sequência e rende XP nos primeiros treinos do dia. */
class CompleteTrainingUseCase @Inject constructor(
    private val progressRepository: ProgressRepository,
    private val practiceRepository: PracticeRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(correctCount: Int): TrainingCompletion {
        val today = LocalDate.now(clock)
        val number = practiceRepository.addTraining(today)
        val xp = GamificationRules.trainingXp(correctCount, trainingNumber = number)
        var milestone: Int? = null
        val state = progressRepository.update { state ->
            val outcome = GamificationRules.completePractice(state.progress, xp, today)
            milestone = outcome.streakMilestone
            state.copy(progress = outcome.progress)
        }
        return TrainingCompletion(xp, state.progress.streakDays, milestone, number)
    }
}

data class TrainingCompletion(
    val xpEarned: Int,
    val streakDays: Int,
    val streakMilestone: Int?,
    /** Qual treino do dia foi este, a partir de 1. */
    val trainingNumber: Int,
)
