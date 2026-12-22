package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.domain.practice.TrainingStatus
import com.jenniffermartinsf.bryqo.domain.repository.PracticeRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.QuestionRepository
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

/** O estado do cartão do Treino do dia, o mesmo no Vale e na Trilha. */
class ObserveTrainingStatusUseCase @Inject constructor(
    private val questionRepository: QuestionRepository,
    private val progressRepository: ProgressRepository,
    private val practiceRepository: PracticeRepository,
    private val clock: Clock,
) {
    operator fun invoke(): Flow<TrainingStatus> = combine(
        questionRepository.questions,
        progressRepository.userState,
        practiceRepository.trainingsByDay,
    ) { questions, user, trainings ->
        TrainingStatus.of(questions, user.progress.completedLessonIds, trainings[LocalDate.now(clock)] ?: 0)
    }.distinctUntilChanged()
}
