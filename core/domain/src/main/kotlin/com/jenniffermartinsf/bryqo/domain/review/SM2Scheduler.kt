package com.jenniffermartinsf.bryqo.domain.review

import java.time.Instant
import java.time.ZoneId
import kotlin.math.roundToInt

/**
 * Agendador SM-2 (SuperMemo 2). Puro e determinístico: a data e o fuso vêm de fora.
 */
object SM2Scheduler {
    const val MIN_EASE = 1.3
    const val DEFAULT_EASE = 2.5

    /** Erros da lição viram uma nota de 0 a 5. Abaixo de 3 é um lapso: a lição volta amanhã. */
    fun quality(mistakes: Int): Int = when (mistakes) {
        0 -> 5
        1 -> 4
        2 -> 3
        else -> 2
    }

    fun schedule(quality: Int, lessonId: String, existing: ReviewState?, now: Instant, zone: ZoneId): ReviewState {
        val q = quality.coerceIn(0, 5)
        var repetitions = existing?.repetitions ?: 0
        var ease = existing?.easeFactor ?: DEFAULT_EASE
        val previousInterval = existing?.intervalDays ?: 0

        val interval: Int
        if (q < 3) {
            repetitions = 0
            interval = 1
        } else {
            interval = when (repetitions) {
                0 -> 1
                1 -> 6
                else -> maxOf(1, (previousInterval * ease).roundToInt())
            }
            repetitions += 1
        }

        ease += 0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)
        ease = maxOf(MIN_EASE, ease)

        return ReviewState(
            lessonId = lessonId,
            repetitions = repetitions,
            easeFactor = ease,
            intervalDays = interval,
            lastReviewedAt = now,
            nextReviewAt = now.atZone(zone).plusDays(interval.toLong()).toInstant(),
        )
    }
}
