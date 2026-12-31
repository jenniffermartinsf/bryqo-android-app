package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.lifecycle.SavedStateHandle
import com.jenniffermartinsf.bryqo.core.testing.FakeContentRepository
import com.jenniffermartinsf.bryqo.core.testing.FakePreferencesRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeProgressRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeUsageAnalytics
import com.jenniffermartinsf.bryqo.core.testing.MainDispatcherRule
import com.jenniffermartinsf.bryqo.core.testing.MutableClock
import com.jenniffermartinsf.bryqo.core.testing.TestContent
import com.jenniffermartinsf.bryqo.domain.algorithms.BinarySearchChoice
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.model.Experience
import com.jenniffermartinsf.bryqo.domain.model.LearningGoal
import com.jenniffermartinsf.bryqo.domain.model.LearningObstacle
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.model.Track
import com.jenniffermartinsf.bryqo.domain.usecase.CompleteOnboardingUseCase
import java.time.Duration
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OnboardingViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val progress = FakeProgressRepository()
    private val preferences = FakePreferencesRepository()
    private val analytics = FakeUsageAnalytics()
    private val clock = MutableClock.at("2026-12-22T10:00:00")

    private fun viewModel(
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
        units: List<LearningUnit> = listOf(LearningUnit("u", "U", "", List(35) { TestContent.lesson("l$it") })),
    ) = OnboardingViewModel(
        completeOnboarding = CompleteOnboardingUseCase(progress, preferences, clock),
        contentRepository = FakeContentRepository(units),
        progressRepository = progress,
        analytics = analytics,
        clock = clock,
        savedStateHandle = savedStateHandle,
    )

    private val OnboardingViewModel.step get() = uiState.value.step

    /** Da promessa até a tela [step], respondendo a cada passo. */
    private fun OnboardingViewModel.advanceTo(step: OnboardingStep) {
        while (this.step != step) {
            when (this.step) {
                OnboardingStep.DEMO -> onDemoAnswer(BinarySearchChoice.EQUAL)
                OnboardingStep.EXPERIENCE -> onExperienceSelect(Experience.KNOWS_BASICS)
                OnboardingStep.GOAL -> onGoalSelect(LearningGoal.INTERVIEWS)
                OnboardingStep.OBSTACLE -> onObstacleSelect(LearningObstacle.FORGETS)
                OnboardingStep.NAME -> onNameChange("  Jenni  ")
                OnboardingStep.DAILY_GOAL -> onDailyGoalSelect(DailyGoal.SERIOUS)
                else -> Unit
            }
            onContinue()
        }
    }

    @Test
    fun `steps that ask for something wait for an answer`() {
        listOf(
            OnboardingStep.DEMO,
            OnboardingStep.EXPERIENCE,
            OnboardingStep.GOAL,
            OnboardingStep.OBSTACLE,
            OnboardingStep.NAME,
        ).forEach { step ->
            val viewModel = viewModel()
            viewModel.advanceTo(step)
            viewModel.onContinue()
            assertEquals(step, viewModel.step)
        }
    }

    @Test
    fun `a blank name is not a name`() {
        val viewModel = viewModel()
        viewModel.advanceTo(OnboardingStep.NAME)
        viewModel.onNameChange("   ")
        assertFalse(viewModel.uiState.value.canContinue)
    }

    @Test
    fun `back returns one step and stops at the first`() {
        val viewModel = viewModel()
        viewModel.advanceTo(OnboardingStep.REVEAL)
        viewModel.onBack()
        assertEquals(OnboardingStep.DEMO, viewModel.step)
        // A partida terminada continua terminada: dá para seguir sem jogar de novo.
        assertTrue(viewModel.uiState.value.canContinue)
        repeat(3) { viewModel.onBack() }
        assertEquals(OnboardingStep.PROMISE, viewModel.step)
    }

    @Test
    fun `skipping the game goes to the questions, not past them`() {
        val viewModel = viewModel()
        viewModel.onDemoSkip()
        assertEquals(OnboardingStep.EXPERIENCE, viewModel.step)
        assertFalse(viewModel.uiState.value.canContinue)
    }

    @Test
    fun `each step is counted once`() {
        val viewModel = viewModel()
        repeat(2) { viewModel.onStepViewed(OnboardingStep.PROMISE) }
        viewModel.onStepViewed(OnboardingStep.DAILY_GOAL)
        assertEquals(listOf("onboarding_step:1:promise", "onboarding_step:9:daily_goal"), analytics.events)
    }

    @Test
    fun `doing it again brings the name and keeps the day the person started`() = runTest {
        viewModel().apply { advanceTo(OnboardingStep.PLAN) }.onContinue()
        val startedAt = progress.state.value.profile!!.accountCreatedAt
        clock.advanceBy(Duration.ofDays(10))

        val again = viewModel()
        assertEquals("Jenni", again.uiState.value.name)
        again.advanceTo(OnboardingStep.PLAN)
        assertFalse(again.uiState.value.isFinished)
        again.onContinue()

        assertTrue(again.uiState.value.isFinished)
        assertEquals(startedAt, progress.state.value.profile!!.accountCreatedAt)
    }

    @Test
    fun `the demo can start over after contradictory answers`() {
        val viewModel = viewModel()
        viewModel.advanceTo(OnboardingStep.DEMO)
        repeat(6) { viewModel.onDemoAnswer(BinarySearchChoice.LOWER) }
        assertFalse(viewModel.uiState.value.canContinue)
        viewModel.onDemoRestart()
        assertEquals(50, viewModel.uiState.value.demo.guess)
    }

    @Test
    fun `the name is limited to what the cloud accepts`() {
        val viewModel = viewModel()
        viewModel.onNameChange("a".repeat(60))
        assertEquals(40, viewModel.uiState.value.name.length)
    }

    @Test
    fun `the plan follows the daily goal and needs the catalog`() {
        val viewModel = viewModel()
        viewModel.onDailyGoalSelect(DailyGoal.REGULAR)
        assertEquals(20, viewModel.uiState.value.plan?.days)
        assertEquals("11 de janeiro", dayAndMonth(viewModel.uiState.value.plan!!.finishDate))
        assertNull(viewModel(units = emptyList()).uiState.value.plan)
    }

    @Test
    fun `the plan promises only the base, not every track`() {
        val base = LearningUnit("u", "U", "", List(35) { TestContent.lesson("l$it") })
        val ai = LearningUnit("ai", "IA", "", List(35) { TestContent.lesson("a$it") }, Track("ia", "IA", ""))
        val viewModel = viewModel(units = listOf(base, ai))
        assertEquals(listOf("u"), viewModel.uiState.value.units.map { it.id })
        assertEquals(20, viewModel.uiState.value.plan?.days)
    }

    @Test
    fun `accepting the plan saves every choice`() = runTest {
        val viewModel = viewModel()
        viewModel.advanceTo(OnboardingStep.PLAN)
        assertNull(progress.state.value.profile)

        viewModel.onContinue()

        val profile = progress.state.value.profile!!
        assertEquals("Jenni", profile.displayName)
        assertEquals("knows_basics", profile.experience)
        assertEquals("interviews", profile.goal)
        assertEquals(15, profile.dailyGoalMinutes)
        assertEquals(LearningObstacle.FORGETS, preferences.obstacle.value)
        // Um segundo toque não salva de novo.
        assertFalse(viewModel.uiState.value.canContinue)
    }

    @Test
    fun `choices and the demo survive the process being recreated`() {
        val handle = SavedStateHandle()
        viewModel(handle).apply {
            advanceTo(OnboardingStep.DEMO)
            onDemoAnswer(BinarySearchChoice.HIGHER)
        }
        assertEquals(75, viewModel(handle).uiState.value.demo.guess)

        viewModel(handle).advanceTo(OnboardingStep.PLAN)
        val restored = viewModel(handle).uiState.value
        assertEquals(OnboardingStep.PLAN, restored.step)
        assertEquals("Jenni", restored.displayName)
        assertEquals(Experience.KNOWS_BASICS, restored.experience)
        assertEquals(LearningObstacle.FORGETS, restored.obstacle)
        assertEquals(DailyGoal.SERIOUS, restored.dailyGoal)
    }
}
