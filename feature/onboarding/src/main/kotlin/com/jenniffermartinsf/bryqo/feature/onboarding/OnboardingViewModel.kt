package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.gamification.DisplayName
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.model.Experience
import com.jenniffermartinsf.bryqo.domain.model.LearningGoal
import com.jenniffermartinsf.bryqo.domain.usecase.CompleteOnboardingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch

/**
 * Conduz os 8 passos do onboarding. As escolhas ficam no [SavedStateHandle], então girar a tela
 * ou o sistema matar o app em segundo plano não faz a pessoa recomeçar.
 */
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val completeOnboarding: CompleteOnboardingUseCase,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val _uiState = MutableStateFlow(restore())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun onNameChange(name: String) {
        // O campo não aceita mais do que as regras da nuvem guardam.
        update { it.copy(name = name.take(DisplayName.MAX_LENGTH)) }
    }

    fun onExperienceSelect(experience: Experience) = update { it.copy(experience = experience) }

    fun onGoalSelect(goal: LearningGoal) = update { it.copy(goal = goal) }

    fun onQuizAnswer(answer: QuizAnswer) = update { it.copy(quizAnswer = answer) }

    fun onDailyGoalSelect(goal: DailyGoal) = update { it.copy(dailyGoal = goal) }

    /** Os dois primeiros passos só apresentam o app: pular leva ao primeiro que pede algo. */
    fun onSkipIntro() = update { it.copy(step = OnboardingStep.NAME) }

    fun onBack() = update { state ->
        val previous = OnboardingStep.entries.getOrNull(state.step.ordinal - 1) ?: return@update state
        state.copy(step = previous)
    }

    fun onContinue() {
        val state = _uiState.value
        if (!state.canContinue) return
        val next = OnboardingStep.entries.getOrNull(state.step.ordinal + 1)
        if (next != null) update { it.copy(step = next) } else finish(state)
    }

    private fun finish(state: OnboardingUiState) {
        val experience = state.experience ?: return
        val goal = state.goal ?: return
        update { it.copy(isSaving = true) }
        viewModelScope.launch {
            completeOnboarding(
                displayName = state.name,
                experience = experience,
                goal = goal,
                dailyGoal = state.dailyGoal,
            )
            update { it.copy(isSaving = false, isCompleted = true) }
        }
    }

    private fun update(transform: (OnboardingUiState) -> OnboardingUiState) {
        val state = _uiState.updateAndGet(transform)
        savedStateHandle[KEY_STEP] = state.step.name
        savedStateHandle[KEY_NAME] = state.name
        savedStateHandle[KEY_EXPERIENCE] = state.experience?.name
        savedStateHandle[KEY_GOAL] = state.goal?.name
        savedStateHandle[KEY_QUIZ] = state.quizAnswer?.name
        savedStateHandle[KEY_DAILY_GOAL] = state.dailyGoal.name
    }

    private fun restore() = OnboardingUiState(
        step = savedStateHandle.enumOrNull<OnboardingStep>(KEY_STEP) ?: OnboardingStep.WELCOME,
        name = savedStateHandle[KEY_NAME] ?: "",
        experience = savedStateHandle.enumOrNull<Experience>(KEY_EXPERIENCE),
        goal = savedStateHandle.enumOrNull<LearningGoal>(KEY_GOAL),
        quizAnswer = savedStateHandle.enumOrNull<QuizAnswer>(KEY_QUIZ),
        dailyGoal = savedStateHandle.enumOrNull<DailyGoal>(KEY_DAILY_GOAL) ?: DailyGoal.REGULAR,
    )

    private inline fun <reified T : Enum<T>> SavedStateHandle.enumOrNull(key: String): T? =
        get<String>(key)?.let { name -> enumValues<T>().firstOrNull { it.name == name } }

    private companion object {
        const val KEY_STEP = "step"
        const val KEY_NAME = "name"
        const val KEY_EXPERIENCE = "experience"
        const val KEY_GOAL = "goal"
        const val KEY_QUIZ = "quiz"
        const val KEY_DAILY_GOAL = "daily_goal"
    }
}

enum class OnboardingStep {
    WELCOME,
    FUNDAMENTALS,
    NAME,
    EXPERIENCE,
    GOAL,
    QUIZ,
    DAILY_GOAL,
    READY,
    ;

    /** Posição contada a partir de 1, como aparece na tela ("3/8"). */
    val number: Int get() = ordinal + 1

    companion object {
        val count: Int = entries.size
    }
}

/** Respostas do mini quiz de aquecimento. Não vale nota: só o Brix reage. */
enum class QuizAnswer(val isCorrect: Boolean) {
    ALGORITHM(isCorrect = true),
    VIRUS(isCorrect = false),
    RAM(isCorrect = false),
    PIXEL(isCorrect = false),
}

data class OnboardingUiState(
    val step: OnboardingStep = OnboardingStep.WELCOME,
    val name: String = "",
    val experience: Experience? = null,
    val goal: LearningGoal? = null,
    val quizAnswer: QuizAnswer? = null,
    val dailyGoal: DailyGoal = DailyGoal.REGULAR,
    val isSaving: Boolean = false,
    val isCompleted: Boolean = false,
) {
    /** O nome como vai ser salvo; é o que a tela final mostra. */
    val displayName: String get() = DisplayName.sanitize(name)

    val canContinue: Boolean
        get() = !isSaving &&
            !isCompleted &&
            when (step) {
                OnboardingStep.NAME -> name.isNotBlank()
                OnboardingStep.EXPERIENCE -> experience != null
                OnboardingStep.GOAL -> goal != null
                OnboardingStep.QUIZ -> quizAnswer != null
                else -> true
            }
}
