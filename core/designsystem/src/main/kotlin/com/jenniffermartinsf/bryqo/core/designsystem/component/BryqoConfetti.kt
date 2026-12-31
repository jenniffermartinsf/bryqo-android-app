package com.jenniffermartinsf.bryqo.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

private const val CONFETTI_SECONDS = 2.5f
private const val PIECES = 60

/** Confete que cai uma vez só, por cima da tela, sem atrapalhar o toque. Sem animações no sistema, não cai. */
@Composable
fun BryqoConfetti(modifier: Modifier = Modifier) {
    var hasFallen by rememberSaveable { mutableStateOf(false) }
    val seconds = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) hasFallen = true
        if (hasFallen) return@LaunchedEffect
        val start = withFrameNanos { it }
        while (seconds.floatValue < CONFETTI_SECONDS) {
            withFrameNanos { seconds.floatValue = (it - start) / 1_000_000_000f }
        }
        hasFallen = true
    }
    if (hasFallen) return
    val theme = BryqoTheme.colors
    val colors = remember(theme) {
        listOf(theme.success, theme.sun, theme.river, Color(0xFFCE82FF), theme.error, Color(0xFFFF9800))
    }
    Canvas(modifier.fillMaxSize()) {
        repeat(PIECES) { index ->
            val duration = 1.1f + index % 7 * 0.15f
            val progress = ((seconds.floatValue - index % 12 * 0.03f) / duration).coerceIn(0f, 1f)
            if (progress <= 0f || progress >= 1f) return@repeat
            // Cai cada vez mais rápido.
            val fall = progress * progress
            val piece = (6 + index % 4 * 2).dp.toPx()
            val center = Offset(
                x = index % 12 / 12f * size.width + (index * 13 % 30 - 15 + (index * 11 % 100 - 50) * fall).dp.toPx(),
                y = -20.dp.toPx() + (size.height + 80.dp.toPx()) * fall,
            )
            val color = colors[index % colors.size]
            if (index % 3 == 0) {
                drawCircle(color, piece / 2, center)
            } else {
                val paper = Size(piece * 1.6f, piece * 0.65f)
                rotate((index * 37 % 720 - 360) * fall, center) {
                    drawRoundRect(
                        color,
                        center - Offset(paper.width / 2, paper.height / 2),
                        paper,
                        CornerRadius(2.dp.toPx()),
                    )
                }
            }
        }
    }
}
