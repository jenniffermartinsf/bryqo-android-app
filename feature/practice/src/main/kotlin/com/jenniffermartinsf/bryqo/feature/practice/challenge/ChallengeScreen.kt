package com.jenniffermartinsf.bryqo.feature.practice.challenge

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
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
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoCodeBlock
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPlaceholder
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoSecondaryButton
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

private val MonoLabel = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, letterSpacing = 1.sp)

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
            ChallengeUiState.Unavailable -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                BryqoPlaceholder(
                    title = stringResource(R.string.feature_practice_challenge_unavailable_title),
                    description = stringResource(R.string.feature_practice_challenge_unavailable_detail),
                ) {
                    BryqoPrimaryButton(
                        stringResource(R.string.feature_practice_close),
                        actions.onSkip ?: actions.onClose,
                    )
                }
            }
            is ChallengeUiState.Building -> Building(uiState, actions)
            is ChallengeUiState.Done -> Done(uiState) { actions.onFinished(uiState) }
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
    BoxWithConstraints(Modifier.statusBarsPadding().navigationBarsPadding()) {
        val panelHeight = maxHeight * 0.4f
        Column(Modifier.fillMaxSize()) {
            TopBar(actions)
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                Statement(workspace.challenge)
                CodeEditor(workspace, state.result?.problemLine, enabled = !state.isRunning, onEdit = actions.onEdit)
                val left = state.tray.filterNot { workspace.isPlaced(it.id) }
                if (left.isNotEmpty()) {
                    Text(
                        stringResource(R.string.feature_practice_blocks_label).uppercase(),
                        style = MonoLabel,
                        color = BryqoTheme.colors.textSecondary,
                        modifier = Modifier.semantics { heading() },
                    )
                    BlockTray(
                        left,
                        enabled = !state.isRunning,
                        onAdd = { id -> actions.onEdit { it.add(id) } },
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
            val hasPanel = state.result != null || state.isHintVisible
            AnimatedVisibility(hasPanel) { ResultPanel(state, actions, Modifier.heightIn(max = panelHeight)) }
            BryqoPrimaryButton(
                text = stringResource(R.string.feature_practice_run),
                onClick = actions.onRun,
                enabled = !state.isRunning,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            )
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
    val colors = BryqoTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        IconButton(onClick = actions.onClose) {
            Box(Modifier.size(40.dp).background(colors.elevatedSurface, CircleShape), Alignment.Center) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.feature_practice_challenge_exit),
                    tint = colors.textPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Spacer(Modifier.weight(1f))
        actions.onSkip?.let { skip ->
            TextButton(onClick = skip) {
                Text(stringResource(R.string.feature_practice_challenge_skip), color = colors.textSecondary)
            }
        }
    }
}

@Composable
private fun Statement(challenge: Challenge) {
    val colors = BryqoTheme.colors
    val example = challenge.cases.first()
    Column {
        Text(
            stringResource(
                R.string.feature_practice_question_label,
                stringResource(challenge.topic.label),
                stringResource(challenge.level.label),
            ).uppercase(),
            style = MonoLabel,
            color = colors.river,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            challenge.title,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(8.dp))
        Text(challenge.statement, style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
        Spacer(Modifier.height(10.dp))
        Text(
            stringResource(
                R.string.feature_practice_example,
                challenge.function.callWith(example.arguments),
                example.expected.format(),
            ),
            style = CodeStyle.copy(fontSize = 14.sp),
            color = colors.textSecondary,
        )
    }
}

/** O primeiro caso que falhou, ou o que falta para executar, com as ajudas que já foram liberadas. */
@Composable
private fun ResultPanel(state: ChallengeUiState.Building, actions: ChallengeActions, modifier: Modifier = Modifier) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surface, shape)
            .border(1.dp, colors.border, shape)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        ) { state.result?.let { ResultText(it, state.workspace.challenge.function) } }
        if (state.isHintVisible) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BrixAvatar(size = 44.dp, mood = BrixMood.THINKING)
                Spacer(Modifier.size(10.dp))
                Text(
                    state.workspace.challenge.hint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary,
                )
            }
        }
        if (state.canSeeHint && !state.isHintVisible) {
            BryqoSecondaryButton(stringResource(R.string.feature_practice_hint), actions.onHint)
        }
        if (state.canSeeSolution) {
            TextButton(onClick = actions.onReveal, enabled = !state.isRunning, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.feature_practice_see_solution), color = colors.river)
            }
        }
    }
}

@Composable
private fun ResultText(result: RunResult, function: FunctionSignature) {
    val colors = BryqoTheme.colors
    when (result) {
        is RunResult.Passed -> Unit
        is RunResult.NotReady -> PanelTitle(stringResource(R.string.feature_practice_not_ready), warning = true)
        is RunResult.Wrong -> PanelTitle(stringResource(R.string.feature_practice_wrong))
        is RunResult.Crashed -> PanelTitle(stringResource(R.string.feature_practice_crashed, result.line + 1))
    }
    val problem = (result as? RunResult.NotReady)?.problem ?: (result as? RunResult.Crashed)?.problem
    problem?.let { Text(it.message(), style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary) }
    val case = (result as? RunResult.Wrong)?.case ?: (result as? RunResult.Crashed)?.case
    case?.let {
        CaseRow(R.string.feature_practice_case_input, function.callWith(it.arguments))
        CaseRow(R.string.feature_practice_case_expected, it.expected.format())
    }
    if (result is RunResult.Wrong) {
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
private fun PanelTitle(text: String, warning: Boolean = false) {
    val colors = BryqoTheme.colors
    Text(
        text,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = if (warning) colors.warning else colors.error,
    )
}

@Composable
private fun CaseRow(label: Int, value: String) {
    val colors = BryqoTheme.colors
    Text(
        stringResource(label, value),
        style = CodeStyle.copy(fontSize = 14.sp),
        color = colors.textPrimary,
    )
}

/** Desafio resolvido, ou a solução que a pessoa pediu para ver. */
@Composable
private fun Done(state: ChallengeUiState.Done, onContinue: () -> Unit) {
    val colors = BryqoTheme.colors
    val haptics = LocalHapticFeedback.current
    val solved = state.outcome == ChallengeOutcome.SOLVED
    LaunchedEffect(Unit) { if (solved) haptics.performHapticFeedback(HapticFeedbackType.Confirm) }
    var showsPython by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
        ) {
            BrixAvatar(size = 112.dp, mood = if (solved) BrixMood.HAPPY else BrixMood.NEUTRAL)
            Spacer(Modifier.height(12.dp))
            Text(
                stringResource(
                    when (state.outcome) {
                        ChallengeOutcome.SOLVED -> R.string.feature_practice_challenge_solved
                        ChallengeOutcome.REVEALED -> R.string.feature_practice_challenge_revealed
                        ChallengeOutcome.COPIED -> R.string.feature_practice_challenge_copied
                    },
                ),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            if (state.xpEarned > 0) {
                Text(
                    stringResource(R.string.feature_practice_xp, state.xpEarned),
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black),
                    color = colors.sun,
                )
            }
            if (!solved) {
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.feature_practice_challenge_tomorrow),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(20.dp))
            BryqoCodeBlock(state.challenge.codeOf(state.code), stringResource(R.string.feature_practice_pseudocode))
            Spacer(Modifier.height(16.dp))
            Text(
                state.challenge.explanation,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textPrimary,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
            if (showsPython) {
                BryqoCodeBlock(state.challenge.python, stringResource(R.string.feature_practice_python))
            } else {
                BryqoSecondaryButton(
                    stringResource(R.string.feature_practice_see_python),
                    onClick = { showsPython = true },
                )
            }
        }
        BryqoPrimaryButton(
            stringResource(R.string.feature_practice_continue),
            onContinue,
            Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
        )
    }
}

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
