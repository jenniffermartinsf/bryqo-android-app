package com.jenniffermartinsf.bryqo.domain.gamification

import com.jenniffermartinsf.bryqo.domain.model.Lesson
import com.jenniffermartinsf.bryqo.domain.model.Level
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserProgress.Companion.MAX_HEARTS
import java.time.Duration
import java.time.Instant
import java.time.LocalDate

/**
 * Regras de XP, corações, sequência, meta diária e conquistas, portadas do `BryqoAppState` do iOS.
 *
 * Todas são funções puras: recebem o progresso e a data/hora de agora e devolvem o novo progresso.
 * Nada aqui lê o relógio, então os testes escolhem qualquer dia (virada de mês, 29 de fevereiro…).
 */
object GamificationRules {
    val HEART_REGEN_INTERVAL: Duration = Duration.ofMinutes(30)
    const val REVIEW_XP = 5
    const val TRAINING_XP_PER_CORRECT = 3

    /** Só na primeira vez que cada desafio é resolvido. */
    const val CHALLENGE_XP = 10

    /** Treinos por dia que rendem XP. Treinar mais é livre, só não vira caça a pontos. */
    const val REWARDED_TRAININGS_PER_DAY = 4
    val STREAK_MILESTONES = setOf(7, 30, 100)

    /** Zera a meta diária quando o último estudo foi antes de hoje. */
    fun startNewDayIfNeeded(progress: UserProgress, today: LocalDate): UserProgress {
        val last = progress.lastActivityDate ?: return progress
        if (last == today) return progress
        // Uma revisão rende XP sem contar como dia de estudo: o que já foi ganho hoje fica.
        val earnedToday = progress.xpByDate[today] ?: 0
        if (progress.dailyXpEarned == earnedToday && progress.dailyMinutesStudied == 0) return progress
        return progress.copy(dailyXpEarned = earnedToday, dailyMinutesStudied = 0)
    }

    /** Usa uma proteção (ou zera a sequência) quando a pessoa perdeu mais de um dia. */
    fun applyStreakDecay(progress: UserProgress, today: LocalDate): UserProgress {
        val last = progress.lastActivityDate ?: return progress
        if (progress.streakDays == 0) return progress
        val yesterday = today.minusDays(1)
        if (!last.isBefore(yesterday)) return progress
        return if (progress.streakFreezeCount > 0) {
            // A proteção cobre o dia perdido.
            progress.copy(streakFreezeCount = progress.streakFreezeCount - 1, lastActivityDate = yesterday)
        } else {
            progress.copy(streakDays = 0)
        }
    }

    /** +1 coração a cada [HEART_REGEN_INTERVAL]; a base avança só pelo tempo consumido. */
    fun applyHeartRegeneration(progress: UserProgress, now: Instant): UserProgress {
        if (progress.hearts >= MAX_HEARTS) return progress
        val elapsed = Duration.between(progress.heartsUpdatedAt, now)
        val regenerated = (elapsed.toMillis() / HEART_REGEN_INTERVAL.toMillis()).toInt()
        if (regenerated <= 0) return progress
        val gained = minOf(regenerated, MAX_HEARTS - progress.hearts)
        return progress.copy(
            hearts = progress.hearts + gained,
            heartsUpdatedAt = progress.heartsUpdatedAt.plus(HEART_REGEN_INTERVAL.multipliedBy(gained.toLong())),
        )
    }

    /** Quando o próximo coração termina de regenerar; `null` com os corações cheios. */
    fun nextHeartAt(progress: UserProgress): Instant? =
        if (progress.hearts >= MAX_HEARTS) null else progress.heartsUpdatedAt.plus(HEART_REGEN_INTERVAL)

    /** Tira [count] corações de uma vez (um passo com vários erros cobra todos juntos). */
    fun loseHearts(progress: UserProgress, count: Int, now: Instant): UserProgress {
        val lost = minOf(count, progress.hearts)
        if (lost <= 0) return progress
        return progress.copy(hearts = progress.hearts - lost, heartsUpdatedAt = now)
    }

    fun isStreakAtRisk(progress: UserProgress, today: LocalDate): Boolean =
        progress.streakDays > 0 && progress.lastActivityDate != null && progress.lastActivityDate != today

    /**
     * Conclusão de uma lição nova: XP, material, corações, sequência, meta diária e conquistas.
     * Repetir uma lição já concluída não muda nada.
     */
    fun completeLesson(
        progress: UserProgress,
        lesson: Lesson,
        mistakeCount: Int,
        today: LocalDate,
        now: Instant,
    ): LessonOutcome {
        if (lesson.id in progress.completedLessonIds) return LessonOutcome(progress, streakMilestone = null)

        val perfect = mistakeCount == 0
        var next = progress.copy(
            completedLessonIds = progress.completedLessonIds + lesson.id,
            xp = progress.xp + lesson.xpReward,
            earnedMaterials = progress.earnedMaterials + lesson.materialReward,
        )
        next = if (perfect) {
            // Lição perfeita devolve um coração; a regeneração dos outros continua de onde estava.
            next.copy(perfectLessonCount = next.perfectLessonCount + 1, hearts = minOf(next.hearts + 1, MAX_HEARTS))
        } else if (next.hearts > 0) {
            next.copy(hearts = next.hearts - 1, heartsUpdatedAt = now)
        } else {
            next
        }

        val streak = updateStreak(next, today)
        next = streak.progress.let { it.copy(activityDates = it.activityDates + today) }
        next = next.copy(dailyXpEarned = next.dailyXpEarned + lesson.xpReward).addXpOn(today, lesson.xpReward)
        next = evaluateAchievements(next)
        return LessonOutcome(next, streak.milestone)
    }

    /** Revisão espaçada: só uma revisão sem erros dá XP. A sequência não muda. */
    fun completeReview(progress: UserProgress, mistakeCount: Int, today: LocalDate): UserProgress {
        val started = startNewDayIfNeeded(progress, today)
        if (mistakeCount != 0) return started
        return started
            .copy(xp = started.xp + REVIEW_XP, dailyXpEarned = started.dailyXpEarned + REVIEW_XP)
            .addXpOn(today, REVIEW_XP)
    }

    /** XP de um treino: por acerto, só nos primeiros [REWARDED_TRAININGS_PER_DAY] do dia. */
    fun trainingXp(correctCount: Int, trainingNumber: Int): Int =
        if (trainingNumber <= REWARDED_TRAININGS_PER_DAY) correctCount * TRAINING_XP_PER_CORRECT else 0

    /** Treino do dia ou desafio resolvido: conta como dia de estudo, mesmo sem XP, e nunca tira corações. */
    fun completePractice(progress: UserProgress, xp: Int, today: LocalDate): LessonOutcome {
        val streak = updateStreak(progress, today)
        val next = streak.progress
            .copy(xp = progress.xp + xp, dailyXpEarned = streak.progress.dailyXpEarned + xp)
            .let { it.copy(activityDates = it.activityDates + today) }
            .let { if (xp > 0) it.addXpOn(today, xp) else it }
        return LessonOutcome(evaluateAchievements(next), streak.milestone)
    }

    private fun UserProgress.addXpOn(day: LocalDate, amount: Int): UserProgress =
        copy(xpByDate = xpByDate + (day to (xpByDate[day] ?: 0) + amount))

    fun evaluateAchievements(progress: UserProgress): UserProgress {
        val count = progress.completedLessonIds.size
        val earned = buildSet {
            addAll(progress.earnedAchievementIds)
            if (count >= 1) add("first_lesson")
            if (count >= 5) add("lessons_5")
            if (count >= 10) add("lessons_10")
            if (progress.streakDays >= 3) add("streak_3")
            if (progress.streakDays >= 7) add("streak_7")
            if (progress.xp >= 100) add("xp_100")
            if (progress.xp >= 500) add("xp_500")
            if (progress.perfectLessonCount >= 1) add("perfect")
            if (progress.earnedMaterials.size >= 5) add("materials_5")
            if (Level.forXp(progress.xp).number >= 3) add("level_3")
        }
        return if (earned == progress.earnedAchievementIds) progress else progress.copy(earnedAchievementIds = earned)
    }

    private fun updateStreak(progress: UserProgress, today: LocalDate): StreakUpdate {
        val last = progress.lastActivityDate
        if (last == null) {
            return StreakUpdate(progress.copy(streakDays = 1, lastActivityDate = today), milestone(1))
        }
        if (last == today) return StreakUpdate(progress, milestone = null)

        val newDay = progress.copy(dailyXpEarned = progress.xpByDate[today] ?: 0, lastActivityDate = today)
        return when {
            last == today.minusDays(1) -> {
                val days = progress.streakDays + 1
                StreakUpdate(newDay.copy(streakDays = days), milestone(days))
            }
            progress.streakFreezeCount > 0 ->
                StreakUpdate(newDay.copy(streakFreezeCount = progress.streakFreezeCount - 1), milestone = null)
            else -> StreakUpdate(newDay.copy(streakDays = 1), milestone = null)
        }
    }

    private fun milestone(days: Int): Int? = days.takeIf { it in STREAK_MILESTONES }

    private data class StreakUpdate(val progress: UserProgress, val milestone: Int?)
}

/** O progresso depois da lição ou do treino e o marco de sequência alcançado (7, 30 ou 100 dias), se houver. */
data class LessonOutcome(val progress: UserProgress, val streakMilestone: Int?)
