package com.jenniffermartinsf.bryqo.domain.review

import java.time.Instant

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
    fun isDue(at: Instant): Boolean = !nextReviewAt.isAfter(at)
}
