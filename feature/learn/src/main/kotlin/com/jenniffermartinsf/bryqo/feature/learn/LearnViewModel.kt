package com.jenniffermartinsf.bryqo.feature.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.learning.LessonStatus
import com.jenniffermartinsf.bryqo.domain.learning.LessonUnlock
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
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
    clock: Clock,
) : ViewModel() {
    val uiState: StateFlow<LearnUiState> = combine(
        contentRepository.units,
        progressRepository.userState,
        reviewRepository.observeDueCount(clock.instant()),
    ) { units, user, dueCount ->
        LearnUiState.Ready(
            units = units.toUi(user.progress.completedLessonIds),
            xp = user.progress.xp,
            streakDays = user.progress.streakDays,
            hearts = user.progress.hearts,
            dueReviewCount = dueCount,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LearnUiState.Loading)
}

sealed interface LearnUiState {
    data object Loading : LearnUiState

    data class Ready(
        val units: List<UnitUi>,
        val xp: Int,
        val streakDays: Int,
        val hearts: Int = UserProgress.MAX_HEARTS,
        val dueReviewCount: Int,
    ) : LearnUiState
}

data class UnitUi(val id: String, val title: String, val subtitle: String, val lessons: List<LessonUi>)

data class LessonUi(val id: String, val title: String, val status: LessonStatus)

internal fun List<LearningUnit>.toUi(completed: Set<String>): List<UnitUi> = mapIndexed { index, unit ->
    val unlocked = index == 0 || this[index - 1].lessons.all { it.id in completed }
    UnitUi(
        id = unit.id,
        title = unit.title,
        subtitle = unit.subtitle,
        lessons = unit.lessons.map { LessonUi(it.id, it.title, LessonUnlock.status(it, unit, completed, unlocked)) },
    )
}
