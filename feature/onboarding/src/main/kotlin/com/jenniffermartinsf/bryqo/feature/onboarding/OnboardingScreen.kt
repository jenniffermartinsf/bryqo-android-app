package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.model.Experience
import com.jenniffermartinsf.bryqo.domain.model.LearningGoal

@Composable
internal fun OnboardingScreen(
    onFinished: () -> Unit,
    onSignInClick: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnFinished by rememberUpdatedState(onFinished)
    LaunchedEffect(uiState.isCompleted) {
        if (uiState.isCompleted) currentOnFinished()
    }
    // O voltar do sistema volta um passo; no primeiro, sai do app como de costume.
    BackHandler(enabled = uiState.step != OnboardingStep.WELCOME, onBack = viewModel::onBack)
    OnboardingContent(
        uiState = uiState,
        actions = OnboardingActions(
            onNameChange = viewModel::onNameChange,
            onExperienceSelect = viewModel::onExperienceSelect,
            onGoalSelect = viewModel::onGoalSelect,
            onQuizAnswer = viewModel::onQuizAnswer,
            onDailyGoalSelect = viewModel::onDailyGoalSelect,
            onSkipIntro = viewModel::onSkipIntro,
            onBack = viewModel::onBack,
            onContinue = viewModel::onContinue,
            onSignInClick = onSignInClick,
        ),
    )
}

internal data class OnboardingActions(
    val onNameChange: (String) -> Unit = {},
    val onExperienceSelect: (Experience) -> Unit = {},
    val onGoalSelect: (LearningGoal) -> Unit = {},
    val onQuizAnswer: (QuizAnswer) -> Unit = {},
    val onDailyGoalSelect: (DailyGoal) -> Unit = {},
    val onSkipIntro: () -> Unit = {},
    val onBack: () -> Unit = {},
    val onContinue: () -> Unit = {},
    val onSignInClick: () -> Unit = {},
)

@Composable
internal fun OnboardingContent(uiState: OnboardingUiState, actions: OnboardingActions) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(BryqoTheme.colors.background),
    ) {
        // No tablet, a coluna fica com largura de leitura no centro.
        val isWelcome = uiState.step == OnboardingStep.WELCOME
        Column(Modifier.widthIn(max = BryqoLayout.readableWidth).weight(1f)) {
            if (isWelcome) {
                WelcomeTopBar(onSkip = actions.onSkipIntro)
            } else {
                StepTopBar(step = uiState.step, onBack = actions.onBack)
            }
            AnimatedContent(
                targetState = uiState.step,
                transitionSpec = { stepTransition() },
                label = "onboardingStep",
                modifier = Modifier.weight(1f),
            ) { step ->
                StepContent(step, uiState, actions)
            }
            BryqoPrimaryButton(
                text = stringResource(uiState.step.buttonLabel),
                onClick = actions.onContinue,
                enabled = uiState.canContinue,
                trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = if (isWelcome) 4.dp else 24.dp),
            )
            if (isWelcome) {
                SignInLink(
                    onClick = actions.onSignInClick,
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun StepContent(step: OnboardingStep, uiState: OnboardingUiState, actions: OnboardingActions) {
    when (step) {
        OnboardingStep.WELCOME -> WelcomeStep()
        OnboardingStep.FUNDAMENTALS -> FundamentalsStep()
        OnboardingStep.NAME -> NameStep(uiState.name, actions.onNameChange, onDone = actions.onContinue)
        OnboardingStep.EXPERIENCE -> ExperienceStep(uiState.experience, actions.onExperienceSelect)
        OnboardingStep.GOAL -> GoalStep(uiState.goal, actions.onGoalSelect)
        OnboardingStep.QUIZ -> QuizStep(uiState.quizAnswer, actions.onQuizAnswer)
        OnboardingStep.DAILY_GOAL -> DailyGoalStep(uiState.dailyGoal, actions.onDailyGoalSelect)
        OnboardingStep.READY -> ReadyStep(uiState.displayName, uiState.dailyGoal)
    }
}

private val OnboardingStep.buttonLabel: Int
    get() = when (this) {
        OnboardingStep.WELCOME -> R.string.feature_onboarding_welcome_start
        OnboardingStep.READY -> R.string.feature_onboarding_ready_start
        else -> R.string.feature_onboarding_continue
    }

/** Avançar desliza da direita; voltar, da esquerda. */
private fun AnimatedContentTransitionScope<OnboardingStep>.stepTransition(): ContentTransform {
    val forward = targetState.ordinal > initialState.ordinal
    val direction = if (forward) 1 else -1
    return (slideInHorizontally { width -> direction * width / 4 } + fadeIn()) togetherWith
        (slideOutHorizontally { width -> -direction * width / 4 } + fadeOut())
}

@Preview(widthDp = 390, heightDp = 884)
@Composable
private fun OnboardingWelcomePreview() {
    BryqoTheme { OnboardingContent(OnboardingUiState(), OnboardingActions()) }
}

@Preview(widthDp = 390, heightDp = 884)
@Composable
private fun OnboardingQuizPreview() {
    BryqoTheme {
        OnboardingContent(
            OnboardingUiState(step = OnboardingStep.QUIZ, quizAnswer = QuizAnswer.ALGORITHM),
            OnboardingActions(),
        )
    }
}

@Preview(widthDp = 390, heightDp = 884)
@Composable
private fun OnboardingReadyPreview() {
    BryqoTheme {
        OnboardingContent(OnboardingUiState(step = OnboardingStep.READY, name = "Jenni"), OnboardingActions())
    }
}
