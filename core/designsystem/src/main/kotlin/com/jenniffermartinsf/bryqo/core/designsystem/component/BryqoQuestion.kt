package com.jenniffermartinsf.bryqo.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HighlightOff
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.R
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

// As peças de uma pergunta, iguais na lição e no treino.

private val OptionBackground = Color(0xFF181D19)
private val OptionBorder = Color(0xFF313631)
private val WrongInk = Color(0xFF2B0605)
private val OptionIcon = Color(0xFFAAB3A9)

/** O painel embaixo da resposta verificada: se acertou, a explicação e como seguir. */
@Composable
fun BryqoAnswerFeedback(
    correct: Boolean,
    explanation: String,
    buttonText: String,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BryqoTheme.colors
    val accent = if (correct) colors.success else colors.error
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background)
            .background(accent.copy(alpha = 0.08f))
            .drawBehind { drawLine(accent, Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = 2.dp.toPx()) },
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.widthIn(max = BryqoLayout.readableWidth).fillMaxWidth().padding(20.dp),
        ) {
            // Explicação longa com letra grande rola aqui, em vez de empurrar a pergunta para fora.
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp)
                    .verticalScroll(rememberScrollState())
                    .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            ) {
                Text(
                    stringResource(
                        if (correct) R.string.core_designsystem_correct else R.string.core_designsystem_wrong,
                    ),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                )
                if (explanation.isNotBlank()) {
                    Text(explanation, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                }
            }
            BryqoPrimaryButton(
                text = buttonText,
                onClick = onContinue,
                color = accent,
                contentColor = if (correct) colors.onPrimary else WrongInk,
            )
        }
    }
}

enum class BryqoOptionState {
    IDLE,
    SELECTED,
    CORRECT,
    WRONG,
    ;

    companion object {
        fun of(isSelected: Boolean, isCorrect: Boolean, hasAnswered: Boolean): BryqoOptionState = when {
            hasAnswered && isCorrect -> CORRECT
            hasAnswered && isSelected -> WRONG
            !hasAnswered && isSelected -> SELECTED
            else -> IDLE
        }
    }
}

@Composable
fun BryqoOptionState.tint(): Color = when (this) {
    BryqoOptionState.IDLE -> OptionIcon
    BryqoOptionState.SELECTED -> BryqoTheme.colors.primary
    BryqoOptionState.CORRECT -> BryqoTheme.colors.success
    BryqoOptionState.WRONG -> BryqoTheme.colors.error
}

@Composable
private fun BryqoOptionState.label(): String? = when (this) {
    BryqoOptionState.CORRECT -> stringResource(R.string.core_designsystem_option_correct)
    BryqoOptionState.WRONG -> stringResource(R.string.core_designsystem_option_wrong)
    else -> null
}

/** A caixa de uma opção, com o toque e o estado, seja qual for o conteúdo. */
@Composable
fun Modifier.bryqoOptionBox(
    state: BryqoOptionState,
    enabled: Boolean,
    onClick: () -> Unit,
    role: Role = Role.RadioButton,
    isSelected: Boolean = state == BryqoOptionState.SELECTED,
    order: Int? = null,
): Modifier {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(BryqoTheme.radius.input)
    val interaction = remember { MutableInteractionSource() }
    val fill by animateColorAsState(
        when (state) {
            BryqoOptionState.IDLE -> OptionBackground
            BryqoOptionState.SELECTED -> colors.primary.copy(alpha = 0.16f)
            BryqoOptionState.CORRECT -> colors.success.copy(alpha = 0.12f)
            BryqoOptionState.WRONG -> colors.error.copy(alpha = 0.10f)
        },
        label = "fill",
    )
    val border by animateColorAsState(
        if (state == BryqoOptionState.IDLE) OptionBorder else state.tint(),
        label = "border",
    )
    val description = listOfNotNull(order?.let { "${it}º" }, state.label()).joinToString(" ")
    return pressScale(interaction)
        .clip(shape)
        .background(fill)
        .border(if (state == BryqoOptionState.IDLE) 1.dp else 2.dp, border, shape)
        .selectable(
            selected = isSelected,
            enabled = enabled,
            role = role,
            interactionSource = interaction,
            indication = null,
            onClick = onClick,
        )
        .semantics { if (description.isNotEmpty()) stateDescription = description }
}

/**
 * Uma opção por linha. Depois de responder, [enabled] é falso e o estado diz o resultado. Na ordenação,
 * [order] é o lugar dela na sequência.
 */
@Composable
fun BryqoOption(
    text: String,
    state: BryqoOptionState,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    role: Role = Role.RadioButton,
    order: Int? = null,
    isCode: Boolean = false,
) {
    val accent = state.tint()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .bryqoOptionBox(
                state,
                enabled,
                onClick,
                role,
                isSelected = order != null || state == BryqoOptionState.SELECTED,
                order = order,
            )
            .heightIn(min = 56.dp)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        if (order != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.defaultMinSize(24.dp, 24.dp).background(accent, CircleShape),
            ) {
                Text(
                    order.toString(),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = BryqoTheme.colors.background,
                    modifier = Modifier.clearAndSetSemantics {},
                )
            }
        } else {
            Icon(
                when (state) {
                    BryqoOptionState.IDLE -> Icons.Rounded.RadioButtonUnchecked
                    BryqoOptionState.SELECTED -> Icons.Rounded.RadioButtonChecked
                    BryqoOptionState.CORRECT -> Icons.Rounded.CheckCircle
                    BryqoOptionState.WRONG -> Icons.Rounded.Cancel
                },
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(24.dp),
            )
        }
        Text(
            text,
            style = if (isCode) BryqoCodeStyle.copy(fontSize = 16.sp) else MaterialTheme.typography.bodyLarge,
            color = BryqoTheme.colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
    }
}

/** Verdadeiro e Falso: o ícone em cima do texto, para as duas ficarem lado a lado. */
@Composable
fun BryqoTrueFalseOption(
    text: String,
    isTrue: Boolean,
    state: BryqoOptionState,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        modifier = modifier
            .fillMaxWidth()
            .bryqoOptionBox(state, enabled, onClick)
            .heightIn(min = 84.dp)
            .padding(12.dp),
    ) {
        Icon(
            if (isTrue) Icons.Rounded.CheckCircle else Icons.Rounded.HighlightOff,
            contentDescription = null,
            tint = state.tint(),
            modifier = Modifier.size(26.dp),
        )
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            color = BryqoTheme.colors.textPrimary,
            textAlign = TextAlign.Center,
        )
    }
}
