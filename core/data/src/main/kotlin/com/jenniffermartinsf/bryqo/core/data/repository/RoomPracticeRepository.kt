package com.jenniffermartinsf.bryqo.core.data.repository

import com.jenniffermartinsf.bryqo.core.data.database.dao.PracticeDao
import com.jenniffermartinsf.bryqo.core.data.database.model.LessonMasteryEntity
import com.jenniffermartinsf.bryqo.core.data.database.model.PracticeAnswerEntity
import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
import com.jenniffermartinsf.bryqo.domain.practice.PracticeAnswer
import com.jenniffermartinsf.bryqo.domain.repository.PracticeRepository
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class RoomPracticeRepository @Inject constructor(private val dao: PracticeDao) : PracticeRepository {
    override val answers: Flow<List<PracticeAnswer>> = dao.observeAnswers().map { rows ->
        rows.mapNotNull { row ->
            MasteryLevel.fromNumber(row.level)?.let {
                PracticeAnswer(row.questionId, row.lessonId, it, row.correct, row.answeredAt)
            }
        }
    }

    override val mastery: Flow<Map<String, MasteryLevel>> = dao.observeMastery().map { rows ->
        rows.mapNotNull { row -> MasteryLevel.fromNumber(row.level)?.let { row.lessonId to it } }.toMap()
    }

    override val trainingsByDay: Flow<Map<LocalDate, Int>> = dao.observeTrainingDays().map { rows ->
        rows.associate { it.day to it.completed }
    }

    override suspend fun addAnswer(answer: PracticeAnswer) = dao.insertAnswer(
        PracticeAnswerEntity(
            questionId = answer.questionId,
            lessonId = answer.lessonId,
            level = answer.level.number,
            correct = answer.correct,
            answeredAt = answer.answeredAt,
        ),
    )

    override suspend fun setMastery(levels: Map<String, MasteryLevel>) =
        dao.upsertMastery(levels.map { (lessonId, level) -> LessonMasteryEntity(lessonId, level.number) })

    override suspend fun addTraining(day: LocalDate): Int = dao.addTraining(day)

    override suspend fun deleteAll() = dao.deleteAll()
}
