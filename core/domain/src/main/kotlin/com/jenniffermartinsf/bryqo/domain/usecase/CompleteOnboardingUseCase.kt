package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.domain.gamification.DisplayName
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.model.Experience
import com.jenniffermartinsf.bryqo.domain.model.LearningGoal
import com.jenniffermartinsf.bryqo.domain.model.LearningObstacle
import com.jenniffermartinsf.bryqo.domain.model.OnboardingProfile
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import java.time.Clock
import javax.inject.Inject

class CompleteOnboardingUseCase @Inject constructor(
    private val progressRepository: ProgressRepository,
    private val preferencesRepository: PreferencesRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(
        displayName: String,
        experience: Experience,
        goal: LearningGoal,
        obstacle: LearningObstacle,
        dailyGoal: DailyGoal,
    ) {
        val profile = OnboardingProfile(
            displayName = DisplayName.sanitize(displayName),
            experience = experience.key,
            goal = goal.key,
            dailyGoalMinutes = dailyGoal.minutes,
            accountCreatedAt = clock.instant(),
        )
        // Antes do perfil: é ele que tira a pessoa do onboarding e abre o paywall.
        preferencesRepository.setLearningObstacle(obstacle)
        progressRepository.update { state ->
            // Quem refez o plano pelo Perfil continua com a data em que começou.
            val startedAt = state.profile?.accountCreatedAt ?: profile.accountCreatedAt
            state.copy(profile = profile.copy(accountCreatedAt = startedAt))
        }
    }
}
