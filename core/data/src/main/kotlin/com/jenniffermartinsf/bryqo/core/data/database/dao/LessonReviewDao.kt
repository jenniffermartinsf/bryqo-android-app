package com.jenniffermartinsf.bryqo.core.data.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.jenniffermartinsf.bryqo.core.data.database.model.LessonReviewEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LessonReviewDao {
    @Query("SELECT * FROM lesson_review ORDER BY nextReviewAt ASC")
    fun observeAll(): Flow<List<LessonReviewEntity>>

    /** Só a contagem, sem carregar as linhas (usado no aviso da trilha). */
    @Query("SELECT COUNT(*) FROM lesson_review WHERE nextReviewAt <= :nowMillis")
    fun observeDueCount(nowMillis: Long): Flow<Int>

    @Query("SELECT * FROM lesson_review WHERE nextReviewAt <= :nowMillis ORDER BY nextReviewAt ASC")
    suspend fun getDue(nowMillis: Long): List<LessonReviewEntity>

    @Query("SELECT * FROM lesson_review WHERE lessonId = :lessonId")
    suspend fun get(lessonId: String): LessonReviewEntity?

    @Upsert
    suspend fun upsert(entity: LessonReviewEntity)

    @Query("DELETE FROM lesson_review")
    suspend fun deleteAll()
}
