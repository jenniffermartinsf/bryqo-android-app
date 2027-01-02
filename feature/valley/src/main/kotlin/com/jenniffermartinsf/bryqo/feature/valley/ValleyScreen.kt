package com.jenniffermartinsf.bryqo.feature.valley

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.R as DesignR
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoDivider
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoProgressBar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoSectionTitle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTopicTitle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTrainingRow
import com.jenniffermartinsf.bryqo.core.designsystem.component.PersonPhoto
import com.jenniffermartinsf.bryqo.core.designsystem.component.TrainingRowState
import com.jenniffermartinsf.bryqo.core.designsystem.component.formatted
import com.jenniffermartinsf.bryqo.core.designsystem.component.isHugeFont
import com.jenniffermartinsf.bryqo.core.designsystem.component.isLargeFont
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.core.scene.NextLesson
import com.jenniffermartinsf.bryqo.core.scene.SceneBeside
import com.jenniffermartinsf.bryqo.core.scene.StatusBarCover
import com.jenniffermartinsf.bryqo.core.scene.ValleyPanorama
import com.jenniffermartinsf.bryqo.core.scene.ValleyProject
import com.jenniffermartinsf.bryqo.core.scene.panoramaHeight
import com.jenniffermartinsf.bryqo.core.scene.projectName
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.practice.TrainingStatus

private object ValleyColors {
    val AvatarRing = Color(0xFF618E6C)
    val PillText = Color(0xFFD5D9D2)
    val Track = Color(0xFF313631)
}

/** O espaço entre um assunto e outro. */
private val SectionGap = 28.dp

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
    SceneBeside(
        scene = { modifier -> uiState.project?.let { Picture(it, modifier) } },
        isActive = uiState.project != null,
        modifier = Modifier.background(BryqoTheme.colors.background),
    ) { isBeside -> ValleyPage(uiState, isBeside, onLessonClick, onTrainingClick) }
}

@Composable
private fun ValleyPage(
    uiState: ValleyUiState,
    isBeside: Boolean,
    onLessonClick: (String) -> Unit,
    onTrainingClick: () -> Unit,
) {
    val scroll = rememberScrollState()
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val sceneHeight = panoramaHeight(maxWidth, maxHeight, perWidth = 0.9f)
        val halfScene = with(LocalDensity.current) { (sceneHeight / 2).toPx() }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize().verticalScroll(scroll),
        ) {
            val project = uiState.project
            if (project != null) {
                Scene(uiState, project, sceneHeight, isBeside)
            } else {
                ValleyHeader(uiState, column.statusBarsPadding().padding(top = 8.dp))
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(SectionGap),
                modifier = column.padding(vertical = SectionGap),
            ) {
                if (project != null) CurrentLesson(project, onLessonClick)
                BryqoDivider()
                DailyGoalRow(uiState)
                BryqoDivider()
                uiState.training.row?.let {
                    BryqoTrainingRow(it, onTrainingClick)
                    if (uiState.foundations.isNotEmpty()) BryqoDivider()
                }
                if (uiState.foundations.isNotEmpty()) Foundations(uiState.foundations)
            }
        }
        if (uiState.project != null) {
            StatusBarCover(isVisible = scroll.value > if (isBeside) 0f else halfScene)
        }
    }
}

/** A coluna de texto, com as margens da tela. */
private val column = Modifier
    .widthIn(max = BryqoLayout.readableWidth)
    .fillMaxWidth()
    .padding(horizontal = 20.dp)

/** O alto do vale: a cena, quem está estudando e, na margem do rio, até onde a obra foi. */
@Composable
private fun Scene(uiState: ValleyUiState, project: ValleyProject, height: Dp, isBeside: Boolean) {
    val name = projectName(project.unitId, project.unitTitle)
    // Uma letra grande cobriria a cena: os textos vão para baixo dela. Com a cena ao lado, ficam só eles.
    val showsTextBelow = isBeside || isLargeFont
    if (!isBeside) {
        Box(contentAlignment = Alignment.TopCenter) {
            Picture(project, Modifier.fillMaxWidth().height(height))
            if (!showsTextBelow) {
                ValleyHeader(uiState, column.statusBarsPadding().padding(top = 8.dp))
                Work(project, name, column.align(Alignment.BottomCenter))
            }
        }
    }
    if (showsTextBelow) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = if (isBeside) {
                Modifier.statusBarsPadding().padding(top = 8.dp)
            } else {
                Modifier.padding(top = 16.dp)
            },
        ) {
            ValleyHeader(uiState, column)
            Work(project, name, column)
        }
    }
}

@Composable
private fun Picture(project: ValleyProject, modifier: Modifier) {
    val description = stringResource(
        R.string.feature_valley_scene_description,
        projectName(project.unitId, project.unitTitle),
        project.completedLessons,
        project.totalLessons,
    )
    ValleyPanorama(
        project.completedLessons,
        project.totalLessons,
        modifier.clearAndSetSemantics {
            role = Role.Image
            contentDescription = description
        },
    )
}

@Composable
private fun ValleyHeader(uiState: ValleyUiState, modifier: Modifier) {
    val person: @Composable (Modifier) -> Unit = { personModifier ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = personModifier,
        ) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, ValleyColors.AvatarRing, CircleShape),
            ) {
                PersonPhoto(uiState.photo?.path, uiState.photo?.version ?: 0, Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(DesignR.drawable.bryqo_logo),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            Text(
                uiState.displayName,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = BryqoTheme.colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
        }
    }
    val numbers: @Composable () -> Unit = {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatPill(
                icon = Icons.Rounded.LocalFireDepartment,
                tint = BryqoTheme.colors.coral,
                text = uiState.streakDays.formatted(),
                description = pluralStringResource(
                    R.plurals.feature_valley_streak_description,
                    uiState.streakDays,
                    uiState.streakDays,
                ),
            )
            StatPill(
                icon = Icons.Rounded.Star,
                tint = BryqoTheme.colors.sun,
                text = stringResource(R.string.feature_valley_xp, uiState.xp.formatted()),
                description = pluralStringResource(
                    R.plurals.feature_valley_xp_description,
                    uiState.xp,
                    uiState.xp,
                ),
            )
        }
    }
    if (isLargeFont) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            person(Modifier.fillMaxWidth())
            numbers()
        }
    } else {
        Row(
            modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            person(Modifier.weight(1f))
            numbers()
        }
    }
}

@Composable
private fun StatPill(icon: ImageVector, tint: Color, text: String, description: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .background(BryqoTheme.colors.elevatedSurface, CircleShape)
            .border(1.dp, BryqoTheme.colors.border, CircleShape)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Text(
            text,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp, fontFeatureSettings = "tnum"),
            color = ValleyColors.PillText,
        )
    }
}

@Composable
private fun Work(project: ValleyProject, name: String, modifier: Modifier) {
    val colors = BryqoTheme.colors
    val status = stringResource(
        if (project.nextLesson == null) R.string.feature_valley_work_done else R.string.feature_valley_work_building,
    )
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.semantics(mergeDescendants = true) {},
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Water, contentDescription = null, tint = colors.river, modifier = Modifier.size(20.dp))
            Text(name, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f, fill = false),
            ) {
                repeat(project.totalLessons) { index ->
                    Box(
                        Modifier
                            .weight(1f, fill = false)
                            .widthIn(max = 30.dp)
                            .fillMaxWidth()
                            .height(5.dp)
                            .background(
                                if (index < project.completedLessons) colors.primary else ValleyColors.Track,
                                CircleShape,
                            ),
                    )
                }
            }
            Text(
                stringResource(R.string.feature_valley_percent, project.percent),
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                color = colors.textPrimary,
            )
            if (!isHugeFont) WorkStatus(status, Modifier)
        }
        if (isHugeFont) WorkStatus(status, Modifier)
    }
}

@Composable
private fun WorkStatus(text: String, modifier: Modifier) {
    val colors = BryqoTheme.colors
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = colors.primary,
        modifier = modifier
            .background(colors.background.copy(alpha = 0.7f), CircleShape)
            .border(1.dp, colors.primary.copy(alpha = 0.6f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 3.dp),
    )
}

@Composable
private fun CurrentLesson(project: ValleyProject, onLessonClick: (String) -> Unit) {
    val colors = BryqoTheme.colors
    val next = project.nextLesson
    val count = pluralStringResource(
        R.plurals.feature_valley_unit_count_a11y,
        project.totalLessons,
        project.completedLessons,
        project.totalLessons,
    )
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                Text(
                    project.unitTitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.river,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    stringResource(R.string.feature_valley_unit_count, project.completedLessons, project.totalLessons),
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = colors.sun,
                    modifier = Modifier.semantics { contentDescription = count },
                )
            }
            BryqoTopicTitle(next?.title ?: stringResource(R.string.feature_valley_track_done_title))
        }
        // Um trecho por lição: verde nas feitas, âmbar na da vez.
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.clearAndSetSemantics {}) {
            repeat(project.totalLessons) { index ->
                val color = when {
                    index < project.completedLessons -> colors.primary
                    index == project.completedLessons -> colors.sun
                    else -> ValleyColors.Track
                }
                Box(Modifier.weight(1f).height(6.dp).background(color, CircleShape))
            }
        }
        if (next != null) {
            BryqoPrimaryButton(stringResource(R.string.feature_valley_track_continue), { onLessonClick(next.id) })
        } else {
            Text(
                stringResource(R.string.feature_valley_track_done_description),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }
    }
}

@Composable
private fun DailyGoalRow(uiState: ValleyUiState) {
    val colors = BryqoTheme.colors
    val reached = uiState.dailyGoalReached
    val texts: @Composable (Modifier) -> Unit = {
        Column(it, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                stringResource(if (reached) R.string.feature_valley_goal_reached else R.string.feature_valley_goal),
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
            )
            Text(
                stringResource(R.string.feature_valley_goal_pace, uiState.dailyGoal.title),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }
    }
    val number: @Composable (Alignment.Horizontal) -> Unit = {
        Column(horizontalAlignment = it) {
            Text(
                uiState.dailyXp.formatted(),
                style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                color = colors.textPrimary,
            )
            Text(
                stringResource(R.string.feature_valley_goal_total, uiState.dailyGoal.xp),
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary,
            )
        }
    }
    if (isHugeFont) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        ) {
            GoalRing(reached, uiState.dailyGoalProgress)
            texts(Modifier)
            number(Alignment.Start)
        }
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        ) {
            GoalRing(reached, uiState.dailyGoalProgress)
            texts(Modifier.weight(1f))
            number(Alignment.End)
        }
    }
}

/** O anel enche com o XP do dia e ganha um "check" quando completa. */
@Composable
private fun GoalRing(reached: Boolean, progress: Float) {
    val colors = BryqoTheme.colors
    val fill = if (reached) colors.success else colors.sun
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(46.dp)
            .padding(2.dp)
            .drawBehind {
                drawCircle(ValleyColors.Track, style = Stroke(2.5.dp.toPx()))
                drawArc(
                    fill,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round),
                )
            },
    ) {
        if (reached) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = fill, modifier = Modifier.size(24.dp))
        }
    }
}

/** Sem perguntas para o que já foi concluído, a linha não aparece. */
private val TrainingStatus.row: TrainingRowState?
    get() = when (this) {
        TrainingStatus.NeedsLesson -> TrainingRowState.NEEDS_LESSON
        TrainingStatus.Unavailable -> null
        is TrainingStatus.Ready -> if (completedToday > 0) TrainingRowState.DONE_TODAY else TrainingRowState.READY
    }

/** A firmeza da base: cada obra começada, com o quanto dela já ficou firme nos treinos e revisões. */
@Composable
private fun Foundations(foundations: List<Foundation>) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            BryqoSectionTitle(stringResource(R.string.feature_valley_foundation_label))
            Text(
                stringResource(R.string.feature_valley_foundation_description),
                style = MaterialTheme.typography.bodyMedium,
                color = BryqoTheme.colors.textSecondary,
            )
        }
        foundations.forEach { FoundationRow(it) }
    }
}

@Composable
private fun FoundationRow(foundation: Foundation) {
    val colors = BryqoTheme.colors
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.semantics(mergeDescendants = true) {},
    ) {
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                projectName(foundation.unitId, foundation.unitTitle),
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            Text(
                stringResource(R.string.feature_valley_percent, (foundation.progress * 100).toInt()),
                style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                color = colors.textPrimary,
            )
        }
        BryqoProgressBar(foundation.progress, Modifier.clearAndSetSemantics {}, height = 6.dp)
        if (foundation.needsReinforcement) {
            Text(
                stringResource(R.string.feature_valley_foundation_reinforce),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                color = colors.coral,
            )
        }
    }
}

@Preview(widthDp = 390, heightDp = 1200)
@Preview(widthDp = 360, heightDp = 1900, fontScale = 2f)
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
                dailyXp = 20,
                training = TrainingStatus.Ready(0),
                foundations = listOf(Foundation("logica-programacao", "Lógica de Programação", 4, 9, true)),
            ),
            onLessonClick = {},
            onTrainingClick = {},
        )
    }
}
