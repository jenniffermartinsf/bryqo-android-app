package com.jenniffermartinsf.bryqo.feature.valley

import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DioramaMotionTest {
    @Test
    fun `the dam grows with every lesson and is only complete at the end`() {
        for (total in 1..DAM_STAGES) {
            val stages = (0..total).map { damStage(it, total) }
            assertEquals("$total", 0, stages.first())
            assertEquals("$total", DAM_STAGES, stages.last())
            assertEquals("$total", stages.distinct().sorted(), stages)
        }
        assertEquals(1, damStage(1, 12))
        assertEquals(DAM_STAGES - 1, damStage(11, 12))
        assertEquals(0, damStage(0, 0))
    }

    @Test
    fun `the camera never shows past the edge of the scenery`() {
        // A imagem de fundo sobra 3% de cada lado.
        val farthest = (0..100).maxOf { abs(parallax(groundDistance(it / 100f))) }
        assertTrue("$farthest", farthest <= 0.03f)
        for (tenth in 0..3000) {
            val camera = cameraAt(tenth / 10f)
            assertTrue(abs(camera.x) <= 1f && abs(camera.y) <= 1f)
        }
    }

    @Test
    fun `what is near slides against what is far`() {
        assertTrue(parallax(9.7f) > 0f)
        assertTrue(parallax(40f) < 0f)
        assertEquals(0f, parallax(10.9f), 0.0001f)
        val distances = (0..100).map { groundDistance(it / 100f) }
        assertEquals(distances.sortedDescending(), distances)
    }

    @Test
    fun `the wheel goes through every frame in order`() {
        assertEquals((0..15).toList() + 0, (0..16).map { wheelFrame((it + 0.5f) / 14f, frames = 16) })
    }

    @Test
    fun `the fireflies stay in the scene and take turns glowing`() {
        for (second in 0..120) {
            val fireflies = List(FIREFLY_COUNT) { fireflyAt(it, second.toFloat()) }
            fireflies.forEach { (position, glow) ->
                assertTrue("$position", position.x in 0f..1f && position.y in 0.3f..1f)
                assertTrue(glow in 0f..1f)
            }
            assertTrue(fireflies.any { it.glow > 0.5f })
        }
    }

    @Test
    fun `Brix has the eyes open most of the time`() {
        assertFalse(isBlinking(0f))
        val closed = (0 until 940).count { isBlinking(it / 100f) }
        assertTrue("$closed", closed in 20..60)
    }
}
