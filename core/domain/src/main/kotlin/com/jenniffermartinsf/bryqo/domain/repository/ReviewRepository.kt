package com.jenniffermartinsf.bryqo.domain.repository

import com.jenniffermartinsf.bryqo.domain.review.ReviewState
import kotlinx.coroutines.flow.Flow
import java.time.Instant

/** Uma linha de revisão espaçada por lição. */
interface ReviewRepository {
    /** Todas as revisões, da mais próxima para a mais distante. */
    val reviews: Flow<List<ReviewState>>

    fun observeDueCount(at: Instant): Flow<Int>

    suspend fun dueReviews(at: Instant): List<ReviewState>

    suspend fun get(lessonId: String): ReviewState?

    suspend fun upsert(review: ReviewState)

    suspend fun deleteAll()
}
