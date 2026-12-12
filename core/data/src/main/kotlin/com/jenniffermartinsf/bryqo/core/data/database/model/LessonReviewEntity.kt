package com.jenniffermartinsf.bryqo.core.data.database.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

/** Uma linha por lição em revisão espaçada. O índice deixa a busca das vencidas barata. */
@Entity(tableName = "lesson_review", indices = [Index("nextReviewAt")])
data class LessonReviewEntity(
    @PrimaryKey val lessonId: String,
    val repetitions: Int,
    val easeFactor: Double,
    val intervalDays: Int,
    val lastReviewedAt: Instant,
    val nextReviewAt: Instant,
)
