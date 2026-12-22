package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.domain.model.LearningGoal
import com.jenniffermartinsf.bryqo.domain.practice.PracticeContext
import com.jenniffermartinsf.bryqo.domain.practice.PracticeQuestion
import com.jenniffermartinsf.bryqo.domain.practice.PracticeSelector
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.PracticeRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.QuestionRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Monta as perguntas do treino do dia ou da revisão de um conceito. Vazio: não há o que perguntar. */
class StartPracticeUseCase @Inject constructor(
    private val questionRepository: QuestionRepository,
    private val practiceRepository: PracticeRepository,
    private val contentRepository: ContentRepository,
    private val progressRepository: ProgressRepository,
    private val reviewRepository: ReviewRepository,
    private val clock: Clock,
) {
    suspend fun training(): List<PracticeQuestion> {
        val user = progressRepository.userState.first()
        val interviewUnits = contentRepository.units.first().filter { it.id in PracticeSelector.INTERVIEW_UNIT_IDS }
        return PracticeSelector.training(
            questionRepository.questions.first(),
            PracticeContext(
                completedLessonIds = user.progress.completedLessonIds,
                dueLessonIds = reviewRepository.dueReviews(clock.instant()).map { it.lessonId },
                mastery = practiceRepository.mastery.first(),
                answers = practiceRepository.answers.first(),
                goal = LearningGoal.fromKey(user.profile?.goal),
                interviewLessonIds = interviewUnits.flatMap { it.lessons }.map { it.id }.toSet(),
            ),
        ).map(::shuffleOptions)
    }

    suspend fun review(lessonId: String): List<PracticeQuestion> = PracticeSelector.review(
        questionRepository.questions.first(),
        lessonId,
        practiceRepository.answers.first(),
    ).map(::shuffleOptions)

    /** Numa repetição, a pessoa lembra a resposta, não o lugar dela. Verdadeiro ou falso não muda. */
    private fun shuffleOptions(question: PracticeQuestion): PracticeQuestion =
        if (question.kind == PracticeQuestion.Kind.TRUE_FALSE) {
            question
        } else {
            question.copy(exercise = question.exercise.copy(options = question.exercise.options.shuffled()))
        }
}
