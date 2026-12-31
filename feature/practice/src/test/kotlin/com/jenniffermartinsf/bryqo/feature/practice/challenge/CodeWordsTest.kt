package com.jenniffermartinsf.bryqo.feature.practice.challenge

import org.junit.Assert.assertEquals
import org.junit.Test

class CodeWordsTest {
    @Test
    fun `a line breaks after each space and loses nothing`() {
        val words = codeWords("se número % 2 == ").map { it.text }
        assertEquals(listOf("se\u00A0", "número\u00A0", "%\u00A0", "2\u00A0", "==\u00A0"), words)
    }

    @Test
    fun `the words keep the colors of the language`() {
        val (keyword, name) = codeWords("devolva total")
        assertEquals(1, keyword.spanStyles.size)
        assertEquals(0, name.spanStyles.size)
    }
}
