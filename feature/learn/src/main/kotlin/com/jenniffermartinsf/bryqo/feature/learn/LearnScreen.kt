package com.jenniffermartinsf.bryqo.feature.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoButtonState
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoDivider
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoRow
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTopicTitle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTrainingRow
import com.jenniffermartinsf.bryqo.core.designsystem.component.RiverScene
import com.jenniffermartinsf.bryqo.core.designsystem.component.RiverStopStatus
import com.jenniffermartinsf.bryqo.core.designsystem.component.TrainingRowState
import com.jenniffermartinsf.bryqo.core.designsystem.component.formatted
import com.jenniffermartinsf.bryqo.core.designsystem.component.isHugeFont
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.learning.LessonStatus
import com.jenniffermartinsf.bryqo.domain.practice.TrainingStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** O rio aparece como estava antes da lição; só depois a nova parada se acende. */
private const val REVEAL_DELAY_MILLIS = 600L

@Composable
internal fun LearnScreen(
    onLessonClick: (String) -> Unit,
    onReviewClick: () -> Unit,
    onTrainingClick: () -> Unit,
    onWorkshopClick: () -> Unit,
    onTracksClick: () -> Unit,
    viewModel: LearnViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LearnContent(uiState, onLessonClick, onReviewClick, onTrainingClick, onWorkshopClick, onTracksClick)
}

@Composable
internal fun LearnContent(
    uiState: LearnUiState,
    onLessonClick: (String) -> Unit,
    onReviewClick: () -> Unit,
    onTrainingClick: () -> Unit,
    onWorkshopClick: () -> Unit,
    onTracksClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(BryqoTheme.colors.background)
            .statusBarsPadding(),
    ) {
        when (uiState) {
            LearnUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            // Cada trilha abre na própria lição, sem herdar a escolha nem a rolagem da anterior.
            is LearnUiState.Ready -> key(uiState.currentTrack?.id) {
                LearnTrail(uiState, onLessonClick, onReviewClick, onTrainingClick, onWorkshopClick, onTracksClick)
            }
        }
    }
}

/** As lições da unidade no rio e, embaixo, a escolhida com o botão dela. */
@Composable
private fun LearnTrail(
    state: LearnUiState.Ready,
    onLessonClick: (String) -> Unit,
    onReviewClick: () -> Unit,
    onTrainingClick: () -> Unit,
    onWorkshopClick: () -> Unit,
    onTracksClick: () -> Unit,
) {
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    // A lição tocada; sem ela, o rio acompanha o progresso.
    var chosenId by rememberSaveable { mutableStateOf<String?>(null) }
    val unrevealed = rememberUnrevealedLesson(state, onReveal = { chosenId = null })
    val stop = chosenId?.let(state::stopOf)
        ?: unrevealed?.let(state::stopBefore)
        ?: state.currentStop

    // Com a letra muito grande, um cabeçalho fixo tomaria metade da tela.
    val fixedHeader = !isHugeFont
    Column {
        if (fixedHeader) TrackHeader(state, onTracksClick)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().verticalScroll(scroll),
        ) {
            if (!fixedHeader) TrackHeader(state, onTracksClick)
            if (stop == null) return@Column
            val unit = stop.unit
            UnitLine(unit)
            // Outra unidade é outro trecho do rio: o Brix não salta de uma para a outra.
            key(unit.id) {
                LessonRiver(unit, stop.index, unrevealed) { index ->
                    haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    chosenId = unit.lessons[index].id
                }
            }
            Column(
                Modifier
                    .widthIn(max = BryqoLayout.readableWidth)
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
            ) {
                val lesson = unit.lessons[stop.index]
                ChosenLesson(
                    number = stop.index + 1,
                    lesson = lesson,
                    status = if (lesson.id == unrevealed) LessonStatus.LOCKED else lesson.status,
                    onStart = { onLessonClick(lesson.id) },
                )
                Spacer(Modifier.height(20.dp))
                BryqoDivider()
                TodayRows(state, onReviewClick, onTrainingClick, onWorkshopClick)
                OtherUnits(state, shownId = unit.id) { opened ->
                    chosenId = (opened.currentLessonId ?: opened.lessons.firstOrNull()?.id)
                    scope.launch { scroll.animateScrollTo(0) }
                }
            }
        }
    }
}

/**
 * A lição que a última conclusão abriu, enquanto o rio ainda não a mostrou aberta. Depois de um instante ela
 * se acende, o Brix salta até lá e o leitor de tela ouve o nome dela.
 */
@Composable
private fun rememberUnrevealedLesson(state: LearnUiState.Ready, onReveal: () -> Unit): String? {
    val current = state.currentStop?.lesson
    val resources = LocalResources.current
    var revealedId by rememberSaveable { mutableStateOf(current?.id) }
    var announcement by remember { mutableStateOf<String?>(null) }
    val isUnlock = current != null &&
        current.status == LessonStatus.AVAILABLE &&
        current.id != revealedId &&
        state.stopBefore(current.id)?.lesson?.id == revealedId

    LaunchedEffect(current?.id) {
        if (isUnlock) {
            delay(REVEAL_DELAY_MILLIS)
            onReveal()
            announcement = resources.getString(R.string.feature_learn_lesson_unlocked, current.title)
        }
        revealedId = current?.id
    }
    announcement?.let { text ->
        Box(
            Modifier.size(1.dp).semantics {
                contentDescription = text
                liveRegion = LiveRegionMode.Polite
            },
        )
        LaunchedEffect(text) {
            delay(3_000)
            announcement = null
        }
    }
    return current?.id.takeIf { isUnlock }
}

/** A trilha atual, sempre à vista, e o XP. Tocar no nome abre o rio com todas elas. */
@Composable
private fun TrackHeader(state: LearnUiState.Ready, onTracksClick: () -> Unit) {
    val colors = BryqoTheme.colors
    val name: @Composable (Modifier) -> Unit = { modifier ->
        val tap = if (state.canSwitchTrack) {
            Modifier.clickable(
                onClickLabel = stringResource(R.string.feature_learn_track_switch),
                role = Role.Button,
                onClick = onTracksClick,
            )
        } else {
            Modifier
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = modifier.then(tap).heightIn(min = BryqoLayout.minTouchTarget),
        ) {
            Text(
                state.currentTrack?.title.orEmpty(),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (state.canSwitchTrack) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = colors.textSecondary)
            }
        }
    }
    val xpLabel = pluralStringResource(R.plurals.feature_learn_xp_a11y, state.xp, state.xp)
    val xp: @Composable () -> Unit = {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.clearAndSetSemantics { contentDescription = xpLabel },
        ) {
            Icon(Icons.Rounded.Star, contentDescription = null, tint = colors.sun, modifier = Modifier.size(22.dp))
            Text(state.xp.formatted(), style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
        }
    }
    val container = Modifier
        .widthIn(max = BryqoLayout.readableWidth)
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 4.dp)
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
        if (isHugeFont) {
            Column(container) {
                name(Modifier.fillMaxWidth())
                xp()
            }
        } else {
            Row(
                container,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                name(Modifier.weight(1f))
                xp()
            }
        }
    }
}

@Composable
private fun UnitLine(unit: UnitUi) {
    val done = pluralStringResource(
        R.plurals.feature_learn_unit_lessons_a11y,
        unit.lessons.size,
        unit.completedLessons,
        unit.lessons.size,
    )
    TwoEnds(
        start = stringResource(R.string.feature_learn_unit_line, unit.number, unit.title),
        end = stringResource(R.string.feature_learn_unit_lessons, unit.completedLessons, unit.lessons.size),
        endTint = BryqoTheme.colors.success,
        endDescription = done,
        modifier = Modifier
            .widthIn(max = BryqoLayout.readableWidth)
            .padding(start = 20.dp, end = 20.dp, top = 8.dp),
    )
}

/** Uma linha pequena com um texto em cada ponta; com a letra muito grande, um embaixo do outro. */
@Composable
private fun TwoEnds(
    start: String,
    end: String,
    endTint: Color,
    modifier: Modifier = Modifier,
    endDescription: String = end,
) {
    val style = MaterialTheme.typography.bodyMedium
    val endText: @Composable () -> Unit = {
        Text(
            end,
            style = style.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
            color = endTint,
            modifier = Modifier.semantics { contentDescription = endDescription },
        )
    }
    if (isHugeFont) {
        Column(modifier.fillMaxWidth()) {
            Text(start, style = style, color = BryqoTheme.colors.textSecondary)
            endText()
        }
    } else {
        Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(start, style = style, color = BryqoTheme.colors.textSecondary, modifier = Modifier.weight(1f))
            endText()
        }
    }
}

@Composable
private fun LessonRiver(unit: UnitUi, selectedIndex: Int, unrevealedId: String?, onSelect: (Int) -> Unit) {
    val statuses = unit.lessons.map {
        when (if (it.id == unrevealedId) LessonStatus.LOCKED else it.status) {
            LessonStatus.COMPLETED -> RiverStopStatus.COMPLETED
            LessonStatus.AVAILABLE -> RiverStopStatus.AVAILABLE
            LessonStatus.LOCKED -> RiverStopStatus.LOCKED
        }
    }
    val names = mapOf(
        RiverStopStatus.COMPLETED to stringResource(R.string.feature_learn_lesson_status_completed),
        RiverStopStatus.AVAILABLE to stringResource(R.string.feature_learn_lesson_status_available),
        RiverStopStatus.LOCKED to stringResource(R.string.feature_learn_lesson_status_locked),
    )
    val resources = LocalResources.current
    RiverScene(
        statuses = statuses,
        selectedIndex = selectedIndex,
        mood = if (statuses[selectedIndex] == RiverStopStatus.LOCKED) BrixMood.THINKING else BrixMood.HAPPY,
        stopDescription = { index ->
            resources.getString(
                R.string.feature_learn_lesson_a11y,
                unit.lessons[index].title,
                index + 1,
                names.getValue(statuses[index]),
            )
        },
        onStopClick = onSelect,
        modifier = Modifier.fillMaxWidth().height(236.dp),
    )
}

/** Do que é a lição e o botão dela, sem nada em volta. */
@Composable
private fun ChosenLesson(number: Int, lesson: LessonUi, status: LessonStatus, onStart: () -> Unit) {
    val colors = BryqoTheme.colors
    val isCompleted = status == LessonStatus.COMPLETED
    Column(Modifier.fillMaxWidth()) {
        TwoEnds(
            start = stringResource(R.string.feature_learn_lesson_line, number, lesson.estimatedMinutes),
            end = if (isCompleted) {
                stringResource(R.string.feature_learn_lesson_completed)
            } else {
                stringResource(R.string.feature_learn_lesson_xp, lesson.xpReward)
            },
            endTint = if (isCompleted) colors.success else colors.sun,
        )
        Spacer(Modifier.height(12.dp))
        BryqoTopicTitle(lesson.title)
        Spacer(Modifier.height(8.dp))
        Text(lesson.subtitle, style = MaterialTheme.typography.bodyLarge, color = colors.textSecondary)
        Spacer(Modifier.height(16.dp))
        BryqoPrimaryButton(
            text = stringResource(
                if (isCompleted) R.string.feature_learn_lesson_redo else R.string.feature_learn_lesson_start,
            ),
            onClick = onStart,
            state = if (status == LessonStatus.LOCKED) {
                BryqoButtonState.Disabled(stringResource(R.string.feature_learn_lesson_blocked))
            } else {
                BryqoButtonState.Normal
            },
        )
    }
}

@Composable
private fun TodayRows(
    state: LearnUiState.Ready,
    onReviewClick: () -> Unit,
    onTrainingClick: () -> Unit,
    onWorkshopClick: () -> Unit,
) {
    val colors = BryqoTheme.colors
    state.training.row?.let {
        BryqoTrainingRow(it, onTrainingClick)
        BryqoDivider()
    }
    if (state.dueReviewCount > 0) {
        BryqoRow(
            title = pluralStringResource(
                R.plurals.feature_learn_reviews_title,
                state.dueReviewCount,
                state.dueReviewCount,
            ),
            detail = stringResource(R.string.feature_learn_reviews_description),
            onClick = onReviewClick,
            trailing = { RowIcon(Icons.Rounded.Sync, colors.river) },
        )
        BryqoDivider()
    }
    state.workshop?.let { workshop ->
        BryqoRow(
            title = stringResource(R.string.feature_learn_workshop_title),
            detail = if (workshop.isLocked) {
                stringResource(R.string.feature_learn_workshop_locked)
            } else {
                pluralStringResource(
                    R.plurals.feature_learn_workshop_progress,
                    workshop.total,
                    workshop.solved,
                    workshop.total,
                )
            },
            onClick = onWorkshopClick,
            trailing = { RowIcon(Icons.Rounded.Construction, colors.sun) },
        )
        BryqoDivider()
    }
}

/** Sem perguntas para o que já foi concluído, a linha não aparece. */
private val TrainingStatus.row: TrainingRowState?
    get() = when (this) {
        TrainingStatus.NeedsLesson -> TrainingRowState.NEEDS_LESSON
        TrainingStatus.Unavailable -> null
        is TrainingStatus.Ready -> if (completedToday > 0) TrainingRowState.DONE_TODAY else TrainingRowState.READY
    }

/** Primeiro o que vem depois; as unidades prontas ficam no fim, para rever. */
@Composable
private fun OtherUnits(state: LearnUiState.Ready, shownId: String, onOpen: (UnitUi) -> Unit) {
    val colors = BryqoTheme.colors
    val others = state.units.filter { it.id != shownId }.sortedBy { it.status == UnitStatus.COMPLETED }
    others.forEachIndexed { index, unit ->
        if (index > 0) BryqoDivider()
        val before = state.units.getOrNull(unit.number - 2)
        BryqoRow(
            title = stringResource(R.string.feature_learn_unit_line, unit.number, unit.title),
            detail = when (unit.status) {
                UnitStatus.COMPLETED -> stringResource(R.string.feature_learn_unit_completed)
                UnitStatus.ACTIVE -> stringResource(R.string.feature_learn_unit_active)
                UnitStatus.LOCKED ->
                    if (before != null) {
                        stringResource(R.string.feature_learn_unit_locked_after, before.title)
                    } else {
                        stringResource(R.string.feature_learn_unit_locked)
                    }
            },
            tint = if (unit.status == UnitStatus.LOCKED) TrackColors.LockedTitle else colors.textPrimary,
            onClick = { onOpen(unit) }.takeIf { unit.status != UnitStatus.LOCKED },
            leading = {
                when (unit.status) {
                    UnitStatus.COMPLETED -> RowIcon(Icons.Rounded.CheckCircle, colors.primary)
                    UnitStatus.ACTIVE -> RowIcon(Icons.Rounded.PlayCircle, colors.sun)
                    UnitStatus.LOCKED -> RowIcon(Icons.Rounded.Lock, colors.stone)
                }
            },
            trailing = {
                Text(
                    stringResource(R.string.feature_learn_unit_lessons, unit.completedLessons, unit.lessons.size),
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = colors.textSecondary,
                )
            },
            modifier = Modifier.semantics(mergeDescendants = true) {},
        )
    }
}

@Composable
private fun RowIcon(icon: ImageVector, tint: Color) =
    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(26.dp))

private val previewState = LearnUiState.Ready(
    units = listOf(
        UnitUi(
            "u1",
            1,
            "Lógica de Programação",
            UnitStatus.ACTIVE,
            listOf(
                LessonUi("l1", "Instruções Precisas", "", 15, 4, LessonStatus.COMPLETED),
                LessonUi("l2", "Decisões e Condições", "", 15, 4, LessonStatus.COMPLETED),
                LessonUi(
                    "l3",
                    "Repetição e Loops",
                    "Faça o computador repetir por você.",
                    20,
                    4,
                    LessonStatus.AVAILABLE,
                ),
            ),
        ),
        UnitUi("u2", 2, "Algoritmos", UnitStatus.LOCKED, emptyList()),
    ),
    xp = 1250,
    dueReviewCount = 1,
    training = TrainingStatus.Ready(0),
    workshop = WorkshopUi(solved = 3, total = 12, isLocked = false),
    tracks = listOf(TrackUi("a", "Base da programação", "", 2, 41), TrackUi("b", "IA", "", 0, 16)),
    currentTrack = TrackUi("a", "Base da programação", "", 2, 41),
)

@Preview(widthDp = 390, heightDp = 1100)
@Preview(widthDp = 360, heightDp = 1400, fontScale = 2f)
@Composable
private fun LearnScreenPreview() {
    BryqoTheme { LearnContent(previewState, {}, {}, {}, {}, {}) }
}
