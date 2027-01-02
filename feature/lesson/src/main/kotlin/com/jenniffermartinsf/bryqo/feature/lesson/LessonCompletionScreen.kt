package com.jenniffermartinsf.bryqo.feature.lesson

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoConfetti
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoDivider
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoMetric
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoMetricStrip
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTextButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTopicTitle
import com.jenniffermartinsf.bryqo.core.designsystem.component.formatted
import com.jenniffermartinsf.bryqo.core.designsystem.component.isLargeFont
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.core.scene.SceneBeside
import com.jenniffermartinsf.bryqo.core.scene.StatusBarCover
import com.jenniffermartinsf.bryqo.core.scene.ValleyPanorama
import com.jenniffermartinsf.bryqo.core.scene.panoramaHeight
import com.jenniffermartinsf.bryqo.core.scene.projectName
import com.jenniffermartinsf.bryqo.core.scene.projectNameWithTo
import kotlinx.coroutines.delay

private const val BUILD_DELAY_MILLIS = 700L

private val Track = Color(0xFF313631)

/** A vitória no vale: a peça que esta lição construiu sobe na cena, e os números dizem o que ela rendeu. */
@Composable
internal fun LessonCompletion(state: LessonUiState.Completed, onContinue: () -> Unit, onShowValley: () -> Unit) {
    // A cena abre como estava antes da lição; depois a peça nova sobe.
    var isBuilt by rememberSaveable { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(Unit) {
        if (isBuilt) return@LaunchedEffect
        delay(BUILD_DELAY_MILLIS)
        isBuilt = true
        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
    }
    Box(Modifier.fillMaxSize().background(BryqoTheme.colors.background)) {
        SceneBeside(scene = { Picture(state, isBuilt, it) }) { isBeside ->
            CompletionPage(state, isBuilt, isBeside, onContinue, onShowValley)
        }
        BryqoConfetti()
    }
}

@Composable
private fun CompletionPage(
    state: LessonUiState.Completed,
    isBuilt: Boolean,
    isBeside: Boolean,
    onContinue: () -> Unit,
    onShowValley: () -> Unit,
) {
    val scroll = rememberScrollState()
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val sceneHeight = panoramaHeight(maxWidth, maxHeight, perWidth = 0.95f, share = 0.44f)
        val halfScene = with(LocalDensity.current) { (sceneHeight / 2).toPx() }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll),
            ) {
                if (isBeside) {
                    Spacer(Modifier.statusBarsPadding())
                } else {
                    Scene(state, isBuilt, Modifier.fillMaxWidth().height(sceneHeight))
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .widthIn(max = BryqoLayout.readableWidth)
                        .fillMaxWidth()
                        .padding(20.dp),
                ) {
                    Milestones(state.lesson.steps.size, isBuilt)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        // Uma letra deste tamanho cobriria o Brix: o nome da lição desce para cá.
                        if (isBeside || isLargeFont) LessonName(state.lesson.title)
                        BryqoTopicTitle(
                            stringResource(
                                if (state.isReview) {
                                    R.string.feature_lesson_done_review_title
                                } else {
                                    R.string.feature_lesson_done_title
                                },
                            ),
                        )
                        Text(
                            message(state),
                            style = MaterialTheme.typography.bodyLarge,
                            color = BryqoTheme.colors.textSecondary,
                        )
                    }
                    BryqoDivider()
                    BryqoMetricStrip(metrics(state))
                    if (state.hasBuilt && state.before != null && state.after != null) {
                        BryqoDivider()
                        WorkGain(
                            name = projectName(state.after.unitId, state.after.unitTitle),
                            before = state.before.percent,
                            after = state.after.percent,
                            isBuilt = isBuilt,
                        )
                    }
                }
            }
            Column(
                Modifier
                    .widthIn(max = BryqoLayout.readableWidth)
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 4.dp),
            ) {
                BryqoPrimaryButton(stringResource(R.string.feature_lesson_continue), onContinue)
                BryqoTextButton(stringResource(R.string.feature_lesson_done_valley), onShowValley)
            }
        }
        StatusBarCover(isVisible = scroll.value > if (isBeside) 0f else halfScene)
    }
}

@Composable
private fun Scene(state: LessonUiState.Completed, isBuilt: Boolean, modifier: Modifier) {
    Box {
        Picture(state, isBuilt, modifier)
        if (!isLargeFont) {
            LessonName(
                state.lesson.title,
                Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .widthIn(max = BryqoLayout.readableWidth)
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun Picture(state: LessonUiState.Completed, isBuilt: Boolean, modifier: Modifier) {
    val project = (if (isBuilt) state.after else state.before) ?: return
    val name = projectName(project.unitId, project.unitTitle)
    val description = stringResource(R.string.feature_lesson_done_scene_a11y, name)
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
private fun LessonName(title: String, modifier: Modifier = Modifier) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        color = BryqoTheme.colors.textPrimary,
        modifier = modifier.fillMaxWidth(),
    )
}

/** Os passos da lição, todos feitos, com uma estrela no meio que cresce junto com a obra. */
@Composable
private fun Milestones(count: Int, isBuilt: Boolean) {
    val colors = BryqoTheme.colors
    val scale by animateFloatAsState(
        if (isBuilt) 1f else 0.3f,
        spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessLow),
        label = "star",
    )
    val description = pluralStringResource(R.plurals.feature_lesson_done_steps_a11y, count, count)
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description },
    ) {
        repeat(count) { index ->
            if (index > 0) {
                Spacer(
                    Modifier
                        .weight(1f, fill = false)
                        .widthIn(max = 24.dp)
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(colors.primary.copy(alpha = 0.6f), CircleShape),
                )
            }
            val isStar = index == count / 2
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(if (isStar) 36.dp else 26.dp)
                    .scale(if (isStar) scale else 1f)
                    .drawBehind {
                        if (isStar) drawCircle(colors.sun.copy(alpha = 0.3f), size.minDimension / 2 + 5.dp.toPx())
                    }
                    .background(if (isStar) colors.sun else colors.primary, CircleShape),
            ) {
                Icon(
                    if (isStar) Icons.Rounded.Star else Icons.Rounded.Check,
                    contentDescription = null,
                    tint = colors.onPrimary,
                    modifier = Modifier.size(if (isStar) 24.dp else 18.dp),
                )
            }
        }
    }
}

@Composable
private fun message(state: LessonUiState.Completed): String = when {
    state.hasBuilt && state.after != null ->
        stringResource(R.string.feature_lesson_done_built, projectNameWithTo(state.after.unitId))
    state.isReview -> stringResource(R.string.feature_lesson_done_review)
    else -> stringResource(R.string.feature_lesson_done_again)
}

@Composable
private fun metrics(state: LessonUiState.Completed): List<BryqoMetric> = buildList {
    val colors = BryqoTheme.colors
    if (state.result.xpEarned > 0) {
        add(BryqoMetric("+${state.result.xpEarned}", stringResource(R.string.feature_lesson_done_xp), colors.sun))
    }
    if (state.questionCount > 0) {
        add(
            BryqoMetric(
                "${state.correctCount}/${state.questionCount}",
                pluralStringResource(R.plurals.feature_lesson_done_correct, state.questionCount),
                colors.success,
            ),
        )
    }
    add(
        BryqoMetric(
            state.streakDays.formatted(),
            pluralStringResource(R.plurals.feature_lesson_done_streak, state.streakDays),
            colors.coral,
        ),
    )
}

/** Até onde a obra ia e, em âmbar, o que esta lição somou. */
@Composable
private fun WorkGain(name: String, before: Int, after: Int, isBuilt: Boolean) {
    val colors = BryqoTheme.colors
    val shown by animateFloatAsState(
        (if (isBuilt) after else before) / 100f,
        spring(stiffness = Spring.StiffnessLow),
        label = "gain",
    )
    val description = stringResource(R.string.feature_lesson_done_gain_a11y, name, before, after)
    val nameText: @Composable (Modifier) -> Unit = {
        Text(name, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary, modifier = it)
    }
    val gain: @Composable () -> Unit = {
        Text(
            stringResource(R.string.feature_lesson_done_gain, before, after),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
            ),
            color = colors.sun,
        )
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.clearAndSetSemantics { contentDescription = description },
    ) {
        if (isLargeFont) {
            nameText(Modifier)
            gain()
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                nameText(Modifier.weight(1f))
                gain()
            }
        }
        Spacer(
            Modifier
                .fillMaxWidth()
                .height(8.dp)
                .drawBehind {
                    val corner = CornerRadius(size.height / 2)
                    drawRoundRect(Track, cornerRadius = corner)
                    drawRoundRect(colors.sun, size = Size(size.width * shown, size.height), cornerRadius = corner)
                    drawRoundRect(
                        colors.primary,
                        size = Size(size.width * before / 100f, size.height),
                        cornerRadius = corner,
                    )
                },
        )
    }
}
