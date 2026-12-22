package com.jenniffermartinsf.bryqo.feature.review

import com.jenniffermartinsf.bryqo.core.testing.MutableClock
import com.jenniffermartinsf.bryqo.core.testing.TestContent
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.review.ReviewState
import java.time.Instant
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewAgendaTest {
    private val clock = MutableClock.at("2026-12-15T10:00:00")
    private val units = listOf(
        TestContent.units.first().copy(lessons = (1..6).map { TestContent.lesson("l$it") }),
    )

    private fun at(dateTime: String): Instant = LocalDateTime.parse(dateTime).atZone(clock.zone).toInstant()

    private fun review(lessonId: String, dueAt: String) =
        ReviewState(lessonId = lessonId, lastReviewedAt = Instant.EPOCH, nextReviewAt = at(dueAt))

    private fun state(vararg reviews: ReviewState, content: List<LearningUnit> = units) =
        reviewUiState(content, reviews.toList(), lessonsWithQuestions = setOf("l1"), clock)

    @Test
    fun `reviews are grouped by day, the closest first`() {
        val agenda = state(
            review("l6", "2026-12-22T09:00:00"),
            review("l5", "2026-12-21T09:00:00"),
            review("l4", "2026-12-16T00:10:00"),
            review("l3", "2026-12-15T20:00:00"),
            review("l2", "2026-12-15T09:00:00"),
            review("l1", "2026-12-13T09:00:00"),
        ).agenda
        val sections = agenda.filterIsInstance<AgendaItem.Header>().associate { it.section to it.count }
        assertEquals(
            listOf(
                AgendaSection.NOW to 2,
                AgendaSection.LATER_TODAY to 1,
                AgendaSection.TOMORROW to 1,
                AgendaSection.THIS_WEEK to 1,
                AgendaSection.LATER to 1,
            ),
            sections.toList(),
        )
        val rows = agenda.filterIsInstance<AgendaItem.Review>()
        assertEquals(listOf("l1", "l2", "l3", "l4", "l5", "l6"), rows.map { it.lessonId })
        assertEquals(listOf(-2, 0, 0, 1, 6, 7), rows.map { it.daysUntil })
        assertTrue(agenda.first() is AgendaItem.Header)
    }

    @Test
    fun `the summary adds up what is due and starts with the oldest`() {
        val summary = state(
            review("l2", "2026-12-15T09:00:00"),
            review("l1", "2026-12-13T09:00:00"),
            review("l3", "2026-12-16T09:00:00"),
        ).summary
        assertEquals(ReviewSummary.Due(count = 2, minutes = 6, maxXp = 10, firstLessonId = "l1"), summary)
    }

    @Test
    fun `with nothing due the summary tells the next one`() {
        val summary = state(review("l2", "2026-12-20T09:00:00"), review("l1", "2026-12-16T09:00:00")).summary
        assertEquals("l1", (summary as ReviewSummary.UpToDate).next.lessonId)
    }

    @Test
    fun `lessons that left the catalog are ignored`() {
        val state = state(review("sumiu", "2026-12-13T09:00:00"))
        assertEquals(ReviewSummary.Empty, state.summary)
        assertTrue(state.agenda.isEmpty())
    }
}
