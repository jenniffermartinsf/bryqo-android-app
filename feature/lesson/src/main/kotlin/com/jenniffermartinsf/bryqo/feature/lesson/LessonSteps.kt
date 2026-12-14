package com.jenniffermartinsf.bryqo.feature.lesson

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.HighlightOff
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.model.CodeSnippet
import com.jenniffermartinsf.bryqo.domain.model.Exercise
import com.jenniffermartinsf.bryqo.domain.model.LessonStep

internal object LessonColors {
    val Track = Color(0xFF313631)
    val HeartEmpty = Color(0xFF3C433C)
    val BadgeBorder = Color(0xFF4D6878)
    val BadgeText = Color(0xFF8FCDFF)
    val Chip = Color(0xFF262B27)
    val Option = Color(0xFF181D19)
    val OptionBorder = Color(0xFF313631)
    val OptionSelected = Color(0xFF2D3C31)
    val OptionIcon = Color(0xFFAAB3A9)
    val Code = Color(0xFF0B0F0C)
    val CodeHighlight = Color(0xFF233127)
}

internal object LessonType {
    val MonoLabel = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 12.sp,
        letterSpacing = 1.sp,
        fontWeight = FontWeight.Medium,
    )
    val Code = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 14.sp, lineHeight = 22.sp)
}

internal val StepCardShape = RoundedCornerShape(20.dp)

/** O conteúdo do passo, rolável e centrado na altura quando cabe, como no protótipo. */
@Composable
internal fun StepBody(state: LessonUiState.InProgress, actions: LessonActions) {
    val step = state.step
    Column(
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Shake(state.session.shakeTrigger) { modifier ->
            Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = modifier) {
                StepBadge(step)
                Text(
                    step.title,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = BryqoTheme.colors.textPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                when (step) {
                    is LessonStep.Story, is LessonStep.Concept, is LessonStep.Summary -> ReadingCard(step)
                    is LessonStep.TrueFalse -> TrueFalseCard(state, step.exercise, actions.onSelect)
                    is LessonStep.SingleChoice, is LessonStep.Ordering, is LessonStep.CodeCompletion ->
                        ChoiceCard(state, step, step.exercise!!, actions.onSelect)
                    is LessonStep.VariableTrace -> TraceStep(state, step, actions)
                    is LessonStep.BinarySearch -> SearchStep(state, step, actions)
                }
            }
        }
    }
}

/** Treme de leve a cada erro, como o exercício do iOS. */
@Composable
private fun Shake(trigger: Int, content: @Composable (Modifier) -> Unit) {
    val offset = remember { Animatable(0f) }
    val start = remember { trigger }
    LaunchedEffect(trigger) {
        if (trigger == start) return@LaunchedEffect
        offset.animateTo(
            0f,
            keyframes {
                durationMillis = 420
                8f at 70
                -8f at 140
                6f at 210
                -6f at 280
                3f at 350
            },
        )
    }
    content(Modifier.offset { IntOffset(offset.value.dp.roundToPx(), 0) })
}

@Composable
private fun StepBadge(step: LessonStep) {
    val (label, icon) = when (step) {
        is LessonStep.Story -> R.string.feature_lesson_kind_story to Icons.AutoMirrored.Rounded.MenuBook
        is LessonStep.Concept -> R.string.feature_lesson_kind_concept to Icons.Rounded.Lightbulb
        is LessonStep.Summary -> R.string.feature_lesson_kind_summary to Icons.Rounded.Verified
        is LessonStep.SingleChoice -> R.string.feature_lesson_kind_choice to Icons.Rounded.Checklist
        is LessonStep.TrueFalse -> R.string.feature_lesson_kind_true_false to Icons.Rounded.HelpOutline
        is LessonStep.Ordering -> R.string.feature_lesson_kind_ordering to Icons.Rounded.SwapVert
        is LessonStep.CodeCompletion -> R.string.feature_lesson_kind_code to Icons.Rounded.EditNote
        is LessonStep.VariableTrace -> R.string.feature_lesson_kind_trace to Icons.Rounded.Memory
        is LessonStep.BinarySearch -> R.string.feature_lesson_kind_search to Icons.Rounded.Search
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(LessonColors.Chip, CircleShape)
            .border(1.dp, LessonColors.BadgeBorder, CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Icon(icon, contentDescription = null, tint = BryqoTheme.colors.river, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text(stringResource(label), style = LessonType.MonoLabel.copy(fontSize = 11.sp), color = LessonColors.BadgeText)
    }
}

@Composable
internal fun StepCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .background(BryqoTheme.colors.surface, StepCardShape)
            .border(1.dp, BryqoTheme.colors.border, StepCardShape)
            .padding(20.dp),
    ) { content() }
}

@Composable
private fun ReadingCard(step: LessonStep) {
    if (step.body.isBlank()) return
    StepCard {
        Text(
            step.body,
            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 26.sp),
            color = BryqoTheme.colors.textSecondary,
        )
    }
}

@Composable
private fun Prompt(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, lineHeight = 25.sp),
        color = BryqoTheme.colors.textPrimary,
    )
}

/** As duas opções lado a lado, como no protótipo. */
@Composable
private fun TrueFalseCard(state: LessonUiState.InProgress, exercise: Exercise, onSelect: (String) -> Unit) {
    StepCard {
        Prompt(exercise.prompt)
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .height(IntrinsicSize.Min)
                .selectableGroup(),
        ) {
            exercise.options.forEach { option ->
                val look = optionLook(state, exercise, option.id)
                val isTrue = option.id == "true"
                val shape = RoundedCornerShape(16.dp)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .heightIn(min = 84.dp)
                        .clip(shape)
                        .background(look.background)
                        .border(if (look.emphasized) 2.dp else 1.dp, look.border, shape)
                        .selectable(
                            selected = look.selected,
                            enabled = !state.session.hasAnswered,
                            role = Role.RadioButton,
                            onClick = { onSelect(option.id) },
                        )
                        .semantics { look.stateLabel?.let { stateDescription = it } }
                        .padding(12.dp),
                ) {
                    Icon(
                        if (isTrue) Icons.Rounded.CheckCircle else Icons.Rounded.HighlightOff,
                        contentDescription = null,
                        tint = look.icon,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        option.text,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                        ),
                        color = BryqoTheme.colors.textPrimary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/** Escolha única, complete-o-código e ordenação: uma opção por linha. */
@Composable
private fun ChoiceCard(
    state: LessonUiState.InProgress,
    step: LessonStep,
    exercise: Exercise,
    onSelect: (String) -> Unit,
) {
    val ordering = step is LessonStep.Ordering
    StepCard {
        if (step.body.isNotBlank() && ordering) {
            Text(step.body, style = MaterialTheme.typography.bodyMedium, color = BryqoTheme.colors.textSecondary)
        }
        Prompt(exercise.prompt)
        exercise.codeSnippet?.let { CodeBlock(it) }
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = if (ordering) Modifier else Modifier.selectableGroup(),
        ) {
            exercise.options.forEach { option ->
                val look = optionLook(state, exercise, option.id)
                val order = state.session.selectedOptionIds.indexOf(option.id).takeIf { it >= 0 }
                val shape = RoundedCornerShape(16.dp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(shape)
                        .background(look.background)
                        .border(if (look.emphasized) 2.dp else 1.dp, look.border, shape)
                        .selectable(
                            selected = look.selected,
                            enabled = !state.session.hasAnswered,
                            role = if (ordering) Role.Checkbox else Role.RadioButton,
                            onClick = { onSelect(option.id) },
                        )
                        .semantics { look.stateLabel?.let { stateDescription = it } }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    if (ordering && order != null && !state.session.hasAnswered) {
                        OrderNumber(order + 1, look.icon)
                    } else {
                        Icon(
                            look.iconVector(ordering),
                            contentDescription = null,
                            tint = look.icon,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        option.text,
                        style = if (step is LessonStep.CodeCompletion) {
                            LessonType.Code
                        } else {
                            MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                        },
                        color = BryqoTheme.colors.textPrimary,
                    )
                }
            }
        }
        if (ordering && state.session.hasAnswered && !LessonFlow.isAnswerCorrect(state.lesson, state.session)) {
            val byId = exercise.options.associateBy { it.id }
            Text(
                stringResource(
                    R.string.feature_lesson_correct_order,
                    exercise.correctOptionIds.mapIndexed { i, id -> "${i + 1}. ${byId[id]?.text}" }.joinToString("\n"),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = BryqoTheme.colors.textSecondary,
            )
        }
    }
}

@Composable
private fun OrderNumber(number: Int, color: Color) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(24.dp)
            .background(color, CircleShape),
    ) {
        Text(
            number.toString(),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = BryqoTheme.colors.background,
        )
    }
}

/** Como uma opção aparece: escolhida, certa ou errada depois de verificar, ou neutra. */
internal data class OptionLook(
    val background: Color,
    val border: Color,
    val icon: Color,
    val selected: Boolean,
    val correct: Boolean,
    val wrong: Boolean,
    val stateLabel: String?,
) {
    val emphasized get() = selected || correct || wrong

    fun iconVector(ordering: Boolean): ImageVector = when {
        correct -> Icons.Rounded.TaskAlt
        wrong -> Icons.Rounded.Cancel
        selected && !ordering -> Icons.Rounded.RadioButtonChecked
        else -> Icons.Rounded.RadioButtonUnchecked
    }
}

@Composable
private fun optionLook(state: LessonUiState.InProgress, exercise: Exercise, optionId: String): OptionLook {
    val colors = BryqoTheme.colors
    val answered = state.session.hasAnswered
    val selected = optionId in state.session.selectedOptionIds
    val isRight = LessonFlow.isAnswerCorrect(state.lesson, state.session)
    val correct: Boolean
    val wrong: Boolean
    if (state.step is LessonStep.Ordering) {
        // Na ordenação, cada opção é julgada pela posição em que foi tocada.
        val inPlace = state.session.selectedOptionIds.indexOf(optionId) == exercise.correctOptionIds.indexOf(optionId)
        correct = answered && selected && inPlace
        wrong = answered && !(selected && inPlace)
    } else {
        correct = answered && optionId in exercise.correctOptionIds && (selected || !isRight)
        wrong = answered && selected && optionId !in exercise.correctOptionIds
    }
    val label = when {
        wrong -> stringResource(R.string.feature_lesson_option_wrong)
        correct -> stringResource(R.string.feature_lesson_option_correct)
        else -> null
    }
    return when {
        wrong -> OptionLook(colors.error.copy(alpha = 0.10f), colors.error, colors.error, selected, false, true, label)
        correct -> OptionLook(LessonColors.OptionSelected, colors.success, colors.success, selected, true, false, label)
        selected -> OptionLook(LessonColors.OptionSelected, colors.primary, colors.primary, true, false, false, null)
        else -> OptionLook(
            LessonColors.Option,
            LessonColors.OptionBorder,
            LessonColors.OptionIcon,
            false,
            false,
            false,
            null,
        )
    }
}

/** Bloco de código com o nome da linguagem e, opcionalmente, uma linha em destaque. */
@Composable
internal fun CodeBlock(snippet: CodeSnippet, highlightedLine: Int? = null) {
    val lines = snippet.code.lines()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(LessonColors.Code, RoundedCornerShape(14.dp))
            .border(1.dp, BryqoTheme.colors.border, RoundedCornerShape(14.dp))
            .padding(vertical = 12.dp),
    ) {
        Text(
            snippet.language.wireValue.uppercase(),
            style = LessonType.MonoLabel.copy(fontSize = 10.sp),
            color = BryqoTheme.colors.textSecondary,
            modifier = Modifier.padding(horizontal = 14.dp),
        )
        Spacer(Modifier.height(8.dp))
        Column(Modifier.horizontalScroll(rememberScrollState())) {
            lines.forEachIndexed { index, line ->
                val highlighted = index == highlightedLine
                Text(
                    line.ifEmpty { " " },
                    style = LessonType.Code,
                    color = if (highlighted) BryqoTheme.colors.primary else BryqoTheme.colors.textPrimary,
                    softWrap = false,
                    modifier = Modifier
                        .background(if (highlighted) LessonColors.CodeHighlight else Color.Transparent)
                        .padding(horizontal = 14.dp, vertical = 1.dp),
                )
            }
        }
    }
}
