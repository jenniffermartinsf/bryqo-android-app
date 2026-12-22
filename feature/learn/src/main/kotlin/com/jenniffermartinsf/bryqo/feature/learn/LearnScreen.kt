package com.jenniffermartinsf.bryqo.feature.learn

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoProgressBar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTrainingCard
import com.jenniffermartinsf.bryqo.core.designsystem.component.TrainingCardState
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.learning.LessonStatus
import com.jenniffermartinsf.bryqo.domain.practice.TrainingStatus

private object LearnColors {
    val ActiveBorder = Color(0xFF735D2A)
    val Track = Color(0xFF313631)
    val LockedCard = Color(0xFF1A1E1B)
    val LockedIconBox = Color(0xFF222623)
    val LockedTitle = Color(0xFFB4BBB4)
}

internal val MonoSmall = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    letterSpacing = 1.sp,
    fontWeight = FontWeight.Medium,
)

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
            .background(BryqoTheme.colors.background),
    ) {
        when (uiState) {
            LearnUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            is LearnUiState.Ready -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (uiState.currentTrack != null && uiState.canSwitchTrack) {
                    TrackHeader(uiState.currentTrack, uiState.tracks, onTracksClick)
                }
                // Cada trilha abre na própria unidade ativa, sem herdar a rolagem da anterior.
                key(uiState.currentTrack?.id) {
                    LearnTrail(uiState, onLessonClick, onReviewClick, onTrainingClick, onWorkshopClick)
                }
            }
        }
    }
}

/** A trilha atual, sempre à vista; tocar abre o rio com todas elas. */
@Composable
private fun TrackHeader(track: TrackUi, tracks: List<TrackUi>, onClick: () -> Unit) {
    val colors = BryqoTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .widthIn(max = BryqoLayout.readableWidth)
            .fillMaxWidth()
            .clickable(
                onClickLabel = stringResource(R.string.feature_learn_track_switch),
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        MiniRiver(tracks.size, tracks.indexOf(track))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(track.title, style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
            Text(trackProgress(track), style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        }
        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = colors.textSecondary)
    }
    HorizontalDivider(color = colors.border)
}

@Composable
private fun LearnTrail(
    state: LearnUiState.Ready,
    onLessonClick: (String) -> Unit,
    onReviewClick: () -> Unit,
    onTrainingClick: () -> Unit,
    onWorkshopClick: () -> Unit,
) {
    val listState = rememberLazyListState()
    // Unidades concluídas ficam recolhidas; o aluno abre as que quiser rever.
    var expanded by rememberSaveable { mutableStateOf(listOf<String>()) }
    var scrolledToActive by rememberSaveable { mutableStateOf(false) }
    val showReviews = state.dueReviewCount > 0
    val trainingCard = state.training.card
    val activeIndex = state.units.indexOfFirst { it.status == UnitStatus.ACTIVE }

    // O que fazer hoje fica junto da unidade ativa: a trilha abre nela, e o topo sairia da tela.
    val cardsIndex = activeIndex.coerceAtLeast(0)

    LaunchedEffect(activeIndex) {
        if (!scrolledToActive && activeIndex > 0) listState.scrollToItem(cardsIndex)
        scrolledToActive = true
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .widthIn(max = BryqoLayout.readableWidth)
            .fillMaxWidth(),
    ) {
        state.units.forEachIndexed { index, unit ->
            if (index == cardsIndex) {
                if (trainingCard != null) {
                    item(key = "training") { BryqoTrainingCard(trainingCard, onTrainingClick) }
                }
                if (showReviews) {
                    item(key = "reviews") { ReviewCard(state.dueReviewCount, onReviewClick) }
                }
                state.workshop?.let { workshop ->
                    item(key = "workshop") { WorkshopCard(workshop, onWorkshopClick) }
                }
            }
            item(key = unit.id) {
                when (unit.status) {
                    UnitStatus.LOCKED -> LockedUnitCard(unit)
                    UnitStatus.ACTIVE -> Column {
                        UnitCard(unit)
                        Spacer(Modifier.height(28.dp))
                        LessonPath(unit, onLessonClick, Modifier.fillMaxWidth())
                        Spacer(Modifier.height(12.dp))
                    }
                    UnitStatus.COMPLETED -> Column {
                        val isOpen = unit.id in expanded
                        UnitCard(
                            unit,
                            expanded = isOpen,
                            onToggle = { expanded = if (isOpen) expanded - unit.id else expanded + unit.id },
                        )
                        AnimatedVisibility(isOpen) {
                            LessonPath(
                                unit,
                                onLessonClick,
                                Modifier.fillMaxWidth().padding(top = 28.dp, bottom = 12.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Sem perguntas para o que já foi concluído, o cartão não aparece. */
private val TrainingStatus.card: TrainingCardState?
    get() = when (this) {
        TrainingStatus.NeedsLesson -> TrainingCardState.NEEDS_LESSON
        TrainingStatus.Unavailable -> null
        is TrainingStatus.Ready ->
            if (completedToday > 0) TrainingCardState.DONE_TODAY else TrainingCardState.READY
    }

/**
 * Cabeçalho de uma unidade liberada. A ativa tem borda dourada e barra âmbar; as concluídas
 * ficam verdes e recolhem as lições com [onToggle].
 */
@Composable
private fun UnitCard(unit: UnitUi, expanded: Boolean = true, onToggle: (() -> Unit)? = null) {
    val colors = BryqoTheme.colors
    val active = unit.status == UnitStatus.ACTIVE
    val accent = if (active) colors.sun else colors.primary
    val shape = RoundedCornerShape(20.dp)
    val toggleLabel =
        stringResource(if (expanded) R.string.feature_learn_unit_collapse else R.string.feature_learn_unit_expand)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, if (active) LearnColors.ActiveBorder else colors.border, shape)
            .then(
                if (onToggle !=
                    null
                ) {
                    Modifier.clickable(onClickLabel = toggleLabel, onClick = onToggle)
                } else {
                    Modifier
                },
            )
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val status =
                stringResource(
                    if (active) R.string.feature_learn_unit_active else R.string.feature_learn_unit_completed,
                )
            Text(
                "${stringResource(R.string.feature_learn_unit_label, unit.number)} · $status".uppercase(),
                style = MonoSmall,
                color = accent,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                pluralStringResource(
                    R.plurals.feature_learn_unit_lessons,
                    unit.lessons.size,
                    unit.completedLessons,
                    unit.lessons.size,
                ),
                style = MonoSmall,
                color = colors.textSecondary,
            )
            if (onToggle != null) {
                Spacer(Modifier.width(6.dp))
                Icon(
                    if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            unit.title,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(4.dp))
        Text(unit.subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        Spacer(Modifier.height(16.dp))
        BryqoProgressBar(unit.progress, color = accent, trackColor = LearnColors.Track)
    }
}

@Composable
private fun LockedUnitCard(unit: UnitUi) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(20.dp)
    val description = stringResource(R.string.feature_learn_unit_locked_a11y, unit.title)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(LearnColors.LockedCard, shape)
            .border(1.dp, colors.border, shape)
            .padding(horizontal = 16.dp, vertical = 20.dp)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .background(LearnColors.LockedIconBox, RoundedCornerShape(12.dp)),
        ) {
            Icon(
                Icons.Rounded.Lock,
                contentDescription = null,
                tint = PathColors.LockedIcon,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.feature_learn_unit_label, unit.number).uppercase(),
                style = MonoSmall,
                color = colors.textSecondary,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                unit.title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                color = LearnColors.LockedTitle,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.feature_learn_unit_locked_description),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }
    }
}

/** Só aparece quando há revisões vencidas: o protótipo não tem, mas sem ela a revisão ficaria sem entrada. */
@Composable
private fun ReviewCard(count: Int, onClick: () -> Unit) = ShortcutCard(
    icon = Icons.Rounded.Replay,
    accent = BryqoTheme.colors.river,
    title = pluralStringResource(R.plurals.feature_learn_reviews_title, count, count),
    description = stringResource(R.string.feature_learn_reviews_description),
    onClick = onClick,
)

/** A Oficina do Brix abre mesmo antes do primeiro desafio: lá dentro cada um diz qual lição falta. */
@Composable
private fun WorkshopCard(workshop: WorkshopUi, onClick: () -> Unit) = ShortcutCard(
    icon = Icons.Rounded.Construction,
    accent = BryqoTheme.colors.sun,
    title = stringResource(R.string.feature_learn_workshop_title),
    description = if (workshop.isLocked) {
        stringResource(R.string.feature_learn_workshop_locked)
    } else {
        pluralStringResource(
            R.plurals.feature_learn_workshop_progress,
            workshop.total,
            workshop.solved,
            workshop.total,
        )
    },
    onClick = onClick,
)

@Composable
private fun ShortcutCard(icon: ImageVector, accent: Color, title: String, description: String, onClick: () -> Unit) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(20.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, accent.copy(alpha = 0.45f), shape)
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .background(accent.copy(alpha = 0.16f), CircleShape),
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
            )
            Text(description, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = colors.textSecondary)
    }
}

@Preview(widthDp = 390, heightDp = 900)
@Composable
private fun LearnScreenPreview() {
    BryqoTheme {
        LearnContent(
            uiState = LearnUiState.Ready(
                units = listOf(
                    UnitUi(
                        "u1",
                        1,
                        "Lógica de Programação",
                        "O jeito de pensar que toda solução precisa.",
                        UnitStatus.ACTIVE,
                        listOf(
                            LessonUi("l1", "Instruções Precisas", 15, LessonStatus.COMPLETED),
                            LessonUi("l2", "Decisões e Condições", 15, LessonStatus.COMPLETED),
                            LessonUi("l3", "Repetição e Loops", 15, LessonStatus.AVAILABLE),
                        ),
                    ),
                    UnitUi("u2", 2, "Algoritmos", "", UnitStatus.LOCKED, emptyList()),
                    UnitUi("u3", 3, "Big O Notation", "", UnitStatus.LOCKED, emptyList()),
                ),
                dueReviewCount = 0,
                training = TrainingStatus.Ready(0),
                workshop = WorkshopUi(solved = 3, total = 12, isLocked = false),
            ),
            onLessonClick = {},
            onReviewClick = {},
            onTrainingClick = {},
            onWorkshopClick = {},
            onTracksClick = {},
        )
    }
}
