package com.jenniffermartinsf.bryqo.feature.practice.challenge

import androidx.lifecycle.SavedStateHandle
import com.jenniffermartinsf.bryqo.core.testing.FakeChallengeRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeContentRepository
import com.jenniffermartinsf.bryqo.core.testing.FakePracticeRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeProgressRepository
import com.jenniffermartinsf.bryqo.core.testing.MainDispatcherRule
import com.jenniffermartinsf.bryqo.core.testing.MutableClock
import com.jenniffermartinsf.bryqo.core.testing.TestContent
import com.jenniffermartinsf.bryqo.domain.challenge.RunResult
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.usecase.AttemptChallengeUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.ObserveWorkshopUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.RunChallengeUseCase
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ChallengeViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val clock = MutableClock.at("2026-12-22T10:00:00")
    private val practice = FakePracticeRepository()
    private val savedState = SavedStateHandle()
    private val progress = FakeProgressRepository(
        UserState(progress = UserProgress(completedLessonIds = setOf("l1"))),
    )
    private val challenges = FakeChallengeRepository(
        listOf(TestContent.challenge("c1", "l1"), TestContent.challenge("c2", "l2")),
    )

    private fun viewModel(id: String = "c1") = ChallengeViewModel(
        savedStateHandle = savedState,
        observeWorkshop = ObserveWorkshopUseCase(challenges, FakeContentRepository(), progress, practice, clock),
        practiceRepository = practice,
        runChallenge = RunChallengeUseCase(Dispatchers.Main),
        attemptChallenge = AttemptChallengeUseCase(progress, practice, clock),
    ).apply { open(id) }

    private val ChallengeViewModel.building get() = uiState.value as ChallengeUiState.Building
    private val ChallengeViewModel.done get() = uiState.value as ChallengeUiState.Done

    private fun ChallengeViewModel.build(comparison: String = ">") {
        edit { Workspace(it.challenge).add("if").choose(0, 0, comparison).add("a").add("b") }
    }

    @Test
    fun `the right code solves the challenge once`() {
        val viewModel = viewModel()
        viewModel.build()
        viewModel.run()
        viewModel.run()
        assertEquals(ChallengeOutcome.SOLVED to 10, viewModel.done.outcome to viewModel.done.xpEarned)
        assertEquals(10, progress.state.value.progress.xp)
    }

    @Test
    fun `code that is not ready is not a failure`() {
        val viewModel = viewModel()
        repeat(5) { viewModel.run() }
        assertTrue(viewModel.building.result is RunResult.NotReady)
        assertFalse(viewModel.building.canSeeHint)
        assertTrue(practice.challengesState.value.isEmpty())
    }

    @Test
    fun `failing opens the helps and editing clears the result`() {
        val viewModel = viewModel()
        viewModel.build("<")
        viewModel.reveal()
        repeat(2) { viewModel.run() }
        assertTrue(viewModel.building.result is RunResult.Wrong)
        assertTrue(viewModel.building.canSeeHint)
        assertFalse(viewModel.building.canSeeSolution)
        viewModel.edit { it.select(0) }
        assertTrue(viewModel.building.result is RunResult.Wrong)
        viewModel.edit { it.indent(1) }
        assertNull(viewModel.building.result)
    }

    @Test
    fun `seeing the solution gives nothing and copying it does not solve`() {
        val viewModel = viewModel()
        viewModel.build("<")
        repeat(4) { viewModel.run() }
        viewModel.reveal()
        assertEquals(ChallengeOutcome.REVEALED to 0, viewModel.done.outcome to viewModel.done.xpEarned)

        val again = viewModel()
        assertTrue(again.building.workspace.lines.isEmpty())
        again.build()
        again.run()
        assertEquals(ChallengeOutcome.COPIED to 0, again.done.outcome to again.done.xpEarned)
        assertEquals(0, progress.state.value.progress.xp)
    }

    @Test
    fun `the draft comes back when the system closes the app`() {
        val before = viewModel()
        before.build()
        assertEquals(before.building.workspace.lines, viewModel().building.workspace.lines)
        assertEquals(before.building.tray, viewModel().building.tray)
    }

    @Test
    fun `a locked or missing challenge does not open`() {
        assertEquals(ChallengeUiState.Unavailable, viewModel("c2").uiState.value)
        assertEquals(ChallengeUiState.Unavailable, viewModel("gone").uiState.value)
    }
}
