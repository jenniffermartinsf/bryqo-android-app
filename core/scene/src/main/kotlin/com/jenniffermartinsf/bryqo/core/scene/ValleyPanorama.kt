package com.jenniffermartinsf.bryqo.core.scene

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private const val ART_RATIO = 350f / 256f

/** Em tela larga a imagem é mais alta que o lugar dela: esta é a altura, logo abaixo dos pés do Brix, que encosta embaixo. */
private const val GROUND = 0.9f

private const val SHIFT = 0.27f
private const val TALL_SHIFT = 0.47f

/** Alta o bastante para o Brix não encostar no cabeçalho, e baixa o bastante para deixar a tela para o texto. */
fun panoramaHeight(screenWidth: Dp, screenHeight: Dp, perWidth: Float, share: Float = 0.5f): Dp =
    minOf(screenWidth * perWidth, maxOf(screenHeight * share, 300.dp))

/** O vale em 3D de uma borda à outra da tela, sumindo no fundo escuro embaixo. */
@Composable
fun ValleyPanorama(completedLessons: Int, totalLessons: Int, modifier: Modifier = Modifier) {
    val background = BryqoTheme.colors.background
    Box(
        modifier
            .clipToBounds()
            .drawWithContent {
                drawContent()
                drawRect(
                    Brush.verticalGradient(
                        0f to background.copy(alpha = 0.55f),
                        0.34f to background.copy(alpha = 0f),
                        0.6f to background.copy(alpha = 0f),
                        0.84f to background.copy(alpha = 0.8f),
                        1f to background,
                    ),
                )
            },
    ) {
        ValleyDiorama(
            completedLessons,
            totalLessons,
            Modifier.layout { measurable, constraints ->
                val width = constraints.maxWidth
                val height = constraints.maxHeight
                val artHeight = max(height.toFloat(), width / ART_RATIO)
                val artWidth = artHeight * ART_RATIO
                val art = measurable.measure(Constraints.fixed(artWidth.roundToInt(), artHeight.roundToInt()))
                layout(width, height) {
                    // O Brix fica à esquerda: a imagem mais larga que a tela perde mais do lado direito. Num lugar
                    // alto e estreito ela perde quase tudo, e quem fica no meio é ele.
                    val spare = artWidth - width
                    art.place(
                        (-spare / 2 + spare * (if (height > width * 1.25f) TALL_SHIFT else SHIFT)).roundToInt(),
                        min(0f, height - artHeight * GROUND).roundToInt(),
                    )
                }
            },
        )
    }
}

/** Numa tela que começa com a cena sob a barra de status: depois que ela passou, o texto não corre sob o relógio. */
@Composable
fun StatusBarCover(isVisible: Boolean, modifier: Modifier = Modifier) {
    val alpha by animateFloatAsState(if (isVisible) 1f else 0f, label = "cover")
    Box(
        modifier
            .fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars)
            .graphicsLayer { this.alpha = alpha }
            .background(BryqoTheme.colors.background),
    )
}
