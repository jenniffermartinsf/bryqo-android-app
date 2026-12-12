package com.jenniffermartinsf.bryqo.domain.gamification

import org.junit.Assert.assertEquals
import org.junit.Test

class DisplayNameTest {
    @Test
    fun `trims spaces and falls back to the default`() {
        assertEquals("Ana", DisplayName.sanitize("  Ana  "))
        assertEquals(DisplayName.DEFAULT, DisplayName.sanitize("   "))
    }

    @Test
    fun `caps long names at the limit`() {
        assertEquals(DisplayName.MAX_LENGTH, DisplayName.sanitize("a".repeat(100)).length)
    }

    @Test
    fun `never splits an emoji and never passes the code point limit`() {
        val name = DisplayName.sanitize("👩‍💻".repeat(30))
        val codePoints = name.codePointCount(0, name.length)
        org.junit.Assert.assertTrue(codePoints <= DisplayName.MAX_LENGTH)
        // Cada 👩‍💻 tem 3 code points: cabem 13 inteiros.
        assertEquals("👩‍💻".repeat(13), name)
    }
}

class GraphemesTest {
    @Test
    fun `keeps composed emoji, flags and accents whole`() {
        assertEquals(listOf("👩‍💻", "🇧🇷", "👍🏽", "e\u0301", "a"), DisplayName.graphemes("👩‍💻🇧🇷👍🏽éa"))
    }
}
