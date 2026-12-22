package com.jenniffermartinsf.bryqo.feature.valley

import com.jenniffermartinsf.bryqo.core.testing.TestContent
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.model.OnboardingProfile
import com.jenniffermartinsf.bryqo.domain.model.Track
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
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
    fun `the project follows the track chosen in the learn tab`() {
        val withAi = units + LearningUnit("ai1", "IA 1", "", listOf(TestContent.lesson("a1")), Track("ia", "IA", ""))
        fun projectOf(vararg completed: String) = valleyUiState(withAi, user(completed.toSet()), "ia").project!!.unitId

        assertEquals("a trilha ainda está fechada", "u1", projectOf("l1"))
        assertEquals("ai1", projectOf("l1", "l2"))
        assertEquals("terminou a trilha, volta para a base", "u2", projectOf("l1", "l2", "a1"))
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

    private fun foundations(completed: Set<String>, mastery: Map<String, MasteryLevel> = emptyMap()) = foundations(
        units = units,
        completedLessonIds = completed,
        lessonsWithQuestions = setOf("l1", "l2"),
        mastery = mastery,
        dueLessonIds = setOf("l2"),
    )

    @Test
    fun `a foundation shows up with the first lesson and counts the firm levels`() {
        assertTrue(foundations(completed = emptySet()).isEmpty())
        val mastery = mapOf("l1" to MasteryLevel.APPLY, "l2" to MasteryLevel.UNDERSTAND)
        val foundation = foundations(completed = setOf("l1"), mastery = mastery).single()
        assertEquals(listOf(3, 6), listOf(foundation.firmLevels, foundation.totalLevels))
        assertEquals(0.5f, foundation.progress)
        assertTrue(foundation.needsReinforcement)
    }

    @Test
    fun `a unit without questions has no foundation to show`() {
        assertEquals(listOf("u1"), foundations(completed = setOf("l1", "l2", "l3")).map { it.unitId })
    }
}
