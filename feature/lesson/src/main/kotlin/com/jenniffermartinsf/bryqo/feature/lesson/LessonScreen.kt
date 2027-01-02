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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixAvatar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoAnswerFeedback
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoButtonState
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoCloseButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPlaceholder
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoProgressBar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen
import com.jenniffermartinsf.bryqo.core.designsystem.component.RiverScene
import com.jenniffermartinsf.bryqo.core.designsystem.component.RiverStopStatus
import com.jenniffermartinsf.bryqo.core.designsystem.component.isHugeFont
import com.jenniffermartinsf.bryqo.core.designsystem.component.isShortScreen
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.algorithms.BinarySearchChoice
import com.jenniffermartinsf.bryqo.domain.model.LessonStep
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.delay

@Composable
internal fun LessonScreen(
    onClose: () -> Unit,
    onShowValley: () -> Unit,
    viewModel: LessonViewModel = hiltViewModel(),
) {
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
            onReminderOffered = viewModel::onReminderOffered,
            onEnableReminder = viewModel::enableReminder,
        ),
        onClose = onClose,
        onShowValley = onShowValley,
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
    val onReminderOffered: () -> Unit = {},
    val onEnableReminder: () -> Unit = {},
)

@Composable
internal fun LessonContent(
    uiState: LessonUiState,
    actions: LessonActions,
    onClose: () -> Unit,
    onShowValley: () -> Unit,
) {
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
        is LessonUiState.Completed -> Completed(uiState, actions, onClose, onShowValley)
        is LessonUiState.InProgress -> InProgress(uiState, actions, onClose)
    }
}

@Composable
private fun Completed(
    state: LessonUiState.Completed,
    actions: LessonActions,
    onClose: () -> Unit,
    onShowValley: () -> Unit,
) {
    var offering by rememberSaveable { mutableStateOf(false) }
    LessonCompletion(
        state,
        onContinue = {
            if (state.offersReminder) {
                actions.onReminderOffered()
                offering = true
            } else {
                onClose()
            }
        },
        onShowValley = onShowValley,
    )
    if (offering) {
        ReminderOfferSheet(state.streakDays, onEnable = actions.onEnableReminder, onDone = onClose)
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

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(BryqoTheme.colors.background)
            .statusBarsPadding(),
    ) {
        // A letra muito grande e a tela muito baixa precisam do espaço do rio: a barra fica no lugar dele.
        val hasRiver = !isHugeFont && !isShortScreen(maxHeight)
        val riverHeight = (maxHeight * 0.23f).coerceIn(152.dp, 200.dp)
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize()) {
            TopBar(state, onClose = requestClose, showsBar = !hasRiver)
            if (hasRiver) StepsRiver(state, riverHeight)
            AnimatedContent(
                targetState = state.session.stepIndex,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "step",
                modifier = Modifier.widthIn(max = BryqoLayout.readableWidth).fillMaxWidth().weight(1f),
            ) { index ->
                // Durante a troca, o passo que sai some em vez de mostrar o conteúdo do seguinte.
                if (index == state.session.stepIndex) StepBody(state, actions) else Box(Modifier.fillMaxSize())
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
    var lastCorrect by remember { mutableStateOf(session.totalCorrect) }
    LaunchedEffect(session.shakeTrigger, session.totalCorrect) {
        if (session.shakeTrigger > lastMistakes) haptics.performHapticFeedback(HapticFeedbackType.Reject)
        if (session.totalCorrect > lastCorrect) haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        lastMistakes = session.shakeTrigger
        lastCorrect = session.totalCorrect
    }
}

@Composable
private fun TopBar(state: LessonUiState.InProgress, onClose: () -> Unit, showsBar: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .widthIn(max = BryqoLayout.readableWidth)
            .fillMaxWidth()
            .padding(start = 8.dp, end = 20.dp, top = 4.dp, bottom = 4.dp),
    ) {
        BryqoCloseButton(stringResource(R.string.feature_lesson_exit), onClose)
        if (showsBar) {
            val stepLabel = progressLabel(state)
            BryqoProgressBar(
                progress = LessonFlow.progress(state.lesson, state.session),
                height = 10.dp,
                modifier = Modifier.weight(1f).clearAndSetSemantics { contentDescription = stepLabel },
            )
        } else {
            Text(
                state.lesson.title,
                style = MaterialTheme.typography.titleMedium,
                color = BryqoTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
        }
        Hearts(state.hearts)
    }
}

@Composable
private fun progressLabel(state: LessonUiState.InProgress): String =
    stringResource(R.string.feature_lesson_progress_a11y, state.session.stepIndex + 1, state.lesson.steps.size)

/** Os corações que restam: um coração e o número. */
@Composable
private fun Hearts(hearts: Int) {
    val description = stringResource(R.string.feature_lesson_hearts_a11y, hearts, UserProgress.MAX_HEARTS)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.clearAndSetSemantics {
            contentDescription = description
            liveRegion = LiveRegionMode.Polite
        },
    ) {
        Icon(
            Icons.Rounded.Favorite,
            contentDescription = null,
            tint = if (hearts > 0) BryqoTheme.colors.coral else BryqoTheme.colors.stone,
            modifier = Modifier.size(22.dp),
        )
        Text(
            hearts.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = BryqoTheme.colors.textPrimary,
        )
    }
}

/** Os passos da lição ao longo do rio. O Brix pensa junto com a pergunta e reage à resposta. */
@Composable
private fun StepsRiver(state: LessonUiState.InProgress, height: Dp) {
    val session = state.session
    val label = progressLabel(state)
    val trace = session.trace
    val answeredRight = when {
        trace != null && trace.hasAnswered -> LessonFlow.isTraceCorrect(state.lesson, session)
        session.search?.state?.isFinished == true -> true
        session.hasAnswered -> LessonFlow.isAnswerCorrect(state.lesson, session)
        else -> null
    }
    RiverScene(
        statuses = List(state.lesson.steps.size) {
            when {
                it < session.stepIndex -> RiverStopStatus.COMPLETED
                it == session.stepIndex -> RiverStopStatus.AVAILABLE
                else -> RiverStopStatus.LOCKED
            }
        },
        selectedIndex = session.stepIndex,
        mood = when (answeredRight) {
            true -> BrixMood.HAPPY
            false -> BrixMood.SAD
            null -> if (state.step.isQuestion) BrixMood.THINKING else BrixMood.NEUTRAL
        },
        cheers = session.totalCorrect,
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clearAndSetSemantics { contentDescription = label },
    )
}

/** O botão de baixo ou, depois de verificar, o painel com a explicação. */
@Composable
private fun BottomArea(state: LessonUiState.InProgress, actions: LessonActions) {
    val session = state.session
    val isLast = LessonFlow.isLastStep(state.lesson, session)
    val next = stringResource(if (isLast) R.string.feature_lesson_finish else R.string.feature_lesson_continue)
    val trace = session.trace
    val search = session.search
    val traceStep = LessonFlow.traceStep(state.lesson, session)
    val answered = if (trace != null) trace.hasAnswered else session.hasAnswered
    AnimatedContent(
        targetState = answered,
        transitionSpec = { slideInVertically { it / 2 } + fadeIn() togetherWith fadeOut() },
        label = "bottom",
    ) { showsFeedback ->
        when {
            // A troca ainda desenha o painel que está saindo.
            showsFeedback != answered -> Box(Modifier.fillMaxWidth())
            showsFeedback && trace != null && traceStep != null -> BryqoAnswerFeedback(
                correct = LessonFlow.isTraceCorrect(state.lesson, session),
                explanation = traceStep.explanation.withoutBackticks(),
                buttonText = if (isLast && LessonFlow.isLastTraceStep(state.lesson, session)) {
                    next
                } else {
                    stringResource(R.string.feature_lesson_continue)
                },
                onContinue = actions.onTraceAdvance,
            )
            showsFeedback -> BryqoAnswerFeedback(
                correct = LessonFlow.isAnswerCorrect(state.lesson, session),
                explanation = explanation(state),
                buttonText = next,
                onContinue = actions.onAdvance,
            )
            // A busca responde a cada toque: o botão só aparece quando ela termina.
            search != null -> if (search.state.isFinished) BottomButton(next, onClick = actions.onSearchFinish)
            trace != null -> BottomButton(
                stringResource(R.string.feature_lesson_verify),
                missing = stringResource(R.string.feature_lesson_missing_choice).takeIf {
                    trace.selectedAnswer == null
                },
                onClick = actions.onTraceVerify,
            )
            state.step.exercise != null -> BottomButton(
                stringResource(R.string.feature_lesson_verify),
                missing = missingAnswer(state),
                onClick = actions.onVerify,
            )
            else -> BottomButton(next, onClick = actions.onAdvance)
        }
    }
}

@Composable
private fun BottomButton(text: String, missing: String? = null, onClick: () -> Unit) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
        BryqoPrimaryButton(
            text = text,
            onClick = onClick,
            state = missing?.let(BryqoButtonState::Disabled) ?: BryqoButtonState.Normal,
            modifier = Modifier
                .widthIn(max = BryqoLayout.readableWidth)
                .padding(horizontal = 20.dp, vertical = 16.dp),
        )
    }
}

/** O que falta para dar para verificar; nulo quando já dá. */
@Composable
private fun missingAnswer(state: LessonUiState.InProgress): String? {
    val missing = LessonFlow.missingOptions(state.lesson, state.session)
    return when {
        missing == 0 -> null
        state.step is LessonStep.Ordering ->
            pluralStringResource(R.plurals.feature_lesson_missing_options, missing, missing)
        else -> stringResource(R.string.feature_lesson_missing_choice)
    }
}

/** Uma ordenação errada diz antes qual era a ordem certa. */
@Composable
private fun explanation(state: LessonUiState.InProgress): String {
    val exercise = state.step.exercise ?: return ""
    if (state.step !is LessonStep.Ordering || LessonFlow.isAnswerCorrect(state.lesson, state.session)) {
        return exercise.explanation
    }
    val byId = exercise.options.associateBy { it.id }
    val order = exercise.correctOptionIds
        .mapIndexed { index, id -> "${index + 1}. ${byId[id]?.text.orEmpty()}" }
        .joinToString("\n")
    return stringResource(R.string.feature_lesson_correct_order, order) + "\n\n" + exercise.explanation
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
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .background(colors.surface, RoundedCornerShape(24.dp))
                .border(1.dp, colors.border, RoundedCornerShape(24.dp))
                .padding(28.dp),
        ) {
            BrixAvatar(mood = BrixMood.SAD, size = 96.dp)
            Spacer(Modifier.height(20.dp))
            Text(
                stringResource(R.string.feature_lesson_no_hearts_title),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.feature_lesson_no_hearts_message),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
            if (nextHeartAt != null) {
                val seconds = Duration.ofMillis((nextHeartAt.toEpochMilli() - now).coerceAtLeast(0)).seconds
                Spacer(Modifier.height(20.dp))
                Text(
                    "%02d:%02d".format(seconds / 60, seconds % 60),
                    style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
                    color = colors.sun,
                )
                Text(
                    stringResource(R.string.feature_lesson_next_heart),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textSecondary,
                )
            }
            Spacer(Modifier.height(20.dp))
            BryqoPrimaryButton(stringResource(R.string.feature_lesson_leave), onClose)
        }
    }
}
