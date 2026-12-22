package com.jenniffermartinsf.bryqo.feature.onboarding

import com.jenniffermartinsf.bryqo.domain.algorithms.BinarySearchChoice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NumberGuessTest {
    @Test
    fun `any number from 1 to 100 is found in at most 7 guesses`() {
        val attempts = (1..100).map { secret ->
            var game = NumberGuess()
            while (!game.isFound) {
                game = game.answer(
                    when {
                        secret < game.guess!! -> BinarySearchChoice.LOWER
                        secret > game.guess!! -> BinarySearchChoice.HIGHER
                        else -> BinarySearchChoice.EQUAL
                    },
                )
            }
            assertEquals(secret, game.guess)
            game.attempts
        }
        assertEquals(7, attempts.max())
    }

    @Test
    fun `contradictory answers end the game instead of guessing forever`() {
        var game = NumberGuess()
        repeat(20) { game = game.answer(BinarySearchChoice.LOWER) }
        assertTrue(game.isContradictory)
        assertNull(game.guess)
        assertTrue(game.range.isEmpty())
        assertEquals(6, game.attempts)
    }

    @Test
    fun `the longest game shows the options being halved`() {
        assertTrue(NumberGuess.LONGEST.isFound)
        assertEquals(listOf(100, 50, 25, 12, 6, 3, 1), NumberGuess.LONGEST.optionsPerGuess)
    }
}
