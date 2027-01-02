package com.jenniffermartinsf.bryqo.feature.lesson

import androidx.lifecycle.SavedStateHandle
import com.jenniffermartinsf.bryqo.core.testing.FakeCloudBackup
import com.jenniffermartinsf.bryqo.core.testing.FakeContentRepository
import com.jenniffermartinsf.bryqo.core.testing.FakePreferencesRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeProgressRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeReminderScheduler
import com.jenniffermartinsf.bryqo.core.testing.FakeReviewRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeUsageAnalytics
import com.jenniffermartinsf.bryqo.core.testing.MainDispatcherRule
import com.jenniffermartinsf.bryqo.core.testing.MutableClock
import com.jenniffermartinsf.bryqo.core.testing.TestContent
import com.jenniffermartinsf.bryqo.domain.model.BinarySearchExercise
import com.jenniffermartinsf.bryqo.domain.model.LessonStep
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.usecase.CompleteLessonUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.CompleteReviewUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.LoseHeartsUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LessonViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val clock = MutableClock.at("2026-12-13T10:00:00")
    private val content = FakeContentRepository()
    private val progress = FakeProgressRepository(UserState(progress = UserProgress(hearts = 1)))
    private val reviews = FakeReviewRepository()
    private val analytics = FakeUsageAnalytics()
    private val preferences = FakePreferencesRepository()
    private val reminders = FakeReminderScheduler()

    private fun viewModel(isReview: Boolean = false) = LessonViewModel(
        savedStateHandle = SavedStateHandle(mapOf("lessonId" to "l1", "isReview" to isReview)),
        contentRepository = content,
        progressRepository = progress,
        completeLesson = CompleteLessonUseCase(progress, reviews, content, FakeCloudBackup(), clock),
        completeReview = CompleteReviewUseCase(progress, reviews, clock),
        loseHearts = LoseHeartsUseCase(progress, clock),
        analytics = analytics,
        preferencesRepository = preferences,
        reminderScheduler = reminders,
    )

    private suspend fun LessonViewModel.completed(): LessonUiState.Completed {
        inProgress()
        advance()
        select("a")
        verify()
        advance()
        return uiState.first { it is LessonUiState.Completed } as LessonUiState.Completed
    }

    private suspend fun LessonViewModel.inProgress() =
        uiState.first { it is LessonUiState.InProgress } as LessonUiState.InProgress

    @Test
    fun `a wrong answer takes the last heart but its feedback stays readable`() = runTest {
        val viewModel = viewModel()
        backgroundScope.launchCollect(viewModel)
        viewModel.inProgress()
        viewModel.advance()
        viewModel.select("b")
        viewModel.verify()

        val state = viewModel.uiState.first { it is LessonUiState.InProgress && it.hearts == 0 }
            as LessonUiState.InProgress
        assertTrue(state.session.hasAnswered)
        assertEquals(false, state.isOutOfHearts)
    }

    @Test
    fun `finishing the last step completes the lesson and saves the progress`() = runTest {
        val viewModel = viewModel()
        backgroundScope.launchCollect(viewModel)
        viewModel.inProgress()
        viewModel.advance()
        viewModel.select("a")
        viewModel.verify()
        viewModel.advance()

        val done = viewModel.uiState.first { it is LessonUiState.Completed } as LessonUiState.Completed
        assertEquals(20, done.result.xpEarned)
        assertEquals(1, done.correctCount)
        assertEquals(1, done.streakDays)
        // A lição pôs uma peça nova na obra dela.
        assertTrue(done.hasBuilt)
        assertEquals(0, done.before?.percent)
        assertEquals(50, done.after?.percent)
        assertEquals(setOf("l1"), progress.state.value.progress.completedLessonIds)
    }

    @Test
    fun `only a lesson not done yet says how much it is worth`() = runTest {
        val viewModel = viewModel()
        backgroundScope.launchCollect(viewModel)
        assertEquals(20, viewModel.inProgress().xpToEarn)

        progress.state.value = UserState(progress = UserProgress(completedLessonIds = setOf("l1")))
        val again = viewModel()
        backgroundScope.launchCollect(again)
        assertEquals(null, again.inProgress().xpToEarn)
    }

    @Test
    fun `a review gives review xp without completing the lesson again`() = runTest {
        val viewModel = viewModel(isReview = true)
        backgroundScope.launchCollect(viewModel)
        viewModel.inProgress()
        viewModel.advance()
        viewModel.select("a")
        viewModel.verify()
        viewModel.advance()

        val done = viewModel.uiState.first { it is LessonUiState.Completed } as LessonUiState.Completed
        assertEquals(5, done.result.xpEarned)
        assertEquals(false, done.hasBuilt)
        assertTrue(progress.state.value.progress.completedLessonIds.isEmpty())
    }

    @Test
    fun `the lesson reports its start, each answer once and its end`() = runTest {
        val viewModel = viewModel()
        backgroundScope.launchCollect(viewModel)
        viewModel.inProgress()
        viewModel.advance()
        val step = viewModel.inProgress().step
        viewModel.verify()
        viewModel.select("a")
        viewModel.verify()
        viewModel.verify()
        viewModel.advance()
        viewModel.uiState.first { it is LessonUiState.Completed }

        assertEquals(
            listOf("lesson_start:l1", "exercise_answered:l1:${step.id}:true", "lesson_complete:l1:20:true"),
            analytics.events,
        )
    }

    @Test
    fun `the reminder is offered once and only while it is off`() = runTest {
        val first = viewModel()
        backgroundScope.launchCollect(first)
        assertEquals(true, first.completed().offersReminder)
        first.onReminderOffered()

        val second = viewModel()
        backgroundScope.launchCollect(second)
        assertEquals(false, second.completed().offersReminder)

        preferences.reminderOfferedState.value = false
        preferences.reminderState.value = true
        val third = viewModel()
        backgroundScope.launchCollect(third)
        assertEquals(false, third.completed().offersReminder)
    }

    @Test
    fun `accepting the offer turns the reminder on and schedules it`() = runTest {
        viewModel().enableReminder()

        assertEquals(true, preferences.reminderState.value)
        assertEquals(true, reminders.scheduled)
    }

    @Test
    fun `the score counts every exercise and the search playground`() {
        // Uma história e uma escolha única, mais a busca: a história não vale acerto.
        val lesson = TestContent.lesson("l1").let {
            it.copy(
                steps =
                it.steps + LessonStep.BinarySearch("bs", "Busque", "", BinarySearchExercise("Guie", listOf(1, 2), 2)),
            )
        }
        assertEquals(2, lesson.questionCount())
    }
}

private fun CoroutineScope.launchCollect(viewModel: LessonViewModel) =
    launch(UnconfinedTestDispatcher()) { viewModel.uiState.collect {} }
