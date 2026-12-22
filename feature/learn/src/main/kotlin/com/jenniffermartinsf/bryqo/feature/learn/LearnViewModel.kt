package com.jenniffermartinsf.bryqo.feature.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeStatus
import com.jenniffermartinsf.bryqo.domain.challenge.Workshop
import com.jenniffermartinsf.bryqo.domain.learning.LessonStatus
import com.jenniffermartinsf.bryqo.domain.learning.LessonUnlock
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.practice.TrainingStatus
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import com.jenniffermartinsf.bryqo.domain.usecase.ObserveTrainingStatusUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.ObserveWorkshopUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class LearnViewModel @Inject constructor(
    contentRepository: ContentRepository,
    progressRepository: ProgressRepository,
    reviewRepository: ReviewRepository,
    observeTrainingStatus: ObserveTrainingStatusUseCase,
    observeWorkshop: ObserveWorkshopUseCase,
    clock: Clock,
) : ViewModel() {
    val uiState: StateFlow<LearnUiState> = combine(
        contentRepository.units,
        progressRepository.userState,
        reviewRepository.observeDueCount(clock.instant()),
        observeTrainingStatus(),
        observeWorkshop(),
    ) { units, user, dueCount, training, workshop ->
        LearnUiState.Ready(
            units = units.toUi(user.progress.completedLessonIds, user.opensAllUnits),
            dueReviewCount = dueCount,
            training = training,
            workshop = workshop.toUi(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LearnUiState.Loading)
}

sealed interface LearnUiState {
    data object Loading : LearnUiState

    data class Ready(
        val units: List<UnitUi>,
        val dueReviewCount: Int,
        val training: TrainingStatus,
        /** Sem desafios no conteúdo, a Oficina não aparece. */
        val workshop: WorkshopUi? = null,
    ) : LearnUiState
}

data class WorkshopUi(val solved: Int, val total: Int, val isLocked: Boolean)

private fun Workshop.toUi(): WorkshopUi? = if (items.isEmpty()) {
    null
} else {
    WorkshopUi(solvedCount, items.size, isLocked = items.all { it.status == ChallengeStatus.LOCKED })
}

enum class UnitStatus { COMPLETED, ACTIVE, LOCKED }

data class UnitUi(
    val id: String,
    /** Posição na trilha, a partir de 1. */
    val number: Int,
    val title: String,
    val subtitle: String,
    val status: UnitStatus,
    val lessons: List<LessonUi>,
) {
    val completedLessons: Int get() = lessons.count { it.status == LessonStatus.COMPLETED }

    val progress: Float get() = if (lessons.isEmpty()) 0f else completedLessons.toFloat() / lessons.size

    /** A lição para começar agora: a primeira liberada e ainda não feita. */
    val currentLessonId: String? get() = lessons.firstOrNull { it.status == LessonStatus.AVAILABLE }?.id
}

data class LessonUi(val id: String, val title: String, val xpReward: Int, val status: LessonStatus)

internal fun List<LearningUnit>.toUi(completed: Set<String>, allUnitsOpen: Boolean = false): List<UnitUi> = mapIndexed {
        index,
        unit,
    ->
    val unlocked = LessonUnlock.isUnitOpen(this, index, completed, allUnitsOpen)
    val status = when {
        unit.lessons.all { it.id in completed } -> UnitStatus.COMPLETED
        unlocked -> UnitStatus.ACTIVE
        else -> UnitStatus.LOCKED
    }
    UnitUi(
        id = unit.id,
        number = index + 1,
        title = unit.title,
        subtitle = unit.subtitle,
        status = status,
        lessons = unit.lessons.map {
            LessonUi(it.id, it.title, it.xpReward, LessonUnlock.status(it, unit, completed, unlocked))
        },
    )
}
