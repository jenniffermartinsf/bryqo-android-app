package com.jenniffermartinsf.bryqo.feature.lesson

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoCodeBlock
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoCodeStyle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoDivider
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoOption
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoOptionState
import com.jenniffermartinsf.bryqo.core.designsystem.component.bryqoOptionBox
import com.jenniffermartinsf.bryqo.core.designsystem.component.isHugeFont
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.algorithms.BinarySearchChoice
import com.jenniffermartinsf.bryqo.domain.model.LessonStep

/** "Pense como a máquina": código com a linha da vez, os valores já guardados e a previsão. */
@Composable
internal fun TraceStep(state: LessonUiState.InProgress, step: LessonStep.VariableTrace, actions: LessonActions) {
    val trace = state.session.trace ?: return
    val current = step.trace.steps[trace.stepIndex]
    val colors = BryqoTheme.colors
    Text(
        step.trace.intro.withoutBackticks(),
        style = MaterialTheme.typography.bodyLarge,
        color = colors.textSecondary,
    )
    BryqoCodeBlock(
        step.trace.codeLines.joinToString("\n"),
        step.trace.language.wireValue,
        highlightedLine = current.highlightedLine,
    )
    if (trace.revealed.isNotEmpty()) MachineState(trace.revealed)
    BryqoDivider()
    Prompt(current.prompt.withoutBackticks())
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.selectableGroup()) {
        current.options.forEach { option ->
            BryqoOption(
                text = option.withoutBackticks(),
                state = BryqoOptionState.of(
                    isSelected = option == trace.selectedAnswer,
                    isCorrect = option == current.correctAnswer,
                    hasAnswered = trace.hasAnswered,
                ),
                enabled = !trace.hasAnswered,
                onClick = { actions.onTraceSelect(option) },
                isCode = true,
            )
        }
    }
    Text(
        stringResource(R.string.feature_lesson_trace_counter, trace.stepIndex + 1, step.trace.steps.size),
        style = MaterialTheme.typography.labelMedium,
        color = colors.textSecondary,
    )
}

/** Os valores que a máquina já guardou. */
@Composable
private fun MachineState(revealed: List<Pair<String, String>>) {
    val colors = BryqoTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(R.string.feature_lesson_trace_state),
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            revealed.forEach { (variable, value) ->
                Text(
                    "${variable.withoutBackticks()} = ${value.withoutBackticks()}",
                    style = BryqoCodeStyle.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary,
                    modifier = Modifier
                        .background(colors.elevatedSurface, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

private val CellBackground = Color(0xFF181D19)
private val CellBorder = Color(0xFF313631)

/** Playground da busca binária: a lista, o meio da vez e as três comparações possíveis. */
@Composable
internal fun SearchStep(state: LessonUiState.InProgress, step: LessonStep.BinarySearch, actions: LessonActions) {
    val search = state.session.search ?: return
    val colors = BryqoTheme.colors
    val machine = search.state
    Text(step.search.intro, style = MaterialTheme.typography.bodyLarge, color = colors.textSecondary)
    Text(
        stringResource(R.string.feature_lesson_search_target, machine.target),
        style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
        color = colors.textPrimary,
    )
    val listLabel = stringResource(
        R.string.feature_lesson_search_list_a11y,
        machine.array.filterIndexed { i, _ -> i !in search.discarded }.joinToString(", "),
    )
    // A lista inteira fica à vista, em quantas linhas precisar: ver metade dela sumir é a lição.
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.clearAndSetSemantics { contentDescription = listLabel },
    ) {
        machine.array.forEachIndexed { index, value ->
            val isMiddle = index == machine.mid
            val shape = RoundedCornerShape(12.dp)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .alpha(if (index in search.discarded) 0.3f else 1f)
                    .defaultMinSize(48.dp, 44.dp)
                    .background(
                        when {
                            isMiddle && machine.found -> colors.success
                            isMiddle -> colors.sun
                            else -> CellBackground
                        },
                        shape,
                    )
                    .border(1.dp, if (isMiddle) Color.Transparent else CellBorder, shape)
                    .padding(horizontal = 8.dp),
            ) {
                Text(
                    value.toString(),
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                    color = if (isMiddle) colors.background else colors.textPrimary,
                )
            }
        }
    }
    val middle = machine.midValue
    if (machine.isFinished || middle == null) {
        Text(
            if (machine.found) {
                pluralStringResource(
                    R.plurals.feature_lesson_search_found,
                    machine.stepsTaken,
                    machine.stepsTaken,
                    machine.array.size,
                )
            } else {
                stringResource(R.string.feature_lesson_search_missing)
            },
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        return
    }
    Prompt(stringResource(R.string.feature_lesson_search_question, machine.target, middle))
    SearchChoices(actions.onSearchChoose)
    if (search.lastWasWrong) {
        Text(
            stringResource(R.string.feature_lesson_search_wrong, machine.target, middle),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.coral,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
}

private val searchChoices = listOf(
    BinarySearchChoice.LOWER to R.string.feature_lesson_search_lower,
    BinarySearchChoice.EQUAL to R.string.feature_lesson_search_equal,
    BinarySearchChoice.HIGHER to R.string.feature_lesson_search_higher,
)

@Composable
private fun SearchChoices(onChoose: (BinarySearchChoice) -> Unit) {
    val button: @Composable (Pair<BinarySearchChoice, Int>, Modifier) -> Unit = { (choice, label), modifier ->
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .bryqoOptionBox(
                    state = BryqoOptionState.IDLE,
                    enabled = true,
                    onClick = { onChoose(choice) },
                    role = Role.Button,
                )
                .heightIn(min = 52.dp)
                .padding(horizontal = 6.dp),
        ) {
            Text(
                stringResource(label),
                style = MaterialTheme.typography.titleMedium,
                color = BryqoTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
            )
        }
    }
    if (isHugeFont) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            searchChoices.forEach { button(it, Modifier.fillMaxWidth()) }
        }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            searchChoices.forEach { button(it, Modifier.weight(1f)) }
        }
    }
}
