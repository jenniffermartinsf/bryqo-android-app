package com.jenniffermartinsf.bryqo.core.scene

import com.jenniffermartinsf.bryqo.core.testing.TestContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValleyProjectTest {
    @Test
    fun `the work names take the right preposition`() {
        assertEquals("à Grande Barragem", withPreposition("A Grande Barragem"))
        assertEquals("ao Farol", withPreposition("O Farol"))
        assertEquals("ao vale", withPreposition("O vale"))
    }

    @Test
    fun `the work of a lesson counts what is done in its own unit`() {
        val before = ValleyProject.containing("l2", TestContent.units, setOf("l1"))
        assertEquals(50, before?.percent)
        assertEquals("l2", before?.nextLesson?.id)

        val after = ValleyProject.containing("l2", TestContent.units, setOf("l1", "l2"))
        assertEquals(100, after?.percent)
        assertNull(after?.nextLesson)
    }

    @Test
    fun `a lesson that left the catalog has no work`() {
        assertNull(ValleyProject.containing("sumiu", TestContent.units, emptySet()))
    }
}
