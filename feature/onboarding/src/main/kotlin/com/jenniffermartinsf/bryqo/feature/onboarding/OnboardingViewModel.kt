package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.gamification.DisplayName
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.usecase.CompleteOnboardingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val completeOnboarding: CompleteOnboardingUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun onNameChange(name: String) {
        // O campo não aceita mais do que as regras da nuvem guardam.
        _uiState.update { it.copy(name = name.take(DisplayName.MAX_LENGTH)) }
    }

    fun onDailyGoalChange(goal: DailyGoal) = _uiState.update { it.copy(dailyGoal = goal) }

    fun finish(onFinished: () -> Unit) {
        val state = _uiState.value
        if (state.isSaving) return
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            completeOnboarding(
                displayName = state.name,
                experience = "",
                goal = "",
                dailyGoalMinutes = state.dailyGoal.minutes,
            )
            onFinished()
        }
    }
}

data class OnboardingUiState(
    val name: String = "",
    val dailyGoal: DailyGoal = DailyGoal.REGULAR,
    val isSaving: Boolean = false,
)
