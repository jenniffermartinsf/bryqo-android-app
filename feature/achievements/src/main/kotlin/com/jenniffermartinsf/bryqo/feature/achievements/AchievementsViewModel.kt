package com.jenniffermartinsf.bryqo.feature.achievements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.model.Achievement
import com.jenniffermartinsf.bryqo.domain.model.Achievements
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class AchievementsViewModel @Inject constructor(progressRepository: ProgressRepository) : ViewModel() {
    val uiState: StateFlow<AchievementsUiState> = progressRepository.userState
        .map { user ->
            AchievementsUiState(
                Achievements.all.map {
                    AchievementUi(
                        it,
                        it.id in user.progress.earnedAchievementIds,
                    )
                },
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AchievementsUiState())
}

data class AchievementsUiState(val achievements: List<AchievementUi> = emptyList()) {
    val earnedCount: Int get() = achievements.count { it.earned }
}

data class AchievementUi(val achievement: Achievement, val earned: Boolean)
