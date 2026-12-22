package com.jenniffermartinsf.bryqo.feature.learn

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

internal object TrackColors {
    val DryBed = Color(0xFF343B35)
    val Shine = Color(0xB3A9D1FF)
    val Lake = Color(0xFF1D3F63)
    val OnLake = Color(0xFFD6E9FF)
    val Current = Color(0xFF7DBBFF)
    val LogLine = Color(0xFF6E4E32)
    val LockedTitle = Color(0xFFB4BBB4)
}

/** O leito seco inteiro e, por cima, a água até onde o progresso chegou. */
internal fun DrawScope.drawStream(stream: Path, progress: Float, water: Color) {
    drawPath(stream, TrackColors.DryBed, style = Stroke(22.dp.toPx(), cap = StrokeCap.Round))
    if (progress <= 0f) return
    val measure = PathMeasure().apply { setPath(stream, false) }
    val filled = Path().also { measure.getSegment(0f, measure.length * progress, it) }
    drawPath(filled, water, style = Stroke(14.dp.toPx(), cap = StrokeCap.Round))
    drawPath(filled, TrackColors.Shine, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
}

/** A represa no pé da tela: a água onde os braços chegam, contida pelos troncos. */
internal fun DrawScope.drawLake(top: Float, water: Color, wood: Color) {
    val wave = 12.dp.toPx()
    val surface = Path().apply {
        moveTo(0f, top)
        cubicTo(size.width * 0.25f, top - wave, size.width * 0.35f, top - wave, size.width * 0.5f, top)
        cubicTo(size.width * 0.65f, top + wave, size.width * 0.75f, top + wave, size.width, top)
    }
    val body = Path().apply {
        addPath(surface)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(body, TrackColors.Lake)
    drawPath(surface, water, style = Stroke(3.dp.toPx()))
    val log = 16.dp.toPx()
    repeat(2) { index ->
        val origin = Offset(-log, size.height - log * (2 - index))
        val logSize = Size(size.width + log * 2, log)
        drawRoundRect(wood, origin, logSize, CornerRadius(log / 2))
        drawRoundRect(TrackColors.LogLine, origin, logSize, CornerRadius(log / 2), style = Stroke(1.5.dp.toPx()))
    }
}

/** O rio em miniatura no topo de Aprender, com a trilha atual acesa. */
@Composable
internal fun MiniRiver(count: Int, currentIndex: Int, modifier: Modifier = Modifier) {
    val water = BryqoTheme.colors.river
    Canvas(modifier.size(40.dp)) {
        val stroke = Stroke(5.dp.toPx(), cap = StrokeCap.Round)
        val step = if (count > 1) 18.dp.toPx() / (count - 1) else 0f
        repeat(count) { index ->
            val x = 5.dp.toPx() + step * index
            val y = 5.dp.toPx() + step * index * 0.8f
            val stream = Path().apply {
                moveTo(size.width - 3.dp.toPx(), y)
                cubicTo(x + 8.dp.toPx(), y, x, y + 3.dp.toPx(), x, y + 13.dp.toPx())
                lineTo(x, size.height - 3.dp.toPx())
            }
            drawPath(stream, if (index == currentIndex) water else TrackColors.DryBed, style = stroke)
        }
    }
}
