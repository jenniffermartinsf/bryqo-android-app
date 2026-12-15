package com.jenniffermartinsf.bryqo.domain.sync

import com.jenniffermartinsf.bryqo.domain.review.ReviewState

/**
 * Junta as revisões do aparelho com as da nuvem: de cada lição vale a revisão feita por último.
 * O agendamento do SM-2 é um conjunto só, então os campos nunca se misturam entre os dois lados.
 */
object ReviewMerge {
    fun merge(local: List<ReviewState>, remote: List<ReviewState>): List<ReviewState> =
        (local + remote).groupBy(ReviewState::lessonId).values.map { same -> same.maxBy(ReviewState::lastReviewedAt) }
}
