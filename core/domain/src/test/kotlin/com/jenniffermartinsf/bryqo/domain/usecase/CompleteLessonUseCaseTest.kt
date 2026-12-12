package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.core.testing.FakeCloudBackup
import com.jenniffermartinsf.bryqo.core.testing.FakeContentRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeProgressRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeReviewRepository
import com.jenniffermartinsf.bryqo.core.testing.MutableClock
import com.jenniffermartinsf.bryqo.core.testing.TestContent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class CompleteLessonUseCaseTest {
    private val progress = FakeProgressRepository()
    private val reviews = FakeReviewRepository()
    private val cloud = FakeCloudBackup()
    private val useCase = CompleteLessonUseCase(
        progressRepository = progress,
        reviewRepository = reviews,
        contentRepository = FakeContentRepository(),
        cloudBackup = cloud,
        clock = MutableClock.at("2026-12-11T10:00:00"),
    )

    @Test
    fun `completing a lesson updates progress, schedules a review and unlocks the next`() = runTest {
        val result = useCase(TestContent.lesson("l1"), mistakeCount = 0)

        assertEquals(20, result.xpEarned)
        assertEquals("l2", result.unlockedLessonId)
        assertEquals(setOf("l1"), progress.state.value.progress.completedLessonIds)
        assertNotNull(reviews.get("l1"))
        assertEquals(listOf("l1" to 0), cloud.lessonProgress)
    }

    @Test
    fun `repeating a lesson earns nothing and unlocks nothing`() = runTest {
        useCase(TestContent.lesson("l1"), mistakeCount = 0)
        val again = useCase(TestContent.lesson("l1"), mistakeCount = 0)

        assertEquals(0, again.xpEarned)
        assertNull(again.unlockedLessonId)
        assertEquals(1, cloud.lessonProgress.size)
    }
}
