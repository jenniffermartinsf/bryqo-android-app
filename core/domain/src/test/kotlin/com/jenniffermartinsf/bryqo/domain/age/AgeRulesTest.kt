package com.jenniffermartinsf.bryqo.domain.age

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AgeRulesTest {
    private val today = LocalDate.of(2026, 12, 22)

    @Test
    fun `whoever turns 18 today is already an adult, and tomorrow is not`() {
        assertTrue(AgeRules.isAdult(LocalDate.of(2008, 12, 22), today))
        assertFalse(AgeRules.isAdult(LocalDate.of(2008, 12, 23), today))
    }

    @Test
    fun `day, month and year are read in the Brazilian order`() {
        assertEquals(LocalDate.of(2001, 5, 3), AgeRules.parseBirthDate("03052001", today))
        assertEquals(LocalDate.of(2004, 2, 29), AgeRules.parseBirthDate("29022004", today))
    }

    @Test
    fun `dates that do not exist or cannot be a birth are refused`() {
        listOf("", "0305200", "31022001", "29022005", "00012001", "01132001", "23122026", "01011800", "aa052001")
            .forEach { assertNull(it, AgeRules.parseBirthDate(it, today)) }
    }
}
