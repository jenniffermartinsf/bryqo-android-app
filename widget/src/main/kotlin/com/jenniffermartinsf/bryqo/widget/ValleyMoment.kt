package com.jenniffermartinsf.bryqo.widget

import java.time.LocalTime
import kotlin.math.ceil

/**
 * O que a cena do widget mostra agora, sem nada de Android: a barragem cresce com o XP do dia e
 * levanta o Brix, e o céu segue a hora do aparelho.
 */
data class ValleyMoment(
    /** O número gigante: a sequência, ou 1 quando ela ainda vai começar. */
    val number: Int,
    /** Cheio quando o dia já está garantido; vazado enquanto falta estudar hoje. */
    val numberSolid: Boolean,
    /** Troncos prontos, de 0 a [LOGS]. */
    val logs: Int,
    val pose: BrixPose,
    val line: BrixLine,
    /** Hora do dia de 0 a 24, para o céu. */
    val hour: Float,
) {
    /** O toque abre o que a frase pede: a revisão só quando é ela que está sendo oferecida. */
    val deepLink: String get() = if (line == BrixLine.REVIEWS) "bryqo://review" else "bryqo://learn"

    companion object {
        const val LOGS = 4
    }
}

enum class BrixPose { HAPPY, NEUTRAL, WORRIED }

/** A frase do Brix. Uma só por vez: a mais útil para o momento. */
enum class BrixLine { START, DONE, LAST_CALL, REVIEWS, FIRST_LOG, KEEP_BUILDING }

private const val EVENING = 18

fun valleyMoment(state: WidgetState, time: LocalTime): ValleyMoment {
    val hour = time.hour + time.minute / 60f
    if (state !is WidgetState.Progress) {
        return ValleyMoment(1, numberSolid = false, logs = 0, BrixPose.NEUTRAL, BrixLine.START, hour)
    }
    val lastCall = state.streakAtRisk && time.hour >= EVENING
    return ValleyMoment(
        number = state.streakDays.coerceAtLeast(1),
        numberSolid = state.streakDays > 0 && !state.streakAtRisk,
        logs = logsFor(state.goalFraction),
        pose = when {
            lastCall -> BrixPose.WORRIED
            state.goalReached -> BrixPose.HAPPY
            else -> BrixPose.NEUTRAL
        },
        line = when {
            // Vem antes de tudo: revisões dão XP e podem bater a meta, mas só uma lição mantém a sequência.
            lastCall -> BrixLine.LAST_CALL
            state.goalReached -> BrixLine.DONE
            state.dueReviews > 0 -> BrixLine.REVIEWS
            state.dailyXp == 0 -> BrixLine.FIRST_LOG
            else -> BrixLine.KEEP_BUILDING
        },
        hour = hour,
    )
}

/** Qualquer XP já põe um tronco; o último só entra com a meta batida. */
private fun logsFor(fraction: Float): Int = when {
    fraction >= 1f -> ValleyMoment.LOGS
    else -> ceil(fraction * ValleyMoment.LOGS).toInt().coerceAtMost(ValleyMoment.LOGS - 1)
}
