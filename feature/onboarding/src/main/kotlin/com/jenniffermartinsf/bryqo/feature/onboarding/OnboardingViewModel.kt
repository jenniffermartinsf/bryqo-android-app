package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.algorithms.BinarySearchChoice
import com.jenniffermartinsf.bryqo.domain.analytics.UsageAnalytics
import com.jenniffermartinsf.bryqo.domain.gamification.DisplayName
import com.jenniffermartinsf.bryqo.domain.learning.StudyPlan
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.model.Experience
import com.jenniffermartinsf.bryqo.domain.model.LearningGoal
import com.jenniffermartinsf.bryqo.domain.model.LearningObstacle
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.model.Track
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.usecase.CompleteOnboardingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch

/**
 * Conduz os 10 passos do onboarding. As escolhas ficam no [SavedStateHandle], então girar a tela
 * ou o sistema matar o app em segundo plano não faz a pessoa recomeçar.
 */
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val completeOnboarding: CompleteOnboardingUseCase,
    contentRepository: ContentRepository,
    progressRepository: ProgressRepository,
    private val analytics: UsageAnalytics,
    private val clock: Clock,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val _uiState = MutableStateFlow(restore())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    private val viewedSteps = mutableSetOf<OnboardingStep>()

    init {
        viewModelScope.launch {
            // Quem está revendo o onboarding já disse o nome: ele vem preenchido.
            val known = progressRepository.userState.first().profile?.displayName ?: return@launch
            update { if (it.name.isEmpty()) it.copy(name = known) else it }
        }
        viewModelScope.launch {
            contentRepository.units.collect { units ->
                update { state -> state.copy(units = units.filter { it.track.id == Track.Base.id }) }
            }
        }
    }

    fun onNameChange(name: String) {
        // O campo não aceita mais do que as regras da nuvem guardam.
        update { it.copy(name = name.take(DisplayName.MAX_LENGTH)) }
    }

    fun onExperienceSelect(experience: Experience) = update { it.copy(experience = experience) }

    fun onGoalSelect(goal: LearningGoal) = update { it.copy(goal = goal) }

    fun onObstacleSelect(obstacle: LearningObstacle) = update { it.copy(obstacle = obstacle) }

    fun onDemoAnswer(answer: BinarySearchChoice) = update { it.copy(demo = it.demo.answer(answer)) }

    /** Pula só o jogo. As perguntas ficam: é delas que o plano é feito. */
    fun onDemoSkip() = update { it.copy(step = OnboardingStep.EXPERIENCE) }

    /** Cada passo conta uma vez: voltar ou girar a tela não é outra visita. */
    fun onStepViewed(step: OnboardingStep) {
        if (viewedSteps.add(step)) analytics.onboardingStepViewed(step.number, step.name.lowercase())
    }

    fun onDemoRestart() = update { it.copy(demo = NumberGuess()) }

    fun onDailyGoalSelect(goal: DailyGoal) = update { it.copy(dailyGoal = goal) }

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
        val obstacle = state.obstacle ?: return
        // Continua salvando até sair da tela: o perfil salvo é o que leva a pessoa adiante.
        update { it.copy(isSaving = true) }
        viewModelScope.launch {
            completeOnboarding(
                displayName = state.name,
                experience = experience,
                goal = goal,
                obstacle = obstacle,
                dailyGoal = state.dailyGoal,
            )
            update { it.copy(isFinished = true) }
        }
    }

    private fun update(transform: (OnboardingUiState) -> OnboardingUiState) {
        val state = _uiState.updateAndGet(transform)
        savedStateHandle[KEY_STEP] = state.step.name
        savedStateHandle[KEY_NAME] = state.name
        savedStateHandle[KEY_EXPERIENCE] = state.experience?.name
        savedStateHandle[KEY_GOAL] = state.goal?.name
        savedStateHandle[KEY_OBSTACLE] = state.obstacle?.name
        savedStateHandle[KEY_DEMO] = state.demo.answers.map { it.ordinal }.toIntArray()
        savedStateHandle[KEY_DAILY_GOAL] = state.dailyGoal.name
    }

    private fun restore() = OnboardingUiState(
        step = savedStateHandle.enumOrNull<OnboardingStep>(KEY_STEP) ?: OnboardingStep.PROMISE,
        name = savedStateHandle[KEY_NAME] ?: "",
        experience = savedStateHandle.enumOrNull<Experience>(KEY_EXPERIENCE),
        goal = savedStateHandle.enumOrNull<LearningGoal>(KEY_GOAL),
        obstacle = savedStateHandle.enumOrNull<LearningObstacle>(KEY_OBSTACLE),
        demo = NumberGuess(savedStateHandle.get<IntArray>(KEY_DEMO).orEmpty().map { BinarySearchChoice.entries[it] }),
        dailyGoal = savedStateHandle.enumOrNull<DailyGoal>(KEY_DAILY_GOAL) ?: DailyGoal.REGULAR,
        today = LocalDate.now(clock),
    )

    private fun IntArray?.orEmpty(): IntArray = this ?: IntArray(0)

    private inline fun <reified T : Enum<T>> SavedStateHandle.enumOrNull(key: String): T? =
        get<String>(key)?.let { name -> enumValues<T>().firstOrNull { it.name == name } }

    private companion object {
        const val KEY_STEP = "step"
        const val KEY_NAME = "name"
        const val KEY_EXPERIENCE = "experience"
        const val KEY_GOAL = "goal"
        const val KEY_OBSTACLE = "obstacle"
        const val KEY_DEMO = "demo"
        const val KEY_DAILY_GOAL = "daily_goal"
    }
}

enum class OnboardingStep {
    PROMISE,
    DEMO,
    REVEAL,
    EXPERIENCE,
    GOAL,
    OBSTACLE,
    ANSWER,
    NAME,
    DAILY_GOAL,
    PLAN,
    ;

    /** Posição contada a partir de 1, como aparece na tela ("3/10"). */
    val number: Int get() = ordinal + 1

    companion object {
        val count: Int = entries.size
    }
}

data class OnboardingUiState(
    val step: OnboardingStep = OnboardingStep.PROMISE,
    val name: String = "",
    val experience: Experience? = null,
    val goal: LearningGoal? = null,
    val obstacle: LearningObstacle? = null,
    val dailyGoal: DailyGoal = DailyGoal.REGULAR,
    val demo: NumberGuess = NumberGuess(),
    /** Só a base: a data do plano promete a trilha por onde todo mundo começa. */
    val units: List<LearningUnit> = emptyList(),
    val today: LocalDate = LocalDate.now(),
    val isSaving: Boolean = false,
    /** O plano já está salvo. */
    val isFinished: Boolean = false,
) {
    /** O nome como vai ser salvo; é o que o plano mostra. */
    val displayName: String get() = DisplayName.sanitize(name)

    /** `null` enquanto o catálogo não chegou: melhor nenhuma data do que uma data inventada. */
    val plan: StudyPlan? get() = if (units.isEmpty()) null else StudyPlan.of(units, dailyGoal, today)

    val canContinue: Boolean
        get() = !isSaving &&
            when (step) {
                OnboardingStep.DEMO -> demo.isFound
                OnboardingStep.EXPERIENCE -> experience != null
                OnboardingStep.GOAL -> goal != null
                OnboardingStep.OBSTACLE -> obstacle != null
                OnboardingStep.NAME -> name.isNotBlank()
                else -> true
            }
}
