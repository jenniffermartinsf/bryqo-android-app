package com.jenniffermartinsf.bryqo.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import kotlin.coroutines.coroutineContext

/**
 * O Brix vivo: respira enquanto espera e, cada vez que [hop] muda, encolhe, estica no ar e achata ao cair.
 * Cada vez que [cheers] muda, dá dois pulinhos no lugar. Com "Remover animações" ligado, fica parado.
 */
@Composable
fun LivingBrix(mood: BrixMood, size: Dp, modifier: Modifier = Modifier, hop: Int = 0, cheers: Int = 0) {
    val breath = remember { Animatable(1f) }
    val stretch = remember { Animatable(1f) }
    val lift = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Sem animações, o laço giraria sem parar no mesmo quadro.
        if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) return@LaunchedEffect
        while (true) {
            breath.animateTo(1.03f, tween(BREATH_MILLIS, easing = EaseInOut))
            breath.animateTo(1f, tween(BREATH_MILLIS, easing = EaseInOut))
        }
    }
    OnChange(hop) {
        stretch.animateTo(
            0.84f,
            keyframes {
                durationMillis = 550
                0.88f at 80
                1.12f at 280
                1.04f at 460
            },
        )
        stretch.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 300f))
    }
    OnChange(cheers) {
        lift.animateTo(
            0f,
            keyframes {
                durationMillis = 610
                0.3f at 180
                0f at 340
                0.16f at 480
            },
        )
    }
    BrixAvatar(
        mood = mood,
        size = size,
        modifier = modifier.graphicsLayer {
            // O que ele ganha de altura, perde de largura; os pés ficam no chão.
            val height = breath.value * stretch.value
            transformOrigin = TransformOrigin(0.5f, 1f)
            scaleY = height
            scaleX = 2f - height
            translationY = -lift.value * this.size.height
        },
    )
}

private const val BREATH_MILLIS = 1_500

/** Roda [block] quando [value] muda, mas não na primeira vez que a tela aparece. */
@Composable
private fun OnChange(value: Int, block: suspend () -> Unit) {
    var last by remember { mutableIntStateOf(value) }
    LaunchedEffect(value) {
        if (value != last) {
            last = value
            block()
        }
    }
}
