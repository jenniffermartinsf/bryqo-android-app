package com.jenniffermartinsf.bryqo.feature.backpack

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.model.LessonStep
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import com.jenniffermartinsf.bryqo.domain.review.ReviewState
import com.jenniffermartinsf.bryqo.domain.review.SM2Scheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class BackpackViewModel @Inject constructor(
    contentRepository: ContentRepository,
    progressRepository: ProgressRepository,
    reviewRepository: ReviewRepository,
    clock: Clock,
) : ViewModel() {
    val uiState: StateFlow<BackpackUiState?> = combine(
        contentRepository.units,
        progressRepository.userState,
        reviewRepository.reviews,
    ) { units, user, reviews ->
        backpackUiState(units, user.progress.completedLessonIds, reviews, clock)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

data class BackpackUiState(
    /** Revisões que já venceram e podem ser feitas agora. */
    val dueCount: Int,
    /** Todas as revisões agendadas, da mais próxima para a mais distante. */
    val scheduled: List<ScheduledReview>,
    /** Os resumos das lições concluídas, agrupados por unidade. */
    val notes: List<UnitNotes>,
)

data class ScheduledReview(
    val lessonId: String,
    val lessonTitle: String,
    val date: LocalDate,
    /** Dias até a revisão: 0 é hoje, negativo é atrasada. */
    val daysUntil: Int,
    /** Força da memória, de 0 a 100, tirada do fator de facilidade do SM-2. */
    val strength: Int,
)

data class UnitNotes(val unitId: String, val unitTitle: String, val notes: List<Note>)

data class Note(val lessonTitle: String, val title: String, val body: String)

internal fun backpackUiState(
    units: List<LearningUnit>,
    completed: Set<String>,
    reviews: List<ReviewState>,
    clock: Clock,
): BackpackUiState {
    val today = LocalDate.now(clock)
    val titles = units.flatMap { it.lessons }.associate { it.id to it.title }
    val now = clock.instant()
    val scheduled = reviews
        .filter { it.lessonId in titles }
        .sortedBy { it.nextReviewAt }
        .map { review ->
            val date = review.nextReviewAt.atZone(clock.zone).toLocalDate()
            ScheduledReview(
                lessonId = review.lessonId,
                lessonTitle = titles.getValue(review.lessonId),
                date = date,
                daysUntil = ChronoUnit.DAYS.between(today, date).toInt(),
                strength = memoryStrength(review.easeFactor),
            )
        }
    val notes = units.mapNotNull { unit ->
        val unitNotes = unit.lessons.filter { it.id in completed }.flatMap { lesson ->
            lesson.steps.filterIsInstance<LessonStep.Summary>().map { Note(lesson.title, it.title, it.body) }
        }
        if (unitNotes.isEmpty()) null else UnitNotes(unit.id, unit.title, unitNotes)
    }
    return BackpackUiState(
        dueCount = reviews.count { it.lessonId in titles && it.isDue(now) },
        scheduled = scheduled,
        notes = notes,
    )
}

/** Facilidade inicial (2,5) ou acima é memória cheia; o mínimo do SM-2 (1,3) é zero. */
internal fun memoryStrength(easeFactor: Double): Int {
    val range = SM2Scheduler.DEFAULT_EASE - SM2Scheduler.MIN_EASE
    return ((easeFactor - SM2Scheduler.MIN_EASE) / range * 100).roundToInt().coerceIn(0, 100)
}
