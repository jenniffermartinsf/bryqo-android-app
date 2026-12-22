package com.jenniffermartinsf.bryqo.domain.practice

import java.time.ZoneId

/**
 * Um nível firma com [CORRECT_ANSWERS] acertos nele, em pelo menos [DISTINCT_DAYS] dias: acertar tudo
 * de uma vez mostra memória recente, não base. Os níveis firmam em ordem.
 */
object MasteryRules {
    const val CORRECT_ANSWERS = 3
    const val DISTINCT_DAYS = 2

    /** O maior nível já firmado com estas respostas; `null` se nenhum. */
    fun levelReached(answers: List<PracticeAnswer>, zone: ZoneId): MasteryLevel? = MasteryLevel.entries
        .takeWhile { level ->
            val correct = answers.filter { it.level == level && it.correct }
            correct.size >= CORRECT_ANSWERS &&
                correct.distinctBy { it.answeredAt.atZone(zone).toLocalDate() }.size >= DISTINCT_DAYS
        }
        .lastOrNull()

    /** A firmeza não desce: o maior dos dois lados vale. */
    fun merge(local: Map<String, MasteryLevel>, remote: Map<String, MasteryLevel>): Map<String, MasteryLevel> =
        (local.keys + remote.keys).associateWith { id ->
            listOfNotNull(local[id], remote[id]).maxBy(MasteryLevel::number)
        }
}
