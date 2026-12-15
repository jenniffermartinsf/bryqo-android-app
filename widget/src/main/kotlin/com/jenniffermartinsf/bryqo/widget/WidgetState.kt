package com.jenniffermartinsf.bryqo.widget

import com.jenniffermartinsf.bryqo.domain.gamification.GamificationRules
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.model.UserState
import java.time.LocalDate

/** O que o widget mostra. [NotStarted] antes do onboarding: ainda não há trilha. */
sealed interface WidgetState {
    data object NotStarted : WidgetState

    data class Progress(
        val streakDays: Int,
        /** Sequência viva que ainda não foi mantida hoje. */
        val streakAtRisk: Boolean,
        val dailyXp: Int,
        val goalXp: Int,
        val dueReviews: Int,
    ) : WidgetState {
        val goalReached: Boolean get() = dailyXp >= goalXp
        val goalFraction: Float get() = (dailyXp.toFloat() / goalXp).coerceIn(0f, 1f)

        /** Com revisões vencidas o toque abre a revisão; sem elas, a trilha. */
        val deepLink: String get() = if (dueReviews > 0) "bryqo://review" else "bryqo://learn"
    }
}

/**
 * O progresso salvo só vira o dia quando o app abre. O widget aparece antes disso (de manhã, por
 * exemplo), então aplica aqui, sem salvar nada, as mesmas regras da virada: meta zerada e sequência
 * perdida ou protegida.
 */
fun widgetState(user: UserState, dueReviews: Int, today: LocalDate): WidgetState {
    if (!user.hasCompletedOnboarding) return WidgetState.NotStarted
    val progress = GamificationRules.applyStreakDecay(
        GamificationRules.startNewDayIfNeeded(user.progress, today),
        today,
    )
    return WidgetState.Progress(
        streakDays = progress.streakDays,
        streakAtRisk = GamificationRules.isStreakAtRisk(progress, today),
        dailyXp = progress.dailyXpEarned,
        goalXp = DailyGoal.fromMinutes(user.profile?.dailyGoalMinutes).xp,
        dueReviews = dueReviews,
    )
}
