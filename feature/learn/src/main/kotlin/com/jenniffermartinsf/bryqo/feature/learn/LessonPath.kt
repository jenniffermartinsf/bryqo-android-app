package com.jenniffermartinsf.bryqo.feature.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.learning.LessonStatus

internal object PathColors {
    val Road = Color(0xFF4A6B52)
    val RoadLocked = Color(0xFF2A302B)
    val Ring = Color(0xFF9E7C30)
    val NodeIcon = Color(0xFF00391B)
    val CompletedShadow = Color(0xFF124D2C)
    val LockedNode = Color(0xFF262B27)
    val LockedShadow = Color(0xFF1A1E1B)
    val LockedIcon = Color(0xFF6B736B)
    val BadgeBackground = Color(0xFF313631)
    val BadgeBorder = Color(0xFF5C4C27)
    val Label = Color(0xFFE0E4DD)
}

/** Onde cada lição fica na largura da trilha: esquerda, centro, direita, centro... */
private val ZigZag = floatArrayOf(0.24f, 0.5f, 0.76f, 0.5f)

private val NodeSize = 64.dp
private val CurrentNodeSize = 80.dp
private val RingGap = 6.dp
private val NodeDepth = 5.dp
private val RowGap = 20.dp

/**
 * As lições de uma unidade em zigue-zague, ligadas por uma estrada. As concluídas mostram o XP
 * ganho, a atual ganha um anel dourado e "Começar agora", e as bloqueadas ficam apagadas.
 */
@Composable
internal fun LessonPath(unit: UnitUi, onLessonClick: (String) -> Unit, modifier: Modifier = Modifier) {
    val currentId = unit.currentLessonId
    // Centro de cada nó, preenchido na medição e lido no desenho da estrada (que vem depois).
    val centers = remember(unit.lessons.size) { MutableList(unit.lessons.size) { Offset.Zero } }
    val roadWidth = 10.dp
    Layout(
        modifier = modifier.drawBehind {
            for (i in 1 until centers.size) {
                val from = centers[i - 1]
                val to = centers[i]
                val midY = (from.y + to.y) / 2
                val road = Path().apply {
                    moveTo(from.x, from.y)
                    cubicTo(from.x, midY, to.x, midY, to.x, to.y)
                }
                val reached = unit.lessons[i].status != LessonStatus.LOCKED
                drawPath(
                    road,
                    if (reached) PathColors.Road else PathColors.RoadLocked,
                    style = Stroke(roadWidth.toPx(), cap = StrokeCap.Round),
                )
            }
        },
        content = {
            unit.lessons.forEach { lesson ->
                LessonStop(
                    lesson = lesson,
                    isCurrent = lesson.id == currentId,
                    onClick = { onLessonClick(lesson.id) },
                )
            }
        },
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val childConstraints = Constraints(maxWidth = (width * 0.62f).toInt())
        val placeables = measurables.map { it.measure(childConstraints) }
        val gap = RowGap.roundToPx()
        var y = 0
        val positions = placeables.mapIndexed { index, placeable ->
            val lesson = unit.lessons[index]
            val nodeOuter = nodeOuterSize(lesson.id == currentId).toPx()
            val target = ZigZag[index % ZigZag.size] * width
            val x = (target - placeable.width / 2f).toInt().coerceIn(0, (width - placeable.width).coerceAtLeast(0))
            centers[index] = Offset(x + placeable.width / 2f, y + nodeOuter / 2f)
            val position = x to y
            y += placeable.height + gap
            position
        }
        val height = (y - gap).coerceAtLeast(0)
        layout(width, height) {
            placeables.forEachIndexed { index, placeable ->
                placeable.place(positions[index].first, positions[index].second)
            }
        }
    }
}

private fun nodeOuterSize(isCurrent: Boolean): Dp = if (isCurrent) CurrentNodeSize + RingGap * 2 + 4.dp else NodeSize

@Composable
private fun LessonStop(lesson: LessonUi, isCurrent: Boolean, onClick: () -> Unit) {
    val enabled = lesson.status != LessonStatus.LOCKED
    val description = when (lesson.status) {
        LessonStatus.COMPLETED -> stringResource(
            R.string.feature_learn_lesson_completed_a11y,
            lesson.title,
            lesson.xpReward,
        )
        LessonStatus.AVAILABLE -> stringResource(R.string.feature_learn_lesson_available_a11y, lesson.title)
        LessonStatus.LOCKED -> stringResource(R.string.feature_learn_lesson_locked_a11y, lesson.title)
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clearAndSetSemantics {
            contentDescription = description
            if (enabled) {
                role = Role.Button
                onClick {
                    onClick()
                    true
                }
            }
        },
    ) {
        Box(Modifier.size(nodeOuterSize(isCurrent)), contentAlignment = Alignment.Center) {
            if (isCurrent) {
                Box(
                    Modifier
                        .size(nodeOuterSize(true))
                        .border(2.dp, PathColors.Ring, CircleShape),
                )
            }
            LessonNode(lesson.status, isCurrent, enabled, onClick)
            if (lesson.status == LessonStatus.COMPLETED) {
                XpBadge(
                    lesson.xpReward,
                    Modifier
                        .align(Alignment.TopStart)
                        .offset(x = NodeSize * 0.62f, y = (-10).dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            lesson.title,
            style = if (isCurrent) {
                MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            } else {
                MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
            },
            color = if (enabled) PathColors.Label else BryqoTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        if (isCurrent) {
            Spacer(Modifier.height(4.dp))
            Text(stringResource(R.string.feature_learn_lesson_start), style = MonoSmall, color = BryqoTheme.colors.sun)
        }
    }
}

/** Círculo com "profundidade": a sombra sólida embaixo dá o mesmo ar dos botões. */
@Composable
private fun LessonNode(status: LessonStatus, isCurrent: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val colors = BryqoTheme.colors
    val size = if (isCurrent) CurrentNodeSize else NodeSize
    val (face, shadow) = when {
        status == LessonStatus.LOCKED -> PathColors.LockedNode to PathColors.LockedShadow
        isCurrent -> colors.primary to colors.primaryShadow
        else -> colors.primary to PathColors.CompletedShadow
    }
    Box(Modifier.size(size)) {
        Box(
            Modifier
                .size(size)
                .offset(y = NodeDepth / 2)
                .background(shadow, CircleShape),
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .offset(y = -NodeDepth / 2)
                .clip(CircleShape)
                .background(face)
                .clickable(enabled = enabled, onClick = onClick),
        ) {
            val icon = when {
                status == LessonStatus.LOCKED -> Icons.Rounded.Lock
                status == LessonStatus.COMPLETED -> Icons.Rounded.Check
                else -> Icons.Rounded.Star
            }
            Icon(
                icon,
                contentDescription = null,
                tint = if (status == LessonStatus.LOCKED) PathColors.LockedIcon else PathColors.NodeIcon,
                modifier = Modifier.size(if (isCurrent) 34.dp else 26.dp),
            )
        }
    }
}

@Composable
private fun XpBadge(xp: Int, modifier: Modifier = Modifier) {
    Text(
        stringResource(R.string.feature_learn_lesson_xp, xp),
        style = MonoSmall.copy(fontSize = 11.sp),
        color = BryqoTheme.colors.sun,
        modifier = modifier
            .background(PathColors.BadgeBackground, CircleShape)
            .border(1.dp, PathColors.BadgeBorder, CircleShape)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}
