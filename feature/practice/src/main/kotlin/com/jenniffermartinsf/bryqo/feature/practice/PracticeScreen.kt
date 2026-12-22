package com.jenniffermartinsf.bryqo.feature.practice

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixAvatar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoAnswerFeedback
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoCodeBlock
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoOption
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoOptionState
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPlaceholder
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoProgressBar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoSecondaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.model.Exercise
import com.jenniffermartinsf.bryqo.domain.model.ExerciseOption
import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
import com.jenniffermartinsf.bryqo.domain.practice.PracticeQuestion
import com.jenniffermartinsf.bryqo.feature.practice.challenge.ChallengeOutcome
import com.jenniffermartinsf.bryqo.feature.practice.challenge.ChallengeScreen

private val MonoLabel = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, letterSpacing = 1.sp)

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
                Box(Modifier.fillMaxSize(), Alignment.Center) {
                    BryqoPlaceholder(
                        title = stringResource(R.string.feature_practice_empty_title),
                        description = stringResource(R.string.feature_practice_empty_detail),
                    ) { BryqoPrimaryButton(stringResource(R.string.feature_practice_close), actions.onClose) }
                }
            }
        }
        is PracticeUiState.InProgress -> InProgress(uiState, actions)
        is PracticeUiState.Completed -> Completed(uiState, actions)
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
    val isLastStep = session.isLast && state.challengeId == null
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(session.index, session.hasAnswered) {
        if (session.hasAnswered) {
            haptics.performHapticFeedback(
                if (session.isCorrect) HapticFeedbackType.Confirm else HapticFeedbackType.Reject,
            )
        }
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(BryqoTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(
            Modifier
                .widthIn(max = BryqoLayout.readableWidth)
                .fillMaxWidth()
                .weight(1f),
        ) {
            TopBar(session, state.stepCount, actions.onClose)
            AnimatedContent(
                targetState = session.index,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "question",
                modifier = Modifier.weight(1f),
            ) { index ->
                // Durante a troca, a pergunta que sai não vira a próxima.
                if (index == session.index) QuestionBody(state, actions.onSelect) else Box(Modifier.fillMaxSize())
            }
        }
        AnimatedContent(
            targetState = session.hasAnswered,
            transitionSpec = { slideInVertically { it / 2 } + fadeIn() togetherWith fadeOut() },
            label = "bottom",
        ) { answered ->
            if (answered) {
                BryqoAnswerFeedback(
                    correct = session.isCorrect,
                    explanation = session.question.exercise.explanation,
                    buttonText = stringResource(
                        if (isLastStep) R.string.feature_practice_finish else R.string.feature_practice_continue,
                    ),
                    onContinue = actions.onAdvance,
                )
            } else {
                BryqoPrimaryButton(
                    text = stringResource(R.string.feature_practice_verify),
                    onClick = actions.onVerify,
                    enabled = session.selectedOptionId != null,
                    modifier = Modifier
                        .widthIn(max = BryqoLayout.readableWidth)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun TopBar(session: PracticeSession, stepCount: Int, onClose: () -> Unit) {
    val colors = BryqoTheme.colors
    val description =
        stringResource(R.string.feature_practice_progress_a11y, session.index + 1, stepCount)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 12.dp, end = 20.dp, top = 8.dp, bottom = 8.dp),
    ) {
        IconButton(onClick = onClose) {
            Box(Modifier.size(40.dp).background(colors.elevatedSurface, CircleShape), Alignment.Center) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.feature_practice_exit),
                    tint = colors.textPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        BryqoProgressBar(
            progress = (session.index + if (session.hasAnswered) 1 else 0).toFloat() / stepCount,
            height = 10.dp,
            modifier = Modifier
                .weight(1f)
                .clearAndSetSemantics { contentDescription = description },
        )
        Spacer(Modifier.width(12.dp))
        Text(
            stringResource(R.string.feature_practice_counter, session.index + 1, stepCount),
            style = MonoLabel,
            color = colors.textSecondary,
            modifier = Modifier.clearAndSetSemantics {},
        )
    }
}

@Composable
private fun QuestionBody(state: PracticeUiState.InProgress, onSelect: (String) -> Unit) {
    val colors = BryqoTheme.colors
    val session = state.session
    val question = session.question
    val exercise = question.exercise
    val shape = RoundedCornerShape(20.dp)
    Column(
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Text(
            stringResource(
                R.string.feature_practice_question_label,
                state.lessonTitles[question.lessonId].orEmpty(),
                stringResource(question.level.label),
            ).uppercase(),
            style = MonoLabel,
            color = colors.river,
        )
        Spacer(Modifier.height(14.dp))
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surface, shape)
                .border(1.dp, colors.border, shape)
                .padding(20.dp),
        ) {
            Text(
                exercise.prompt,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, lineHeight = 26.sp),
                color = colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
            exercise.codeSnippet?.let { BryqoCodeBlock(it.code, it.language.wireValue) }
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

/** Depois de responder, a certa sempre aparece; a errada, só se foi a escolhida. */
internal fun PracticeSession.optionState(optionId: String): BryqoOptionState = when {
    !hasAnswered -> if (optionId == selectedOptionId) BryqoOptionState.SELECTED else BryqoOptionState.IDLE
    optionId in question.exercise.correctOptionIds -> BryqoOptionState.CORRECT
    optionId == selectedOptionId -> BryqoOptionState.WRONG
    else -> BryqoOptionState.IDLE
}

private val MasteryLevel.label: Int
    get() = when (this) {
        MasteryLevel.UNDERSTAND -> R.string.feature_practice_level_understand
        MasteryLevel.APPLY -> R.string.feature_practice_level_apply
        MasteryLevel.INTERVIEW -> R.string.feature_practice_level_interview
    }

@Composable
private fun Completed(state: PracticeUiState.Completed, actions: PracticeActions) {
    val colors = BryqoTheme.colors
    val isReview = state.reviewedLessonId != null
    BryqoScreen {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
            ) {
                BrixAvatar(
                    size = 140.dp,
                    mood = if (state.correctCount * 2 >= state.questionCount) BrixMood.HAPPY else BrixMood.THINKING,
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    stringResource(
                        if (isReview) R.string.feature_practice_review_done else R.string.feature_practice_done,
                    ),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    pluralStringResource(
                        R.plurals.feature_practice_score,
                        state.correctCount,
                        state.correctCount,
                        state.questionCount,
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                )
                if (state.challengeSolved) {
                    Text(
                        stringResource(R.string.feature_practice_training_challenge_solved),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.primary,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.height(24.dp))
                Rewards(state)
                state.firmed.forEach { concept ->
                    Spacer(Modifier.height(12.dp))
                    FirmedRow(concept)
                }
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            ) {
                BryqoPrimaryButton(stringResource(R.string.feature_practice_close), actions.onClose)
                val lessonId = state.reviewedLessonId
                if (lessonId != null) {
                    BryqoSecondaryButton(
                        stringResource(R.string.feature_practice_read_lesson),
                        onClick = { actions.onReadLesson(lessonId) },
                    )
                } else {
                    TextButton(onClick = actions.onTrainMore, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.feature_practice_train_more), color = colors.river)
                    }
                }
            }
        }
    }
}

@Composable
private fun Rewards(state: PracticeUiState.Completed) {
    val colors = BryqoTheme.colors
    if (state.xpEarned > 0) {
        Text(
            stringResource(R.string.feature_practice_xp, state.xpEarned),
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black),
            color = colors.sun,
        )
    } else if (state.isPastDailyReward) {
        Text(
            stringResource(R.string.feature_practice_no_more_xp),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
    state.streakDays?.let { days ->
        Spacer(Modifier.height(4.dp))
        Text(
            pluralStringResource(R.plurals.feature_practice_streak, days, days),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.coral,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun FirmedRow(concept: FirmedConcept) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .background(colors.selectedSurface, shape)
            .border(1.dp, colors.primary.copy(alpha = 0.5f), shape)
            .padding(16.dp),
    ) {
        Text(
            stringResource(R.string.feature_practice_firmed_label).uppercase(),
            style = MonoLabel,
            color = colors.primary,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(
                R.string.feature_practice_firmed,
                concept.lessonTitle,
                stringResource(concept.level.label),
            ),
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
        )
    }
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
            ),
            PracticeActions(),
        )
    }
}

@Preview(widthDp = 390, heightDp = 860)
@Composable
private fun CompletedPreview() {
    BryqoTheme {
        PracticeContent(
            PracticeUiState.Completed(
                correctCount = 4,
                questionCount = 5,
                xpEarned = 12,
                firmed = listOf(FirmedConcept("Busca Linear", MasteryLevel.UNDERSTAND)),
                streakDays = 6,
            ),
            PracticeActions(),
        )
    }
}
