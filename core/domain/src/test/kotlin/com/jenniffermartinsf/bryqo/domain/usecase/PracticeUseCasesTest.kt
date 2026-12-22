package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.core.testing.FakePracticeRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeProgressRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeQuestionRepository
import com.jenniffermartinsf.bryqo.core.testing.MutableClock
import com.jenniffermartinsf.bryqo.core.testing.TestContent
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
import com.jenniffermartinsf.bryqo.domain.practice.TrainingStatus
import java.time.Duration
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PracticeUseCasesTest {
    private val clock = MutableClock.at("2026-12-22T10:00:00")
    private val today = LocalDate.of(2026, 12, 22)
    private val practice = FakePracticeRepository()
    private val progress = FakeProgressRepository(
        UserState(progress = UserProgress(streakDays = 5, lastActivityDate = today.minusDays(1), hearts = 3)),
    )
    private val answer = AnswerPracticeQuestionUseCase(practice, clock)
    private val completeTraining = CompleteTrainingUseCase(progress, practice, clock)

    @Test
    fun `the answer that makes a level firm says so only once`() = runTest {
        val question = TestContent.question("q", "l1")
        assertNull(answer(question, correct = true))
        assertNull(answer(question, correct = true))
        clock.advanceBy(Duration.ofDays(1))
        assertEquals(MasteryLevel.UNDERSTAND, answer(question, correct = true))
        assertNull(answer(question, correct = true))
        assertEquals(mapOf("l1" to MasteryLevel.UNDERSTAND), practice.masteryState.value)
        assertEquals(4, practice.answersState.value.size)
    }

    @Test
    fun `mastery that came from the cloud never goes down`() = runTest {
        practice.setMastery(mapOf("l1" to MasteryLevel.INTERVIEW))
        val question = TestContent.question("q", "l1")
        repeat(3) {
            answer(question, correct = true)
            clock.advanceBy(Duration.ofDays(1))
        }
        assertEquals(MasteryLevel.INTERVIEW, practice.masteryState.value["l1"])
    }

    @Test
    fun `a training grows the streak and gives xp without touching hearts`() = runTest {
        val result = completeTraining(correctCount = 4)
        assertEquals(
            TrainingCompletion(xpEarned = 12, streakDays = 6, streakMilestone = null, trainingNumber = 1),
            result,
        )
        val after = progress.state.value.progress
        assertEquals(listOf(12, 12, 3), listOf(after.xp, after.dailyXpEarned, after.hearts))
        assertEquals(setOf(today), after.activityDates)
        assertEquals(mapOf(today to 12), after.xpByDate)
    }

    @Test
    fun `only the first four trainings of a day give xp`() = runTest {
        val earned = List(5) { completeTraining(correctCount = 5).xpEarned }
        assertEquals(listOf(15, 15, 15, 15, 0), earned)
        assertEquals(60, progress.state.value.progress.dailyXpEarned)
        clock.advanceBy(Duration.ofDays(1))
        assertEquals(15, completeTraining(correctCount = 5).xpEarned)
        assertEquals(15, progress.state.value.progress.dailyXpEarned)
    }

    @Test
    fun `a training with no right answer still counts as a study day`() = runTest {
        assertEquals(0, completeTraining(correctCount = 0).xpEarned)
        assertEquals(6, progress.state.value.progress.streakDays)
        assertEquals(emptyMap<LocalDate, Int>(), progress.state.value.progress.xpByDate)
    }

    @Test
    fun `the card follows what can be trained`() = runTest {
        val questions = FakeQuestionRepository()
        val status = ObserveTrainingStatusUseCase(questions, progress, practice, clock)
        assertEquals(TrainingStatus.NeedsLesson, status().first())
        progress.update { it.copy(progress = it.progress.copy(completedLessonIds = setOf("l1"))) }
        assertEquals(TrainingStatus.Ready(0), status().first())
        completeTraining(correctCount = 1)
        assertEquals(TrainingStatus.Ready(1), status().first())
        questions.state.value = emptyList()
        assertEquals(TrainingStatus.Unavailable, status().first())
    }
}
