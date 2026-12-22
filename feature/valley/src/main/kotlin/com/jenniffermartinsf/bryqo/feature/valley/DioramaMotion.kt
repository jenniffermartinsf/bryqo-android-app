package com.jenniffermartinsf.bryqo.feature.valley

import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

// O movimento do diorama, sem Android: tudo é função do tempo, em segundos, e repete sem saltos.
// Posições em fração da cena, de 0 a 1.

internal const val DAM_STAGES = 5

/** Quantas das [DAM_STAGES] partes da represa já estão de pé. Obra começada nunca parece vazia, nem pronta antes. */
internal fun damStage(completed: Int, total: Int): Int = when {
    completed <= 0 || total <= 0 -> 0
    completed >= total -> DAM_STAGES
    else -> (DAM_STAGES * completed.toFloat() / total).roundToInt().coerceIn(1, DAM_STAGES - 1)
}

/**
 * Para onde a câmera foi neste instante, de -1 a 1 em cada eixo. Os dois ritmos são diferentes, para o
 * passeio não parecer um vaivém.
 */
internal fun cameraAt(seconds: Float): Offset = Offset(wave(seconds, period = 14f), wave(seconds, period = 22f))

/** Quanto algo a [distance] da câmera desliza quando ela anda: o que está na represa é o eixo e não sai do lugar. */
internal fun parallax(distance: Float): Float = CAMERA_REACH * (1f / distance - 1f / FOCUS_DISTANCE)

/** A distância do chão em cada altura da imagem: longe no horizonte, perto embaixo. */
internal fun groundDistance(y: Float): Float {
    val next = Ground.indexOfFirst { it.first >= y }
    if (next < 0) return Ground.last().second
    if (next == 0) return Ground.first().second
    val (fromY, from) = Ground[next - 1]
    val (toY, to) = Ground[next]
    return from + (to - from) * (y - fromY) / (toY - fromY)
}

private val Ground = listOf(0.30f to 40f, 0.48f to 28f, 0.60f to 17f, 0.76f to 10.8f, 0.84f to 9.7f, 1f to 8.2f)
private const val FOCUS_DISTANCE = 10.9f
private const val CAMERA_REACH = 0.32f

/** O quadro da roda d'água, que tem [frames] quadros até se repetir. */
internal fun wheelFrame(seconds: Float, frames: Int, framesPerSecond: Float = 14f): Int =
    floor(seconds * framesPerSecond).toInt().mod(frames)

/** O Brix pisca de tempos em tempos, às vezes duas vezes seguidas. */
internal fun isBlinking(seconds: Float): Boolean {
    val moment = seconds % 9.4f
    return moment in 3.1f..3.24f || moment in 7.6f..7.72f || moment in 7.92f..8.04f
}

/** Um vaga-lume num instante: onde está e quanto brilha, de 0 a 1. */
internal data class Firefly(val position: Offset, val glow: Float)

internal const val FIREFLY_COUNT = 13

/** Cada vaga-lume vaga em volta de um lugar seu, com ritmo próprio, e acende e apaga devagar. */
internal fun fireflyAt(index: Int, seconds: Float): Firefly {
    val seed = index * 0.618f
    val home = Offset(0.06f + 0.88f * ((index * 0.381f + 0.12f) % 1f), 0.40f + 0.48f * ((index * 0.618f + 0.3f) % 1f))
    val x = wave(seconds, period = 11f + index % 4 * 2.3f, phase = seed)
    val y = wave(seconds, period = 7f + index % 5 * 1.7f, phase = seed * 2)
    val light = wave(seconds, period = 3.2f + index % 3 * 0.9f, phase = seed * 3)
    return Firefly(Offset(home.x + 0.045f * x, home.y + 0.05f * y), glow = (0.55f + 0.45f * light).coerceIn(0f, 1f))
}

internal fun wave(seconds: Float, period: Float, phase: Float = 0f): Float =
    sin(2 * PI * (seconds / period + phase)).toFloat()
