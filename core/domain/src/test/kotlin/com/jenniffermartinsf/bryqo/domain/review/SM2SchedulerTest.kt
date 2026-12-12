package com.jenniffermartinsf.bryqo.domain.review

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class SM2SchedulerTest {
    private val zone = ZoneId.of("America/Sao_Paulo")
    private val now = Instant.parse("2026-12-11T15:00:00Z")

    @Test
    fun `mistakes map to quality grades`() {
        assertEquals(5, SM2Scheduler.quality(0))
        assertEquals(4, SM2Scheduler.quality(1))
        assertEquals(3, SM2Scheduler.quality(2))
        assertEquals(2, SM2Scheduler.quality(3))
        assertEquals(2, SM2Scheduler.quality(10))
    }

    @Test
    fun `intervals grow 1, 6, then by the ease factor`() {
        val first = SM2Scheduler.schedule(5, "l1", null, now, zone)
        assertEquals(1, first.intervalDays)
        assertEquals(1, first.repetitions)

        val second = SM2Scheduler.schedule(5, "l1", first, now, zone)
        assertEquals(6, second.intervalDays)

        val third = SM2Scheduler.schedule(5, "l1", second, now, zone)
        assertEquals(Math.round(6 * second.easeFactor).toInt(), third.intervalDays)
        assertEquals(3, third.repetitions)
    }

    @Test
    fun `a lapse resets repetitions and brings the lesson back tomorrow`() {
        val learned = SM2Scheduler.schedule(5, "l1", SM2Scheduler.schedule(5, "l1", null, now, zone), now, zone)
        val lapse = SM2Scheduler.schedule(2, "l1", learned, now, zone)
        assertEquals(0, lapse.repetitions)
        assertEquals(1, lapse.intervalDays)
        assertEquals(now.atZone(zone).plusDays(1).toInstant(), lapse.nextReviewAt)
    }

    @Test
    fun `ease factor never drops below the floor`() {
        var state: ReviewState? = null
        repeat(20) { state = SM2Scheduler.schedule(0, "l1", state, now, zone) }
        assertEquals(SM2Scheduler.MIN_EASE, state!!.easeFactor, 0.0001)
    }

    @Test
    fun `a perfect review raises the ease factor`() {
        val state = SM2Scheduler.schedule(5, "l1", null, now, zone)
        assertTrue(state.easeFactor > SM2Scheduler.DEFAULT_EASE)
    }

    @Test
    fun `due means next review is now or earlier`() {
        val state = SM2Scheduler.schedule(5, "l1", null, now, zone)
        assertTrue(!state.isDue(now))
        assertTrue(state.isDue(state.nextReviewAt))
    }
}
