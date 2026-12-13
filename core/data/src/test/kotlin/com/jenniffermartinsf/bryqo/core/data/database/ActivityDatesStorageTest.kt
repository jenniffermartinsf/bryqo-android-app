package com.jenniffermartinsf.bryqo.core.data.database

import com.jenniffermartinsf.bryqo.core.data.database.model.toDomain
import com.jenniffermartinsf.bryqo.core.data.database.model.toEntity
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityDatesStorageTest {
    private val day = LocalDate.of(2026, 12, 12)

    @Test
    fun `the seed covers the streak days ending on the last study day`() {
        assertEquals(setOf(day.minusDays(2), day.minusDays(1), day), seedActivityDates(day, 3))
        assertTrue(seedActivityDates(day, 0).isEmpty())
        assertTrue(seedActivityDates(null, 4).isEmpty())
    }

    @Test
    fun `dates are stored sorted and read back as the same set`() {
        val converters = Converters()
        val json = converters.dateSetToJson(setOf(day, day.minusDays(5)))
        assertEquals("""["2026-12-07","2026-12-12"]""", json)
        assertEquals(setOf(day, day.minusDays(5)), converters.jsonToDateSet(json))
    }

    @Test
    fun `the history survives the round trip through the entity`() {
        val state = UserState(progress = UserProgress(activityDates = setOf(day), xpByDate = mapOf(day to 30)))
        val progress = state.toEntity().toDomain().progress
        assertEquals(setOf(day), progress.activityDates)
        assertEquals(mapOf(day to 30), progress.xpByDate)
    }

    @Test
    fun `xp per day is stored sorted by date and read back`() {
        val converters = Converters()
        val json = converters.dateMapToJson(mapOf(day to 30, day.minusDays(1) to 5))
        assertEquals("""{"2026-12-11":5,"2026-12-12":30}""", json)
        assertEquals(mapOf(day to 30, day.minusDays(1) to 5), converters.jsonToDateMap(json))
    }
}
