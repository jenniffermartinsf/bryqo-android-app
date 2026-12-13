package com.jenniffermartinsf.bryqo.feature.valley

import com.jenniffermartinsf.bryqo.core.testing.TestContent
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.model.OnboardingProfile
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValleyUiStateTest {
    private val units = TestContent.units

    private fun user(completed: Set<String> = emptySet(), dailyXp: Int = 0, minutes: Int = 10) = UserState(
        profile = OnboardingProfile("Jenni", "learning", "interviews", minutes, Instant.EPOCH),
        progress = UserProgress(completedLessonIds = completed, xp = 40, streakDays = 2, dailyXpEarned = dailyXp),
    )

    @Test
    fun `a new learner builds the first unit, starting with its first lesson`() {
        val project = valleyUiState(units, user()).project!!
        assertEquals("u1", project.unitId)
        assertEquals(0, project.completedLessons)
        assertEquals(2, project.totalLessons)
        assertEquals("l1", project.nextLesson?.id)
    }

    @Test
    fun `the project moves to the next unit once the current one is done`() {
        val project = valleyUiState(units, user(completed = setOf("l1", "l2"))).project!!
        assertEquals("u2", project.unitId)
        assertEquals("l3", project.nextLesson?.id)
    }

    @Test
    fun `with every lesson done the valley shows the last project finished`() {
        val project = valleyUiState(units, user(completed = setOf("l1", "l2", "l3"))).project!!
        assertEquals("u2", project.unitId)
        assertEquals(1, project.completedLessons)
        assertNull(project.nextLesson)
    }

    @Test
    fun `daily goal follows the minutes chosen in onboarding`() {
        val pending = valleyUiState(units, user(dailyXp = 20, minutes = 10))
        assertEquals(DailyGoal.REGULAR, pending.dailyGoal)
        assertFalse(pending.dailyGoalReached)

        val reached = valleyUiState(units, user(dailyXp = 35, minutes = 10))
        assertTrue(reached.dailyGoalReached)
        assertEquals(1f, reached.dailyGoalProgress)
    }

    @Test
    fun `an empty catalog has no project`() {
        assertNull(valleyUiState(emptyList(), user()).project)
    }
}
