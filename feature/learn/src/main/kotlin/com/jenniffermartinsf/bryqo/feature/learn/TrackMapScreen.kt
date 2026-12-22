package com.jenniffermartinsf.bryqo.feature.learn

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixAvatar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import kotlin.math.max
import kotlin.math.roundToInt

private const val WATER_MILLIS = 900

/** Onde começam os textos; à esquerda fica o rio. */
private val TextStart = 124.dp
private val RowPadding = 12.dp
private val MinRowGap = 12.dp
private val MaxRowGap = 72.dp
private val LakeHeight = 92.dp
private val LakeTextTop = 24.dp

/** Os troncos e um respiro acima deles: o texto da represa nunca encosta. */
private val LakeTextBottom = 40.dp
private val BrixSize = 58.dp

@Composable
internal fun TrackMapScreen(onClose: () -> Unit, viewModel: TrackMapViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isDone = uiState?.isDone == true
    LaunchedEffect(isDone) { if (isDone) onClose() }
    TrackMapContent(uiState, onTrackClick = viewModel::select, onClose = onClose)
}

@Composable
internal fun TrackMapContent(uiState: TrackMapUiState?, onTrackClick: (String) -> Unit, onClose: () -> Unit) {
    BryqoScreen {
        Column(Modifier.fillMaxSize()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
            ) {
                Text(
                    stringResource(R.string.feature_learn_tracks_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = BryqoTheme.colors.textPrimary,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                IconButton(onClick = onClose) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.feature_learn_tracks_close),
                        tint = BryqoTheme.colors.textPrimary,
                    )
                }
            }
            if (uiState != null) {
                BoxWithConstraints(Modifier.weight(1f)) {
                    val viewport = maxHeight
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        River(uiState, viewport, onTrackClick)
                    }
                }
            }
        }
    }
}

/**
 * Cada trilha é um braço do rio que desce até a represa. A água cobre a parte já concluída, e o Brix
 * fica na ponta dela, na trilha atual. O desenho é decorativo: cada linha diz o progresso em texto.
 */
@Composable
private fun River(uiState: TrackMapUiState, viewport: Dp, onTrackClick: (String) -> Unit) {
    // A água corre uma vez, ao abrir. Com as animações desligadas, já aparece no lugar.
    var hasFlowed by rememberSaveable { mutableStateOf(false) }
    val flow = remember { Animatable(if (hasFlowed) 1f else 0f) }
    LaunchedEffect(Unit) {
        flow.animateTo(1f, tween(WATER_MILLIS, easing = FastOutSlowInEasing))
        hasFlowed = true
    }
    // Preenchidos na medição e lidos no desenho, que vem depois.
    val streams = remember(uiState.tracks.size) { MutableList(uiState.tracks.size) { Path() } }
    val lakeTop = remember { mutableFloatStateOf(0f) }
    val colors = BryqoTheme.colors
    Layout(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup()
            .drawBehind {
                streams.forEachIndexed { index, stream ->
                    drawStream(stream, uiState.tracks[index].progress * flow.value, colors.river)
                }
                drawLake(lakeTop.floatValue, colors.river, colors.wood)
            },
        content = {
            uiState.tracks.forEach { track ->
                TrackRow(track, isCurrent = track.id == uiState.currentTrackId, onClick = { onTrackClick(track.id) })
            }
            Text(
                pluralStringResource(
                    R.plurals.feature_learn_tracks_total,
                    uiState.totalLessons,
                    uiState.completedLessons,
                    uiState.totalLessons,
                ),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TrackColors.OnLake,
            )
            BrixAvatar(mood = BrixMood.HAPPY, size = BrixSize)
        },
    ) { measurables, constraints ->
        val textStart = TextStart.roundToPx()
        val rowPadding = RowPadding.roundToPx()
        val rows = measurables.dropLast(2).map {
            it.measure(Constraints(maxWidth = constraints.maxWidth - textStart))
        }
        val total = measurables[rows.size].measure(
            Constraints(maxWidth = constraints.maxWidth - textStart - rowPadding * 2),
        )
        val brix = measurables.last().measure(Constraints())

        val rowsHeight = rows.sumOf { it.height }
        val lake = max(LakeHeight.roundToPx(), total.height + (LakeTextTop + LakeTextBottom).roundToPx())
        val free = viewport.roundToPx() - rowsHeight - lake
        val gap = (free / rows.size.coerceAtLeast(1)).coerceIn(MinRowGap.roundToPx(), MaxRowGap.roundToPx())
        val height = max(viewport.roundToPx(), rowsHeight + gap * rows.size + lake)

        lakeTop.floatValue = (height - lake).toFloat()

        var y = 0
        val tops = rows.mapIndexed { index, row ->
            val source = y + rowPadding + MaterialTitleCenter.toPx()
            streams[index] = streamPath(index, rows.size, source, lakeTop.floatValue)
            y.also { y += row.height + gap }
        }
        layout(constraints.maxWidth, height) {
            rows.forEachIndexed { index, row -> row.place(textStart, tops[index]) }
            total.place(textStart + rowPadding, height - lake + LakeTextTop.roundToPx())

            val current = uiState.tracks.indexOfFirst { it.id == uiState.currentTrackId }
            if (current >= 0) {
                val measure = PathMeasure().apply { setPath(streams[current], false) }
                val tip = measure.getPosition(measure.length * uiState.tracks[current].progress * flow.value)
                val x = (tip.x - brix.width / 2f).coerceIn(0f, (textStart - brix.width).toFloat())
                brix.place(x.roundToInt(), (tip.y - brix.height * 0.58f).roundToInt().coerceAtLeast(0))
            }
        }
    }
}

/** Meia linha do título (`headlineSmall`), para o braço nascer na altura do nome da trilha. */
private val MaterialTitleCenter = 14.sp

/** O braço nasce ao lado do nome, faz a curva e desce no próprio canal até a represa. */
private fun Density.streamPath(index: Int, count: Int, sourceY: Float, lakeTop: Float): Path {
    val spacing = if (count > 1) minOf(32f, 64f / (count - 1)) else 0f
    val channel = (26f + spacing * index).dp.toPx()
    val source = Offset(110.dp.toPx(), sourceY)
    return Path().apply {
        moveTo(source.x, source.y)
        cubicTo(
            channel + 30.dp.toPx(),
            source.y,
            channel,
            source.y + 12.dp.toPx(),
            channel,
            source.y + 70.dp.toPx(),
        )
        lineTo(channel, lakeTop + 12.dp.toPx())
    }
}

@Composable
private fun TrackRow(track: TrackUi, isCurrent: Boolean, onClick: () -> Unit) {
    val colors = BryqoTheme.colors
    val status = when {
        track.isLocked ->
            pluralStringResource(R.plurals.feature_learn_track_locked, track.lessonsToOpen, track.lessonsToOpen)
        track.completedLessons == 0 && !isCurrent ->
            pluralStringResource(R.plurals.feature_learn_track_new, track.totalLessons, track.totalLessons)
        else -> trackProgress(track)
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .selectable(
                selected = isCurrent,
                enabled = !track.isLocked,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(RowPadding),
    ) {
        Text(
            track.title,
            style = MaterialTheme.typography.headlineSmall,
            color = if (track.isLocked) TrackColors.LockedTitle else colors.textPrimary,
        )
        Text(track.subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        Text(
            status,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = when {
                track.isLocked -> colors.sun
                isCurrent -> TrackColors.Current
                else -> colors.textPrimary
            },
        )
    }
}

@Composable
internal fun trackProgress(track: TrackUi): String = pluralStringResource(
    R.plurals.feature_learn_track_progress,
    track.totalLessons,
    track.completedLessons,
    track.totalLessons,
)

private val previewTracks = listOf(
    TrackUi("base", "Base da programação", "Do primeiro algoritmo ao banco de dados.", 11, 41),
    TrackUi("engenharia", "Pensar como engenheiro", "Decidir, projetar e manter software.", 3, 28),
    TrackUi("ia", "Fundamentos de IA", "LLMs, RAG, agentes e como medir tudo isso.", 0, 16),
)

@Preview(widthDp = 390, heightDp = 800)
@Composable
private fun TrackMapPreview() {
    BryqoTheme { TrackMapContent(TrackMapUiState(previewTracks, "base"), {}, {}) }
}

@Preview(widthDp = 360, heightDp = 640, fontScale = 2f)
@Composable
private fun TrackMapLockedLargeFontPreview() {
    val tracks = previewTracks.mapIndexed { index, track ->
        if (index == 0) track.copy(completedLessons = 1) else track.copy(completedLessons = 0, lessonsToOpen = 2)
    }
    BryqoTheme { TrackMapContent(TrackMapUiState(tracks, "base"), {}, {}) }
}
