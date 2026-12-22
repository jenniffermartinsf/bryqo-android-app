package com.jenniffermartinsf.bryqo.domain.gamification

import com.jenniffermartinsf.bryqo.core.testing.TestContent
import com.jenniffermartinsf.bryqo.domain.model.Level
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GamificationRulesTest {
    private val today = LocalDate.of(2026, 12, 11)
    private val now = Instant.parse("2026-12-11T15:00:00Z")
    private val lesson = TestContent.lesson("l1", xp = 20)

    // Sequência

    @Test
    fun `first lesson starts a streak of one`() {
        val outcome = GamificationRules.completeLesson(UserProgress(), lesson, 0, today, now)
        assertEquals(1, outcome.progress.streakDays)
        assertEquals(today, outcome.progress.lastActivityDate)
    }

    @Test
    fun `a lesson the day after grows the streak`() {
        val progress = UserProgress(streakDays = 6, lastActivityDate = today.minusDays(1))
        val outcome = GamificationRules.completeLesson(progress, lesson, 0, today, now)
        assertEquals(7, outcome.progress.streakDays)
        assertEquals(7, outcome.streakMilestone)
    }

    @Test
    fun `a second lesson on the same day keeps the streak`() {
        val progress = UserProgress(streakDays = 3, lastActivityDate = today)
        val outcome = GamificationRules.completeLesson(progress, lesson, 0, today, now)
        assertEquals(3, outcome.progress.streakDays)
        assertNull(outcome.streakMilestone)
    }

    @Test
    fun `each lesson day is kept in the study history`() {
        val earlier = today.minusDays(4)
        val progress = UserProgress(activityDates = setOf(earlier), lastActivityDate = earlier, streakDays = 1)
        val first = GamificationRules.completeLesson(progress, lesson, 0, today, now).progress
        assertEquals(setOf(earlier, today), first.activityDates)

        val second = GamificationRules.completeLesson(first, TestContent.lesson("l2"), 0, today, now).progress
        assertEquals(setOf(earlier, today), second.activityDates)
    }

    @Test
    fun `a day covered by a freeze is not a study day`() {
        val progress = UserProgress(streakDays = 5, streakFreezeCount = 1, lastActivityDate = today.minusDays(3))
        assertEquals(emptySet<LocalDate>(), GamificationRules.applyStreakDecay(progress, today).activityDates)
    }

    @Test
    fun `a missed day uses a freeze instead of resetting`() {
        val progress = UserProgress(streakDays = 5, streakFreezeCount = 1, lastActivityDate = today.minusDays(3))
        val decayed = GamificationRules.applyStreakDecay(progress, today)
        assertEquals(5, decayed.streakDays)
        assertEquals(0, decayed.streakFreezeCount)
        assertEquals(today.minusDays(1), decayed.lastActivityDate)
    }

    @Test
    fun `a missed day without freezes resets the streak`() {
        val progress = UserProgress(streakDays = 5, streakFreezeCount = 0, lastActivityDate = today.minusDays(2))
        assertEquals(0, GamificationRules.applyStreakDecay(progress, today).streakDays)
    }

    @Test
    fun `studying yesterday is not a missed day`() {
        val progress = UserProgress(streakDays = 5, lastActivityDate = today.minusDays(1))
        assertEquals(progress, GamificationRules.applyStreakDecay(progress, today))
    }

    @Test
    fun `streak decay works across a month and leap day`() {
        val march1 = LocalDate.of(2028, 3, 1)
        val progress = UserProgress(streakDays = 2, streakFreezeCount = 0, lastActivityDate = LocalDate.of(2028, 2, 29))
        assertEquals(progress, GamificationRules.applyStreakDecay(progress, march1))
    }

    @Test
    fun `streak is at risk when today has no study yet`() {
        val progress = UserProgress(streakDays = 2, lastActivityDate = today.minusDays(1))
        assertTrue(GamificationRules.isStreakAtRisk(progress, today))
        assertFalse(GamificationRules.isStreakAtRisk(progress.copy(lastActivityDate = today), today))
    }

    // Corações

    @Test
    fun `hearts regenerate one every thirty minutes`() {
        val progress = UserProgress(hearts = 2, heartsUpdatedAt = now)
        val later = now.plus(Duration.ofMinutes(65))
        val regenerated = GamificationRules.applyHeartRegeneration(progress, later)
        assertEquals(4, regenerated.hearts)
        assertEquals(now.plus(Duration.ofMinutes(60)), regenerated.heartsUpdatedAt)
    }

    @Test
    fun `hearts never regenerate past five`() {
        val progress = UserProgress(hearts = 4, heartsUpdatedAt = now)
        assertEquals(5, GamificationRules.applyHeartRegeneration(progress, now.plus(Duration.ofHours(10))).hearts)
    }

    @Test
    fun `losing several hearts takes them at once`() {
        val progress = GamificationRules.loseHearts(UserProgress(hearts = 5), 3, now)
        assertEquals(2, progress.hearts)
        assertEquals(now, progress.heartsUpdatedAt)
        assertEquals(0, GamificationRules.loseHearts(progress, 10, now).hearts)
    }

    @Test
    fun `a perfect lesson gives a heart back and a lesson with mistakes costs one`() {
        val perfect = GamificationRules.completeLesson(UserProgress(hearts = 3), lesson, 0, today, now)
        assertEquals(4, perfect.progress.hearts)
        assertEquals(1, perfect.progress.perfectLessonCount)

        val withMistakes = GamificationRules.completeLesson(UserProgress(hearts = 3), lesson, 2, today, now)
        assertEquals(2, withMistakes.progress.hearts)
    }

    // XP, meta diária e conquistas

    @Test
    fun `a lesson adds xp, daily xp and its material`() {
        val progress = GamificationRules.completeLesson(UserProgress(), lesson, 0, today, now).progress
        assertEquals(20, progress.xp)
        assertEquals(20, progress.dailyXpEarned)
        assertEquals(listOf(lesson.materialReward), progress.earnedMaterials)
        assertTrue("first_lesson" in progress.earnedAchievementIds)
        assertTrue("perfect" in progress.earnedAchievementIds)
    }

    @Test
    fun `repeating a completed lesson changes nothing`() {
        val done = GamificationRules.completeLesson(UserProgress(), lesson, 0, today, now).progress
        assertEquals(done, GamificationRules.completeLesson(done, lesson, 0, today, now).progress)
    }

    @Test
    fun `the daily goal resets on a new day`() {
        val progress = UserProgress(dailyXpEarned = 40, lastActivityDate = today.minusDays(1))
        assertEquals(0, GamificationRules.startNewDayIfNeeded(progress, today).dailyXpEarned)
        assertEquals(40, GamificationRules.startNewDayIfNeeded(progress, today.minusDays(1)).dailyXpEarned)
    }

    @Test
    fun `the first lesson of a new day counts toward today only`() {
        val progress = UserProgress(dailyXpEarned = 40, streakDays = 1, lastActivityDate = today.minusDays(1))
        assertEquals(20, GamificationRules.completeLesson(progress, lesson, 0, today, now).progress.dailyXpEarned)
    }

    @Test
    fun `only a review without mistakes gives xp`() {
        assertEquals(5, GamificationRules.completeReview(UserProgress(), 0, today).xp)
        assertEquals(0, GamificationRules.completeReview(UserProgress(), 1, today).xp)
    }

    // XP da semana (2026-12-11 é uma sexta; a semana começa na segunda, 2026-12-07)

    @Test
    fun `lessons and reviews add their xp to the day`() {
        val afterLesson = GamificationRules.completeLesson(UserProgress(), lesson, 0, today, now).progress
        val afterReview = GamificationRules.completeReview(afterLesson, 0, today)
        assertEquals(mapOf(today to 25), afterReview.xpByDate)
    }

    @Test
    fun `levels follow the thresholds`() {
        assertEquals(1, Level.forXp(0).number)
        assertEquals(2, Level.forXp(100).number)
        assertEquals("Desenvolvedor", Level.forXp(250).name)
        assertEquals(0.5, Level.forXp(175).progress, 0.0001)
        assertEquals(10, Level.forXp(50_000).number)
    }

    @Test
    fun `reviews before the first lesson of the day keep adding to the daily goal`() {
        val yesterday = UserProgress(streakDays = 1, lastActivityDate = today.minusDays(1), dailyXpEarned = 40)
        val one = GamificationRules.completeReview(yesterday, 0, today)
        val two = GamificationRules.completeReview(one, 0, today)
        assertEquals(10, two.dailyXpEarned)
        assertEquals(10, GamificationRules.startNewDayIfNeeded(two, today).dailyXpEarned)
        assertEquals(30, GamificationRules.completeLesson(two, lesson, 0, today, now).progress.dailyXpEarned)
    }
}
