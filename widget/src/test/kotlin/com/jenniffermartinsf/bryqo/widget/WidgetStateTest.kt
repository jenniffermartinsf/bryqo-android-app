package com.jenniffermartinsf.bryqo.widget

import com.jenniffermartinsf.bryqo.domain.model.OnboardingProfile
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetStateTest {
    private val today = LocalDate.of(2026, 12, 15)
    private val profile =
        OnboardingProfile("Jenni", "learning", "interviews", 10, Instant.parse("2026-11-20T12:00:00Z"))

    private fun state(progress: UserProgress, due: Int = 0) =
        widgetState(UserState(profile = profile, progress = progress), due, today) as WidgetState.Progress

    @Test
    fun `before the onboarding there is nothing to show`() {
        assertEquals(WidgetState.NotStarted, widgetState(UserState(), dueReviews = 3, today = today))
    }

    @Test
    fun `studied today keeps the streak safe and counts toward the goal`() {
        val state = state(UserProgress(streakDays = 3, lastActivityDate = today, dailyXpEarned = 20))
        assertEquals(3, state.streakDays)
        assertFalse(state.streakAtRisk)
        assertEquals(20, state.dailyXp)
        assertEquals(30, state.goalXp)
        assertFalse(state.goalReached)
    }

    @Test
    fun `a new day resets the goal and puts the streak at risk before the app opens`() {
        val state = state(UserProgress(streakDays = 3, lastActivityDate = today.minusDays(1), dailyXpEarned = 40))
        assertEquals(0, state.dailyXp)
        assertTrue(state.streakAtRisk)
        assertEquals(3, state.streakDays)
    }

    @Test
    fun `a missed day without a freeze shows the streak lost`() {
        val progress = UserProgress(streakDays = 5, lastActivityDate = today.minusDays(3), streakFreezeCount = 0)
        assertEquals(0, state(progress).streakDays)
    }

    @Test
    fun `the tap opens the review only when there is one waiting`() {
        val progress = UserProgress(streakDays = 1, lastActivityDate = today, dailyXpEarned = 35)
        assertEquals("bryqo://review", state(progress, due = 2).deepLink)
        assertEquals("bryqo://learn", state(progress, due = 0).deepLink)
        assertTrue(state(progress).goalReached)
        assertEquals(1f, state(progress).goalFraction)
    }
}
