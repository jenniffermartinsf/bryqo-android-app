package com.jenniffermartinsf.bryqo.core.designsystem.component

import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

enum class RiverStopStatus { COMPLETED, AVAILABLE, LOCKED }

private object RiverColors {
    val Water = Color(0xFF24384C)
    val LitWater = Color(0xFF3B7CC0)
    val Sky = Color(0xFF14251D)
    val Moon = Color(0xFFC99A3E)
    val FarHill = Color(0xFF172A20)
    val NearHill = Color(0xFF142219)
    val CompletedFace = Color(0xFF17251C)
    val SelectedRing = Color(0xFFC4F0CE)
    val LockedRing = Color(0xFF3A413B)
    val LockedInk = Color(0xFFB4BBB4)
    val Edge = Color(0xFF0B0E0C)
}

private val BrixSize = 78.dp
private val HopArc = 26.dp
private val SelectedDisc = 62.dp
private val Disc = 48.dp
private val DiscDepth = 5.dp
private val StopTouch = 56.dp

/**
 * O rio à noite, com uma parada para cada lição (ou para cada etapa de uma) e o Brix em pé na parada
 * atual: quando ela muda, ele salta para lá. A água fica acesa até a última parada já aberta.
 *
 * Com [onStopClick], cada parada é um botão lido como [stopDescription]; sem ele, o rio é só um desenho, e
 * quem chama diz o que ele significa.
 */
@Composable
fun RiverScene(
    statuses: List<RiverStopStatus>,
    selectedIndex: Int,
    mood: BrixMood,
    modifier: Modifier = Modifier,
    cheers: Int = 0,
    stopDescription: (Int) -> String = { "" },
    onStopClick: ((Int) -> Unit)? = null,
) {
    BoxWithConstraints(modifier.nightHills(BryqoTheme.colors.background, BryqoTheme.colors.sun)) {
        val density = LocalDensity.current
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val river = remember(width, height, statuses.size, density) {
            RiverGeometry(width, height, statuses.size, density.density)
        }
        val reached = statuses.indexOfLast { it != RiverStopStatus.LOCKED }.coerceAtLeast(0)
        val litEnd by animateFloatAsState(
            if (reached == statuses.lastIndex) width else river.stop(reached.toFloat()).x,
            tween(600, easing = EaseInOut),
            label = "water",
        )
        val place by animateFloatAsState(
            selectedIndex.toFloat(),
            tween(500, easing = EaseInOut),
            label = "hop",
        )

        Canvas(Modifier.fillMaxSize()) {
            val stroke = Stroke(9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            drawPath(river.path, RiverColors.Water, style = stroke)
            clipRect(right = litEnd) { drawPath(river.path, RiverColors.LitWater, style = stroke) }
        }
        statuses.forEachIndexed { index, status ->
            val center = river.stop(index.toFloat())
            val touch = with(density) { StopTouch.toPx() }.coerceAtMost(river.gap)
            val box = with(density) { maxOf(touch, SelectedDisc.toPx()).toDp() }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset {
                        IntOffset((center.x - box.toPx() / 2).roundToInt(), (center.y - box.toPx() / 2).roundToInt())
                    }
                    .size(box)
                    .stopButton(index == selectedIndex, stopDescription(index), onStopClick?.let { { it(index) } }),
            ) {
                RiverStopDisc(index + 1, status, isSelected = index == selectedIndex)
            }
        }
        LivingBrix(
            mood = mood,
            size = BrixSize,
            hop = selectedIndex,
            cheers = cheers,
            modifier = Modifier.offset {
                val ground = river.stop(place)
                val lift = abs(sin(place * PI)).toFloat() * HopArc.toPx()
                // Os pés encostam no alto do disco.
                val top = ground.y - SelectedDisc.toPx() / 2 - BrixSize.toPx() + 5.dp.toPx() - lift
                IntOffset((ground.x - BrixSize.toPx() / 2).roundToInt(), top.roundToInt())
            },
        )
    }
}

@Composable
private fun Modifier.stopButton(isSelected: Boolean, description: String, onClick: (() -> Unit)?): Modifier {
    if (onClick == null) return this
    return clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onClick,
    ).clearAndSetSemantics {
        contentDescription = description
        role = Role.Button
        selected = isSelected
        onClick {
            onClick()
            true
        }
    }
}

/** Uma curva suave de uma borda à outra, com as paradas espalhadas por igual. Medidas em pixels. */
internal class RiverGeometry(
    private val width: Float,
    private val height: Float,
    private val stops: Int,
    private val density: Float,
) {
    /** Mais longe do que isto, as paradas deixariam de parecer um caminho. */
    val gap: Float = min((width - MARGIN * 2 * density) / (stops - 1).coerceAtLeast(1), WIDEST_GAP * density)

    /** Onde fica uma parada; entre dois números inteiros, a água entre elas. */
    fun stop(place: Float): Offset {
        val x = width / 2 + (place - (stops - 1) / 2f) * gap
        return Offset(x, surface(x))
    }

    private fun surface(x: Float): Float {
        if (width <= 0f) return height * 0.7f
        return height * 0.7f + sin(x / width * 2 * PI - 0.4).toFloat() * SWAY * density
    }

    val path: Path by lazy {
        Path().apply {
            val step = 6 * density
            var x = -2 * step
            moveTo(x, surface(x))
            while (x < width + 2 * step) {
                x += step
                lineTo(x, surface(x))
            }
        }
    }

    private companion object {
        const val WIDEST_GAP = 130f
        const val MARGIN = 48f
        const val SWAY = 13f
    }
}

/** O disco de uma parada: verde na atual, com anel verde nas feitas e apagado nas trancadas. */
@Composable
private fun RiverStopDisc(number: Int, status: RiverStopStatus, isSelected: Boolean) {
    val colors = BryqoTheme.colors
    val isOpen = status != RiverStopStatus.LOCKED
    val face = when {
        isSelected && isOpen -> colors.primary
        !isSelected && status == RiverStopStatus.COMPLETED -> RiverColors.CompletedFace
        else -> colors.elevatedSurface
    }
    val ring = when (status) {
        RiverStopStatus.LOCKED -> if (isSelected) colors.stone else RiverColors.LockedRing
        RiverStopStatus.COMPLETED -> if (isSelected) RiverColors.SelectedRing else colors.primary
        RiverStopStatus.AVAILABLE -> if (isSelected) RiverColors.SelectedRing else colors.sun
    }
    val ink = when {
        isSelected && isOpen -> colors.onPrimary
        status == RiverStopStatus.COMPLETED -> colors.primary
        status == RiverStopStatus.AVAILABLE -> colors.sun
        else -> RiverColors.LockedInk
    }
    val edge = if (isSelected && isOpen) colors.primaryShadow else RiverColors.Edge
    val ringWidth = if (isSelected) 4.dp else 2.5.dp
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(if (isSelected) SelectedDisc else Disc)
            .drawBehind {
                val radius = size.minDimension / 2
                drawCircle(edge, radius, center.copy(y = center.y + DiscDepth.toPx()))
                drawCircle(face, radius)
                drawCircle(ring, radius - ringWidth.toPx() / 2, style = Stroke(ringWidth.toPx()))
            },
    ) {
        // O disco não cresce com a letra do sistema, então o que vai dentro também não.
        if (status == RiverStopStatus.COMPLETED) {
            Icon(
                Icons.Rounded.Check,
                contentDescription = null,
                tint = ink,
                modifier = Modifier.size(if (isSelected) 32.dp else 24.dp),
            )
        } else {
            val size: Dp = if (isSelected) 22.dp else 17.dp
            Text(
                number.toString(),
                style = TextStyle(
                    fontSize = with(LocalDensity.current) { size.toSp() },
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = ink,
            )
        }
    }
}

/** O vale ao longe: a lua, umas estrelas e três linhas de morros. Desenhado uma vez só. */
private fun Modifier.nightHills(background: Color, glow: Color): Modifier = drawWithCache {
    val sky = Brush.verticalGradient(listOf(background, RiverColors.Sky, background))
    // Alta o bastante para não encostar no Brix da parada embaixo dela.
    val moon = Offset(size.width * 0.84f, size.height * 0.15f)
    val moonlight = Brush.radialGradient(
        0.24f to glow.copy(alpha = 0.32f),
        1f to glow.copy(alpha = 0f),
        center = moon,
        radius = 34.dp.toPx(),
    )
    val hills = listOf(
        hill(size, top = 0.5f, sway = 0.09f, shift = 0.6f, density) to RiverColors.FarHill,
        hill(size, top = 0.6f, sway = 0.07f, shift = 2.9f, density) to RiverColors.NearHill,
        // A margem de cá some na página.
        hill(size, top = 0.82f, sway = 0.04f, shift = 4.4f, density) to background,
    )
    onDrawBehind {
        drawRect(sky)
        drawCircle(moonlight, 34.dp.toPx(), moon)
        drawCircle(RiverColors.Moon, 13.dp.toPx(), moon)
        drawStars()
        hills.forEach { (path, color) -> drawPath(path, color) }
    }
}

/** Posição em fração da cena e raio em dp. */
private val Stars = listOf(
    Offset(0.09f, 0.3f) to 1.2f,
    Offset(0.27f, 0.2f) to 1.6f,
    Offset(0.44f, 0.3f) to 1.1f,
    Offset(0.6f, 0.17f) to 1.5f,
    Offset(0.7f, 0.36f) to 1.1f,
)

private fun DrawScope.drawStars() = Stars.forEach { (place, radius) ->
    drawCircle(
        Color(0xFFE6EAE7).copy(alpha = 0.5f),
        radius.dp.toPx(),
        Offset(place.x * size.width, place.y * size.height),
    )
}

private fun hill(size: Size, top: Float, sway: Float, shift: Float, density: Float) = Path().apply {
    val step = 6 * density
    moveTo(0f, size.height)
    var x = 0f
    while (x <= size.width + step) {
        lineTo(x, size.height * (top + sin(x / size.width * 5 + shift) * sway))
        x += step
    }
    lineTo(size.width + step, size.height)
    close()
}

@Preview(widthDp = 390, heightDp = 236)
@Composable
private fun RiverScenePreview() {
    BryqoTheme {
        RiverScene(
            statuses = listOf(RiverStopStatus.COMPLETED, RiverStopStatus.AVAILABLE, RiverStopStatus.LOCKED),
            selectedIndex = 1,
            mood = BrixMood.HAPPY,
        )
    }
}
