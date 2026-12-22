package com.jenniffermartinsf.bryqo.domain.practice

import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel.APPLY
import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel.INTERVIEW
import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel.UNDERSTAND
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MasteryRulesTest {
    private val zone = ZoneId.of("America/Sao_Paulo")

    private fun answers(level: MasteryLevel, vararg times: String, correct: Boolean = true) = times.map {
        PracticeAnswer("q", "l1", level, correct, LocalDateTime.parse(it).atZone(zone).toInstant())
    }

    private val understood = answers(UNDERSTAND, "2026-12-20T10:00", "2026-12-20T10:01", "2026-12-21T10:00")

    @Test
    fun `three right answers on two days make a level firm`() {
        assertEquals(UNDERSTAND, MasteryRules.levelReached(understood, zone))
    }

    @Test
    fun `one day alone or a wrong answer is not enough`() {
        val sameDay = answers(UNDERSTAND, "2026-12-20T10:00", "2026-12-20T10:01", "2026-12-20T23:59")
        assertNull(MasteryRules.levelReached(sameDay, zone))
        val oneWrong = understood.take(2) + answers(UNDERSTAND, "2026-12-21T10:00", correct = false)
        assertNull(MasteryRules.levelReached(oneWrong, zone))
    }

    @Test
    fun `the day is the one of the person and not of UTC`() {
        // 23h e 1h em São Paulo caem no mesmo dia em UTC.
        val aroundMidnight = answers(UNDERSTAND, "2026-12-20T23:00", "2026-12-20T23:10", "2026-12-21T01:00")
        assertEquals(UNDERSTAND, MasteryRules.levelReached(aroundMidnight, zone))
    }

    @Test
    fun `levels become firm in order`() {
        val applied = answers(APPLY, "2026-12-20T10:00", "2026-12-21T10:00", "2026-12-22T10:00")
        assertNull(MasteryRules.levelReached(applied, zone))
        assertEquals(APPLY, MasteryRules.levelReached(understood + applied, zone))
    }

    @Test
    fun `merging keeps the highest level of each side`() {
        val merged = MasteryRules.merge(
            mapOf("l1" to APPLY, "l2" to UNDERSTAND),
            mapOf("l1" to UNDERSTAND, "l3" to INTERVIEW),
        )
        assertEquals(mapOf("l1" to APPLY, "l2" to UNDERSTAND, "l3" to INTERVIEW), merged)
    }
}
