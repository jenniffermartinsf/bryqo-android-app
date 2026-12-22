package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
import com.jenniffermartinsf.bryqo.domain.practice.MasteryRules
import com.jenniffermartinsf.bryqo.domain.practice.PracticeAnswer
import com.jenniffermartinsf.bryqo.domain.practice.PracticeQuestion
import com.jenniffermartinsf.bryqo.domain.repository.PracticeRepository
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/**
 * Guarda uma resposta na hora, para sair no meio não perder nada, e atualiza a firmeza do conceito.
 * Devolve o nível que esta resposta acabou de firmar, se houver.
 */
class AnswerPracticeQuestionUseCase @Inject constructor(
    private val practiceRepository: PracticeRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(question: PracticeQuestion, correct: Boolean): MasteryLevel? {
        practiceRepository.addAnswer(
            PracticeAnswer(question.id, question.lessonId, question.level, correct, clock.instant()),
        )
        val answers = practiceRepository.answers.first().filter { it.lessonId == question.lessonId }
        val reached = MasteryRules.levelReached(answers, clock.zone) ?: return null
        val current = practiceRepository.mastery.first()[question.lessonId]
        if (current != null && current.number >= reached.number) return null
        practiceRepository.setMastery(mapOf(question.lessonId to reached))
        return reached
    }
}
