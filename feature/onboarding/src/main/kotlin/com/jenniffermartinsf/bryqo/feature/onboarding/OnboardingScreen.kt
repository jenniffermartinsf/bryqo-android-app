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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.jenniffermartinsf.bryqo.domain.algorithms.BinarySearchChoice
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.model.Experience
import com.jenniffermartinsf.bryqo.domain.model.LearningGoal
import com.jenniffermartinsf.bryqo.domain.model.LearningObstacle

@Composable
internal fun OnboardingScreen(onSignInClick: () -> Unit, viewModel: OnboardingViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // O voltar do sistema volta um passo; no primeiro, sai do app como de costume.
    BackHandler(enabled = uiState.step != OnboardingStep.PROMISE, onBack = viewModel::onBack)
    OnboardingContent(
        uiState = uiState,
        actions = OnboardingActions(
            onNameChange = viewModel::onNameChange,
            onExperienceSelect = viewModel::onExperienceSelect,
            onGoalSelect = viewModel::onGoalSelect,
            onObstacleSelect = viewModel::onObstacleSelect,
            onDemoAnswer = viewModel::onDemoAnswer,
            onDemoRestart = viewModel::onDemoRestart,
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
    val onDailyGoalSelect: (DailyGoal) -> Unit = {},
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
        val isPromise = uiState.step == OnboardingStep.PROMISE
        Column(Modifier.widthIn(max = BryqoLayout.readableWidth).weight(1f)) {
            if (isPromise) {
                // A primeira tela tem uma promessa e um botão: nada mais disputa a atenção.
                Spacer(Modifier.height(16.dp))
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
            val buttonModifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = if (isPromise) 4.dp else 24.dp)
            if (uiState.step == OnboardingStep.DEMO && !uiState.demo.isFound) {
                // Durante a brincadeira, as respostas ocupam o lugar do botão: uma decisão por vez.
                DemoControls(uiState.demo, actions.onDemoAnswer, actions.onDemoRestart, buttonModifier)
            } else {
                BryqoPrimaryButton(
                    text = stringResource(uiState.step.buttonLabel),
                    onClick = actions.onContinue,
                    enabled = uiState.canContinue,
                    trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                    modifier = buttonModifier,
                )
            }
            if (isPromise) {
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
        OnboardingStep.PROMISE -> PromiseStep()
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

/** Avançar desliza da direita; voltar, da esquerda. */
private fun AnimatedContentTransitionScope<OnboardingStep>.stepTransition(): ContentTransform {
    val forward = targetState.ordinal > initialState.ordinal
    val direction = if (forward) 1 else -1
    return (slideInHorizontally { width -> direction * width / 4 } + fadeIn()) togetherWith
        (slideOutHorizontally { width -> -direction * width / 4 } + fadeOut())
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
