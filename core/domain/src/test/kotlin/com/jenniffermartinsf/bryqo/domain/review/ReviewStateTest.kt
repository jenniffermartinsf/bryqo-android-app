package com.jenniffermartinsf.bryqo.domain.review

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class ReviewStateTest {
    private fun strength(ease: Double) = ReviewState(
        lessonId = "l1",
        easeFactor = ease,
        lastReviewedAt = Instant.EPOCH,
        nextReviewAt = Instant.EPOCH,
    ).memoryStrength

    @Test
    fun `memory strength maps the SM-2 ease factor to a percentage`() {
        assertEquals(listOf(100, 100, 50, 0), listOf(2.8, 2.5, 1.9, 1.3).map(::strength))
    }
}
