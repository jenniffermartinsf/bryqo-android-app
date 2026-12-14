package com.jenniffermartinsf.bryqo.feature.lesson

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.algorithms.BinarySearchChoice
import com.jenniffermartinsf.bryqo.domain.model.CodeSnippet
import com.jenniffermartinsf.bryqo.domain.model.LessonStep

/** "Pense como a máquina": código com a linha da vez, a tabela de valores e a previsão. */
@Composable
internal fun TraceStep(state: LessonUiState.InProgress, step: LessonStep.VariableTrace, actions: LessonActions) {
    val trace = state.session.trace ?: return
    val current = step.trace.steps[trace.stepIndex]
    val colors = BryqoTheme.colors
    StepCard {
        Text(step.trace.intro, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        CodeBlock(CodeSnippet(step.trace.codeLines.joinToString("\n"), step.trace.language), current.highlightedLine)
        if (trace.revealed.isNotEmpty()) MachineState(trace.revealed)
        Text(
            stringResource(R.string.feature_lesson_trace_counter, trace.stepIndex + 1, step.trace.steps.size),
            style = LessonType.MonoLabel,
            color = colors.textSecondary,
        )
        Text(
            current.prompt.replace("`", ""),
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp),
            color = colors.textPrimary,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.selectableGroup()) {
            current.options.forEach { option ->
                val selected = option == trace.selectedAnswer
                val isRight = trace.hasAnswered && option == current.correctAnswer
                val isWrong = trace.hasAnswered && selected && option != current.correctAnswer
                val border = when {
                    isRight -> colors.success
                    isWrong -> colors.error
                    selected -> colors.primary
                    else -> LessonColors.OptionBorder
                }
                val shape = RoundedCornerShape(14.dp)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .clip(shape)
                        .background(if (selected || isRight) LessonColors.OptionSelected else LessonColors.Option)
                        .border(if (selected || isRight || isWrong) 2.dp else 1.dp, border, shape)
                        .selectable(
                            selected = selected,
                            enabled = !trace.hasAnswered,
                            role = Role.RadioButton,
                            onClick = { actions.onTraceSelect(option) },
                        ),
                ) {
                    Text(option, style = LessonType.Code.copy(fontSize = 18.sp), color = colors.textPrimary)
                }
            }
        }
    }
    Spacer(Modifier.height(4.dp))
    if (trace.hasAnswered) {
        val correct = trace.selectedAnswer == current.correctAnswer
        AnswerFeedback(
            correct = correct,
            explanation = current.explanation.replace("`", ""),
            isLast = trace.stepIndex == step.trace.steps.lastIndex &&
                LessonFlow.isLastStep(state.lesson, state.session),
            onContinue = actions.onTraceAdvance,
        )
    } else {
        BryqoPrimaryButton(
            text = stringResource(R.string.feature_lesson_verify),
            onClick = actions.onTraceVerify,
            enabled = trace.selectedAnswer != null,
        )
    }
}

/** A tabela com os valores que a máquina já guardou. */
@Composable
private fun MachineState(revealed: List<Pair<String, String>>) {
    val colors = BryqoTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(LessonColors.Chip, RoundedCornerShape(12.dp))
            .padding(12.dp),
    ) {
        Text(
            stringResource(R.string.feature_lesson_trace_state),
            style = LessonType.MonoLabel,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(6.dp))
        FlowRowValues(revealed)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRowValues(revealed: List<Pair<String, String>>) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        revealed.forEachIndexed { index, (variable, value) ->
            val latest = index == revealed.lastIndex
            Text(
                "$variable = $value",
                style = LessonType.Code,
                color = if (latest) BryqoTheme.colors.primary else BryqoTheme.colors.textSecondary,
                modifier = Modifier
                    .background(BryqoTheme.colors.background, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
    }
}

/** Playground da busca binária: a lista, o meio da vez e as três comparações possíveis. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SearchStep(state: LessonUiState.InProgress, step: LessonStep.BinarySearch, actions: LessonActions) {
    val search = state.session.search ?: return
    val colors = BryqoTheme.colors
    val machine = search.state
    StepCard {
        Text(step.search.intro, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        Text(
            stringResource(R.string.feature_lesson_search_target, machine.target),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.sun,
        )
        val listLabel = stringResource(
            R.string.feature_lesson_search_list_a11y,
            machine.array.filterIndexed { i, _ -> i !in search.discarded }.joinToString(", "),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.clearAndSetSemantics { contentDescription = listLabel },
        ) {
            machine.array.forEachIndexed { index, value ->
                val isMid = index == machine.mid && !machine.isFinished
                val found = machine.found && index == machine.mid
                val out = index in search.discarded
                val shape = RoundedCornerShape(10.dp)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(width = 48.dp, height = 44.dp)
                        .background(
                            when {
                                found -> colors.success.copy(alpha = 0.25f)
                                isMid -> colors.sun.copy(alpha = 0.18f)
                                else -> LessonColors.Option
                            },
                            shape,
                        )
                        .border(
                            if (isMid || found) 2.dp else 1.dp,
                            when {
                                found -> colors.success
                                isMid -> colors.sun
                                else -> LessonColors.OptionBorder
                            },
                            shape,
                        ),
                ) {
                    Text(
                        value.toString(),
                        style = LessonType.Code.copy(fontWeight = FontWeight.Bold),
                        color = if (out) colors.textSecondary.copy(alpha = 0.3f) else colors.textPrimary,
                    )
                }
            }
        }
        val message = when {
            machine.found -> pluralStringResource(
                R.plurals.feature_lesson_search_found,
                machine.stepsTaken,
                machine.stepsTaken,
                machine.array.size,
            )
            machine.exhausted -> stringResource(R.string.feature_lesson_search_missing)
            search.lastWasWrong -> stringResource(
                R.string.feature_lesson_search_wrong,
                machine.target,
                machine.midValue ?: 0,
            )
            else -> stringResource(R.string.feature_lesson_search_question, machine.target, machine.midValue ?: 0)
        }
        Text(
            message,
            style = MaterialTheme.typography.bodyLarge,
            color = when {
                machine.found -> colors.success
                search.lastWasWrong -> colors.error
                else -> colors.textPrimary
            },
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        if (!machine.isFinished) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SearchButton(stringResource(R.string.feature_lesson_search_lower), Modifier.weight(1f)) {
                    actions.onSearchChoose(BinarySearchChoice.LOWER)
                }
                SearchButton(stringResource(R.string.feature_lesson_search_equal), Modifier.weight(1f)) {
                    actions.onSearchChoose(BinarySearchChoice.EQUAL)
                }
                SearchButton(stringResource(R.string.feature_lesson_search_higher), Modifier.weight(1f)) {
                    actions.onSearchChoose(BinarySearchChoice.HIGHER)
                }
            }
        }
    }
    if (machine.isFinished) {
        Spacer(Modifier.height(4.dp))
        BryqoPrimaryButton(
            text = stringResource(
                if (LessonFlow.isLastStep(state.lesson, state.session)) {
                    R.string.feature_lesson_finish
                } else {
                    R.string.feature_lesson_continue
                },
            ),
            onClick = actions.onSearchFinish,
        )
    }
}

@Composable
private fun SearchButton(label: String, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(LessonColors.OptionSelected)
            .border(1.dp, BryqoTheme.colors.primary.copy(alpha = 0.5f), shape)
            .selectable(selected = false, role = Role.Button, onClick = onClick)
            .padding(horizontal = 6.dp),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = BryqoTheme.colors.primary,
            textAlign = TextAlign.Center,
        )
    }
}
