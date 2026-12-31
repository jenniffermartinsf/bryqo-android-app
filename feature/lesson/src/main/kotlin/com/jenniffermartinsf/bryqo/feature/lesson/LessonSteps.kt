package com.jenniffermartinsf.bryqo.feature.lesson

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoCodeBlock
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoOption
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoOptionState
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTopicTitle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTrueFalseOption
import com.jenniffermartinsf.bryqo.core.designsystem.component.isHugeFont
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.model.Exercise
import com.jenniffermartinsf.bryqo.domain.model.LessonStep

/** A lacuna do código que o exercício manda completar. */
private const val GAP = "___"

/** O conteúdo do passo, aberto sobre o fundo: rola quando não cabe e treme a cada erro. */
@Composable
internal fun StepBody(state: LessonUiState.InProgress, actions: LessonActions) {
    val step = state.step
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .shakeOnMistake(state.session.shakeTrigger)
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Kicker(state)
        val exercise = step.exercise
        // A pergunta é o próprio título. Na ordenação, o título diz do que é a sequência.
        BryqoTopicTitle(
            if (exercise != null &&
                step !is LessonStep.Ordering
            ) {
                exercise.prompt
            } else {
                step.title
            },
            size = 26.sp,
        )
        when {
            step is LessonStep.VariableTrace -> TraceStep(state, step, actions)
            step is LessonStep.BinarySearch -> SearchStep(state, step, actions)
            exercise != null -> ExerciseOptions(state, step, exercise, actions.onSelect)
            step.body.isNotBlank() -> Text(
                step.body,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Normal, lineHeight = 30.sp),
                color = BryqoTheme.colors.textPrimary,
            )
        }
    }
}

/** Treme de leve a cada erro, como o exercício do iOS. */
@Composable
private fun Modifier.shakeOnMistake(trigger: Int): Modifier {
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
    return offset { IntOffset(offset.value.dp.roundToPx(), 0) }
}

/** Em cima do passo: o lugar dele na lição, de que tipo é e quanto a lição vale. */
@Composable
private fun Kicker(state: LessonUiState.InProgress) {
    val colors = BryqoTheme.colors
    val step = state.step
    val kind = stringResource(
        when (step) {
            is LessonStep.Story -> R.string.feature_lesson_kind_story
            is LessonStep.Concept -> R.string.feature_lesson_kind_concept
            is LessonStep.Summary -> R.string.feature_lesson_kind_summary
            is LessonStep.SingleChoice -> R.string.feature_lesson_kind_choice
            is LessonStep.TrueFalse -> R.string.feature_lesson_kind_true_false
            is LessonStep.Ordering -> R.string.feature_lesson_kind_ordering
            is LessonStep.CodeCompletion -> R.string.feature_lesson_kind_code
            is LessonStep.VariableTrace -> R.string.feature_lesson_kind_trace
            is LessonStep.BinarySearch -> R.string.feature_lesson_kind_search
        },
    )
    val place = stringResource(
        if (step.isQuestion) R.string.feature_lesson_kicker_question else R.string.feature_lesson_kicker_step,
        state.session.stepIndex + 1,
        kind,
    )
    val style = MaterialTheme.typography.bodyMedium
    val xp: @Composable () -> Unit = {
        // Refazer uma lição não dá XP: aí não há número para mostrar.
        state.xpToEarn?.let {
            Text(
                stringResource(R.string.feature_lesson_xp, it),
                style = style.copy(fontWeight = FontWeight.Bold),
                color = colors.sun,
            )
        }
    }
    if (isHugeFont) {
        Column {
            Text(place, style = style, color = colors.textSecondary)
            xp()
        }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(place, style = style, color = colors.textSecondary, modifier = Modifier.weight(1f))
            xp()
        }
    }
}

/** Uma pergunta dentro de um passo que já tem título. */
@Composable
internal fun Prompt(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = BryqoTheme.colors.textPrimary,
    )
}

/** As opções de escolha única, ordenação, código para completar e verdadeiro ou falso. */
@Composable
private fun ExerciseOptions(
    state: LessonUiState.InProgress,
    step: LessonStep,
    exercise: Exercise,
    onSelect: (String) -> Unit,
) {
    val session = state.session
    val isOrdering = step is LessonStep.Ordering
    if (isOrdering) {
        Text(
            step.body.ifBlank { exercise.prompt },
            style = MaterialTheme.typography.bodyLarge,
            color = BryqoTheme.colors.textSecondary,
        )
    }
    exercise.codeSnippet?.let { snippet ->
        // A lacuna mostra a escolha.
        val choice = exercise.options.firstOrNull { it.id == session.selectedOptionIds.firstOrNull() }
        val code = if (step is LessonStep.CodeCompletion && choice != null) {
            snippet.code.replace(GAP, choice.text)
        } else {
            snippet.code
        }
        BryqoCodeBlock(code, snippet.language.wireValue)
    }
    if (step is LessonStep.TrueFalse) {
        TrueFalse(state, exercise, onSelect)
        return
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = if (isOrdering) Modifier else Modifier.selectableGroup(),
    ) {
        LessonFlow.displayedOptions(step).forEach { option ->
            BryqoOption(
                text = option.text,
                state = optionState(state, exercise, option.id),
                enabled = !session.hasAnswered,
                onClick = { onSelect(option.id) },
                role = if (isOrdering) Role.Checkbox else Role.RadioButton,
                order = if (isOrdering) {
                    session.selectedOptionIds.indexOf(option.id).takeIf { it >= 0 }?.plus(1)
                } else {
                    null
                },
                isCode = step is LessonStep.CodeCompletion,
            )
        }
    }
}

@Composable
private fun TrueFalse(state: LessonUiState.InProgress, exercise: Exercise, onSelect: (String) -> Unit) {
    val option: @Composable (Int, Modifier) -> Unit = { index, modifier ->
        val option = exercise.options[index]
        BryqoTrueFalseOption(
            text = option.text,
            isTrue = option.id == "true",
            state = optionState(state, exercise, option.id),
            enabled = !state.session.hasAnswered,
            onClick = { onSelect(option.id) },
            modifier = modifier,
        )
    }
    if (isHugeFont) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.selectableGroup()) {
            exercise.options.indices.forEach { option(it, Modifier.fillMaxWidth()) }
        }
    } else {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.height(IntrinsicSize.Min).selectableGroup(),
        ) {
            exercise.options.indices.forEach { option(it, Modifier.weight(1f).fillMaxHeight()) }
        }
    }
}

/** Na ordenação, cada opção é julgada pelo lugar em que foi posta. */
private fun optionState(state: LessonUiState.InProgress, exercise: Exercise, optionId: String): BryqoOptionState {
    val place = state.session.selectedOptionIds.indexOf(optionId)
    val hasAnswered = state.session.hasAnswered
    if (state.step !is LessonStep.Ordering) {
        return BryqoOptionState.of(place >= 0, optionId in exercise.correctOptionIds, hasAnswered)
    }
    if (place < 0) return BryqoOptionState.IDLE
    return BryqoOptionState.of(true, exercise.correctOptionIds.getOrNull(place) == optionId, hasAnswered)
}

/** O conteúdo marca o código com crases; a letra do código já diz isso. */
internal fun String.withoutBackticks(): String = replace("`", "")
