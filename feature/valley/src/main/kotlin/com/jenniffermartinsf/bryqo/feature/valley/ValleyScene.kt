package com.jenniffermartinsf.bryqo.feature.valley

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
    val Overlay = Color(0xEB141916)
    val Pending = Color(0xFF2F342F)
}

private const val SCENE_WIDTH = 350f
private const val SCENE_HEIGHT = 256f

/** A cena do vale: o diorama da obra e, por cima, o andamento dela e o que o Brix está fazendo. */
@Composable
internal fun ValleyScene(project: ValleyProject, projectName: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    val description = stringResource(
        R.string.feature_valley_scene_description,
        projectName,
        project.completedLessons,
        project.totalLessons,
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(SCENE_WIDTH / SCENE_HEIGHT)
            .clip(shape)
            .border(1.dp, BryqoTheme.colors.border, shape)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        ValleyDiorama(project, Modifier.fillMaxSize())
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
