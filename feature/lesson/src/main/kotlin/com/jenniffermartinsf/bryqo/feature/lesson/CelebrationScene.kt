package com.jenniffermartinsf.bryqo.feature.lesson

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.LivingBrix
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoColors
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/** Onde a água começa e onde ficam os pés do Brix, em frações da altura da cena. */
private const val HORIZON = 0.66f
private const val GROUND = 0.9f

/** As chaves abertas por inteiro: o momento da imagem parada. */
private const val STILL_SECONDS = 1.5f

/** Trinta quadros por segundo bastam para as faíscas e poupam a bateria. */
private const val FRAME_SECONDS = 1f / 31

/**
 * A festa da lição concluída: o Brix pula na margem enquanto os fogos abrem sobre o vale, os primeiros como
 * as chaves de um bloco de código em volta dele. Com "Remover animações" ligado, é a imagem desse momento.
 */
@Composable
internal fun CelebrationScene(modifier: Modifier = Modifier) {
    val seconds = remember { mutableFloatStateOf(0f) }
    var isVisible by remember { mutableStateOf(true) }
    LaunchedEffect(isVisible) {
        if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) {
            seconds.floatValue = STILL_SECONDS
            return@LaunchedEffect
        }
        if (!isVisible) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                val passed = (now - last) / 1_000_000_000f
                if (passed >= FRAME_SECONDS) {
                    seconds.floatValue += passed
                    last = now
                }
            }
        }
    }
    val cheers by remember {
        derivedStateOf {
            val sinceBraces = seconds.floatValue - Firework.BRACES_OPEN_SECONDS
            if (sinceBraces < 0f) 0 else 1 + (sinceBraces / Firework.SHOW_SECONDS).toInt()
        }
    }
    val colors = BryqoTheme.colors
    val description = stringResource(R.string.feature_lesson_done_scene_a11y)
    BoxWithConstraints(
        modifier
            .clipToBounds()
            .onVisibilityChanged(minFractionVisible = 0.01f) { isVisible = it }
            .clearAndSetSemantics {
                role = Role.Image
                contentDescription = description
            },
    ) {
        val brix = brixSize(maxWidth, maxHeight)
        // Cada camada na sua: só a dos fogos é redesenhada.
        Canvas(Modifier.fillMaxSize().graphicsLayer()) { drawNight(colors) }
        Canvas(Modifier.fillMaxSize().graphicsLayer()) {
            Firework.show.forEach { draw(it, seconds.floatValue, brix.toPx(), colors) }
        }
        Canvas(Modifier.fillMaxSize().graphicsLayer()) { drawBank(colors.background) }
        LivingBrix(
            mood = BrixMood.HAPPY,
            size = brix,
            cheers = cheers,
            modifier = Modifier.align(Alignment.TopCenter).offset(y = maxHeight * GROUND - brix),
        )
    }
}

private fun brixSize(width: Dp, height: Dp): Dp = minOf(width * 0.62f, height * 0.58f)

private fun BryqoColors.of(color: FireworkColor): Color = when (color) {
    FireworkColor.GREEN -> primary
    FireworkColor.AMBER -> sun
    FireworkColor.BLUE -> river
    FireworkColor.CORAL -> coral
    FireworkColor.WHITE -> textPrimary
}

private fun DrawScope.draw(firework: Firework, seconds: Float, brix: Float, colors: BryqoColors) {
    val isBrace = firework.figure != FireworkFigure.BURST
    // As chaves ficam na altura das mãos do Brix, qualquer que seja o tamanho dele.
    val center = Offset(
        x = size.width * firework.center.x,
        y = if (isBrace) size.height * GROUND - brix * 0.78f else size.height * firework.center.y,
    )
    when (val stage = firework.stage(seconds)) {
        FireworkStage.Waiting -> Unit
        is FireworkStage.Climbing -> drawStreak(center, stage.progress, colors.of(firework.outer))
        is FireworkStage.Open -> drawOpen(firework, stage, center, isBrace, colors)
    }
}

private fun DrawScope.drawStreak(center: Offset, progress: Float, color: Color) {
    val water = size.height * HORIZON
    val head = water + (center.y - water) * (1f - (1f - progress).pow(2))
    val tail = head + 22.dp.toPx()
    drawLine(
        Brush.verticalGradient(listOf(color, color.copy(alpha = 0f)), startY = head, endY = tail),
        start = Offset(center.x, head),
        end = Offset(center.x, minOf(tail, water)),
        strokeWidth = 2.5.dp.toPx(),
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawOpen(
    firework: Firework,
    stage: FireworkStage.Open,
    center: Offset,
    isBrace: Boolean,
    colors: BryqoColors,
) {
    val light = 1f - stage.fade
    val outer = colors.of(firework.outer)
    val inner = colors.of(firework.inner)
    val radius = size.minDimension * firework.radius
    val reach = radius * stage.growth

    val glow = (reach * 1.3f).coerceAtLeast(1f)
    drawCircle(
        Brush.radialGradient(listOf(outer.copy(alpha = 0.3f * light), outer.copy(alpha = 0f)), center, glow),
        glow,
        center,
    )
    drawReflection(outer.copy(alpha = 0.5f * light * stage.growth), center.x, radius)

    // As faíscas encolhem para a ponta e descem um pouco ao sumir.
    val tail = if (isBrace) 0.94f else 0.5f + 0.3f * stage.fade
    val fallen = center + Offset(0f, stage.fade * stage.fade * radius * 0.16f)
    val width = maxOf(1.6.dp.toPx(), radius * if (isBrace) 0.052f else 0.045f)
    firework.sparks.forEach { spark ->
        val color = (if (spark.isInner) inner else outer).copy(alpha = light)
        val tip = fallen + spark.end * reach
        drawLine(color, fallen + spark.end * (reach * tail), tip, width, StrokeCap.Round)
        drawCircle(color, width * 1.1f, tip)
    }
}

/** O rio devolve cada cor, quebrada pelas ondas. */
private fun DrawScope.drawReflection(color: Color, x: Float, width: Float) {
    val top = size.height * HORIZON + 5.dp.toPx()
    val height = 3.dp.toPx()
    val clear = color.copy(alpha = 0f)
    repeat(RIPPLES) { row ->
        val place = row / RIPPLES.toFloat()
        val half = width * (0.55f + 0.35f * sin(row * 2.3f))
        drawRoundRect(
            Brush.horizontalGradient(
                listOf(clear, color.copy(alpha = color.alpha * (1f - place)), clear),
                startX = x - half,
                endX = x + half,
            ),
            topLeft = Offset(x - half, top + size.height * 0.2f * place),
            size = Size(half * 2, height),
            cornerRadius = CornerRadius(height / 2),
        )
    }
}

private const val RIPPLES = 7

private val SkyTop = Color(0xFF0A1420)
private val SkyBottom = Color(0xFF12303A)
private val FarHill = Color(0xFF143028)
private val NearHill = Color(0xFF10241D)
private val WaterTop = Color(0xFF1D4A66)
private val WaterBottom = Color(0xFF10283A)
private val BankTop = Color(0xFF1E3B2A)

/** Onde ficam as janelinhas acesas, em frações da largura. */
private val Cabins = listOf(0.05f, 0.1f, 0.13f, 0.26f, 0.71f, 0.77f, 0.88f, 0.94f)

/** O vale à noite, parado: estrelas, morros com cabanas acesas e o rio. */
private fun DrawScope.drawNight(colors: BryqoColors) {
    val water = size.height * HORIZON
    drawRect(Brush.verticalGradient(listOf(SkyTop, SkyBottom), endY = water))
    repeat(26) { index ->
        val radius = (if (index % 4 == 0) 1.4f else 0.8f).dp.toPx()
        drawCircle(
            colors.textPrimary.copy(alpha = if (index % 3 == 0) 0.6f else 0.3f),
            radius,
            Offset(
                x = index * 37 % 100 / 100f * size.width + radius,
                y = index * 53 % 90 / 100f * water * 0.8f + radius,
            ),
        )
    }
    drawPath(land { 0.54f + sin(it * 6 + 0.4f) * 0.05f }, FarHill)
    drawPath(land { 0.61f + sin(it * 6 + 3.1f) * 0.03f }, NearHill)
    drawRect(
        Brush.verticalGradient(listOf(WaterTop, WaterBottom), startY = water, endY = size.height * GROUND),
        topLeft = Offset(0f, water),
    )
    Cabins.forEach { place ->
        val left = size.width * place
        drawRoundRect(
            colors.sun,
            topLeft = Offset(left, water - (6f + place * 70 % 5).dp.toPx()),
            size = Size(3.5.dp.toPx(), 3.5.dp.toPx()),
            cornerRadius = CornerRadius(1.dp.toPx()),
        )
        drawRoundRect(
            colors.sun.copy(alpha = 0.22f),
            topLeft = Offset(left + 0.5.dp.toPx(), water + 2.dp.toPx()),
            size = Size(2.5.dp.toPx(), 12.dp.toPx()),
            cornerRadius = CornerRadius(1.25.dp.toPx()),
        )
    }
}

/** A margem onde o Brix pisa, que some no fundo da página. */
private fun DrawScope.drawBank(background: Color) {
    drawPath(
        land { 0.87f + cos(it * 2 * PI.toFloat()) * 0.025f },
        Brush.verticalGradient(listOf(BankTop, background), startY = size.height * 0.845f, endY = size.height * 0.99f),
    )
}

/** O chão da cena, de uma borda à outra. [top] recebe o lugar na largura e devolve a altura, de 0 a 1. */
private fun DrawScope.land(top: (Float) -> Float): Path = Path().apply {
    moveTo(0f, size.height)
    val steps = (size.width / 6.dp.toPx()).toInt() + 1
    for (step in 0..steps) {
        val place = step / steps.toFloat()
        lineTo(place * size.width, top(place) * size.height)
    }
    lineTo(size.width, size.height)
    close()
}

@Preview(widthDp = 390, heightDp = 380)
@Composable
private fun CelebrationScenePreview() {
    BryqoTheme { CelebrationScene(Modifier.fillMaxSize()) }
}
