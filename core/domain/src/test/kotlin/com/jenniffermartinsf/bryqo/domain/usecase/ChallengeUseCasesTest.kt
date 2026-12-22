package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.core.testing.FakeChallengeRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeContentRepository
import com.jenniffermartinsf.bryqo.core.testing.FakePracticeRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeProgressRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeQuestionRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeReviewRepository
import com.jenniffermartinsf.bryqo.core.testing.MutableClock
import com.jenniffermartinsf.bryqo.core.testing.TestContent
import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeStatus
import com.jenniffermartinsf.bryqo.domain.model.Experience
import com.jenniffermartinsf.bryqo.domain.model.OnboardingProfile
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChallengeUseCasesTest {
    private val clock = MutableClock.at("2026-12-22T10:00:00")
    private val today = LocalDate.of(2026, 12, 22)
    private val practice = FakePracticeRepository()
    private val content = FakeContentRepository()
    private val progress = FakeProgressRepository(
        UserState(
            progress = UserProgress(
                completedLessonIds = setOf("l1"),
                streakDays = 5,
                lastActivityDate = today.minusDays(1),
                hearts = 2,
            ),
        ),
    )
    private val challenges = FakeChallengeRepository(
        listOf(
            TestContent.challenge("c1", "l1"),
            TestContent.challenge("c2", "l1"),
            TestContent.challenge("c3", "l1", "l2"),
        ),
    )
    private val workshop = ObserveWorkshopUseCase(challenges, content, progress, practice, clock)
    private val attempt = AttemptChallengeUseCase(progress, practice, clock)
    private val start = StartPracticeUseCase(
        FakeQuestionRepository(),
        practice,
        content,
        progress,
        FakeReviewRepository(),
        workshop,
        clock,
    )

    @Test
    fun `a challenge opens with its lessons and says which ones are missing`() = runTest {
        val items = workshop().first().items
        assertEquals(
            listOf(ChallengeStatus.OPEN, ChallengeStatus.OPEN, ChallengeStatus.LOCKED),
            items.map { it.status },
        )
        assertEquals(listOf("Lição l2"), items.last().missingLessonTitles)
    }

    @Test
    fun `who already knows the basics finds everything open`() = runTest {
        val profile = OnboardingProfile("Jenni", Experience.KNOWS_BASICS.key, "", 10, Instant.EPOCH)
        progress.update { it.copy(profile = profile) }
        assertTrue(workshop().first().items.all { it.status == ChallengeStatus.OPEN })
    }

    @Test
    fun `solving gives xp once and counts as a study day`() = runTest {
        assertEquals(ChallengeCompletion(10), attempt.solved("c1"))
        val after = progress.state.value.progress
        assertEquals(listOf(10, 6, 2), listOf(after.xp, after.streakDays, after.hearts))
        assertEquals(setOf(today), after.activityDates)

        assertEquals(ChallengeCompletion(0), attempt.solved("c1"))
        assertEquals(10, progress.state.value.progress.xp)
        assertEquals(1, workshop().first().solvedCount)
        assertEquals("c2", workshop().first().next?.id)
    }

    @Test
    fun `failing opens the hint and then the solution`() = runTest {
        attempt.failed("c1")
        assertFalse(practice.challengesState.value.getValue("c1").canSeeHint)
        assertTrue(attempt.failed("c1").let { it.canSeeHint && !it.canSeeSolution })
        attempt.failed("c1")
        assertTrue(attempt.failed("c1").canSeeSolution)
        assertEquals(0, progress.state.value.progress.xp)
    }

    @Test
    fun `who sees the solution tries again on another day and then it is worth xp`() = runTest {
        repeat(4) { attempt.failed("c1") }
        attempt.reveal("c1")
        assertEquals("c2", workshop().first().next?.id)
        assertTrue(workshop().first().items.first().isResting)

        assertEquals(ChallengeCompletion(0, comesBackTomorrow = true), attempt.solved("c1"))
        assertEquals(0, workshop().first().solvedCount)
        assertEquals(5, progress.state.value.progress.streakDays)

        clock.advanceBy(Duration.ofDays(1))
        assertEquals("c1", workshop().first().next?.id)
        assertFalse(practice.challengesState.value.getValue("c1").canSeeHint)
        assertEquals(ChallengeCompletion(10), attempt.solved("c1"))
    }

    @Test
    fun `the training ends with the next open challenge or one more question`() = runTest {
        val training = start.training()
        assertEquals(4, training.questions.size)
        assertEquals("c1", training.challenge?.id)

        attempt.solved("c1")
        attempt.solved("c2")
        assertNull(start.training().challenge)
        assertEquals(5, start.training().questions.size)
    }
}
