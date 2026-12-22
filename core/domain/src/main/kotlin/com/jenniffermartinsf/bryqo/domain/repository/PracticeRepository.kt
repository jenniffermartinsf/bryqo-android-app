package com.jenniffermartinsf.bryqo.domain.repository

import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
import com.jenniffermartinsf.bryqo.domain.practice.PracticeAnswer
import com.jenniffermartinsf.bryqo.domain.practice.PracticeQuestion
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** As perguntas rápidas, offline-first como o catálogo de lições e com versão própria. */
interface QuestionRepository {
    val questions: Flow<List<PracticeQuestion>>

    suspend fun refresh(): ContentRefreshResult
}

/** O que a pessoa treinou: respostas, firmeza por conceito e treinos concluídos em cada dia. */
interface PracticeRepository {
    val answers: Flow<List<PracticeAnswer>>

    /** Só os conceitos que já firmaram algum nível, por id de lição. */
    val mastery: Flow<Map<String, MasteryLevel>>

    val trainingsByDay: Flow<Map<LocalDate, Int>>

    suspend fun addAnswer(answer: PracticeAnswer)

    suspend fun setMastery(levels: Map<String, MasteryLevel>)

    /** Conta mais um treino em [day] e devolve quantos o dia já tem. */
    suspend fun addTraining(day: LocalDate): Int

    suspend fun deleteAll()
}
