package com.jenniffermartinsf.bryqo.feature.achievements

import com.jenniffermartinsf.bryqo.domain.gamification.GamificationRules
import com.jenniffermartinsf.bryqo.domain.model.Level
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** A liga da semana: a posição da pessoa e todos os participantes, do primeiro ao último. */
data class RankingUiState(val position: Int, val entries: List<RankingEntry>) {
    val podium: List<RankingEntry> get() = entries.take(PODIUM_SIZE)
    val others: List<RankingEntry> get() = entries.drop(PODIUM_SIZE)

    companion object {
        const val PODIUM_SIZE = 3
    }
}

data class RankingEntry(
    val position: Int,
    val name: String,
    val weeklyXp: Int,
    val isYou: Boolean,
    /** Sequência da pessoa; `null` para os amigos. */
    val streakDays: Int?,
    /** Nome do nível dos amigos; `null` para a pessoa. */
    val levelName: String?,
)

/**
 * Amigos de exemplo da Liga do Vale, até existir uma conta na nuvem para buscar os amigos de verdade.
 * O XP de cada um cresce ao longo da semana e chega ao total no domingo, como o de quem estuda todo dia.
 */
internal object SampleLeague {
    data class Friend(val name: String, val weekTotalXp: Int, val totalXp: Int)

    val friends = listOf(
        Friend("Marina", weekTotalXp = 240, totalXp = 820),
        Friend("Lucas", weekTotalXp = 185, totalXp = 460),
        Friend("Rafael", weekTotalXp = 120, totalXp = 310),
        Friend("Camila", weekTotalXp = 25, totalXp = 60),
        Friend("Thiago", weekTotalXp = 15, totalXp = 40),
    )

    fun xpOn(friend: Friend, today: LocalDate): Int {
        val daysIn = ChronoUnit.DAYS.between(GamificationRules.weekStart(today), today) + 1
        return (friend.weekTotalXp * daysIn / DAYS_IN_WEEK).toInt()
    }

    private const val DAYS_IN_WEEK = 7
}

/** Monta a liga com o XP da semana da pessoa. Num empate, a pessoa fica à frente. */
internal fun rankingUiState(displayName: String, progress: UserProgress, today: LocalDate): RankingUiState {
    val you = RankingEntry(
        position = 0,
        name = displayName,
        weeklyXp = GamificationRules.xpThisWeek(progress, today),
        isYou = true,
        streakDays = progress.streakDays,
        levelName = null,
    )
    val friends = SampleLeague.friends.map { friend ->
        RankingEntry(
            position = 0,
            name = friend.name,
            weeklyXp = SampleLeague.xpOn(friend, today),
            isYou = false,
            streakDays = null,
            levelName = Level.forXp(friend.totalXp).name,
        )
    }
    val entries = (listOf(you) + friends)
        .sortedByDescending { it.weeklyXp }
        .mapIndexed { index, entry -> entry.copy(position = index + 1) }
    return RankingUiState(position = entries.first { it.isYou }.position, entries = entries)
}
