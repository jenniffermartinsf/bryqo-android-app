package com.jenniffermartinsf.bryqo.feature.practice.challenge

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoButtonState
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoCloseButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoCodeBlock
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoCodeStyle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoDivider
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPlaceholder
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoSectionTitle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTextButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTopicTitle
import com.jenniffermartinsf.bryqo.core.designsystem.component.LivingBrix
import com.jenniffermartinsf.bryqo.core.designsystem.component.PSEUDOCODE
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.challenge.Challenge
import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeLevel
import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeTopic
import com.jenniffermartinsf.bryqo.domain.challenge.CodeBlock
import com.jenniffermartinsf.bryqo.domain.challenge.CodeValue
import com.jenniffermartinsf.bryqo.domain.challenge.FunctionSignature
import com.jenniffermartinsf.bryqo.domain.challenge.PlacedBlock
import com.jenniffermartinsf.bryqo.domain.challenge.RunResult
import com.jenniffermartinsf.bryqo.domain.challenge.TestCase
import com.jenniffermartinsf.bryqo.feature.practice.R

/**
 * [onFinished] recebe o resultado quando a pessoa sai da tela final. No treino, [onSkip] deixa o
 * desafio para depois.
 */
@Composable
internal fun ChallengeScreen(
    challengeId: String,
    onClose: () -> Unit,
    onFinished: (ChallengeUiState.Done) -> Unit,
    onSkip: (() -> Unit)? = null,
    viewModel: ChallengeViewModel = hiltViewModel(key = challengeId),
) {
    LaunchedEffect(challengeId) { viewModel.open(challengeId) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Com o desafio pronto, voltar é o mesmo que continuar: o treino não perde a conclusão.
    BackHandler(enabled = uiState is ChallengeUiState.Done) { (uiState as? ChallengeUiState.Done)?.let(onFinished) }
    ChallengeContent(
        uiState = uiState,
        actions = ChallengeActions(
            onEdit = viewModel::edit,
            onRun = viewModel::run,
            onHint = viewModel::showHint,
            onReveal = viewModel::reveal,
            onSkip = onSkip,
            onFinished = onFinished,
            onClose = onClose,
        ),
    )
}

internal data class ChallengeActions(
    val onEdit: ((Workspace) -> Workspace) -> Unit = {},
    val onRun: () -> Unit = {},
    val onHint: () -> Unit = {},
    val onReveal: () -> Unit = {},
    val onSkip: (() -> Unit)? = null,
    val onFinished: (ChallengeUiState.Done) -> Unit = {},
    val onClose: () -> Unit = {},
)

@Composable
internal fun ChallengeContent(uiState: ChallengeUiState, actions: ChallengeActions) {
    BryqoScreen {
        when (uiState) {
            ChallengeUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            ChallengeUiState.Unavailable -> BryqoPlaceholder(
                title = stringResource(R.string.feature_practice_challenge_unavailable_title),
                description = stringResource(R.string.feature_practice_challenge_unavailable_detail),
                modifier = Modifier.align(Alignment.Center),
            ) {
                BryqoPrimaryButton(
                    stringResource(R.string.feature_practice_close),
                    actions.onSkip ?: actions.onClose,
                )
            }
            is ChallengeUiState.Building -> Building(uiState, actions)
            is ChallengeUiState.Done -> ChallengeDone(uiState) { actions.onFinished(uiState) }
        }
    }
}

@Composable
private fun Building(state: ChallengeUiState.Building, actions: ChallengeActions) {
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(state.result) {
        if (state.result != null) haptics.performHapticFeedback(HapticFeedbackType.Reject)
    }
    val workspace = state.workspace
    BoxWithConstraints {
        val panelHeight = maxHeight * 0.4f
        Column(Modifier.fillMaxSize()) {
            TopBar(actions)
            Column(
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            ) {
                Statement(workspace.challenge)
                CodeEditor(workspace, state.result?.problemLine, enabled = !state.isRunning, onEdit = actions.onEdit)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    BryqoSectionTitle(stringResource(R.string.feature_practice_blocks_label))
                    BlockTray(
                        state.tray,
                        workspace,
                        enabled = !state.isRunning,
                        onAdd = { id -> actions.onEdit { it.add(id) } },
                    )
                }
            }
            BryqoDivider()
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                AnimatedVisibility(state.result != null || state.isHintVisible) {
                    ResultPanel(state, actions, Modifier.heightIn(max = panelHeight))
                }
                BryqoPrimaryButton(
                    text = stringResource(R.string.feature_practice_run),
                    onClick = actions.onRun,
                    state = if (state.isRunning) BryqoButtonState.Loading else BryqoButtonState.Normal,
                )
            }
        }
    }
}

private val RunResult.problemLine: Int?
    get() = when (this) {
        is RunResult.NotReady -> line
        is RunResult.Crashed -> line
        is RunResult.Passed, is RunResult.Wrong -> null
    }

@Composable
private fun TopBar(actions: ChallengeActions) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 20.dp, top = 4.dp, bottom = 4.dp),
    ) {
        BryqoCloseButton(stringResource(R.string.feature_practice_challenge_exit), actions.onClose)
        Spacer(Modifier.weight(1f))
        actions.onSkip?.let { BryqoTextButton(stringResource(R.string.feature_practice_challenge_skip), it) }
    }
}

@Composable
private fun Statement(challenge: Challenge) {
    val colors = BryqoTheme.colors
    val example = challenge.cases.first()
    val call = challenge.function.callWith(example.arguments)
    val expected = example.expected.format()
    val exampleDescription = stringResource(R.string.feature_practice_example_a11y, call, expected)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            stringResource(
                R.string.feature_practice_kicker,
                stringResource(challenge.level.label),
                stringResource(challenge.topic.label),
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
        BryqoTopicTitle(challenge.title, size = 26.sp)
        challenge.statement.split("\n\n").forEach {
            Text(it, style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
        }
        Text(
            buildAnnotatedString {
                append(stringResource(R.string.feature_practice_example))
                withStyle(SpanStyle(fontFamily = FontFamily.Monospace)) { append(" $call → $expected") }
            },
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            modifier = Modifier.semantics { contentDescription = exampleDescription },
        )
    }
}

/** O primeiro caso que falhou, ou o que falta para executar, com as ajudas que já foram liberadas. */
@Composable
private fun ResultPanel(state: ChallengeUiState.Building, actions: ChallengeActions, modifier: Modifier = Modifier) {
    val colors = BryqoTheme.colors
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        ) { state.result?.let { ResultText(it, state.workspace.challenge.function) } }
        if (state.isHintVisible) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = colors.sun,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    state.workspace.challenge.hint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.sun,
                )
            }
        }
        val offersHint = state.canSeeHint && !state.isHintVisible
        if (offersHint || state.canSeeSolution) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (offersHint) {
                    BryqoTextButton(stringResource(R.string.feature_practice_hint), actions.onHint, tint = colors.sun)
                }
                if (state.canSeeSolution) {
                    BryqoTextButton(
                        stringResource(R.string.feature_practice_see_solution),
                        actions.onReveal,
                        enabled = !state.isRunning,
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultText(result: RunResult, function: FunctionSignature) {
    when (result) {
        is RunResult.Passed -> Unit
        is RunResult.NotReady -> PanelTitle(stringResource(R.string.feature_practice_not_ready), BryqoTheme.colors.sun)
        is RunResult.Wrong -> PanelTitle(stringResource(R.string.feature_practice_wrong))
        is RunResult.Crashed -> PanelTitle(stringResource(R.string.feature_practice_crashed, result.line + 1))
    }
    val problem = (result as? RunResult.NotReady)?.problem ?: (result as? RunResult.Crashed)?.problem
    problem?.let {
        Text(it.message(), style = MaterialTheme.typography.bodyMedium, color = BryqoTheme.colors.textPrimary)
    }
    val case = (result as? RunResult.Wrong)?.case ?: (result as? RunResult.Crashed)?.case
    case?.let { CaseRow(R.string.feature_practice_case_input, function.callWith(it.arguments)) }
    if (result is RunResult.Wrong) {
        CaseRow(R.string.feature_practice_case_expected, result.case.expected.format())
        CaseRow(
            R.string.feature_practice_case_actual,
            if (result.actual == CodeValue.Nothing) {
                stringResource(R.string.feature_practice_case_nothing)
            } else {
                result.actual.format()
            },
        )
    }
}

@Composable
private fun PanelTitle(text: String, tint: Color = BryqoTheme.colors.error) {
    Text(text, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = tint)
}

@Composable
private fun CaseRow(label: Int, value: String) {
    Text(
        stringResource(label, value),
        style = BryqoCodeStyle.copy(fontSize = 14.sp, lineHeight = 20.sp),
        color = BryqoTheme.colors.textPrimary,
    )
}

/** O código que funciona, por que funciona e o mesmo em Python. */
@Composable
private fun ChallengeDone(state: ChallengeUiState.Done, onContinue: () -> Unit) {
    val colors = BryqoTheme.colors
    val haptics = LocalHapticFeedback.current
    val wasRevealed = state.outcome == ChallengeOutcome.REVEALED
    var cheers by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        if (wasRevealed) return@LaunchedEffect
        cheers++
        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
    }
    var showsPython by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 16.dp),
        ) {
            LivingBrix(
                mood = if (wasRevealed) BrixMood.THINKING else BrixMood.HAPPY,
                size = 132.dp,
                cheers = cheers,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            BryqoTopicTitle(
                stringResource(
                    when (state.outcome) {
                        ChallengeOutcome.SOLVED -> R.string.feature_practice_challenge_solved
                        ChallengeOutcome.REVEALED -> R.string.feature_practice_challenge_revealed
                        ChallengeOutcome.COPIED -> R.string.feature_practice_challenge_copied
                    },
                ),
            )
            if (state.xpEarned > 0) {
                Text(
                    stringResource(R.string.feature_practice_xp, state.xpEarned),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.sun,
                )
            }
            if (state.outcome != ChallengeOutcome.SOLVED) {
                Text(
                    stringResource(R.string.feature_practice_challenge_tomorrow),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.sun,
                )
            }
            Text(state.challenge.explanation, style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
            if (showsPython) {
                BryqoCodeBlock(state.challenge.python, PYTHON)
            } else {
                BryqoCodeBlock(state.challenge.codeOf(state.code), PSEUDOCODE)
            }
            BryqoTextButton(
                stringResource(
                    if (showsPython) R.string.feature_practice_see_portuguese else R.string.feature_practice_see_python,
                ),
                onClick = { showsPython = !showsPython },
                tint = colors.primary,
            )
        }
        BryqoPrimaryButton(
            stringResource(R.string.feature_practice_finish),
            onContinue,
            Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        )
    }
}

private const val PYTHON = "Python"

private fun Challenge.codeOf(placed: List<PlacedBlock>): String =
    (listOf(function.header) + program(placed).map { "    ".repeat(it.indent + 1) + it.text }).joinToString("\n")

internal val ChallengeLevel.label: Int
    get() = when (this) {
        ChallengeLevel.WARM_UP -> R.string.feature_practice_challenge_warm_up
        ChallengeLevel.BASE -> R.string.feature_practice_challenge_base
        ChallengeLevel.INTERVIEW -> R.string.feature_practice_level_interview
    }

internal val ChallengeTopic.label: Int
    get() = when (this) {
        ChallengeTopic.CONDITIONS -> R.string.feature_practice_topic_conditions
        ChallengeTopic.LOOPS -> R.string.feature_practice_topic_loops
        ChallengeTopic.TEXTS -> R.string.feature_practice_topic_texts
        ChallengeTopic.LISTS -> R.string.feature_practice_topic_lists
        ChallengeTopic.SEARCH -> R.string.feature_practice_topic_search
        ChallengeTopic.SORTING -> R.string.feature_practice_topic_sorting
        ChallengeTopic.STACKS_AND_QUEUES -> R.string.feature_practice_topic_stacks
        ChallengeTopic.DICTIONARIES -> R.string.feature_practice_topic_dictionaries
        ChallengeTopic.RECURSION -> R.string.feature_practice_topic_recursion
        ChallengeTopic.BOOLEAN_LOGIC -> R.string.feature_practice_topic_boolean
    }

internal val previewChallenge = Challenge(
    id = "maior-de-dois",
    title = "O maior de dois",
    level = ChallengeLevel.WARM_UP,
    topic = ChallengeTopic.CONDITIONS,
    lessonIds = listOf("l"),
    statement = "Receba o tamanho de dois troncos e devolva o maior.",
    function = FunctionSignature("maior", listOf("a", "b")),
    blocks = listOf(
        CodeBlock("if", "se a ___ b:", listOf(listOf("<", ">"))),
        CodeBlock("a", "devolva a"),
        CodeBlock("b", "devolva b"),
        CodeBlock("sum", "devolva a + b"),
    ),
    cases = listOf(TestCase(listOf(CodeValue.Whole(3), CodeValue.Whole(8)), CodeValue.Whole(8))),
    solution = listOf(PlacedBlock("if", 0, listOf(">")), PlacedBlock("a", 1), PlacedBlock("b")),
    hint = "Compare os dois.",
    explanation = "Uma comparação basta.",
    python = "def maior(a, b):\n    if a > b:\n        return a\n    return b",
)

@Preview(widthDp = 390, heightDp = 860)
@Composable
private fun BuildingPreview() {
    BryqoTheme {
        ChallengeContent(
            ChallengeUiState.Building(
                workspace = Workspace(previewChallenge).add("if").add("b").select(1),
                tray = previewChallenge.blocks,
                result = RunResult.Wrong(previewChallenge.cases[0], CodeValue.Whole(3)),
                canSeeHint = true,
            ),
            ChallengeActions(onSkip = {}),
        )
    }
}

@Preview(widthDp = 390, heightDp = 860)
@Composable
private fun DonePreview() {
    BryqoTheme {
        ChallengeContent(
            ChallengeUiState.Done(previewChallenge, previewChallenge.solution, ChallengeOutcome.SOLVED, xpEarned = 10),
            ChallengeActions(),
        )
    }
}
