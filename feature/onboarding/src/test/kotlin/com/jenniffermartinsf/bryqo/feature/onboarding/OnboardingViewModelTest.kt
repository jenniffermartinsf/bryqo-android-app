package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.lifecycle.SavedStateHandle
import com.jenniffermartinsf.bryqo.core.testing.FakeProgressRepository
import com.jenniffermartinsf.bryqo.core.testing.MainDispatcherRule
import com.jenniffermartinsf.bryqo.core.testing.MutableClock
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.model.Experience
import com.jenniffermartinsf.bryqo.domain.model.LearningGoal
import com.jenniffermartinsf.bryqo.domain.usecase.CompleteOnboardingUseCase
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

    private fun viewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) = OnboardingViewModel(
        completeOnboarding = CompleteOnboardingUseCase(progress, MutableClock.at("2026-12-12T10:00:00")),
        savedStateHandle = savedStateHandle,
    )

    @Test
    fun `skipping the intro goes straight to the name step`() {
        val viewModel = viewModel()
        viewModel.onSkipIntro()
        assertEquals(OnboardingStep.NAME, viewModel.uiState.value.step)
    }

    @Test
    fun `steps that ask for something wait for an answer`() {
        val viewModel = viewModel()
        viewModel.onSkipIntro()

        viewModel.onContinue()
        assertEquals(OnboardingStep.NAME, viewModel.uiState.value.step)

        viewModel.onNameChange("   ")
        assertFalse(viewModel.uiState.value.canContinue)

        viewModel.onNameChange("Jenni")
        viewModel.onContinue()
        assertEquals(OnboardingStep.EXPERIENCE, viewModel.uiState.value.step)

        viewModel.onContinue()
        assertEquals(OnboardingStep.EXPERIENCE, viewModel.uiState.value.step)
    }

    @Test
    fun `back returns one step and stops at the first`() {
        val viewModel = viewModel()
        viewModel.onContinue()
        assertEquals(OnboardingStep.FUNDAMENTALS, viewModel.uiState.value.step)

        viewModel.onBack()
        viewModel.onBack()
        assertEquals(OnboardingStep.WELCOME, viewModel.uiState.value.step)
    }

    @Test
    fun `the name is limited to what the cloud accepts`() {
        val viewModel = viewModel()
        viewModel.onNameChange("a".repeat(60))
        assertEquals(40, viewModel.uiState.value.name.length)
    }

    @Test
    fun `finishing saves every choice to the profile`() = runTest {
        val viewModel = viewModel()
        viewModel.onSkipIntro()
        viewModel.onNameChange("  Jenni  ")
        viewModel.onContinue()
        viewModel.onExperienceSelect(Experience.LEARNING)
        viewModel.onContinue()
        viewModel.onGoalSelect(LearningGoal.INTERVIEWS)
        viewModel.onContinue()
        viewModel.onQuizAnswer(QuizAnswer.VIRUS)
        viewModel.onContinue()
        viewModel.onDailyGoalSelect(DailyGoal.SERIOUS)
        viewModel.onContinue()
        assertEquals(OnboardingStep.READY, viewModel.uiState.value.step)
        assertNull(progress.state.value.profile)

        viewModel.onContinue()

        val profile = progress.state.value.profile!!
        assertEquals("Jenni", profile.displayName)
        assertEquals("learning", profile.experience)
        assertEquals("interviews", profile.goal)
        assertEquals(15, profile.dailyGoalMinutes)
        assertTrue(viewModel.uiState.value.isCompleted)
    }

    @Test
    fun `choices survive the process being recreated`() {
        val handle = SavedStateHandle()
        viewModel(handle).apply {
            onSkipIntro()
            onNameChange("Jenni")
            onContinue()
            onExperienceSelect(Experience.KNOWS_BASICS)
        }

        val restored = viewModel(handle).uiState.value
        assertEquals(OnboardingStep.EXPERIENCE, restored.step)
        assertEquals("Jenni", restored.name)
        assertEquals(Experience.KNOWS_BASICS, restored.experience)
    }
}
