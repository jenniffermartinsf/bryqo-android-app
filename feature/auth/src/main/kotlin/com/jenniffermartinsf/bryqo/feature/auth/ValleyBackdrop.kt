package com.jenniffermartinsf.bryqo.feature.auth

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.jenniffermartinsf.bryqo.core.designsystem.component.isHugeFont
import com.jenniffermartinsf.bryqo.core.designsystem.component.isWideScreen
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import kotlin.math.PI
import kotlin.math.cos

/** Altura da imagem para cada ponto de largura. */
private const val ART_RATIO = 2745f / 1239f

/** Onde o Brix e a barragem ficam na imagem, a partir do topo. */
private const val BRIX_CENTER = 0.31f

/** O vale à noite, com o Brix junto da barragem. A metade de baixo escurece para os botões se lerem bem. */
@Composable
internal fun ValleyBackdrop(modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxSize().background(EntryColors.Night).clipToBounds()) {
        // No celular a imagem cabe inteira; em tela larga ela sobe só o bastante para o Brix aparecer.
        val artWidth = maxOf(maxWidth, maxHeight / ART_RATIO)
        val artHeight = artWidth * ART_RATIO
        val centered = maxHeight * 0.45f - artHeight * BRIX_CENTER
        val top = maxOf(maxHeight - artHeight, minOf(0.dp, centered))
        Image(
            painterResource(R.drawable.feature_auth_valley),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .wrapContentSize(Alignment.TopCenter, unbounded = true)
                .offset(y = top)
                .requiredSize(artWidth, artHeight),
        )
        Fireflies()
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.54f)
                .background(
                    Brush.verticalGradient(
                        0f to EntryColors.Scrim.copy(alpha = 0f),
                        0.5f to EntryColors.Scrim.copy(alpha = 0.55f),
                        1f to EntryColors.Scrim.copy(alpha = 0.9f),
                    ),
                ),
        )
        // Em tela larga os botões ficam à direita do Brix, e é ali que a imagem escurece.
        if (isWideScreen(maxWidth, maxHeight)) {
            Box(
                Modifier.fillMaxSize().background(
                    Brush.horizontalGradient(
                        0.3f to EntryColors.Scrim.copy(alpha = 0f),
                        0.55f to EntryColors.Scrim.copy(alpha = 0.85f),
                    ),
                ),
            )
        }
        // Com a letra muito grande os botões sobem por cima da imagem, que escurece inteira.
        if (isHugeFont) Box(Modifier.fillMaxSize().background(EntryColors.Night.copy(alpha = 0.7f)))
    }
}

private data class Fly(
    /** Em parte da tela, a partir do canto de cima à esquerda. */
    val x: Float,
    val y: Float,
    val radius: Float,
    val isLeaf: Boolean,
    val driftX: Float,
    val driftY: Float,
    val periodMillis: Int,
)

private val Flies = listOf(
    Fly(x = 0.83f, y = 0.625f, radius = 4.5f, isLeaf = true, driftX = -14f, driftY = -22f, periodMillis = 8_400),
    Fly(x = 0.19f, y = 0.543f, radius = 3.5f, isLeaf = false, driftX = 18f, driftY = -16f, periodMillis = 10_200),
    Fly(x = 0.71f, y = 0.483f, radius = 3.5f, isLeaf = false, driftX = 12f, driftY = 18f, periodMillis = 9_400),
)

/** Três vaga-lumes sobre o rio. Com "Remover animações" ligado, ficam parados. */
@Composable
private fun Fireflies() {
    val transition = rememberInfiniteTransition(label = "fireflies")
    val phases = Flies.map { fly ->
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(fly.periodMillis, easing = LinearEasing)),
            label = "fly",
        )
    }
    val sun = BryqoTheme.colors.sun
    Canvas(Modifier.fillMaxSize()) {
        Flies.forEachIndexed { index, fly ->
            // 0 no lugar do desenho, 1 no ponto mais longe do passeio.
            val away = (1f - cos(2f * PI.toFloat() * phases[index].value)) / 2f
            val center = Offset(
                size.width * fly.x + fly.driftX.dp.toPx() * away,
                size.height * fly.y + fly.driftY.dp.toPx() * away,
            )
            val color = if (fly.isLeaf) EntryColors.Leaf else sun
            val glow = fly.radius.dp.toPx() * 2.5f
            drawCircle(
                Brush.radialGradient(
                    0.15f to color,
                    0.4f to color.copy(alpha = 0.35f),
                    1f to color.copy(alpha = 0f),
                    center = center,
                    radius = glow,
                ),
                radius = glow,
                center = center,
                alpha = 0.9f - 0.6f * away,
            )
        }
    }
}
