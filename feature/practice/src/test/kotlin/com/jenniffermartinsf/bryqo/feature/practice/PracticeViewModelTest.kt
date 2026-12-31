package com.jenniffermartinsf.bryqo.feature.practice

import androidx.lifecycle.SavedStateHandle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoOptionState
import com.jenniffermartinsf.bryqo.core.testing.FakeChallengeRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeContentRepository
import com.jenniffermartinsf.bryqo.core.testing.FakePracticeRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeProgressRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeQuestionRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeReviewRepository
import com.jenniffermartinsf.bryqo.core.testing.MainDispatcherRule
import com.jenniffermartinsf.bryqo.core.testing.MutableClock
import com.jenniffermartinsf.bryqo.core.testing.TestContent
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
import com.jenniffermartinsf.bryqo.domain.practice.PracticeAnswer
import com.jenniffermartinsf.bryqo.domain.usecase.AnswerPracticeQuestionUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.CompleteReviewUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.CompleteTrainingUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.ObserveWorkshopUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.StartPracticeUseCase
import java.time.Duration
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PracticeViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val clock = MutableClock.at("2026-12-22T10:00:00")
    private val questions = FakeQuestionRepository()
    private val challenges = FakeChallengeRepository()
    private val practice = FakePracticeRepository()
    private val reviews = FakeReviewRepository()
    private val progress = FakeProgressRepository(
        UserState(progress = UserProgress(completedLessonIds = setOf("l1", "l2"), hearts = 2)),
    )

    private fun viewModel(lessonId: String? = null): PracticeViewModel {
        val content = FakeContentRepository()
        val workshop = ObserveWorkshopUseCase(challenges, content, progress, practice, clock)
        return PracticeViewModel(
            savedStateHandle = SavedStateHandle(if (lessonId == null) emptyMap() else mapOf("lessonId" to lessonId)),
            contentRepository = content,
            startPractice = StartPracticeUseCase(questions, practice, content, progress, reviews, workshop, clock),
            answerQuestion = AnswerPracticeQuestionUseCase(practice, clock),
            completeTraining = CompleteTrainingUseCase(progress, practice, clock),
            completeReview = CompleteReviewUseCase(progress, reviews, clock),
        )
    }

    private val PracticeViewModel.session get() = (uiState.value as PracticeUiState.InProgress).session

    private fun PracticeViewModel.answer(option: String) {
        select(option)
        verify()
        advance()
    }

    @Test
    fun `a training asks five questions and ends with xp and streak`() {
        val viewModel = viewModel()
        assertEquals(5, viewModel.session.questions.size)
        viewModel.answer("b")
        repeat(4) { viewModel.answer("a") }

        val done = viewModel.uiState.value as PracticeUiState.Completed
        assertEquals(listOf(4, 5, 12, 1), listOf(done.correctCount, done.questionCount, done.xpEarned, done.streakDays))
        assertNull(done.reviewedLessonId)
        assertEquals(2, progress.state.value.progress.hearts)
        assertEquals(5, practice.answersState.value.size)
    }

    @Test
    fun `the challenge is the last step and its xp enters the total`() {
        challenges.state.value = listOf(TestContent.challenge("c1", "l1"))
        val viewModel = viewModel()
        assertEquals(5, (viewModel.uiState.value as PracticeUiState.InProgress).stepCount)
        repeat(4) { viewModel.answer("a") }
        assertEquals("c1", (viewModel.uiState.value as PracticeUiState.Challenge).challengeId)
        assertTrue(practice.trainingsState.value.isEmpty())

        viewModel.finishChallenge(solved = true, xpEarned = 10)
        viewModel.finishChallenge(solved = true, xpEarned = 10)
        val done = viewModel.uiState.value as PracticeUiState.Completed
        assertEquals(listOf(4, 4, 22), listOf(done.correctCount, done.questionCount, done.xpEarned))
        assertTrue(done.challengeSolved)
        assertEquals(listOf(1), practice.trainingsState.value.values.toList())
    }

    @Test
    fun `skipping the challenge still completes the training`() {
        challenges.state.value = listOf(TestContent.challenge("c1", "l1"))
        val viewModel = viewModel()
        repeat(4) { viewModel.answer("a") }
        viewModel.finishChallenge(solved = false, xpEarned = 0)
        val done = viewModel.uiState.value as PracticeUiState.Completed
        assertEquals(listOf(12, 1), listOf(done.xpEarned, done.streakDays))
        assertFalse(done.challengeSolved)
    }

    @Test
    fun `a review never brings a challenge`() {
        challenges.state.value = listOf(TestContent.challenge("c1", "l1"))
        assertNull((viewModel("l1").uiState.value as PracticeUiState.InProgress).challengeId)
    }

    @Test
    fun `an answer is saved once and before leaving`() {
        val viewModel = viewModel()
        viewModel.verify()
        assertTrue(practice.answersState.value.isEmpty())
        viewModel.select("b")
        viewModel.verify()
        viewModel.verify()
        viewModel.select("a")
        assertEquals(listOf(false), practice.answersState.value.map(PracticeAnswer::correct))
        assertEquals(BryqoOptionState.CORRECT, viewModel.session.optionState("a"))
        assertEquals(BryqoOptionState.WRONG, viewModel.session.optionState("b"))
    }

    @Test
    fun `training more brings the questions not seen yet`() {
        val viewModel = viewModel()
        val first = viewModel.session.questions.map { it.id }
        repeat(5) { viewModel.answer("a") }
        viewModel.start()
        assertTrue(viewModel.session.questions.none { it.id in first })
    }

    @Test
    fun `a review reschedules the lesson and leaves the streak alone`() {
        val viewModel = viewModel("l1")
        repeat(4) { viewModel.answer("a") }

        val done = viewModel.uiState.value as PracticeUiState.Completed
        assertEquals("l1", done.reviewedLessonId)
        assertEquals(5, done.xpEarned)
        assertNull(done.streakDays)
        assertEquals(1, reviews.state.value.getValue("l1").repetitions)
        assertEquals(0, progress.state.value.progress.streakDays)
    }

    @Test
    fun `a review of a lesson without questions goes back to the lesson`() {
        questions.state.value = emptyList()
        assertEquals(PracticeUiState.NoQuestions("l1"), viewModel("l1").uiState.value)
        assertEquals(PracticeUiState.NoQuestions(null), viewModel().uiState.value)
    }

    @Test
    fun `the end tells which concept became firm`() {
        val question = TestContent.question("l1-1", "l1")
        practice.answersState.value = List(2) {
            PracticeAnswer("l1-1", "l1", question.level, true, clock.instant().minus(Duration.ofDays(1)))
        }
        questions.state.value = listOf(question)
        val viewModel = viewModel("l1")
        viewModel.answer("a")

        val done = viewModel.uiState.value as PracticeUiState.Completed
        assertEquals(listOf(FirmedConcept("Lição l1", MasteryLevel.UNDERSTAND)), done.firmed)
    }

    @Test
    fun `an answer shows its xp only in the trainings of the day that give it`() {
        val state = { viewModel().uiState.value as PracticeUiState.InProgress }
        assertEquals(3, state().xpPerCorrect)
        practice.trainingsState.value = mapOf(LocalDate.now(clock) to 4)
        assertEquals(0, state().xpPerCorrect)
        assertEquals(0, (viewModel("l1").uiState.value as PracticeUiState.InProgress).xpPerCorrect)
    }
}
