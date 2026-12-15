package com.jenniffermartinsf.bryqo.widget

import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValleyMomentTest {
    private val morning = LocalTime.of(9, 0)
    private val evening = LocalTime.of(20, 0)

    private fun progress(days: Int = 3, atRisk: Boolean = false, xp: Int = 0, due: Int = 0) =
        WidgetState.Progress(streakDays = days, streakAtRisk = atRisk, dailyXp = xp, goalXp = 30, dueReviews = due)

    @Test
    fun `any xp lays a log and the last one waits for the goal`() {
        val logs = listOf(0, 1, 15, 29, 30, 80).map { valleyMoment(progress(xp = it), morning).logs }
        assertEquals(listOf(0, 1, 2, 3, 4, 4), logs)
    }

    @Test
    fun `the number is hollow until today is secured`() {
        assertFalse(valleyMoment(progress(atRisk = true), morning).numberSolid)
        assertTrue(valleyMoment(progress(atRisk = false), morning).numberSolid)
    }

    @Test
    fun `a streak that has not started invites to day one`() {
        val moment = valleyMoment(progress(days = 0), morning)
        assertEquals(1, moment.number)
        assertFalse(moment.numberSolid)
        assertEquals(BrixLine.FIRST_LOG, moment.line)
        assertEquals(BrixLine.START, valleyMoment(WidgetState.NotStarted, morning).line)
    }

    @Test
    fun `reviews are offered and the tap opens them`() {
        val moment = valleyMoment(progress(atRisk = true, due = 5), morning)
        assertEquals(BrixLine.REVIEWS, moment.line)
        assertEquals("bryqo://review", moment.deepLink)
        assertEquals("bryqo://learn", valleyMoment(progress(xp = 10), morning).deepLink)
    }

    @Test
    fun `in the evening a streak at risk comes first and opens a lesson`() {
        // Revisões bateram a meta, mas não mantêm a sequência.
        val moment = valleyMoment(progress(atRisk = true, xp = 30, due = 5), evening)
        assertEquals(BrixLine.LAST_CALL, moment.line)
        assertEquals(BrixPose.WORRIED, moment.pose)
        assertEquals("bryqo://learn", moment.deepLink)
    }

    @Test
    fun `a finished dam celebrates`() {
        val moment = valleyMoment(progress(xp = 30), evening)
        assertEquals(BrixLine.DONE, moment.line)
        assertEquals(BrixPose.HAPPY, moment.pose)
    }
}
