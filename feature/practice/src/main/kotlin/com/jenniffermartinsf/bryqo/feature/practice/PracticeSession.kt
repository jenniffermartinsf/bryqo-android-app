package com.jenniffermartinsf.bryqo.feature.practice

import com.jenniffermartinsf.bryqo.domain.practice.PracticeQuestion

/** O andamento de um treino ou de uma revisão, sem Android. Erro não tira coração: só mostra o porquê. */
data class PracticeSession(
    val questions: List<PracticeQuestion>,
    val index: Int = 0,
    val selectedOptionId: String? = null,
    val hasAnswered: Boolean = false,
    val correctCount: Int = 0,
) {
    val question: PracticeQuestion get() = questions[index]

    val isLast: Boolean get() = index == questions.lastIndex

    val isCorrect: Boolean get() = selectedOptionId in question.exercise.correctOptionIds

    val mistakeCount: Int get() = index + (if (hasAnswered) 1 else 0) - correctCount

    fun select(optionId: String): PracticeSession = if (hasAnswered) this else copy(selectedOptionId = optionId)

    fun verify(): PracticeSession = if (hasAnswered || selectedOptionId == null) {
        this
    } else {
        copy(hasAnswered = true, correctCount = correctCount + if (isCorrect) 1 else 0)
    }

    fun next(): PracticeSession = if (!hasAnswered || isLast) {
        this
    } else {
        copy(index = index + 1, selectedOptionId = null, hasAnswered = false)
    }
}
