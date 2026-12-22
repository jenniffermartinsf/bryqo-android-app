package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.domain.gamification.GamificationRules
import com.jenniffermartinsf.bryqo.domain.learning.LessonUnlock
import com.jenniffermartinsf.bryqo.domain.model.Lesson
import com.jenniffermartinsf.bryqo.domain.repository.CloudBackup
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import com.jenniffermartinsf.bryqo.domain.review.SM2Scheduler
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/**
 * Concluir uma lição mexe em quase tudo: XP, material, corações, sequência, meta diária,
 * conquistas, a revisão espaçada e o desbloqueio da próxima lição. Fica num lugar só.
 */
class CompleteLessonUseCase @Inject constructor(
    private val progressRepository: ProgressRepository,
    private val reviewRepository: ReviewRepository,
    private val contentRepository: ContentRepository,
    private val cloudBackup: CloudBackup,
    private val clock: Clock,
) {
    suspend operator fun invoke(lesson: Lesson, mistakeCount: Int): LessonCompletion {
        val now = clock.instant()
        val today = LocalDate.now(clock)
        val units = contentRepository.units.first()

        var milestone: Int? = null
        var before: Set<String> = emptySet()
        val updated = progressRepository.update { state ->
            before = state.progress.completedLessonIds
            val outcome = GamificationRules.completeLesson(state.progress, lesson, mistakeCount, today, now)
            milestone = outcome.streakMilestone
            state.copy(progress = outcome.progress)
        }
        val alreadyCompleted = lesson.id in before

        if (!alreadyCompleted) {
            val existing = reviewRepository.get(lesson.id)
            val quality = SM2Scheduler.quality(mistakeCount)
            reviewRepository.upsert(SM2Scheduler.schedule(quality, lesson.id, existing, now, clock.zone))
            cloudBackup.saveLessonProgress(lesson.id, mistakeCount)
            cloudBackup.save(updated)
        }

        return LessonCompletion(
            xpEarned = if (alreadyCompleted) 0 else lesson.xpReward,
            perfect = mistakeCount == 0,
            streakMilestone = milestone,
            unlockedLessonId = if (alreadyCompleted) {
                null
            } else {
                LessonUnlock.newlyUnlocked(
                    units,
                    before,
                    updated.progress.completedLessonIds,
                    updated.opensAllUnits,
                )
            },
        )
    }
}

data class LessonCompletion(
    val xpEarned: Int,
    val perfect: Boolean,
    val streakMilestone: Int?,
    /** A lição que esta conclusão liberou, para o mapa revelar. */
    val unlockedLessonId: String?,
)
