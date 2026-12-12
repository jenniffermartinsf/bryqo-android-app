package com.jenniffermartinsf.bryqo.domain.model

data class Achievement(val id: String, val title: String, val description: String, val rarity: Rarity) {
    enum class Rarity { COMMON, RARE, EPIC }
}

object Achievements {
    val all: List<Achievement> = listOf(
        Achievement("first_lesson", "Primeiro Bloco", "Conclua sua primeira lição.", Achievement.Rarity.COMMON),
        Achievement("streak_3", "Em Ritmo", "3 dias consecutivos de estudo.", Achievement.Rarity.COMMON),
        Achievement("streak_7", "Semana Sólida", "7 dias consecutivos de estudo.", Achievement.Rarity.RARE),
        Achievement("lessons_5", "Construtor", "Conclua 5 lições no total.", Achievement.Rarity.COMMON),
        Achievement("lessons_10", "Maratonista", "Conclua 10 lições no total.", Achievement.Rarity.RARE),
        Achievement("xp_100", "Centenário", "Acumule 100 pontos de XP.", Achievement.Rarity.COMMON),
        Achievement("xp_500", "Mestre da XP", "Acumule 500 pontos de XP.", Achievement.Rarity.RARE),
        Achievement("perfect", "Impecável", "Conclua uma lição sem nenhum erro.", Achievement.Rarity.EPIC),
        Achievement("materials_5", "Mochila Cheia", "Colecione 5 materiais no total.", Achievement.Rarity.COMMON),
        Achievement("level_3", "Nível 3", "Alcance o nível 3.", Achievement.Rarity.RARE),
    )
}

/** Meta diária escolhida no onboarding: minutos por dia viram uma meta de XP. */
enum class DailyGoal(val minutes: Int, val xp: Int, val title: String) {
    CASUAL(5, 15, "Casual"),
    REGULAR(10, 30, "Regular"),
    SERIOUS(15, 50, "Sério"),
    INTENSE(20, 75, "Intenso"),
    ;

    companion object {
        fun fromMinutes(minutes: Int?): DailyGoal = when (minutes ?: REGULAR.minutes) {
            5 -> CASUAL
            10 -> REGULAR
            15 -> SERIOUS
            else -> INTENSE
        }
    }
}

/** Nível atual, a partir do XP total. */
data class Level(
    val number: Int,
    val name: String,
    val xpForLevel: Int,
    val xpForNextLevel: Int,
    val progress: Double,
) {
    companion object {
        val thresholds = listOf(0, 100, 250, 500, 1000, 2000, 3500, 5000, 7500, 10000)

        fun forXp(xp: Int): Level {
            val number = thresholds.indexOfLast { xp >= it }.coerceAtLeast(0) + 1
            val current = thresholds[number - 1]
            val next = thresholds.getOrElse(number) { thresholds.last() }
            val total = next - current
            val progress = if (total > 0) ((xp - current).toDouble() / total).coerceAtMost(1.0) else 1.0
            return Level(number, nameFor(number), current, next, progress)
        }

        private fun nameFor(level: Int) = when (level) {
            1 -> "Aprendiz"
            2 -> "Estudante"
            3 -> "Desenvolvedor"
            4 -> "Arquiteto"
            else -> "Engenheiro"
        }
    }
}
