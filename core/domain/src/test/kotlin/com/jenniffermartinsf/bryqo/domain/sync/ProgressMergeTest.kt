package com.jenniffermartinsf.bryqo.domain.sync

import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressMergeTest {
    private val today = LocalDate.of(2026, 12, 11)

    @Test
    fun `numbers keep the highest value and collections are joined`() {
        val local =
            UserState(progress = UserProgress(xp = 120, completedLessonIds = setOf("a"), earnedMaterials = listOf("x")))
        val remote =
            UserState(
                progress = UserProgress(xp = 80, completedLessonIds = setOf("b"), earnedMaterials = listOf("x", "y")),
            )
        val merged = ProgressMerge.merge(local, remote, today).progress
        assertEquals(120, merged.xp)
        assertEquals(setOf("a", "b"), merged.completedLessonIds)
        assertEquals(listOf("x", "y"), merged.earnedMaterials)
    }

    @Test
    fun `study history from both sides is joined`() {
        val local = UserState(progress = UserProgress(activityDates = setOf(today)))
        val remote = UserState(progress = UserProgress(activityDates = setOf(today.minusDays(2))))
        assertEquals(setOf(today.minusDays(2), today), ProgressMerge.merge(local, remote, today).progress.activityDates)
    }

    @Test
    fun `xp per day keeps the highest value of each side`() {
        val yesterday = today.minusDays(1)
        val local = UserState(progress = UserProgress(xpByDate = mapOf(today to 30, yesterday to 5)))
        val remote = UserState(progress = UserProgress(xpByDate = mapOf(today to 20, yesterday to 15)))
        assertEquals(mapOf(today to 30, yesterday to 15), ProgressMerge.merge(local, remote, today).progress.xpByDate)
    }

    @Test
    fun `hearts from the cloud are clamped`() {
        val remote = UserState(progress = UserProgress(hearts = 99))
        assertEquals(5, ProgressMerge.merge(UserState(), remote, today).progress.hearts)
    }

    @Test
    fun `daily xp from the cloud counts only when it is from today`() {
        val local = UserState(progress = UserProgress(dailyXpEarned = 10))
        val fromToday = UserState(progress = UserProgress(dailyXpEarned = 30, lastActivityDate = today))
        val fromYesterday =
            UserState(progress = UserProgress(dailyXpEarned = 30, lastActivityDate = today.minusDays(1)))
        assertEquals(30, ProgressMerge.merge(local, fromToday, today).progress.dailyXpEarned)
        assertEquals(10, ProgressMerge.merge(local, fromYesterday, today).progress.dailyXpEarned)
    }
}
