package com.jenniffermartinsf.bryqo.feature.learn

import app.cash.turbine.test
import com.jenniffermartinsf.bryqo.core.testing.FakeChallengeRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeContentRepository
import com.jenniffermartinsf.bryqo.core.testing.FakePracticeRepository
import com.jenniffermartinsf.bryqo.core.testing.FakePreferencesRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeProgressRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeQuestionRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeReviewRepository
import com.jenniffermartinsf.bryqo.core.testing.MainDispatcherRule
import com.jenniffermartinsf.bryqo.core.testing.MutableClock
import com.jenniffermartinsf.bryqo.core.testing.TestContent
import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeProgress
import com.jenniffermartinsf.bryqo.domain.learning.LessonStatus
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.model.Track
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.practice.TrainingStatus
import com.jenniffermartinsf.bryqo.domain.usecase.ObserveTrainingStatusUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.ObserveWorkshopUseCase
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class LearnViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val clock = MutableClock.at("2026-12-11T10:00:00")
    private val progress = FakeProgressRepository()
    private val questions = FakeQuestionRepository()
    private val content = FakeContentRepository()
    private val challenges = FakeChallengeRepository()
    private val practice = FakePracticeRepository()
    private val preferences = FakePreferencesRepository()
    private val ai = Track("ia", "IA", "")
    private val withAi = TestContent.units + LearningUnit("ai1", "IA 1", "", listOf(TestContent.lesson("a1")), ai)

    private fun viewModel() = LearnViewModel(
        contentRepository = content,
        progressRepository = progress,
        reviewRepository = FakeReviewRepository(),
        preferencesRepository = preferences,
        observeTrainingStatus = ObserveTrainingStatusUseCase(questions, progress, practice, clock),
        observeWorkshop = ObserveWorkshopUseCase(challenges, content, progress, practice, clock),
        clock = clock,
    )

    @Test
    fun `a new learner sees only the first lesson available`() = runTest {
        viewModel().uiState.test {
            val state = awaitReady()
            assertEquals(
                listOf(LessonStatus.AVAILABLE, LessonStatus.LOCKED, LessonStatus.LOCKED),
                state.units.flatMap { it.lessons }.map { it.status },
            )
        }
    }

    @Test
    fun `finishing a unit unlocks the next one`() = runTest {
        progress.state.value = UserState(progress = UserProgress(completedLessonIds = setOf("l1", "l2"), xp = 40))
        viewModel().uiState.test {
            val state = awaitReady()
            assertEquals(LessonStatus.AVAILABLE, state.units[1].lessons.single().status)
            assertEquals(listOf(UnitStatus.COMPLETED, UnitStatus.ACTIVE), state.units.map { it.status })
        }
    }

    @Test
    fun `units are numbered and locked until the previous one is done`() = runTest {
        viewModel().uiState.test {
            val units = awaitReady().units
            assertEquals(listOf(1, 2), units.map { it.number })
            assertEquals(listOf(UnitStatus.ACTIVE, UnitStatus.LOCKED), units.map { it.status })
        }
    }

    @Test
    fun `the current lesson is the first one available, with progress counted per unit`() = runTest {
        progress.state.value = UserState(progress = UserProgress(completedLessonIds = setOf("l1")))
        viewModel().uiState.test {
            val unit = awaitReady().units.first()
            assertEquals("l2", unit.currentLessonId)
            assertEquals(1, unit.completedLessons)
            assertEquals(20, unit.lessons.first().xpReward)
        }
    }

    @Test
    fun `Brix waits on the lesson to start now, and on the last one once the track is done`() = runTest {
        progress.state.value = UserState(progress = UserProgress(completedLessonIds = setOf("l1", "l2"), xp = 40))
        viewModel().uiState.test {
            val state = awaitReady()
            val next = state.units[1].lessons.single().id
            assertEquals(40, state.xp)
            assertEquals(next, state.currentStop?.lesson?.id)
            // A lição que a abriu fica na unidade anterior.
            assertEquals("l2", state.stopBefore(next)?.lesson?.id)
            assertNull(state.stopBefore("l1"))
            progress.state.value = UserState(progress = UserProgress(completedLessonIds = setOf("l1", "l2", next)))
            assertEquals(next, awaitReady().currentStop?.lesson?.id)
        }
    }

    @Test
    fun `the training opens with the first lesson and remembers the ones done today`() = runTest {
        viewModel().uiState.test { assertEquals(TrainingStatus.NeedsLesson, awaitReady().training) }
        progress.state.value = UserState(progress = UserProgress(completedLessonIds = setOf("l1")))
        practice.addTraining(LocalDate.now(clock))
        viewModel().uiState.test { assertEquals(TrainingStatus.Ready(1), awaitReady().training) }
    }

    @Test
    fun `the workshop only shows with challenges and counts the solved ones`() = runTest {
        viewModel().uiState.test { assertNull(awaitReady().workshop) }
        challenges.state.value = listOf(TestContent.challenge("c1", "l1"), TestContent.challenge("c2", "l2"))
        viewModel().uiState.test { assertEquals(WorkshopUi(0, 2, isLocked = true), awaitReady().workshop) }
        progress.state.value = UserState(progress = UserProgress(completedLessonIds = setOf("l1")))
        practice.saveChallenge(ChallengeProgress("c1", solvedAt = clock.instant()))
        viewModel().uiState.test { assertEquals(WorkshopUi(1, 2, isLocked = false), awaitReady().workshop) }
    }

    @Test
    fun `with a single track there is nothing to switch`() = runTest {
        viewModel().uiState.test { assertFalse(awaitReady().canSwitchTrack) }
    }

    @Test
    fun `the chosen track shows only its units, numbered from one`() = runTest {
        content.state.value = withAi
        progress.state.value = UserState(progress = UserProgress(completedLessonIds = setOf("l1", "l2")))
        preferences.selectedTrack.value = "ia"
        viewModel().uiState.test {
            val state = awaitReady()
            assertEquals("ia", state.currentTrack?.id)
            assertEquals(listOf("ai1" to 1), state.units.map { it.id to it.number })
            assertEquals(LessonStatus.AVAILABLE, state.units.single().lessons.single().status)
        }
    }

    @Test
    fun `a locked or missing choice falls back to the base`() = runTest {
        content.state.value = withAi
        listOf("ia", "sumiu").forEach { choice ->
            preferences.selectedTrack.value = choice
            viewModel().uiState.test {
                val state = awaitReady()
                assertEquals(Track.Base.id, state.currentTrack?.id)
                assertEquals(2, state.tracks.last().lessonsToOpen)
            }
        }
    }

    private suspend fun app.cash.turbine.ReceiveTurbine<LearnUiState>.awaitReady(): LearnUiState.Ready {
        var item = awaitItem()
        while (item !is LearnUiState.Ready) item = awaitItem()
        return item
    }
}
