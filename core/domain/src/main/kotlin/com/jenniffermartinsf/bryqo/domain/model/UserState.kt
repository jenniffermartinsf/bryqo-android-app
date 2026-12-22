package com.jenniffermartinsf.bryqo.domain.model

import java.time.Instant
import java.time.LocalDate

/** Tudo o que é da pessoa: o perfil do onboarding (ou nada, antes dele) e o progresso. */
data class UserState(val profile: OnboardingProfile? = null, val progress: UserProgress = UserProgress()) {
    val hasCompletedOnboarding: Boolean get() = profile != null

    val opensAllUnits: Boolean get() = Experience.fromKey(profile?.experience)?.opensAllUnits == true
}

data class OnboardingProfile(
    val displayName: String,
    val experience: String,
    val goal: String,
    val dailyGoalMinutes: Int,
    val accountCreatedAt: Instant,
)

data class UserProgress(
    val completedLessonIds: Set<String> = emptySet(),
    val xp: Int = 0,
    val streakDays: Int = 0,
    val earnedMaterials: List<String> = emptyList(),
    val hearts: Int = MAX_HEARTS,
    /** Último dia com estudo, no fuso da pessoa. */
    val lastActivityDate: LocalDate? = null,
    val earnedAchievementIds: Set<String> = emptySet(),
    val perfectLessonCount: Int = 0,
    /** Proteções de sequência: cada uma cobre um dia perdido, automaticamente. */
    val streakFreezeCount: Int = 1,
    val dailyMinutesStudied: Int = 0,
    val dailyXpEarned: Int = 0,
    /** Base da regeneração de corações: avança a cada coração recuperado. */
    val heartsUpdatedAt: Instant = Instant.EPOCH,
    /** Dias em que a pessoa concluiu ao menos uma lição: o histórico por trás da sequência. */
    val activityDates: Set<LocalDate> = emptySet(),
    /** XP ganho em cada dia (lições e revisões). */
    val xpByDate: Map<LocalDate, Int> = emptyMap(),
) {
    companion object {
        const val MAX_HEARTS = 5
    }
}
