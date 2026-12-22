package com.jenniffermartinsf.bryqo.domain.learning

import com.jenniffermartinsf.bryqo.core.testing.TestContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LessonUnlockTest {
    private val units = TestContent.units

    @Test
    fun `only the first lesson starts unlocked`() {
        assertEquals(listOf("l1"), LessonUnlock.startableLessonIds(units, emptySet()))
    }

    @Test
    fun `finishing a lesson unlocks the next one in the unit`() {
        assertEquals("l2", LessonUnlock.newlyUnlocked(units, emptySet(), setOf("l1")))
    }

    @Test
    fun `finishing a unit unlocks the first lesson of the next`() {
        assertEquals("l3", LessonUnlock.newlyUnlocked(units, setOf("l1"), setOf("l1", "l2")))
    }

    @Test
    fun `repeating a lesson unlocks nothing`() {
        assertNull(LessonUnlock.newlyUnlocked(units, setOf("l1"), setOf("l1")))
    }

    @Test
    fun `with every unit open the lessons still follow the order inside each one`() {
        assertEquals(listOf("l1", "l3"), LessonUnlock.startableLessonIds(units, emptySet(), allUnitsOpen = true))
    }

    @Test
    fun `finishing a unit reveals nothing new when every unit was already open`() {
        assertNull(LessonUnlock.newlyUnlocked(units, setOf("l1"), setOf("l1", "l2"), allUnitsOpen = true))
    }
}
