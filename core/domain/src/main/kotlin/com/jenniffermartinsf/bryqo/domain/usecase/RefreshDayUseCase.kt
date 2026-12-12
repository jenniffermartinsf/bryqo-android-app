package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.domain.gamification.GamificationRules
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

/**
 * Roda ao abrir o app e sempre que ele volta para o primeiro plano: zera a meta num dia novo,
 * aplica a perda (ou a proteção) da sequência e regenera corações.
 */
class RefreshDayUseCase @Inject constructor(
    private val progressRepository: ProgressRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke() {
        val today = LocalDate.now(clock)
        val now = clock.instant()
        progressRepository.update { state ->
            val progress = state.progress
                .let { GamificationRules.startNewDayIfNeeded(it, today) }
                .let { GamificationRules.applyStreakDecay(it, today) }
                .let { GamificationRules.applyHeartRegeneration(it, now) }
            if (progress == state.progress) state else state.copy(progress = progress)
        }
    }
}
