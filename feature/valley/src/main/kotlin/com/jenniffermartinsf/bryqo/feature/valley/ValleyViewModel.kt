package com.jenniffermartinsf.bryqo.feature.valley

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.model.Level
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class ValleyViewModel @Inject constructor(
    contentRepository: ContentRepository,
    progressRepository: ProgressRepository,
) : ViewModel() {
    val uiState: StateFlow<ValleyUiState?> = combine(contentRepository.units, progressRepository.userState) {
            units,
            user,
        ->
        val goal = DailyGoal.fromMinutes(user.profile?.dailyGoalMinutes)
        ValleyUiState(
            displayName = user.profile?.displayName.orEmpty(),
            completedLessons = user.progress.completedLessonIds.size,
            totalLessons = units.sumOf { it.lessons.size },
            level = Level.forXp(user.progress.xp),
            dailyXp = user.progress.dailyXpEarned,
            dailyGoalXp = goal.xp,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

data class ValleyUiState(
    val displayName: String,
    val completedLessons: Int,
    val totalLessons: Int,
    val level: Level,
    val dailyXp: Int,
    val dailyGoalXp: Int,
) {
    val dailyGoalProgress: Float get() = if (dailyGoalXp > 0) (dailyXp.toFloat() / dailyGoalXp).coerceAtMost(1f) else 0f
}
