package com.jenniffermartinsf.bryqo.domain.algorithms

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BinarySearchEngineTest {
    private val array = listOf(2, 5, 8, 12, 16, 23, 38, 56, 72, 91)

    @Test
    fun `mid is the middle of the window`() {
        val state = BinarySearchState(array, target = 23)
        assertEquals(4, state.mid)
        assertEquals(16, state.midValue)
    }

    @Test
    fun `correct choice compares target with the middle`() {
        assertEquals(BinarySearchChoice.HIGHER, BinarySearchEngine.correctChoice(BinarySearchState(array, 23)))
        assertEquals(BinarySearchChoice.LOWER, BinarySearchEngine.correctChoice(BinarySearchState(array, 5)))
        assertEquals(BinarySearchChoice.EQUAL, BinarySearchEngine.correctChoice(BinarySearchState(array, 16)))
    }

    @Test
    fun `following the correct choices finds the target`() {
        var state = BinarySearchState(array, target = 72)
        while (!state.isFinished) state = BinarySearchEngine.apply(BinarySearchEngine.correctChoice(state)!!, state)
        assertTrue(state.found)
        assertEquals(72, state.midValue)
        assertTrue(state.stepsTaken <= 4)
    }

    @Test
    fun `a missing target exhausts the window`() {
        var state = BinarySearchState(array, target = 40)
        while (!state.isFinished) state = BinarySearchEngine.apply(BinarySearchEngine.correctChoice(state)!!, state)
        assertTrue(state.exhausted)
        assertNull(BinarySearchEngine.correctChoice(state))
    }

    @Test
    fun `an empty array starts exhausted`() {
        assertTrue(BinarySearchState(emptyList(), target = 1).isFinished)
    }
}
