package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.domain.gamification.DisplayName
import com.jenniffermartinsf.bryqo.domain.model.OnboardingProfile
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import java.time.Clock
import javax.inject.Inject

class CompleteOnboardingUseCase @Inject constructor(
    private val progressRepository: ProgressRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(displayName: String, experience: String, goal: String, dailyGoalMinutes: Int) {
        val profile = OnboardingProfile(
            displayName = DisplayName.sanitize(displayName),
            experience = experience,
            goal = goal,
            dailyGoalMinutes = dailyGoalMinutes,
            accountCreatedAt = clock.instant(),
        )
        progressRepository.update { it.copy(profile = profile) }
    }
}
