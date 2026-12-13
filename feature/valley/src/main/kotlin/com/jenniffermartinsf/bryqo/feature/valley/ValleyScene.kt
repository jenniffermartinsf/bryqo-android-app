package com.jenniffermartinsf.bryqo.feature.valley

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixAvatar
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import kotlin.math.roundToInt

private object SceneColors {
    val SkyTop = Color(0xFF111512)
    val SkyBottom = Color(0xFF181D19)
    val Sun = Color(0xFFDFA839)
    val Star = Color(0xFF5E635D)
    val HillBack = Color(0xFF19462A)
    val HillFront = Color(0xFF357756)
    val River = Color(0xFF3F8B90)
    val Log = Color(0xFF8C6445)
    val LogTop = Color(0xFFA67B57)
    val Overlay = Color(0xE6181D19)
    val Pending = Color(0xFF2F342F)
    val Building = Color(0xFF90D6A1)
}

private const val SCENE_WIDTH = 350f
private const val SCENE_HEIGHT = 256f

/**
 * A cena do vale: céu noturno, sol, colinas, rio e a obra da unidade atual. Cada lição é um
 * tronco: os concluídos ficam prontos e o da próxima lição aparece translúcido, pulsando.
 */
@Composable
internal fun ValleyScene(project: ValleyProject, projectName: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    val description = stringResource(
        R.string.feature_valley_scene_description,
        projectName,
        project.completedLessons,
        project.totalLessons,
    )
    val transition = rememberInfiniteTransition(label = "building")
    val pulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "pulse",
    )
    val wheel by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing)),
        label = "wheel",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(SCENE_WIDTH / SCENE_HEIGHT)
            .clip(shape)
            .border(1.dp, BryqoTheme.colors.border, shape)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawLandscape()
            drawProject(project, buildingAlpha = pulse, wheelAngle = if (project.nextLesson != null) wheel else 0f)
        }
        ProjectCard(project, projectName, Modifier.align(Alignment.TopStart).padding(16.dp))
        BrixStatus(
            done = project.nextLesson == null,
            modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
        )
    }
}

@Composable
private fun ProjectCard(project: ValleyProject, name: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .widthIn(max = 220.dp)
            .background(SceneColors.Overlay, shape)
            .border(1.dp, BryqoTheme.colors.border, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.Water,
                contentDescription = null,
                tint = BryqoTheme.colors.river,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                name,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                color = BryqoTheme.colors.textPrimary,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            SegmentedProgress(
                done = project.completedLessons,
                total = project.totalLessons,
                current = null,
                segmentWidth = 30.dp,
                height = 5.dp,
            )
            Spacer(Modifier.width(10.dp))
            Text(
                stringResource(R.string.feature_valley_percent, (project.progress * 100).roundToInt()),
                style = MonoSmall,
                color = BryqoTheme.colors.textSecondary,
            )
        }
    }
}

@Composable
private fun BrixStatus(done: Boolean, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .background(SceneColors.Overlay, CircleShape)
            .border(1.dp, BryqoTheme.colors.border, CircleShape)
            .padding(start = 6.dp, end = 14.dp, top = 4.dp, bottom = 4.dp),
    ) {
        BrixAvatar(size = 24.dp)
        Spacer(Modifier.width(6.dp))
        Text(
            stringResource(if (done) R.string.feature_valley_brix_done else R.string.feature_valley_brix_building),
            style = MaterialTheme.typography.labelMedium,
            color = BryqoTheme.colors.textPrimary,
        )
    }
}

/**
 * Barra em segmentos, um por lição: [done] verdes, o [current] em âmbar e o resto apagado.
 * Com [segmentWidth] nulo, os segmentos dividem a largura disponível.
 */
@Composable
internal fun SegmentedProgress(
    done: Int,
    total: Int,
    current: Int?,
    modifier: Modifier = Modifier,
    segmentWidth: Dp? = null,
    height: Dp = 6.dp,
) {
    val colors = BryqoTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = modifier.clearAndSetSemantics { }) {
        repeat(total) { index ->
            val color = when {
                index < done -> colors.primary
                index == current -> colors.sun
                else -> SceneColors.Pending
            }
            val size = if (segmentWidth != null) Modifier.width(segmentWidth) else Modifier.weight(1f)
            Box(size.height(height).background(color, CircleShape))
        }
    }
}

internal val MonoSmall = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    letterSpacing = 1.sp,
    fontWeight = FontWeight.Medium,
)

private fun DrawScope.drawLandscape() {
    val sx = size.width / SCENE_WIDTH
    val sy = size.height / SCENE_HEIGHT
    fun Path.m(x: Float, y: Float) = moveTo(x * sx, y * sy)
    fun Path.c(x1: Float, y1: Float, x2: Float, y2: Float, x: Float, y: Float) =
        cubicTo(x1 * sx, y1 * sy, x2 * sx, y2 * sy, x * sx, y * sy)
    fun Path.closeAtBottom() {
        lineTo(SCENE_WIDTH * sx, SCENE_HEIGHT * sy)
        lineTo(0f, SCENE_HEIGHT * sy)
        close()
    }

    drawRect(Brush.verticalGradient(listOf(SceneColors.SkyTop, SceneColors.SkyBottom)))
    drawCircle(SceneColors.Star, radius = 1.2f * sx, center = Offset(210f * sx, 54f * sy))
    drawCircle(SceneColors.Star, radius = 1.2f * sx, center = Offset(317f * sx, 84f * sy))
    drawCircle(SceneColors.Star, radius = 1f * sx, center = Offset(150f * sx, 30f * sy))
    drawCircle(SceneColors.Sun, radius = 24f * sx, center = Offset(283f * sx, 63f * sy))
    drawPath(
        Path().apply {
            m(0f, 142f)
            c(80f, 120f, 170f, 132f, 235f, 132f)
            c(295f, 132f, 330f, 118f, 350f, 124f)
            closeAtBottom()
        },
        SceneColors.HillBack,
    )
    drawPath(
        Path().apply {
            m(0f, 176f)
            c(100f, 162f, 210f, 180f, 350f, 152f)
            closeAtBottom()
        },
        SceneColors.HillFront,
    )
    drawPath(
        Path().apply {
            m(0f, 206f)
            c(120f, 198f, 230f, 214f, 350f, 200f)
            closeAtBottom()
        },
        SceneColors.River,
    )
}

/** Troncos da obra, lado a lado sobre o rio, e a roda d'água à direita. */
private fun DrawScope.drawProject(project: ValleyProject, buildingAlpha: Float, wheelAngle: Float) {
    val sx = size.width / SCENE_WIDTH
    val sy = size.height / SCENE_HEIGHT
    val logWidth = 23f
    val gap = 8f
    val count = project.totalLessons
    val startX = 196f - (count - 1) * (logWidth + gap) / 2f - logWidth / 2f
    repeat(count) { index ->
        // Alturas alternadas, como troncos de verdade.
        val top = if (index % 2 == 0) 181f else 175f
        val left = startX + index * (logWidth + gap)
        val topLeft = Offset(left * sx, top * sy)
        val logSize = Size(logWidth * sx, (218f - top) * sy)
        val radius = CornerRadius(3f * sx)
        when {
            index < project.completedLessons -> {
                drawRoundRect(SceneColors.Log, topLeft, logSize, radius)
                drawRoundRect(SceneColors.LogTop, topLeft, Size(logSize.width, 4f * sy), radius)
            }
            index == project.completedLessons && project.nextLesson != null ->
                drawRoundRect(SceneColors.Building.copy(alpha = buildingAlpha * 0.5f), topLeft, logSize, radius)
        }
    }
    // Roda d'água: gira devagar enquanto a obra está em andamento.
    val center = Offset(258f * sx, 184f * sy)
    val radius = 16f * sx
    drawCircle(SceneColors.Log, radius = radius, center = center, style = Stroke(width = 3f * sx))
    rotate(degrees = wheelAngle, pivot = center) {
        drawLine(SceneColors.Log, Offset(center.x - radius, center.y), Offset(center.x + radius, center.y), 3f * sx)
        drawLine(SceneColors.Log, Offset(center.x, center.y - radius), Offset(center.x, center.y + radius), 3f * sx)
    }
}
