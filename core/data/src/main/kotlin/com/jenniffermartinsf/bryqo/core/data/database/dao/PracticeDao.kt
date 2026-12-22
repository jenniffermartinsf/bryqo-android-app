package com.jenniffermartinsf.bryqo.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.jenniffermartinsf.bryqo.core.data.database.model.ChallengeProgressEntity
import com.jenniffermartinsf.bryqo.core.data.database.model.LessonMasteryEntity
import com.jenniffermartinsf.bryqo.core.data.database.model.PracticeAnswerEntity
import com.jenniffermartinsf.bryqo.core.data.database.model.TrainingDayEntity
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
abstract class PracticeDao {
    @Query("SELECT * FROM practice_answer ORDER BY answeredAt ASC")
    abstract fun observeAnswers(): Flow<List<PracticeAnswerEntity>>

    @Query("SELECT * FROM lesson_mastery")
    abstract fun observeMastery(): Flow<List<LessonMasteryEntity>>

    @Query("SELECT * FROM training_day")
    abstract fun observeTrainingDays(): Flow<List<TrainingDayEntity>>

    @Query("SELECT * FROM challenge_progress")
    abstract fun observeChallenges(): Flow<List<ChallengeProgressEntity>>

    @Upsert
    abstract suspend fun upsertChallenge(entity: ChallengeProgressEntity)

    @Insert
    abstract suspend fun insertAnswer(entity: PracticeAnswerEntity)

    @Upsert
    abstract suspend fun upsertMastery(entities: List<LessonMasteryEntity>)

    @Upsert
    abstract suspend fun upsertTrainingDay(entity: TrainingDayEntity)

    @Query("SELECT completed FROM training_day WHERE day = :day")
    abstract suspend fun trainingsOn(day: LocalDate): Int?

    @Transaction
    open suspend fun addTraining(day: LocalDate): Int {
        val completed = (trainingsOn(day) ?: 0) + 1
        upsertTrainingDay(TrainingDayEntity(day, completed))
        return completed
    }

    @Query("DELETE FROM practice_answer")
    abstract suspend fun deleteAnswers()

    @Query("DELETE FROM lesson_mastery")
    abstract suspend fun deleteMastery()

    @Query("DELETE FROM training_day")
    abstract suspend fun deleteTrainingDays()

    @Query("DELETE FROM challenge_progress")
    abstract suspend fun deleteChallenges()

    @Transaction
    open suspend fun deleteAll() {
        deleteAnswers()
        deleteMastery()
        deleteTrainingDays()
        deleteChallenges()
    }
}
