package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeStatus
import com.jenniffermartinsf.bryqo.domain.challenge.Workshop
import com.jenniffermartinsf.bryqo.domain.challenge.WorkshopItem
import com.jenniffermartinsf.bryqo.domain.repository.ChallengeRepository
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.PracticeRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Um desafio abre quando todas as lições de que ele depende estão concluídas. Quem já conhece a base
 * começa com todos abertos.
 */
class ObserveWorkshopUseCase @Inject constructor(
    private val challengeRepository: ChallengeRepository,
    private val contentRepository: ContentRepository,
    private val progressRepository: ProgressRepository,
    private val practiceRepository: PracticeRepository,
    private val clock: Clock,
) {
    operator fun invoke(): Flow<Workshop> = combine(
        challengeRepository.challenges,
        contentRepository.units,
        progressRepository.userState,
        practiceRepository.challenges,
    ) { challenges, units, user, progress ->
        val titles = units.flatMap { it.lessons }.associate { it.id to it.title }
        val today = LocalDate.now(clock)
        Workshop(
            challenges.map { challenge ->
                val missing = challenge.lessonIds.filter { it !in user.progress.completedLessonIds }
                val done = progress[challenge.id]
                val status = when {
                    done?.isSolved == true -> ChallengeStatus.SOLVED
                    user.opensAllUnits || missing.isEmpty() -> ChallengeStatus.OPEN
                    else -> ChallengeStatus.LOCKED
                }
                WorkshopItem(
                    challenge = challenge,
                    status = status,
                    missingLessonTitles = if (status == ChallengeStatus.LOCKED) {
                        missing.map { titles[it] ?: it }
                    } else {
                        emptyList()
                    },
                    isResting = done?.isResting(today, clock.zone) == true,
                )
            },
        )
    }.distinctUntilChanged()
}
