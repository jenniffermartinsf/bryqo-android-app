package com.jenniffermartinsf.bryqo.feature.lesson

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixAvatar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPlaceholder
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoProgressBar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.algorithms.BinarySearchChoice
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.delay

@Composable
internal fun LessonScreen(onClose: () -> Unit, viewModel: LessonViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LessonContent(
        uiState = uiState,
        actions = LessonActions(
            onSelect = viewModel::select,
            onVerify = viewModel::verify,
            onAdvance = viewModel::advance,
            onTraceSelect = viewModel::traceSelect,
            onTraceVerify = viewModel::traceVerify,
            onTraceAdvance = viewModel::traceAdvance,
            onSearchChoose = viewModel::searchChoose,
            onSearchFinish = viewModel::searchFinish,
        ),
        onClose = onClose,
    )
}

/** Tudo o que a tela da lição repassa para o ViewModel. */
internal data class LessonActions(
    val onSelect: (String) -> Unit = {},
    val onVerify: () -> Unit = {},
    val onAdvance: () -> Unit = {},
    val onTraceSelect: (String) -> Unit = {},
    val onTraceVerify: () -> Unit = {},
    val onTraceAdvance: () -> Unit = {},
    val onSearchChoose: (BinarySearchChoice) -> Unit = {},
    val onSearchFinish: () -> Unit = {},
)

@Composable
internal fun LessonContent(uiState: LessonUiState, actions: LessonActions, onClose: () -> Unit) {
    when (uiState) {
        LessonUiState.Loading -> BryqoScreen {
            Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        }
        LessonUiState.NotFound -> BryqoScreen {
            BryqoPlaceholder(
                title = stringResource(R.string.feature_lesson_not_found),
                description = stringResource(R.string.feature_lesson_not_found_description),
            ) { BryqoPrimaryButton(stringResource(R.string.feature_lesson_close), onClose) }
        }
        is LessonUiState.Completed -> BryqoScreen {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                BryqoPlaceholder(
                    title = stringResource(R.string.feature_lesson_completed, uiState.result.xpEarned),
                    description = stringResource(
                        R.string.feature_lesson_completed_score,
                        uiState.correctCount,
                        uiState.questionCount,
                    ),
                    // Na conclusão, o Brix comemora no lugar da logo.
                    mood = BrixMood.HAPPY,
                ) { BryqoPrimaryButton(stringResource(R.string.feature_lesson_close), onClose) }
            }
        }
        is LessonUiState.InProgress -> InProgress(uiState, actions, onClose)
    }
}

@Composable
private fun InProgress(state: LessonUiState.InProgress, actions: LessonActions, onClose: () -> Unit) {
    var confirmingExit by rememberSaveable { mutableStateOf(false) }
    // Sair no meio da lição perde o andamento: pergunta antes, a não ser no primeiro passo.
    val askBeforeLeaving = state.session.stepIndex > 0 || state.session.hasAnswered
    val requestClose = { if (askBeforeLeaving) confirmingExit = true else onClose() }
    BackHandler(enabled = !state.isOutOfHearts, onBack = requestClose)
    Feedback(state.session)

    Box(
        Modifier
            .fillMaxSize()
            .background(BryqoTheme.colors.background),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Column(
                Modifier
                    .widthIn(max = BryqoLayout.readableWidth)
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                TopBar(state, onClose = requestClose)
                AnimatedContent(
                    targetState = state.session.stepIndex,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "step",
                    modifier = Modifier.weight(1f),
                ) { index ->
                    // Durante a troca, o passo que sai continua com o próprio estado.
                    if (index == state.session.stepIndex) StepBody(state, actions) else Box(Modifier.fillMaxSize())
                }
            }
            BottomArea(state, actions)
        }
        if (state.isOutOfHearts) OutOfHearts(state.nextHeartAt, onClose)
    }
    if (confirmingExit) {
        AlertDialog(
            onDismissRequest = { confirmingExit = false },
            title = { Text(stringResource(R.string.feature_lesson_exit_title)) },
            text = { Text(stringResource(R.string.feature_lesson_exit_message)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmingExit = false
                    onClose()
                }) { Text(stringResource(R.string.feature_lesson_exit_confirm), color = BryqoTheme.colors.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmingExit = false }) {
                    Text(stringResource(R.string.feature_lesson_exit_stay))
                }
            },
            containerColor = BryqoTheme.colors.surface,
        )
    }
}

/** Vibração curta: confirma um acerto, avisa um erro. Só dispara quando o placar muda. */
@Composable
private fun Feedback(session: LessonSession) {
    val haptics = LocalHapticFeedback.current
    var lastMistakes by remember { mutableStateOf(session.shakeTrigger) }
    var lastCorrect by remember { mutableStateOf(session.correctCount) }
    LaunchedEffect(session.shakeTrigger, session.correctCount) {
        if (session.shakeTrigger > lastMistakes) haptics.performHapticFeedback(HapticFeedbackType.Reject)
        if (session.correctCount > lastCorrect) haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        lastMistakes = session.shakeTrigger
        lastCorrect = session.correctCount
    }
}

@Composable
private fun TopBar(state: LessonUiState.InProgress, onClose: () -> Unit) {
    val colors = BryqoTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 12.dp, end = 20.dp, top = 8.dp, bottom = 8.dp),
    ) {
        IconButton(onClick = onClose) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .background(colors.elevatedSurface, CircleShape),
            ) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.feature_lesson_exit),
                    tint = colors.textPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        val progress = LessonFlow.progress(state.lesson, state.session)
        val stepLabel = stringResource(
            R.string.feature_lesson_progress_a11y,
            state.session.stepIndex + 1,
            state.lesson.steps.size,
        )
        BryqoProgressBar(
            progress = progress,
            height = 10.dp,
            trackColor = LessonColors.Track,
            modifier = Modifier
                .weight(1f)
                .clearAndSetSemantics { contentDescription = stepLabel },
        )
        Spacer(Modifier.width(16.dp))
        Hearts(state.hearts)
    }
}

@Composable
private fun Hearts(hearts: Int) {
    val description = stringResource(R.string.feature_lesson_hearts_a11y, hearts, UserProgress.MAX_HEARTS)
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.clearAndSetSemantics {
            contentDescription = description
            liveRegion = LiveRegionMode.Polite
        },
    ) {
        repeat(UserProgress.MAX_HEARTS) { index ->
            val full = index < hearts
            Icon(
                if (full) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = null,
                tint = if (full) BryqoTheme.colors.coral else LessonColors.HeartEmpty,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/** O botão de baixo ou, depois de verificar, o retorno com a explicação e o Brix. */
@Composable
private fun BottomArea(state: LessonUiState.InProgress, actions: LessonActions) {
    val step = state.step
    val exercise = step.exercise
    // Os passos interativos têm botões próprios dentro do passo.
    if (state.session.trace != null || state.session.search != null) return
    AnimatedContent(
        targetState = state.session.hasAnswered,
        transitionSpec = { slideInVertically { it / 2 } + fadeIn() togetherWith fadeOut() },
        label = "bottom",
    ) { answered ->
        if (answered && exercise != null) {
            AnswerFeedback(
                correct = LessonFlow.isAnswerCorrect(state.lesson, state.session),
                explanation = exercise.explanation,
                isLast = LessonFlow.isLastStep(state.lesson, state.session),
                onContinue = actions.onAdvance,
            )
        } else {
            Box(
                Modifier
                    .widthIn(max = BryqoLayout.readableWidth)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            ) {
                val isExercise = exercise != null
                BryqoPrimaryButton(
                    text = stringResource(
                        when {
                            isExercise -> R.string.feature_lesson_verify
                            LessonFlow.isLastStep(state.lesson, state.session) -> R.string.feature_lesson_finish
                            else -> R.string.feature_lesson_continue
                        },
                    ),
                    onClick = if (isExercise) actions.onVerify else actions.onAdvance,
                    enabled = LessonFlow.canVerify(state.lesson, state.session),
                )
            }
        }
    }
}

/** Retorno depois de verificar: Brix feliz no acerto, pensativo no erro, sempre com a explicação. */
@Composable
internal fun AnswerFeedback(correct: Boolean, explanation: String, isLast: Boolean, onContinue: () -> Unit) {
    val colors = BryqoTheme.colors
    val accent = if (correct) colors.success else colors.error
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(accent.copy(alpha = 0.08f))
            .drawBehind { drawLine(accent, Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = 2.dp.toPx()) }
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        ) {
            BrixAvatar(mood = if (correct) BrixMood.HAPPY else BrixMood.THINKING, size = 52.dp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    stringResource(if (correct) R.string.feature_lesson_correct else R.string.feature_lesson_wrong),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp),
                    color = accent,
                )
                if (explanation.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(explanation, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        BryqoPrimaryButton(
            text = stringResource(if (isLast) R.string.feature_lesson_finish else R.string.feature_lesson_continue),
            onClick = onContinue,
            color = accent,
            contentColor = if (correct) colors.onPrimary else Color.White,
            trailingIcon = if (isLast) Icons.Rounded.Verified else null,
        )
    }
}

/** Sem corações: a lição para, com a hora em que o próximo coração volta. */
@Composable
private fun OutOfHearts(nextHeartAt: Instant?, onClose: () -> Unit) {
    val colors = BryqoTheme.colors
    BackHandler(onBack = onClose)
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(nextHeartAt) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1_000)
        }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
            .padding(20.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .background(colors.surface, RoundedCornerShape(24.dp))
                .border(1.dp, colors.border, RoundedCornerShape(24.dp))
                .padding(24.dp),
        ) {
            BrixAvatar(mood = BrixMood.SAD, size = 96.dp)
            Spacer(Modifier.height(12.dp))
            Text(
                stringResource(R.string.feature_lesson_no_hearts_title),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.error,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.feature_lesson_no_hearts_message),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
            if (nextHeartAt != null) {
                val seconds = Duration.ofMillis((nextHeartAt.toEpochMilli() - now).coerceAtLeast(0)).seconds
                Spacer(Modifier.height(16.dp))
                Text(
                    stringResource(R.string.feature_lesson_next_heart),
                    style = LessonType.MonoLabel,
                    color = colors.textSecondary,
                )
                Text(
                    "%02d:%02d".format(seconds / 60, seconds % 60),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.coral,
                )
            }
            Spacer(Modifier.height(20.dp))
            BryqoPrimaryButton(
                text = stringResource(R.string.feature_lesson_leave),
                onClick = onClose,
                color = colors.error,
                contentColor = Color.White,
            )
        }
    }
}
