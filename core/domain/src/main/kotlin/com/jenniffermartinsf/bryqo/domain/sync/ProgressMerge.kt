package com.jenniffermartinsf.bryqo.domain.sync

import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserProgress.Companion.MAX_HEARTS
import com.jenniffermartinsf.bryqo.domain.model.UserState
import java.time.LocalDate

/**
 * Junta o progresso local com o backup da nuvem sem perder nada: números usam o maior valor e
 * coleções usam a união. É a mesma regra do app iOS: os dois gravam o mesmo documento no Firestore.
 */
object ProgressMerge {
    fun merge(local: UserState, remote: UserState, today: LocalDate): UserState {
        val l = local.progress
        val r = remote.progress
        val lastActivity = listOfNotNull(l.lastActivityDate, r.lastActivityDate).maxOrNull()
        val progress = UserProgress(
            completedLessonIds = l.completedLessonIds + r.completedLessonIds,
            xp = maxOf(l.xp, r.xp),
            streakDays = maxOf(l.streakDays, r.streakDays),
            earnedMaterials = l.earnedMaterials + r.earnedMaterials.filter { it !in l.earnedMaterials },
            // O que vem da nuvem é entrada como outra qualquer: fica dentro do que o app mostra.
            hearts = r.hearts.coerceIn(0, MAX_HEARTS),
            heartsUpdatedAt = r.heartsUpdatedAt,
            lastActivityDate = lastActivity,
            activityDates = l.activityDates + r.activityDates,
            // O XP de um dia só cresce: o maior dos dois lados é o mais completo.
            xpByDate = (l.xpByDate.keys + r.xpByDate.keys).associateWith {
                maxOf(l.xpByDate[it] ?: 0, r.xpByDate[it] ?: 0)
            },
            earnedAchievementIds = l.earnedAchievementIds + r.earnedAchievementIds,
            perfectLessonCount = maxOf(l.perfectLessonCount, r.perfectLessonCount),
            streakFreezeCount = maxOf(l.streakFreezeCount, r.streakFreezeCount),
            dailyMinutesStudied = l.dailyMinutesStudied,
            dailyXpEarned = if (r.lastActivityDate ==
                today
            ) {
                maxOf(l.dailyXpEarned, r.dailyXpEarned)
            } else {
                l.dailyXpEarned
            },
        )
        return UserState(profile = local.profile ?: remote.profile, progress = progress)
    }
}
