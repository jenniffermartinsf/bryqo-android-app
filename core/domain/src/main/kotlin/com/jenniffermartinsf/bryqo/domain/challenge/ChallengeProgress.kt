package com.jenniffermartinsf.bryqo.domain.challenge

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** O que a pessoa já fez num desafio. [failures] conta as execuções que não passaram desde a última solução vista. */
data class ChallengeProgress(
    val challengeId: String,
    val failures: Int = 0,
    val solvedAt: Instant? = null,
    val revealedAt: Instant? = null,
) {
    val isSolved: Boolean get() = solvedAt != null

    val canSeeHint: Boolean get() = failures >= HINT_AFTER

    val canSeeSolution: Boolean get() = failures >= SOLUTION_AFTER

    /** Quem viu a solução hoje tenta de novo amanhã, valendo XP: copiar na hora não ensina. */
    fun isResting(today: LocalDate, zone: ZoneId): Boolean =
        !isSolved && revealedAt?.atZone(zone)?.toLocalDate() == today

    companion object {
        const val HINT_AFTER = 2
        const val SOLUTION_AFTER = 4
    }
}
