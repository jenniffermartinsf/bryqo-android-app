package com.jenniffermartinsf.bryqo.feature.valley

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.R as DesignR
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoProgressBar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTrainingCard
import com.jenniffermartinsf.bryqo.core.designsystem.component.TrainingCardState
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.practice.TrainingStatus

private val PillBackground = Color(0xFF262B27)
private val PillText = Color(0xFFD5D9D2)
private val Coral = Color(0xFFF26B4E)
private val TrackLabel = Color(0xFF7FB6E1)
private val GoalCircle = Color(0xFF2D3C31)

@Composable
internal fun ValleyScreen(
    onLessonClick: (String) -> Unit,
    onTrainingClick: () -> Unit,
    viewModel: ValleyViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    uiState?.let { ValleyContent(it, onLessonClick, onTrainingClick) }
}

@Composable
internal fun ValleyContent(uiState: ValleyUiState, onLessonClick: (String) -> Unit, onTrainingClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(BryqoTheme.colors.background),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .widthIn(max = BryqoLayout.readableWidth)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            ValleyHeader(uiState)
            uiState.project?.let { project ->
                val name = projectName(project.unitId, project.unitTitle)
                ValleyScene(project, name)
                TrackCard(project, onLessonClick)
            }
            uiState.training.card?.let { BryqoTrainingCard(it, onTrainingClick) }
            GoalCard(uiState)
            if (uiState.foundations.isNotEmpty()) FoundationsCard(uiState.foundations)
        }
    }
}

@Composable
private fun ValleyHeader(uiState: ValleyUiState) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Image(
            painter = painterResource(DesignR.drawable.bryqo_logo),
            contentDescription = stringResource(R.string.feature_valley_avatar_description),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .border(1.5.dp, Color(0xFF618E6C), CircleShape),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).semantics(mergeDescendants = true) { heading() }) {
            Text(
                stringResource(R.string.feature_valley_welcome_back),
                style = MaterialTheme.typography.labelMedium,
                color = BryqoTheme.colors.textSecondary,
            )
            Text(
                uiState.displayName,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = BryqoTheme.colors.textPrimary,
                maxLines = 1,
            )
        }
        Spacer(Modifier.width(8.dp))
        StatPill(
            icon = Icons.Rounded.LocalFireDepartment,
            tint = Coral,
            text = uiState.streakDays.toString(),
            description = pluralStringResource(
                R.plurals.feature_valley_streak_description,
                uiState.streakDays,
                uiState.streakDays,
            ),
        )
        Spacer(Modifier.width(8.dp))
        StatPill(
            icon = Icons.Rounded.Star,
            tint = BryqoTheme.colors.sun,
            text = stringResource(R.string.feature_valley_xp, uiState.xp),
            description = stringResource(R.string.feature_valley_xp_description, uiState.xp),
        )
    }
}

@Composable
private fun StatPill(icon: ImageVector, tint: Color, text: String, description: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(PillBackground, CircleShape)
            .border(1.dp, BryqoTheme.colors.border, CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp), color = PillText)
    }
}

@Composable
private fun TrackCard(project: ValleyProject, onLessonClick: (String) -> Unit) {
    val colors = BryqoTheme.colors
    val next = project.nextLesson
    ValleyCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.feature_valley_track_label, project.unitTitle).uppercase(),
                style = MonoSmall,
                color = TrackLabel,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(R.string.feature_valley_track_count, project.completedLessons, project.totalLessons),
                style = MonoSmall,
                color = colors.sun,
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            next?.title ?: stringResource(R.string.feature_valley_track_done_title),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() },
        )
        if (next == null) {
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.feature_valley_track_done_description),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }
        Spacer(Modifier.height(14.dp))
        SegmentedProgress(
            done = project.completedLessons,
            total = project.totalLessons,
            current = if (next != null) project.completedLessons else null,
            modifier = Modifier.fillMaxWidth(),
        )
        if (next != null) {
            Spacer(Modifier.height(18.dp))
            BryqoPrimaryButton(
                text = stringResource(R.string.feature_valley_track_continue),
                onClick = { onLessonClick(next.id) },
                trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
            )
        }
    }
}

@Composable
private fun GoalCard(uiState: ValleyUiState) {
    val colors = BryqoTheme.colors
    val reached = uiState.dailyGoalReached
    ValleyCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GoalBadge(reached = reached, progress = uiState.dailyGoalProgress)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.feature_valley_goal_label, uiState.dailyGoal.title).uppercase(),
                        style = MonoSmall,
                        color = colors.textSecondary,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        stringResource(R.string.feature_valley_goal_value, uiState.dailyXp, uiState.dailyGoal.xp),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        ),
                        color = colors.textPrimary,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    if (reached) {
                        stringResource(R.string.feature_valley_goal_reached)
                    } else {
                        stringResource(R.string.feature_valley_goal_remaining, uiState.dailyGoal.xp - uiState.dailyXp)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (reached) colors.primary else colors.textSecondary,
                )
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

/** A firmeza da base: cada obra começada, com o quanto dela já ficou firme nos treinos e revisões. */
@Composable
private fun FoundationsCard(foundations: List<Foundation>) {
    val colors = BryqoTheme.colors
    ValleyCard {
        Text(
            stringResource(R.string.feature_valley_foundation_label).uppercase(),
            style = MonoSmall,
            color = colors.textSecondary,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(R.string.feature_valley_foundation_description),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
        foundations.forEach { foundation ->
            Spacer(Modifier.height(18.dp))
            FoundationRow(foundation)
        }
    }
}

@Composable
private fun FoundationRow(foundation: Foundation) {
    val colors = BryqoTheme.colors
    val percent = (foundation.progress * 100).toInt()
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                projectName(foundation.unitId, foundation.unitTitle),
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.feature_valley_percent, percent), style = MonoSmall, color = colors.sun)
        }
        Spacer(Modifier.height(8.dp))
        BryqoProgressBar(foundation.progress, Modifier.clearAndSetSemantics {})
        if (foundation.needsReinforcement) {
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.feature_valley_foundation_reinforce),
                style = MaterialTheme.typography.bodySmall,
                color = Coral,
            )
        }
    }
}

/** Círculo da meta: anel que enche com o XP do dia e vira um "check" quando completa. */
@Composable
private fun GoalBadge(reached: Boolean, progress: Float) {
    val colors = BryqoTheme.colors
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(46.dp)) {
        if (reached) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .background(GoalCircle, CircleShape)
                    .border(1.5.dp, colors.primary, CircleShape),
            ) {
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(24.dp),
                )
            }
        } else {
            val track = colors.elevatedSurface
            val fill = colors.sun
            Canvas(Modifier.size(46.dp)) {
                val stroke = 4.dp.toPx()
                val inset = stroke / 2
                val arcSize = Size(size.width - stroke, size.height - stroke)
                drawArc(track, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
                drawArc(
                    fill,
                    -90f,
                    360f * progress,
                    false,
                    Offset(inset, inset),
                    arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
        }
    }
}

@Composable
private fun ValleyCard(content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BryqoTheme.colors.surface, shape)
            .border(1.dp, BryqoTheme.colors.border, shape)
            .padding(20.dp),
    ) { content() }
}

/** O nome da obra de cada unidade. Uma unidade nova no catálogo usa o próprio título. */
@Composable
private fun projectName(unitId: String, unitTitle: String): String {
    val res = when (unitId) {
        "logica-programacao" -> R.string.feature_valley_project_logic
        "algoritmos" -> R.string.feature_valley_project_algorithms
        "big-o-notation" -> R.string.feature_valley_project_big_o
        "recursao" -> R.string.feature_valley_project_recursion
        "estrutura-de-dados" -> R.string.feature_valley_project_data_structures
        "matematica-discreta" -> R.string.feature_valley_project_discrete_math
        "arquitetura-computadores" -> R.string.feature_valley_project_architecture
        "sistemas-operacionais" -> R.string.feature_valley_project_operating_systems
        "internet-page-delivery" -> R.string.feature_valley_project_internet
        "redes-internet" -> R.string.feature_valley_project_networks
        "bancos-de-dados" -> R.string.feature_valley_project_databases
        "engenharia-software" -> R.string.feature_valley_project_software_engineering
        else -> null
    }
    return if (res != null) stringResource(res) else unitTitle
}

@Preview(widthDp = 390, heightDp = 860)
@Composable
private fun ValleyPreview() {
    BryqoTheme {
        ValleyContent(
            ValleyUiState(
                displayName = "Jenni",
                streakDays = 1,
                xp = 30,
                project = ValleyProject(
                    unitId = "logica-programacao",
                    unitTitle = "Lógica de Programação",
                    completedLessons = 2,
                    totalLessons = 3,
                    nextLesson = NextLesson("l3", "Repetição e Loops"),
                ),
                dailyGoal = DailyGoal.REGULAR,
                dailyXp = 30,
                training = TrainingStatus.Ready(0),
                foundations = listOf(Foundation("logica-programacao", "Lógica de Programação", 4, 9, true)),
            ),
            onLessonClick = {},
            onTrainingClick = {},
        )
    }
}
