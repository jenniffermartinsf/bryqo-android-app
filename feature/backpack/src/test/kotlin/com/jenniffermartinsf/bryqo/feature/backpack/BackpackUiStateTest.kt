package com.jenniffermartinsf.bryqo.feature.backpack

import com.jenniffermartinsf.bryqo.core.testing.MutableClock
import com.jenniffermartinsf.bryqo.core.testing.TestContent
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.model.LessonStep
import com.jenniffermartinsf.bryqo.domain.review.ReviewState
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackpackUiStateTest {
    private val zone = ZoneId.of("America/Sao_Paulo")
    private val clock = MutableClock.at("2026-11-02T10:00:00")

    private val units = listOf(
        LearningUnit(
            "u1",
            "Unidade 1",
            "Primeira",
            listOf(
                TestContent.lesson("l1").let {
                    it.copy(
                        steps =
                        it.steps + LessonStep.Summary("l1-sm", "Resumo 1", "Texto 1"),
                    )
                },
                TestContent.lesson("l2").let {
                    it.copy(
                        steps =
                        it.steps + LessonStep.Summary("l2-sm", "Resumo 2", "Texto 2"),
                    )
                },
            ),
        ),
    )

    private fun review(lessonId: String, next: String, ease: Double = 2.5) = ReviewState(
        lessonId = lessonId,
        easeFactor = ease,
        lastReviewedAt = clock.instant(),
        nextReviewAt = LocalDateTime.parse(next).atZone(zone).toInstant(),
    )

    @Test
    fun `reviews are listed soonest first with the day counted from today`() {
        val state = backpackUiState(
            units,
            setOf("l1", "l2"),
            listOf(review("l2", "2026-11-08T09:00:00"), review("l1", "2026-11-03T09:00:00")),
            clock,
        )
        assertEquals(listOf("l1", "l2"), state.scheduled.map { it.lessonId })
        assertEquals(listOf(1, 6), state.scheduled.map { it.daysUntil })
        assertEquals(LocalDate.of(2026, 11, 3), state.scheduled.first().date)
        assertEquals("Lição l1", state.scheduled.first().lessonTitle)
        assertEquals(0, state.dueCount)
    }

    @Test
    fun `a review whose time has come counts as due`() {
        val state = backpackUiState(units, setOf("l1"), listOf(review("l1", "2026-11-02T08:00:00")), clock)
        assertEquals(1, state.dueCount)
        assertEquals(0, state.scheduled.single().daysUntil)
        assertTrue(state.scheduled.single().isDue)
    }

    @Test
    fun `a review for later today is not due yet`() {
        val state = backpackUiState(units, setOf("l1"), listOf(review("l1", "2026-11-02T20:00:00")), clock)
        assertEquals(0, state.dueCount)
        assertEquals(false, state.scheduled.single().isDue)
    }

    @Test
    fun `reviews of lessons no longer in the catalog are ignored`() {
        val state = backpackUiState(units, emptySet(), listOf(review("gone", "2026-11-01T08:00:00")), clock)
        assertTrue(state.scheduled.isEmpty())
        assertEquals(0, state.dueCount)
    }

    @Test
    fun `notes come only from completed lessons, grouped by unit`() {
        val state = backpackUiState(units, setOf("l1"), emptyList(), clock)
        val notes = state.notes.single()
        assertEquals("u1", notes.unitId)
        assertEquals(listOf(Note("Lição l1", "Resumo 1", "Texto 1")), notes.notes)
        assertTrue(backpackUiState(units, emptySet(), emptyList(), clock).notes.isEmpty())
    }
}
