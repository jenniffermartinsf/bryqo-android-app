package com.jenniffermartinsf.bryqo.core.data.cloud

import com.jenniffermartinsf.bryqo.domain.model.OnboardingProfile
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
import com.jenniffermartinsf.bryqo.domain.review.ReviewState
import com.jenniffermartinsf.bryqo.domain.review.SM2Scheduler
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * O documento `users/{uid}`, campo a campo como o app iOS grava (BryqoFirestoreService) e como o
 * `firestore.rules` aceita. Datas saem como [Instant]; quem fala com o Firestore troca por `Timestamp`.
 *
 * `activityDates`, `xpByDate`, `reviews`, `mastery` e `solvedChallengeIds` são só do Android: o iOS os
 * ignora e, como grava com merge, os preserva. Campo novo entra antes no `firestore.rules`: um a mais recusa tudo.
 */
internal object UserDocument {
    /** Limites do `firestore.rules`: passar deles faria a gravação inteira falhar. */
    private const val MAX_IDS = 500
    private const val MAX_NAME = 60

    /** Dez anos de estudo, abaixo do limite das regras. */
    private const val MAX_DAYS = 3650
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
            "activityDates" to p.activityDates.sortedDescending().take(MAX_DAYS).map(LocalDate::toString),
            "xpByDate" to p.xpByDate.entries.sortedByDescending { it.key }.take(MAX_DAYS)
                .associate { (day, xp) -> day.toString() to xp.coerceAtLeast(0) },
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
            activityDates = strings("activityDates").mapNotNull(::day).toSet(),
            xpByDate = (data["xpByDate"] as? Map<*, *>).orEmpty().entries.mapNotNull { (key, xp) ->
                day(key)?.let { date -> (xp as? Number)?.let { date to it.toInt().coerceAtLeast(0) } }
            }.toMap(),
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

    /** As revisões ficam num mapa por lição, dentro do mesmo documento: uma leitura traz tudo. */
    fun encodeReviews(reviews: List<ReviewState>): Map<String, Any> = mapOf(
        "reviews" to reviews.take(MAX_IDS).associate {
            it.lessonId to mapOf(
                "repetitions" to it.repetitions,
                "easeFactor" to it.easeFactor,
                "intervalDays" to it.intervalDays,
                "lastReviewedAt" to it.lastReviewedAt,
                "nextReviewAt" to it.nextReviewAt,
            )
        },
    )

    /** Uma revisão sem as datas não diz quando voltar: fica de fora. */
    fun decodeReviews(data: Map<String, Any?>): List<ReviewState> =
        (data["reviews"] as? Map<*, *>).orEmpty().mapNotNull { (id, value) ->
            val review = value as? Map<*, *> ?: return@mapNotNull null
            ReviewState(
                lessonId = id as? String ?: return@mapNotNull null,
                repetitions = (review["repetitions"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0,
                easeFactor = (review["easeFactor"] as? Number)?.toDouble()?.takeIf { it >= SM2Scheduler.MIN_EASE }
                    ?: SM2Scheduler.DEFAULT_EASE,
                intervalDays = (review["intervalDays"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0,
                lastReviewedAt = review["lastReviewedAt"] as? Instant ?: return@mapNotNull null,
                nextReviewAt = review["nextReviewAt"] as? Instant ?: return@mapNotNull null,
            )
        }

    /** A firmeza de cada conceito: lição → número do nível. */
    fun encodeMastery(mastery: Map<String, MasteryLevel>): Map<String, Any> =
        mapOf("mastery" to mastery.entries.take(MAX_IDS).associate { (id, level) -> id to level.number })

    fun decodeMastery(data: Map<String, Any?>): Map<String, MasteryLevel> =
        (data["mastery"] as? Map<*, *>).orEmpty().mapNotNull { (id, value) ->
            val level = MasteryLevel.fromNumber((value as? Number)?.toInt()) ?: return@mapNotNull null
            (id as? String)?.let { it to level }
        }.toMap()

    fun encodeSolvedChallenges(ids: Set<String>): Map<String, Any> =
        mapOf("solvedChallengeIds" to ids.sorted().take(MAX_IDS))

    fun decodeSolvedChallenges(data: Map<String, Any?>): Set<String> =
        (data["solvedChallengeIds"] as? List<*>)?.filterIsInstance<String>().orEmpty().toSet()

    /** A foto vai sozinha: um tamanho recusado pelas regras não leva o progresso junto. */
    const val PHOTO = "photo"

    fun decodePhoto(data: Map<String, Any?>): ByteArray? = (data[PHOTO] as? ByteArray)?.takeIf { it.isNotEmpty() }

    private fun day(value: Any?): LocalDate? = (value as? String)?.let {
        runCatching { LocalDate.parse(it) }.getOrNull()
    }
}
