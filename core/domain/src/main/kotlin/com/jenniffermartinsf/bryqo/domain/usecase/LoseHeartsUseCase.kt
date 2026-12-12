package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.domain.gamification.GamificationRules
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import java.time.Clock
import javax.inject.Inject

class LoseHeartsUseCase @Inject constructor(
    private val progressRepository: ProgressRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(count: Int) {
        progressRepository.update { state ->
            state.copy(progress = GamificationRules.loseHearts(state.progress, count, clock.instant()))
        }
    }
}
