package com.jenniffermartinsf.bryqo.feature.achievements

import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RankingUiStateTest {
    // 2026-12-13 é um domingo: os amigos de exemplo já estão com o XP da semana inteira.
    private val sunday = LocalDate.of(2026, 12, 13)

    @Test
    fun `the learner is placed by the xp earned this week`() {
        val progress = UserProgress(
            streakDays = 1,
            xp = 500,
            xpByDate = mapOf(sunday to 30, sunday.minusDays(7) to 400),
        )
        val ranking = rankingUiState("Jenni", progress, sunday)

        assertEquals(4, ranking.position)
        assertEquals(listOf("Marina", "Lucas", "Rafael"), ranking.podium.map { it.name })
        val you = ranking.others.first()
        assertTrue(you.isYou)
        assertEquals(30, you.weeklyXp)
        assertEquals(1, you.streakDays)
        assertEquals(listOf(4, 5, 6), ranking.others.map { it.position })
    }

    @Test
    fun `the learner wins a tie and can reach the podium`() {
        val ranking = rankingUiState("Jenni", UserProgress(xpByDate = mapOf(sunday to 240)), sunday)
        assertEquals(1, ranking.position)
        assertTrue(ranking.podium.first().isYou)
    }

    @Test
    fun `friends earn their xp along the week`() {
        val monday = LocalDate.of(2026, 12, 7)
        val ranking = rankingUiState("Jenni", UserProgress(), monday)
        val marina = ranking.entries.first { it.name == "Marina" }
        assertEquals(240 / 7, marina.weeklyXp)
        assertEquals("Aprendiz", ranking.entries.first { it.name == "Camila" }.levelName)
    }
}
