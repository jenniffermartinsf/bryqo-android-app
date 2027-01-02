package com.jenniffermartinsf.bryqo.feature.lesson

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FireworkTest {
    private val brace = Firework.show.first()

    @Test
    fun `a firework waits, climbs, opens and dies out`() {
        assertEquals(FireworkStage.Waiting, brace.stage(0.1f))
        assertTrue(brace.stage(0.4f) is FireworkStage.Climbing)
        val opening = brace.stage(1f) as FireworkStage.Open
        assertTrue(opening.growth in 0.5f..0.99f)
        assertEquals(0f, opening.fade)
        val dying = brace.stage(3f) as FireworkStage.Open
        assertEquals(1f, dying.growth)
        assertTrue(dying.fade in 0.5f..0.99f)
        assertEquals(FireworkStage.Waiting, brace.stage(4f))
    }

    @Test
    fun `the show starts over`() {
        Firework.show.forEach { firework ->
            val first = firework.stage(6.5f)
            val second = firework.stage(6.5f + Firework.SHOW_SECONDS)
            assertEquals(first::class, second::class)
        }
        assertTrue(brace.stage(Firework.SHOW_SECONDS + 1f) is FireworkStage.Open)
    }

    @Test
    fun `the two braces mirror each other and every spark stays within reach`() {
        val (open, close) = Firework.show.take(2)
        assertEquals(open.sparks.map { it.end.copy(x = -it.end.x) }, close.sparks.map { it.end })
        Firework.show.flatMap { it.sparks }.forEach { assertTrue(it.end.getDistance() <= 1.1f) }
    }
}
