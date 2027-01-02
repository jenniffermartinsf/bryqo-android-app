package com.jenniffermartinsf.bryqo.feature.lesson

import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * Um fogo de artifício da festa: um risco sobe, abre em faíscas e some devagar. Lugares e tamanhos são
 * frações da cena, para caber em qualquer tela. Tempos em segundos.
 */
internal class Firework(
    private val launch: Float,
    val center: Offset,
    val radius: Float,
    val outer: FireworkColor,
    val inner: FireworkColor = outer,
    val figure: FireworkFigure = FireworkFigure.BURST,
) {
    /** Onde cada faísca termina em volta do centro, para um raio de 1. */
    val sparks: List<Spark> = when (figure) {
        FireworkFigure.BURST ->
            ring(count = 20, radius = 1f, turn = 0f).map { Spark(it, isInner = false) } +
                ring(count = 12, radius = 0.56f, turn = 0.26f).map { Spark(it, isInner = true) }
        FireworkFigure.OPEN_BRACE -> brace(side = 1f)
        FireworkFigure.CLOSE_BRACE -> brace(side = -1f)
    }

    fun stage(time: Float): FireworkStage {
        if (time < launch) return FireworkStage.Waiting
        // Um fogo do fim do show ainda está sumindo quando o próximo show começa.
        val turn = (time - launch) % SHOW_SECONDS
        if (turn < CLIMB_SECONDS) return FireworkStage.Climbing(turn / CLIMB_SECONDS)
        val open = turn - CLIMB_SECONDS
        if (open >= LIFE_SECONDS) return FireworkStage.Waiting
        return FireworkStage.Open(
            growth = 1f - (1f - (open / GROWTH_SECONDS).coerceAtMost(1f)).pow(3),
            fade = ((open - GROWTH_SECONDS) / (LIFE_SECONDS - GROWTH_SECONDS)).coerceAtLeast(0f),
        )
    }

    companion object {
        /** O show inteiro, que depois recomeça. */
        const val SHOW_SECONDS = 7f
        private const val CLIMB_SECONDS = 0.55f
        private const val GROWTH_SECONDS = 0.9f
        private const val LIFE_SECONDS = 2.9f
        private const val BRACES_LAUNCH = 0.15f

        /** Quando as chaves abrem: o Brix pula, a estrela cresce e a obra avança. */
        const val BRACES_OPEN_SECONDS = BRACES_LAUNCH + CLIMB_SECONDS

        /** As chaves abrem primeiro, uma de cada lado do Brix; a altura delas acompanha a dele. */
        val show = listOf(
            Firework(
                BRACES_LAUNCH,
                Offset(0.14f, 0.42f),
                0.21f,
                FireworkColor.GREEN,
                figure = FireworkFigure.OPEN_BRACE,
            ),
            Firework(
                BRACES_LAUNCH,
                Offset(0.86f, 0.42f),
                0.21f,
                FireworkColor.GREEN,
                figure = FireworkFigure.CLOSE_BRACE,
            ),
            Firework(1.5f, Offset(0.5f, 0.22f), 0.17f, FireworkColor.AMBER, FireworkColor.CORAL),
            Firework(2.7f, Offset(0.15f, 0.3f), 0.21f, FireworkColor.BLUE, FireworkColor.WHITE),
            Firework(3.5f, Offset(0.84f, 0.27f), 0.22f, FireworkColor.CORAL, FireworkColor.AMBER),
            Firework(4.6f, Offset(0.34f, 0.2f), 0.15f, FireworkColor.GREEN, FireworkColor.AMBER),
            Firework(5.2f, Offset(0.68f, 0.21f), 0.14f, FireworkColor.AMBER, FireworkColor.BLUE),
        )
    }
}

internal enum class FireworkFigure { BURST, OPEN_BRACE, CLOSE_BRACE }

internal enum class FireworkColor { GREEN, AMBER, BLUE, CORAL, WHITE }

/** As de dentro levam a segunda cor. */
internal class Spark(val end: Offset, val isInner: Boolean)

/** Em que ponto da vida o fogo está. Cada valor vai de 0 a 1. */
internal sealed interface FireworkStage {
    data object Waiting : FireworkStage

    data class Climbing(val progress: Float) : FireworkStage

    data class Open(val growth: Float, val fade: Float) : FireworkStage
}

private fun ring(count: Int, radius: Float, turn: Float): List<Offset> = List(count) { index ->
    val angle = index * 2 * PI.toFloat() / count + turn
    Offset(cos(angle) * radius, sin(angle) * radius)
}

/** Metade de um `{`: da ponta do meio até o fim da curva. */
private val HalfBrace = listOf(
    Offset(-0.52f, 0f),
    Offset(-0.3f, 0.07f),
    Offset(-0.13f, 0.2f),
    Offset(-0.08f, 0.36f),
    Offset(-0.08f, 0.53f),
    Offset(-0.06f, 0.7f),
    Offset(0.05f, 0.86f),
    Offset(0.23f, 0.96f),
    Offset(0.44f, 1f),
)

/** Um `{` ou, com [side] negativo, um `}`. */
private fun brace(side: Float): List<Spark> {
    // Mais uma faísca entre cada duas, para a figura parecer uma linha.
    val half = HalfBrace + HalfBrace.zipWithNext { a, b -> (a + b) / 2f }
    return half.flatMap { point ->
        val end = Offset(point.x * side, point.y)
        if (point.y == 0f) listOf(end) else listOf(end, end.copy(y = -end.y))
    }.map { Spark(it, isInner = false) }
}
