package com.jenniffermartinsf.bryqo.core.scene

import android.graphics.Paint
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint as ComposePaint
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.floor
import kotlinx.coroutines.delay

private object DioramaColors {
    val Night = Color(0xFF14211C)
    val NextPart = Color(0xFF90D6A1)
    val Firefly = Color(0xFFFFD873)
    val Bolt = Color(0xFFFFB02E)
    val Moon = Color(0xFFF2B65A)
    val Water = Color(0xFFBFE4FF)
}

/** Distância da câmera a cada peça, a mesma da cena 3D. */
private const val WHEEL_DISTANCE = 11.4f
private const val DAM_DISTANCE = 10.8f
private const val BRIX_DISTANCE = 9.7f

private const val LANDSCAPE_ROWS = 24

/** Um pouco menos que dois quadros de 60 Hz: o desenho sai no segundo. */
private const val FRAME_REST_MILLIS = 26L

/**
 * O vale em 3D: a câmera passeia devagar, a roda gira, a água cai e os vaga-lumes acendem. A represa
 * mostra as lições concluídas, e a parte da próxima lição aparece como um contorno verde pulsando. Quando
 * uma lição se junta às concluídas, a parte dela sobe da água.
 */
@Composable
internal fun ValleyDiorama(completedLessons: Int, totalLessons: Int, modifier: Modifier = Modifier) {
    val art by rememberDioramaArt()
    var visible by remember { mutableStateOf(true) }
    val seconds = rememberSceneSeconds(running = visible)
    val appear by animateFloatAsState(if (art == null) 0f else 1f, tween(600), label = "appear")
    val landscape = remember { LandscapeMesh() }
    val stage by animateFloatAsState(
        damStage(completedLessons, totalLessons).toFloat(),
        spring(dampingRatio = 0.7f, stiffness = 80f),
        label = "dam",
    )
    val nextStage = if (completedLessons < totalLessons) damStage(completedLessons + 1, totalLessons) else null
    Canvas(
        modifier
            .onGloballyPositioned { visible = !it.boundsInWindow().isEmpty }
            .background(DioramaColors.Night)
            .graphicsLayer { alpha = appear },
    ) {
        art?.let { drawDiorama(it, landscape, stage, nextStage, seconds.floatValue) }
    }
}

/**
 * O tempo da cena, a 30 quadros por segundo: basta para um movimento lento e poupa bateria. Com "Remover
 * animações" ligado no sistema, ou com a cena fora da tela, o tempo não anda.
 */
@Composable
private fun rememberSceneSeconds(running: Boolean): FloatState {
    val seconds = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(running) {
        if (!running || coroutineContext[MotionDurationScale]?.scaleFactor == 0f) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            // Espera fora do relógio de quadros: pedir todo quadro manteria a tela redesenhando sem parar.
            delay(FRAME_REST_MILLIS)
            withFrameNanos { now ->
                // Depois de uma pausa (app em segundo plano) a cena continua de onde estava.
                seconds.floatValue += ((now - last) / 1e9f).coerceAtMost(0.1f)
                last = now
            }
        }
    }
    return seconds
}

private fun DrawScope.drawDiorama(
    art: DioramaArt,
    landscape: LandscapeMesh,
    stage: Float,
    nextStage: Int?,
    seconds: Float,
) {
    val camera = cameraAt(seconds)
    landscape.draw(this, art, camera)
    drawMoonlight(camera, seconds)
    drawRiverGlints(seconds)
    at(WHEEL_DISTANCE, camera) {
        drawLayer(art.mill, DioramaArt.Mill)
        drawWheel(art.wheel, wheelFrame(seconds, WHEEL_FRAMES))
        drawFallingWater(seconds)
    }
    at(DAM_DISTANCE, camera) {
        if (nextStage != null) {
            drawLayer(
                art.dam[nextStage - 1],
                DioramaArt.Dam,
                alpha = 0.50f + 0.18f * wave(seconds, period = 2.6f),
                colorFilter = NextPartFilter,
            )
        }
        drawDam(art, stage)
    }
    at(BRIX_DISTANCE, camera) { drawBrix(art, seconds) }
    repeat(FIREFLY_COUNT) { drawFirefly(fireflyAt(it, seconds), camera, near = it % 3 == 0) }
    // Escurece as bordas e segura o olhar no meio.
    drawRect(Brush.verticalGradient(0f to Color.Black.copy(alpha = 0.22f), 0.3f to Color.Transparent))
    drawRect(Brush.verticalGradient(0.78f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.34f)))
}

/** As partes prontas e, no meio de uma mudança, a nova subindo até o lugar dela. */
private fun DrawScope.drawDam(art: DioramaArt, stage: Float) {
    val standing = floor(stage + 0.001f).toInt().coerceIn(0, DAM_STAGES)
    if (standing > 0) drawLayer(art.dam[standing - 1], DioramaArt.Dam)
    val rising = (stage - standing).coerceIn(0f, 1f)
    if (rising > 0.001f && standing < DAM_STAGES) {
        val area = DioramaArt.Dam.translate(0f, 0.09f * (1f - rising))
        drawLayer(art.dam[standing], area, alpha = rising)
    }
}

private const val WHEEL_FRAMES = DioramaArt.WHEEL_COLUMNS * DioramaArt.WHEEL_COLUMNS
private val NextPartFilter = ColorFilter.tint(DioramaColors.NextPart.copy(alpha = 0.62f), BlendMode.SrcAtop)

/**
 * A paisagem numa malha: cada linha desliza conforme a distância do chão naquela altura, então o rio e as
 * colinas se afastam de verdade, sem emendas.
 */
private class LandscapeMesh {
    private val points = FloatArray((LANDSCAPE_ROWS + 1) * 4)
    private val paint = Paint(Paint.FILTER_BITMAP_FLAG)

    fun draw(scope: DrawScope, art: DioramaArt, camera: Offset) {
        val (width, height) = scope.size
        val area = DioramaArt.Landscape
        for (row in 0..LANDSCAPE_ROWS) {
            val y = area.top + area.height * row / LANDSCAPE_ROWS
            val slide = slide(groundDistance(y), camera)
            val i = row * 4
            points[i] = (area.left + slide.x) * width
            points[i + 1] = (y + slide.y) * height
            points[i + 2] = (area.right + slide.x) * width
            points[i + 3] = points[i + 1]
        }
        scope.drawIntoCanvas {
            it.nativeCanvas.drawBitmapMesh(art.landscape, 1, LANDSCAPE_ROWS, points, 0, null, 0, paint)
        }
    }
}

/** Quanto uma peça desliza, em fração da cena. Na vertical, menos: a câmera anda mais de lado. */
private fun slide(distance: Float, camera: Offset): Offset {
    val reach = parallax(distance)
    return Offset(camera.x * reach, camera.y * reach * 0.5f)
}

private inline fun DrawScope.at(distance: Float, camera: Offset, crossinline draw: DrawScope.() -> Unit) {
    val slide = slide(distance, camera)
    withTransform({ translate(slide.x * size.width, slide.y * size.height) }) { draw() }
}

/** Desenha com posição fracionária: arredondar para o pixel faria o movimento lento tremer. */
private fun DrawScope.drawLayer(
    image: ImageBitmap,
    area: Rect,
    alpha: Float = 1f,
    colorFilter: ColorFilter? = null,
    source: IntOffset = IntOffset.Zero,
    sourceSize: IntSize = IntSize(image.width, image.height),
) {
    withTransform({
        translate(area.left * size.width, area.top * size.height)
        scale(
            area.width * size.width / sourceSize.width,
            area.height * size.height / sourceSize.height,
            pivot = Offset.Zero,
        )
    }) {
        drawImage(image, source, sourceSize, dstSize = sourceSize, alpha = alpha, colorFilter = colorFilter)
    }
}

private fun DrawScope.drawWheel(frames: ImageBitmap, frame: Int) {
    val size = IntSize(frames.width / DioramaArt.WHEEL_COLUMNS, frames.height / DioramaArt.WHEEL_COLUMNS)
    val source = IntOffset(
        x = frame % DioramaArt.WHEEL_COLUMNS * size.width,
        y = frame / DioramaArt.WHEEL_COLUMNS * size.height,
    )
    drawLayer(frames, DioramaArt.Wheel, source = source, sourceSize = size)
}

private fun DrawScope.drawBrix(art: DioramaArt, seconds: Float) {
    val area = DioramaArt.Brix
    // Menor que no original, para a cabeça ficar abaixo do painel de progresso; e respira a partir dos pés.
    val breath = BRIX_SCALE * (1f + 0.006f * wave(seconds, period = 3.6f))
    val feet = Offset(0.2f * size.width, 0.79f * size.height)
    withTransform({ scale(BRIX_SCALE, breath, pivot = feet) }) {
        drawLayer(art.brix, area)
        if (isBlinking(seconds)) {
            val eyes = DioramaArt.BlinkInBrix
            drawLayer(
                art.brixBlink,
                Rect(
                    area.left + eyes.left * area.width,
                    area.top + eyes.top * area.height,
                    area.left + eyes.right * area.width,
                    area.top + eyes.bottom * area.height,
                ),
            )
        }
        val glow = 0.16f + 0.08f * wave(seconds, period = 2.8f)
        drawGlow(DioramaColors.Bolt, BoltCenter, radius = 0.085f, alpha = glow)
    }
}

private const val BRIX_SCALE = 0.86f
private val BoltCenter = Offset(0.226f, 0.548f)
private val MoonCenter = Offset(0.78f, 0.15f)

private fun DrawScope.drawMoonlight(camera: Offset, seconds: Float) {
    val slide = slide(groundDistance(0f), camera)
    val alpha = 0.16f + 0.05f * wave(seconds, period = 6f)
    drawGlow(DioramaColors.Moon, MoonCenter + slide, radius = 0.17f, alpha = alpha)
}

/** Um brilho redondo em volta de [center]; o [radius] é uma fração da largura da cena. */
private fun DrawScope.drawGlow(color: Color, center: Offset, radius: Float, alpha: Float) {
    val reach = radius * size.width
    val pixels = GlowSprite.width.toFloat()
    withTransform({
        translate(center.x * size.width - reach, center.y * size.height - reach)
        scale(2 * reach / pixels, 2 * reach / pixels, pivot = Offset.Zero)
    }) {
        drawImage(GlowSprite, alpha = alpha, colorFilter = ColorFilter.tint(color), blendMode = BlendMode.Plus)
    }
}

/** O brilho pronto numa imagem: criar um degradê por vaga-lume a cada quadro pesaria no processador. */
private val GlowSprite: ImageBitmap by lazy {
    val pixels = 96
    val center = Offset(pixels / 2f, pixels / 2f)
    ImageBitmap(pixels, pixels).also { image ->
        val paint = ComposePaint().apply {
            shader = RadialGradientShader(center, pixels / 2f, listOf(Color.White, Color.Transparent))
        }
        ComposeCanvas(image).drawCircle(center, pixels / 2f, paint)
    }
}

private fun DrawScope.drawFirefly(firefly: Firefly, camera: Offset, near: Boolean) {
    val slide = slide(if (near) BRIX_DISTANCE - 1.5f else DAM_DISTANCE + 3f, camera)
    val position = firefly.position + slide
    drawGlow(DioramaColors.Firefly, position, radius = if (near) 0.035f else 0.024f, alpha = 0.55f * firefly.glow)
    drawCircle(
        DioramaColors.Firefly.copy(alpha = firefly.glow),
        radius = (if (near) 0.0052f else 0.0036f) * size.width,
        center = Offset(position.x * size.width, position.y * size.height),
    )
}

/** Reflexos que acendem e apagam na água da frente e na curva do rio. */
private fun DrawScope.drawRiverGlints(seconds: Float) {
    Glints.forEachIndexed { index, (center, width) ->
        val light = wave(seconds, period = 2.4f + index % 4 * 0.7f, phase = index * 0.37f)
        if (light <= 0f) return@forEachIndexed
        val x = center.x + 0.006f * wave(seconds, period = 7f, phase = index * 0.2f)
        drawOval(
            DioramaColors.Water.copy(alpha = 0.34f * light),
            topLeft = Offset((x - width / 2) * size.width, center.y * size.height),
            size = Size(width * size.width, 0.005f * size.height),
        )
    }
}

private val Glints = listOf(
    Offset(0.52f, 0.50f) to 0.030f,
    Offset(0.58f, 0.54f) to 0.036f,
    Offset(0.55f, 0.60f) to 0.040f,
    Offset(0.50f, 0.64f) to 0.034f,
    Offset(0.62f, 0.86f) to 0.060f,
    Offset(0.74f, 0.90f) to 0.075f,
    Offset(0.68f, 0.955f) to 0.085f,
    Offset(0.90f, 0.945f) to 0.065f,
    Offset(0.52f, 0.965f) to 0.060f,
    Offset(0.82f, 0.845f) to 0.050f,
)

/** O fio de água da calha sobre a roda e os respingos onde ela toca o rio. */
private fun DrawScope.drawFallingWater(seconds: Float) {
    repeat(3) { strand ->
        val x = SPOUT_X - 0.007f * strand
        drawLine(
            DioramaColors.Water.copy(alpha = 0.34f + 0.12f * wave(seconds, 0.9f, strand * 0.3f)),
            start = Offset(x * size.width, SPOUT_Y * size.height),
            end = Offset((x - 0.012f) * size.width, (SPOUT_Y + 0.075f) * size.height),
            strokeWidth = 0.0055f * size.width,
            cap = StrokeCap.Round,
        )
    }
    repeat(DROPS) { index ->
        val fromSpout = index % 3 == 0
        val life = (seconds * (0.9f + index % 4 * 0.13f) + index * 0.618f) % 1f
        val side = (index * 0.381f % 1f) - 0.5f
        val startX = if (fromSpout) SPOUT_X - 0.02f else SPLASH_X
        val startY = if (fromSpout) SPOUT_Y + 0.07f else SPLASH_Y
        val x = startX + side * 0.13f * life
        val y = startY - 0.11f * life + 0.17f * life * life
        drawCircle(
            DioramaColors.Water.copy(alpha = 0.75f * (1f - life)),
            radius = (0.0022f + 0.0016f * (index % 3)) * size.width,
            center = Offset(x * size.width, y * size.height),
        )
    }
}

private const val DROPS = 18
private const val SPOUT_X = 0.892f
private const val SPOUT_Y = 0.372f
private const val SPLASH_X = 0.905f
private const val SPLASH_Y = 0.775f
