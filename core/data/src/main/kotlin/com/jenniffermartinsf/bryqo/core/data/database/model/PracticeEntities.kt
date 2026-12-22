package com.jenniffermartinsf.bryqo.core.data.database.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDate

/** Cada resposta dada no treino ou numa revisão. */
@Entity(tableName = "practice_answer", indices = [Index("lessonId")])
data class PracticeAnswerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val questionId: String,
    val lessonId: String,
    val level: Int,
    val correct: Boolean,
    val answeredAt: Instant,
)

/** O maior nível já firmado em cada conceito. */
@Entity(tableName = "lesson_mastery")
data class LessonMasteryEntity(@PrimaryKey val lessonId: String, val level: Int)

/** O que a pessoa já fez em cada desafio da Oficina. */
@Entity(tableName = "challenge_progress")
data class ChallengeProgressEntity(
    @PrimaryKey val challengeId: String,
    val failures: Int,
    val solvedAt: Instant?,
    val revealedAt: Instant?,
)

/** Quantos treinos a pessoa concluiu em cada dia. */
@Entity(tableName = "training_day")
data class TrainingDayEntity(@PrimaryKey val day: LocalDate, val completed: Int)
