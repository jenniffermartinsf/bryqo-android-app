package com.jenniffermartinsf.bryqo.core.data.repository

import com.jenniffermartinsf.bryqo.core.data.database.dao.LessonReviewDao
import com.jenniffermartinsf.bryqo.core.data.database.model.toDomain
import com.jenniffermartinsf.bryqo.core.data.database.model.toEntity
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import com.jenniffermartinsf.bryqo.domain.review.ReviewState
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class RoomReviewRepository @Inject constructor(private val dao: LessonReviewDao) : ReviewRepository {
    override val reviews: Flow<List<ReviewState>> = dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override fun observeDueCount(at: Instant): Flow<Int> = dao.observeDueCount(at.toEpochMilli())

    override suspend fun dueReviews(at: Instant): List<ReviewState> = dao.getDue(at.toEpochMilli()).map {
        it.toDomain()
    }

    override suspend fun get(lessonId: String): ReviewState? = dao.get(lessonId)?.toDomain()

    override suspend fun upsert(review: ReviewState) = dao.upsert(review.toEntity())

    override suspend fun deleteAll() = dao.deleteAll()
}
