package com.jenniffermartinsf.bryqo.domain.reminder

import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyReminderTest {
    private val zone = ZoneId.of("America/Sao_Paulo")

    private fun at(year: Int, month: Int, day: Int, hour: Int, minute: Int = 0) =
        ZonedDateTime.of(year, month, day, hour, minute, 0, 0, zone)

    @Test
    fun `before seven pm the reminder is today`() {
        assertEquals(Duration.ofHours(4).plusMinutes(30), DailyReminder.delayUntilNext(at(2026, 12, 13, 14, 30)))
    }

    @Test
    fun `at or after seven pm the reminder moves to tomorrow`() {
        assertEquals(Duration.ofHours(24), DailyReminder.delayUntilNext(at(2026, 12, 13, 19)))
        assertEquals(Duration.ofHours(23), DailyReminder.delayUntilNext(at(2026, 12, 13, 20)))
    }

    @Test
    fun `the next day crosses the end of the month and the year`() {
        // O "dia 32" que o iOS encontrou: depois das 19h de 31/12 o próximo lembrete é 01/01.
        val delay = DailyReminder.delayUntilNext(at(2026, 12, 31, 21))
        assertEquals(at(2027, 1, 1, 19), at(2026, 12, 31, 21).plus(delay))
    }

    @Test
    fun `only a streak not yet kept today is worth a notification`() {
        val today = LocalDate.of(2026, 12, 13)
        assertTrue(
            DailyReminder.shouldNotify(UserProgress(streakDays = 3, lastActivityDate = today.minusDays(1)), today),
        )
        assertFalse(DailyReminder.shouldNotify(UserProgress(streakDays = 3, lastActivityDate = today), today))
        assertFalse(DailyReminder.shouldNotify(UserProgress(), today))
    }
}
