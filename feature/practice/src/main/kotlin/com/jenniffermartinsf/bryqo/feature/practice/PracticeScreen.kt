package com.jenniffermartinsf.bryqo.feature.practice

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoAnswerFeedback
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoButtonState
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoCloseButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoCodeBlock
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoOption
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoOptionState
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPlaceholder
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoProgressBar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTopicTitle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTrueFalseOption
import com.jenniffermartinsf.bryqo.core.designsystem.component.RiverScene
import com.jenniffermartinsf.bryqo.core.designsystem.component.RiverStopStatus
import com.jenniffermartinsf.bryqo.core.designsystem.component.isHugeFont
import com.jenniffermartinsf.bryqo.core.designsystem.component.isShortScreen
import com.jenniffermartinsf.bryqo.core.designsystem.component.shake
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.model.Exercise
import com.jenniffermartinsf.bryqo.domain.model.ExerciseOption
import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
import com.jenniffermartinsf.bryqo.domain.practice.PracticeQuestion
import com.jenniffermartinsf.bryqo.feature.practice.challenge.ChallengeOutcome
import com.jenniffermartinsf.bryqo.feature.practice.challenge.ChallengeScreen

@Composable
internal fun PracticeScreen(
    onClose: () -> Unit,
    onLessonReview: (String) -> Unit,
    onReadLesson: (String) -> Unit,
    viewModel: PracticeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lessonWithoutQuestions = (uiState as? PracticeUiState.NoQuestions)?.lessonId
    LaunchedEffect(lessonWithoutQuestions) { lessonWithoutQuestions?.let(onLessonReview) }
    (uiState as? PracticeUiState.Challenge)?.let { state ->
        ChallengeScreen(
            challengeId = state.challengeId,
            onClose = onClose,
            onFinished = { viewModel.finishChallenge(it.outcome == ChallengeOutcome.SOLVED, it.xpEarned) },
            onSkip = { viewModel.finishChallenge(solved = false, xpEarned = 0) },
        )
        return
    }
    PracticeContent(
        uiState = uiState,
        actions = PracticeActions(
            onSelect = viewModel::select,
            onVerify = viewModel::verify,
            onAdvance = viewModel::advance,
            onTrainMore = viewModel::start,
            onReadLesson = onReadLesson,
            onClose = onClose,
        ),
    )
}

internal data class PracticeActions(
    val onSelect: (String) -> Unit = {},
    val onVerify: () -> Unit = {},
    val onAdvance: () -> Unit = {},
    val onTrainMore: () -> Unit = {},
    val onReadLesson: (String) -> Unit = {},
    val onClose: () -> Unit = {},
)

@Composable
internal fun PracticeContent(uiState: PracticeUiState, actions: PracticeActions) {
    when (uiState) {
        PracticeUiState.Loading, is PracticeUiState.Challenge -> Loading()
        is PracticeUiState.NoQuestions -> if (uiState.lessonId != null) {
            Loading()
        } else {
            BryqoScreen {
                BryqoPlaceholder(
                    title = stringResource(R.string.feature_practice_empty_title),
                    description = stringResource(R.string.feature_practice_empty_detail),
                    modifier = Modifier.align(Alignment.Center),
                ) { BryqoPrimaryButton(stringResource(R.string.feature_practice_close), actions.onClose) }
            }
        }
        is PracticeUiState.InProgress -> InProgress(uiState, actions)
        is PracticeUiState.Completed -> PracticeCompletion(uiState, actions)
    }
}

@Composable
private fun Loading() {
    BryqoScreen { Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() } }
}

/** Sair no meio não pergunta nada: cada resposta já foi salva e nada se perde. */
@Composable
private fun InProgress(state: PracticeUiState.InProgress, actions: PracticeActions) {
    val session = state.session
    val haptics = LocalHapticFeedback.current
    // O erro vibra junto com o tremor da pergunta.
    LaunchedEffect(session.index, session.hasAnswered) {
        if (session.hasAnswered && session.isCorrect) haptics.performHapticFeedback(HapticFeedbackType.Confirm)
    }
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
            TopBar(state, actions.onClose, showsBar = !hasRiver)
            if (hasRiver) StepsRiver(state, Modifier.fillMaxWidth().height(riverHeight))
            AnimatedContent(
                targetState = session.index,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "question",
                modifier = Modifier.widthIn(max = BryqoLayout.readableWidth).fillMaxWidth().weight(1f),
            ) { index ->
                // Durante a troca, a pergunta que sai não vira a próxima.
                if (index == session.index) QuestionBody(state, actions.onSelect) else Box(Modifier.fillMaxSize())
            }
            BottomArea(state, actions)
        }
    }
}

@Composable
private fun TopBar(state: PracticeUiState.InProgress, onClose: () -> Unit, showsBar: Boolean) {
    val colors = BryqoTheme.colors
    val step = state.session.index + 1
    val description = stringResource(R.string.feature_practice_progress_a11y, step, state.stepCount)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .widthIn(max = BryqoLayout.readableWidth)
            .fillMaxWidth()
            .padding(start = 8.dp, end = 20.dp, top = 4.dp, bottom = 4.dp),
    ) {
        BryqoCloseButton(
            stringResource(
                if (state.isReview) R.string.feature_practice_review_exit else R.string.feature_practice_exit,
            ),
            onClose,
        )
        if (showsBar) {
            BryqoProgressBar(
                progress = state.session.index.toFloat() / state.stepCount,
                height = 10.dp,
                modifier = Modifier.weight(1f).clearAndSetSemantics {},
            )
        } else {
            Text(
                stringResource(
                    if (state.isReview) R.string.feature_practice_review_title else R.string.feature_practice_title,
                ),
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
        }
        Text(
            stringResource(R.string.feature_practice_counter, step, state.stepCount),
            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
            color = colors.textSecondary,
            textAlign = TextAlign.End,
            modifier = Modifier
                .widthIn(min = 40.dp)
                .clearAndSetSemantics { contentDescription = description },
        )
    }
}

/** Uma parada por pergunta e, no fim, a do desafio. O contador lá em cima já diz isso a quem não vê. */
@Composable
private fun StepsRiver(state: PracticeUiState.InProgress, modifier: Modifier) {
    val session = state.session
    RiverScene(
        statuses = List(state.stepCount) {
            when {
                it < session.index -> RiverStopStatus.COMPLETED
                it == session.index -> RiverStopStatus.AVAILABLE
                else -> RiverStopStatus.LOCKED
            }
        },
        selectedIndex = session.index,
        mood = when {
            !session.hasAnswered -> BrixMood.THINKING
            session.isCorrect -> BrixMood.HAPPY
            else -> BrixMood.SAD
        },
        cheers = session.correctCount,
        modifier = modifier.clearAndSetSemantics {},
    )
}

/** O botão de baixo ou, depois de verificar, o painel com a explicação. */
@Composable
private fun BottomArea(state: PracticeUiState.InProgress, actions: PracticeActions) {
    val session = state.session
    val isLastStep = session.isLast && state.challengeId == null
    AnimatedContent(
        targetState = session.hasAnswered,
        transitionSpec = { slideInVertically { it / 2 } + fadeIn() togetherWith fadeOut() },
        contentAlignment = Alignment.BottomCenter,
        label = "bottom",
    ) { answered ->
        when {
            // A troca ainda desenha o painel que está saindo.
            answered != session.hasAnswered -> Box(Modifier.fillMaxWidth())
            answered -> BryqoAnswerFeedback(
                correct = session.isCorrect,
                explanation = session.question.exercise.explanation,
                buttonText = stringResource(
                    if (isLastStep) R.string.feature_practice_finish else R.string.feature_practice_continue,
                ),
                onContinue = actions.onAdvance,
            )
            else -> Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                BryqoPrimaryButton(
                    text = stringResource(R.string.feature_practice_verify),
                    onClick = actions.onVerify,
                    state = if (session.selectedOptionId == null) {
                        BryqoButtonState.Disabled(stringResource(R.string.feature_practice_missing_choice))
                    } else {
                        BryqoButtonState.Normal
                    },
                    modifier = Modifier
                        .widthIn(max = BryqoLayout.readableWidth)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun QuestionBody(state: PracticeUiState.InProgress, onSelect: (String) -> Unit) {
    val session = state.session
    val question = session.question
    val exercise = question.exercise
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .shake(session.hasAnswered && !session.isCorrect)
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Kicker(state)
        BryqoTopicTitle(exercise.prompt, size = 26.sp)
        exercise.codeSnippet?.let { BryqoCodeBlock(it.code, it.language.wireValue) }
        if (question.kind == PracticeQuestion.Kind.TRUE_FALSE) {
            TrueFalse(session, onSelect)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.selectableGroup()) {
                exercise.options.forEach { option ->
                    BryqoOption(
                        text = option.text,
                        state = session.optionState(option.id),
                        enabled = !session.hasAnswered,
                        onClick = { onSelect(option.id) },
                    )
                }
            }
        }
    }
}

/** De que lição e nível é a pergunta e, enquanto o treino dá XP, quanto ela vale. */
@Composable
private fun Kicker(state: PracticeUiState.InProgress) {
    val question = state.session.question
    val style = MaterialTheme.typography.bodyMedium
    FlowRow(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Text(
            stringResource(
                R.string.feature_practice_kicker,
                state.lessonTitles[question.lessonId].orEmpty(),
                stringResource(question.level.label),
            ),
            style = style,
            color = BryqoTheme.colors.river,
        )
        if (state.xpPerCorrect > 0) {
            Text(
                stringResource(R.string.feature_practice_xp, state.xpPerCorrect),
                style = style.copy(fontWeight = FontWeight.Bold),
                color = BryqoTheme.colors.sun,
            )
        }
    }
}

@Composable
private fun TrueFalse(session: PracticeSession, onSelect: (String) -> Unit) {
    val options = session.question.exercise.options
    val option: @Composable (Int, Modifier) -> Unit = { index, modifier ->
        val option = options[index]
        BryqoTrueFalseOption(
            text = option.text,
            isTrue = option.id == "true",
            state = session.optionState(option.id),
            enabled = !session.hasAnswered,
            onClick = { onSelect(option.id) },
            modifier = modifier,
        )
    }
    if (isHugeFont) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.selectableGroup()) {
            options.indices.forEach { option(it, Modifier.fillMaxWidth()) }
        }
    } else {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.height(IntrinsicSize.Min).selectableGroup(),
        ) {
            options.indices.forEach { option(it, Modifier.weight(1f).fillMaxHeight()) }
        }
    }
}

/** Depois de responder, a certa sempre aparece; a errada, só se foi a escolhida. */
internal fun PracticeSession.optionState(optionId: String): BryqoOptionState = BryqoOptionState.of(
    isSelected = optionId == selectedOptionId,
    isCorrect = optionId in question.exercise.correctOptionIds,
    hasAnswered = hasAnswered,
)

internal val MasteryLevel.label: Int
    get() = when (this) {
        MasteryLevel.UNDERSTAND -> R.string.feature_practice_level_understand
        MasteryLevel.APPLY -> R.string.feature_practice_level_apply
        MasteryLevel.INTERVIEW -> R.string.feature_practice_level_interview
    }

@Preview(widthDp = 390, heightDp = 860)
@Composable
private fun QuestionPreview() {
    val question = PracticeQuestion(
        id = "q",
        lessonId = "l",
        level = MasteryLevel.APPLY,
        kind = PracticeQuestion.Kind.SINGLE_CHOICE,
        exercise = Exercise(
            prompt = "Quantas comparações a busca linear faz para achar 9 em [4, 7, 9, 2]?",
            options = listOf("3", "1", "2", "4").mapIndexed { i, text -> ExerciseOption("$i", text) },
            correctOptionIds = listOf("0"),
            explanation = "Ela compara com 4, depois com 7 e então com 9, onde para.",
        ),
    )
    BryqoTheme {
        PracticeContent(
            PracticeUiState.InProgress(
                PracticeSession(listOf(question, question), selectedOptionId = "2", hasAnswered = true),
                mapOf("l" to "Busca Linear"),
                challengeId = "c",
                xpPerCorrect = 3,
            ),
            PracticeActions(),
        )
    }
}
