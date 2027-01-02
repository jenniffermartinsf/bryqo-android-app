package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoButtonState
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTextButton
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.core.scene.SceneBeside
import com.jenniffermartinsf.bryqo.domain.algorithms.BinarySearchChoice
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.model.Experience
import com.jenniffermartinsf.bryqo.domain.model.LearningGoal
import com.jenniffermartinsf.bryqo.domain.model.LearningObstacle

/**
 * Os dez passos que terminam no plano da pessoa. Com [onSignInClick] nulo, é alguém revendo o onboarding
 * pelo Perfil: o plano antigo vale até o novo ficar pronto, e [onFinished] avisa quando isso acontece.
 */
@Composable
internal fun OnboardingScreen(
    onSignInClick: (() -> Unit)?,
    onFinished: () -> Unit = {},
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isFirstTime = onSignInClick != null
    // O voltar do sistema volta um passo; no primeiro, sai da tela como de costume.
    BackHandler(enabled = uiState.step != OnboardingStep.PROMISE, onBack = viewModel::onBack)
    LaunchedEffect(uiState.step) {
        if (isFirstTime) viewModel.onStepViewed(uiState.step)
    }
    val currentOnFinished by rememberUpdatedState(onFinished)
    LaunchedEffect(uiState.isFinished) {
        if (uiState.isFinished) currentOnFinished()
    }
    OnboardingContent(
        uiState = uiState,
        actions = OnboardingActions(
            onNameChange = viewModel::onNameChange,
            onExperienceSelect = viewModel::onExperienceSelect,
            onGoalSelect = viewModel::onGoalSelect,
            onObstacleSelect = viewModel::onObstacleSelect,
            onDemoAnswer = viewModel::onDemoAnswer,
            onDemoRestart = viewModel::onDemoRestart,
            onDemoSkip = viewModel::onDemoSkip,
            onDailyGoalSelect = viewModel::onDailyGoalSelect,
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
    val onObstacleSelect: (LearningObstacle) -> Unit = {},
    val onDemoAnswer: (BinarySearchChoice) -> Unit = {},
    val onDemoRestart: () -> Unit = {},
    val onDemoSkip: () -> Unit = {},
    val onDailyGoalSelect: (DailyGoal) -> Unit = {},
    val onBack: () -> Unit = {},
    val onContinue: () -> Unit = {},
    val onSignInClick: (() -> Unit)? = {},
)

@Composable
internal fun OnboardingContent(uiState: OnboardingUiState, actions: OnboardingActions) {
    SceneBeside(
        scene = { PromiseScene(it) },
        isActive = uiState.step == OnboardingStep.PROMISE,
        modifier = Modifier.background(BryqoTheme.colors.background),
    ) { isBeside -> OnboardingPage(uiState, actions, isBeside) }
}

@Composable
private fun OnboardingPage(uiState: OnboardingUiState, actions: OnboardingActions, isBeside: Boolean) {
    val isPromise = uiState.step == OnboardingStep.PROMISE
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            // A cena da promessa passa por baixo da barra de status; os outros passos, não.
            .then(if (isPromise) Modifier else Modifier.statusBarsPadding()),
    ) {
        // No tablet, tudo menos a cena fica com largura de leitura no centro.
        val readable = Modifier.widthIn(max = BryqoLayout.readableWidth).fillMaxWidth()
        if (!isPromise) {
            Box(readable) { StepTopBar(step = uiState.step, onBack = actions.onBack) }
        }
        AnimatedContent(
            targetState = uiState.step,
            transitionSpec = { stepTransition() },
            contentAlignment = Alignment.TopCenter,
            label = "onboardingStep",
            modifier = Modifier.weight(1f),
        ) { step ->
            val pane = stringResource(
                R.string.feature_onboarding_progress_description,
                step.number,
                OnboardingStep.count,
            )
            Box(
                (if (step == OnboardingStep.PROMISE) Modifier.fillMaxSize() else readable)
                    .semantics { paneTitle = pane },
            ) {
                StepContent(step, uiState, actions, isBeside)
            }
        }
        val signIn = actions.onSignInClick.takeIf { isPromise }
        Column(
            readable
                .padding(horizontal = BryqoTheme.spacing.xl)
                .padding(
                    top = BryqoTheme.spacing.sm,
                    bottom = if (signIn != null) BryqoTheme.spacing.sm else BryqoTheme.spacing.xl,
                ),
        ) {
            if (uiState.step == OnboardingStep.DEMO && !uiState.demo.isFound) {
                // Durante a brincadeira, as respostas ocupam o lugar do botão: uma decisão por vez.
                DemoControls(uiState.demo, actions.onDemoAnswer, actions.onDemoRestart)
            } else {
                BryqoPrimaryButton(
                    text = stringResource(uiState.step.buttonLabel),
                    onClick = actions.onContinue,
                    state = buttonState(uiState),
                )
            }
            if (signIn != null) {
                BryqoTextButton(
                    stringResource(R.string.feature_onboarding_sign_in),
                    onClick = signIn,
                    modifier = Modifier.padding(top = BryqoTheme.spacing.sm),
                )
            }
        }
    }
}

@Composable
private fun StepContent(
    step: OnboardingStep,
    uiState: OnboardingUiState,
    actions: OnboardingActions,
    isBeside: Boolean,
) {
    when (step) {
        OnboardingStep.PROMISE -> PromiseStep(isBeside, onSkip = actions.onDemoSkip)
        OnboardingStep.DEMO -> DemoStep(uiState.demo)
        OnboardingStep.REVEAL -> RevealStep(uiState.demo)
        OnboardingStep.EXPERIENCE -> ExperienceStep(uiState.experience, actions.onExperienceSelect)
        OnboardingStep.GOAL -> GoalStep(uiState.goal, actions.onGoalSelect)
        OnboardingStep.OBSTACLE -> ObstacleStep(uiState.obstacle, actions.onObstacleSelect)
        OnboardingStep.ANSWER -> uiState.obstacle?.let { AnswerStep(it) }
        OnboardingStep.NAME -> NameStep(uiState.name, actions.onNameChange, onDone = actions.onContinue)
        OnboardingStep.DAILY_GOAL -> DailyGoalStep(uiState.dailyGoal, actions.onDailyGoalSelect)
        OnboardingStep.PLAN -> PlanStep(uiState)
    }
}

private val OnboardingStep.buttonLabel: Int
    get() = when (this) {
        OnboardingStep.PROMISE -> R.string.feature_onboarding_promise_start
        OnboardingStep.DEMO -> R.string.feature_onboarding_demo_reveal
        OnboardingStep.PLAN -> R.string.feature_onboarding_plan_start
        else -> R.string.feature_onboarding_continue
    }

/** Enquanto falta uma resposta, o botão diz qual. */
@Composable
private fun buttonState(uiState: OnboardingUiState): BryqoButtonState = when {
    uiState.isSaving -> BryqoButtonState.Loading
    uiState.canContinue -> BryqoButtonState.Normal
    else -> BryqoButtonState.Disabled(
        stringResource(
            if (uiState.step == OnboardingStep.NAME) {
                R.string.feature_onboarding_missing_name
            } else {
                R.string.feature_onboarding_missing_choice
            },
        ),
    )
}

/** O passo novo entra do lado de onde vem; o antigo some depressa, para os textos não se misturarem. */
private fun AnimatedContentTransitionScope<OnboardingStep>.stepTransition(): ContentTransform {
    val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
    return (slideInHorizontally(tween(280)) { width -> direction * width / 4 } + fadeIn(tween(280))) togetherWith
        fadeOut(tween(100))
}

@Preview(widthDp = 390, heightDp = 884)
@Composable
private fun OnboardingPromisePreview() {
    BryqoTheme { OnboardingContent(OnboardingUiState(), OnboardingActions()) }
}

@Preview(widthDp = 390, heightDp = 884)
@Composable
private fun OnboardingDemoPreview() {
    BryqoTheme { OnboardingContent(OnboardingUiState(step = OnboardingStep.DEMO), OnboardingActions()) }
}

@Preview(widthDp = 390, heightDp = 884)
@Composable
private fun OnboardingPlanPreview() {
    BryqoTheme {
        OnboardingContent(OnboardingUiState(step = OnboardingStep.PLAN, name = "Jenni"), OnboardingActions())
    }
}
