package com.jenniffermartinsf.bryqo.core.designsystem.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RiverGeometryTest {
    private fun river(stops: Int, width: Float = 390f, height: Float = 200f) =
        RiverGeometry(width, height, stops, density = 1f)

    @Test
    fun `the stops are centred and keep away from the edges`() {
        val river = river(stops = 5)
        assertEquals(390f / 2, river.stop(2f).x, 0.01f)
        assertTrue(river.stop(0f).x >= 48f - 0.01f)
        assertTrue(river.stop(4f).x <= 390f - 48f + 0.01f)
    }

    @Test
    fun `few stops do not spread over a wide screen`() {
        assertEquals(130f, river(stops = 2, width = 1200f).gap, 0.01f)
    }

    @Test
    fun `a single stop stays in the middle and every stop is on the drawing`() {
        assertEquals(195f, river(stops = 1).stop(0f).x, 0.01f)
        val river = river(stops = 6)
        repeat(6) { assertTrue(river.stop(it.toFloat()).y in 0f..200f) }
    }
}
