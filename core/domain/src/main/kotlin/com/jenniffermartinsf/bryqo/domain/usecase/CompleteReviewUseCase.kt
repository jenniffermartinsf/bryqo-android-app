package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.domain.gamification.GamificationRules
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import com.jenniffermartinsf.bryqo.domain.review.SM2Scheduler
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

class CompleteReviewUseCase @Inject constructor(
    private val progressRepository: ProgressRepository,
    private val reviewRepository: ReviewRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(lessonId: String, mistakeCount: Int) {
        val now = clock.instant()
        val existing = reviewRepository.get(lessonId)
        reviewRepository.upsert(
            SM2Scheduler.schedule(SM2Scheduler.quality(mistakeCount), lessonId, existing, now, clock.zone),
        )
        progressRepository.update { state ->
            state.copy(progress = GamificationRules.completeReview(state.progress, mistakeCount, LocalDate.now(clock)))
        }
    }
}
