package com.jenniffermartinsf.bryqo.domain.review

import java.time.Instant
import kotlin.math.roundToInt

/** Estado de revisão espaçada (SM-2) de uma lição. */
data class ReviewState(
    val lessonId: String,
    /** Revisões seguidas com sucesso. */
    val repetitions: Int = 0,
    /** Fator de facilidade do SM-2 (nunca abaixo de [SM2Scheduler.MIN_EASE]). */
    val easeFactor: Double = SM2Scheduler.DEFAULT_EASE,
    /** Dias até a próxima revisão. */
    val intervalDays: Int = 0,
    val lastReviewedAt: Instant,
    val nextReviewAt: Instant,
) {
    /** Força da memória, de 0 a 100: a facilidade inicial ou acima é memória cheia; o mínimo do SM-2 é zero. */
    val memoryStrength: Int
        get() {
            val range = SM2Scheduler.DEFAULT_EASE - SM2Scheduler.MIN_EASE
            return ((easeFactor - SM2Scheduler.MIN_EASE) / range * 100).roundToInt().coerceIn(0, 100)
        }

    fun isDue(at: Instant): Boolean = !nextReviewAt.isAfter(at)
}
