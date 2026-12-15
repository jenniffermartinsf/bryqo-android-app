package com.jenniffermartinsf.bryqo.core.data.cloud

import com.jenniffermartinsf.bryqo.domain.model.OnboardingProfile
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

/**
 * O documento `users/{uid}`, campo a campo como o app iOS grava (BryqoFirestoreService) e como o
 * `firestore.rules` aceita. Datas saem como [Instant]; quem fala com o Firestore troca por `Timestamp`.
 *
 * O histórico de dias de estudo e o XP por dia ficam só no aparelho: as regras recusam qualquer
 * campo fora da lista, e um campo a mais faria o documento inteiro ser recusado.
 */
internal object UserDocument {
    /** Limites do `firestore.rules`: passar deles faria a gravação inteira falhar. */
    private const val MAX_IDS = 500
    private const val MAX_NAME = 60
    private const val MAX_EXPERIENCE = 60
    private const val MAX_GOAL = 120

    fun encode(state: UserState, zone: ZoneId, now: Instant): Map<String, Any> {
        val p = state.progress
        val fields = mutableMapOf<String, Any>(
            "xp" to p.xp.coerceIn(0, 1_000_000),
            "streakDays" to p.streakDays.coerceIn(0, 100_000),
            "hearts" to p.hearts.coerceIn(0, UserProgress.MAX_HEARTS),
            "heartsUpdatedAt" to p.heartsUpdatedAt,
            "completedLessonIds" to p.completedLessonIds.sorted().take(MAX_IDS),
            "earnedMaterials" to p.earnedMaterials.take(MAX_IDS),
            "earnedAchievementIds" to p.earnedAchievementIds.sorted().take(MAX_IDS),
            "perfectLessonCount" to p.perfectLessonCount.coerceIn(0, 100_000),
            "streakFreezeCount" to p.streakFreezeCount.coerceIn(0, 100),
            "dailyMinutesStudied" to p.dailyMinutesStudied.coerceIn(0, 1440),
            "dailyXpEarned" to p.dailyXpEarned.coerceIn(0, 100_000),
            "updatedAt" to now,
        )
        // Meio-dia: o mesmo dia em qualquer fuso próximo, também quando o iOS ler a data.
        p.lastActivityDate?.let { fields["lastActivityDate"] = it.atTime(LocalTime.NOON).atZone(zone).toInstant() }
        state.profile?.let { profile ->
            fields["displayName"] = profile.displayName.take(MAX_NAME)
            fields["experience"] = profile.experience.take(MAX_EXPERIENCE)
            fields["goal"] = profile.goal.take(MAX_GOAL)
            fields["dailyGoalMinutes"] = profile.dailyGoalMinutes.coerceIn(0, 1440)
            fields["accountCreatedDate"] = profile.accountCreatedAt
        }
        return fields
    }

    /** O que vem da nuvem é entrada como outra qualquer: tipos errados viram o valor padrão. */
    fun decode(data: Map<String, Any?>, zone: ZoneId): UserState {
        fun int(key: String, default: Int) = (data[key] as? Number)?.toInt() ?: default
        fun instant(key: String) = data[key] as? Instant
        fun strings(key: String) = (data[key] as? List<*>)?.filterIsInstance<String>().orEmpty()
        fun text(key: String) = data[key] as? String

        val progress = UserProgress(
            completedLessonIds = strings("completedLessonIds").toSet(),
            xp = int("xp", 0).coerceAtLeast(0),
            streakDays = int("streakDays", 0).coerceAtLeast(0),
            earnedMaterials = strings("earnedMaterials"),
            hearts = int("hearts", UserProgress.MAX_HEARTS).coerceIn(0, UserProgress.MAX_HEARTS),
            heartsUpdatedAt = instant("heartsUpdatedAt") ?: Instant.EPOCH,
            lastActivityDate = instant("lastActivityDate")?.atZone(zone)?.toLocalDate(),
            earnedAchievementIds = strings("earnedAchievementIds").toSet(),
            perfectLessonCount = int("perfectLessonCount", 0).coerceAtLeast(0),
            streakFreezeCount = int("streakFreezeCount", 1).coerceAtLeast(0),
            dailyMinutesStudied = int("dailyMinutesStudied", 0).coerceAtLeast(0),
            dailyXpEarned = int("dailyXpEarned", 0).coerceAtLeast(0),
        )
        // Sem nome não houve onboarding: o aparelho decide se pede ou usa o perfil dele.
        val profile = text("displayName")?.takeIf { it.isNotBlank() }?.let { name ->
            OnboardingProfile(
                displayName = name,
                experience = text("experience").orEmpty(),
                goal = text("goal").orEmpty(),
                dailyGoalMinutes = int("dailyGoalMinutes", 10),
                accountCreatedAt = instant("accountCreatedDate") ?: Instant.EPOCH,
            )
        }
        return UserState(profile = profile, progress = progress)
    }
}
