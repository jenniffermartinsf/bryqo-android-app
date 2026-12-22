package com.jenniffermartinsf.bryqo.domain.learning

import com.jenniffermartinsf.bryqo.core.testing.TestContent
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.model.Track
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

    private val ai = Track("ia", "IA", "")
    private val withTracks = units + listOf(
        LearningUnit("ai1", "IA 1", "", listOf(TestContent.lesson("a1")), ai),
        LearningUnit("ai2", "IA 2", "", listOf(TestContent.lesson("a2")), ai),
    )

    @Test
    fun `another track opens after the first base unit and does not wait for the whole base`() {
        assertEquals(2, LessonUnlock.lessonsToOpenTrack(withTracks, "ia", emptySet()))
        assertEquals(1, LessonUnlock.lessonsToOpenTrack(withTracks, "ia", setOf("l1")))
        assertEquals(listOf("l2"), LessonUnlock.startableLessonIds(withTracks, setOf("l1")))
        assertEquals(listOf("l3", "a1"), LessonUnlock.startableLessonIds(withTracks, setOf("l1", "l2")))
    }

    @Test
    fun `each track unlocks its own units in order`() {
        val completed = setOf("l1", "l2", "a1")
        assertEquals(listOf("l3", "a2"), LessonUnlock.startableLessonIds(withTracks, completed))
        assertEquals("a2", LessonUnlock.newlyUnlocked(withTracks, setOf("l1", "l2"), completed))
    }

    @Test
    fun `a locked or missing choice falls back to the base`() {
        assertEquals("ia", LessonUnlock.currentTrackId(withTracks, "ia", setOf("l1", "l2")))
        assertEquals(Track.Base.id, LessonUnlock.currentTrackId(withTracks, "ia", setOf("l1")))
        assertEquals(Track.Base.id, LessonUnlock.currentTrackId(withTracks, "sumiu", emptySet()))
        assertNull(LessonUnlock.currentTrackId(emptyList(), "ia", emptySet()))
    }

    @Test
    fun `the base and every track for experienced people are always open`() {
        assertEquals(0, LessonUnlock.lessonsToOpenTrack(withTracks, Track.Base.id, emptySet()))
        assertEquals(0, LessonUnlock.lessonsToOpenTrack(withTracks, "ia", emptySet(), allUnitsOpen = true))
    }
}
