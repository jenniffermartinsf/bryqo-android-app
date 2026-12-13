package com.jenniffermartinsf.bryqo.feature.achievements

import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AchievementsUiStateTest {
    private val today = LocalDate.of(2026, 11, 2)

    @Test
    fun `activity covers 35 days ending today, marking the days studied`() {
        val history = setOf(today.minusDays(40), today.minusDays(20), today.minusDays(1))
        val state = achievementsUiState(UserProgress(streakDays = 1, activityDates = history), today)
        assertEquals(35, state.activity.size)
        assertEquals(today, state.activity.last().date)
        assertTrue(state.activity.last().isToday)
        // O dia de 40 dias atrás fica fora da janela; o resto aparece mesmo com a sequência quebrada.
        assertEquals(
            listOf(today.minusDays(20), today.minusDays(1)),
            state.activity.filter {
                it.active
            }.map { it.date },
        )
    }

    @Test
    fun `a learner who never studied has no active days`() {
        val state = achievementsUiState(UserProgress(), today)
        assertFalse(state.activity.any { it.active })
        assertEquals(1, state.level.number)
    }

    @Test
    fun `unlocked milestones come first and the others show how far they are`() {
        val progress = UserProgress(
            completedLessonIds = setOf("l1", "l2"),
            xp = 30,
            streakDays = 1,
            earnedAchievementIds = setOf("first_lesson"),
        )
        val achievements = achievementsUiState(progress, today).achievements
        assertEquals("first_lesson", achievements.first().achievement.id)
        assertTrue(achievements.first().earned)
        val streak = achievements.single { it.achievement.id == "streak_3" }
        assertEquals(1 to 3, streak.current to streak.target)
        val lessons = achievements.single { it.achievement.id == "lessons_5" }
        assertEquals(2 to 5, lessons.current to lessons.target)
    }

    @Test
    fun `progress never shows more than the target`() {
        val progress = UserProgress(completedLessonIds = (1..12).map { "l$it" }.toSet())
        val first = achievementsUiState(progress, today).achievements.single { it.achievement.id == "first_lesson" }
        assertEquals(1, first.current)
    }
}
