package com.jenniffermartinsf.bryqo.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.R
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

// As peças de uma pergunta, iguais na lição e no treino.

private val CodeBackground = Color(0xFF0B0F0C)
private val CodeHighlight = Color(0xFF233127)
private val OptionBackground = Color(0xFF181D19)
private val OptionBorder = Color(0xFF313631)
private val OptionSelected = Color(0xFF2D3C31)
private val OptionIcon = Color(0xFFAAB3A9)

/** Bloco de código com o nome da linguagem e, opcionalmente, uma linha em destaque. */
@Composable
fun BryqoCodeBlock(code: String, language: String, modifier: Modifier = Modifier, highlightedLine: Int? = null) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(CodeBackground, shape)
            .border(1.dp, colors.border, shape)
            .padding(vertical = 12.dp),
    ) {
        Text(
            language.uppercase(),
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = colors.textSecondary,
            modifier = Modifier.padding(horizontal = 14.dp),
        )
        Spacer(Modifier.height(8.dp))
        Column(Modifier.horizontalScroll(rememberScrollState())) {
            code.lines().forEachIndexed { index, line ->
                val highlighted = index == highlightedLine
                Text(
                    line.ifEmpty { " " },
                    style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 14.sp, lineHeight = 22.sp),
                    color = if (highlighted) colors.primary else colors.textPrimary,
                    softWrap = false,
                    modifier = Modifier
                        .background(if (highlighted) CodeHighlight else Color.Transparent)
                        .padding(horizontal = 14.dp, vertical = 1.dp),
                )
            }
        }
    }
}

/** Retorno depois de verificar: Brix feliz no acerto, pensativo no erro, sempre com a explicação. */
@Composable
fun BryqoAnswerFeedback(
    correct: Boolean,
    explanation: String,
    buttonText: String,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    buttonIcon: ImageVector? = null,
) {
    val colors = BryqoTheme.colors
    val accent = if (correct) colors.success else colors.error
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(accent.copy(alpha = 0.08f))
            .drawBehind { drawLine(accent, Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = 2.dp.toPx()) }
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        ) {
            BrixAvatar(mood = if (correct) BrixMood.HAPPY else BrixMood.THINKING, size = 52.dp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    stringResource(
                        if (correct) R.string.core_designsystem_correct else R.string.core_designsystem_wrong,
                    ),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp),
                    color = accent,
                )
                if (explanation.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(explanation, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        BryqoPrimaryButton(
            text = buttonText,
            onClick = onContinue,
            color = accent,
            contentColor = if (correct) colors.onPrimary else Color.White,
            trailingIcon = buttonIcon,
        )
    }
}

enum class BryqoOptionState { IDLE, SELECTED, CORRECT, WRONG }

/** Uma opção de resposta única. Depois de responder, [enabled] é falso e o estado diz o resultado. */
@Composable
fun BryqoOption(
    text: String,
    state: BryqoOptionState,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(16.dp)
    val accent = when (state) {
        BryqoOptionState.IDLE -> OptionIcon
        BryqoOptionState.SELECTED -> colors.primary
        BryqoOptionState.CORRECT -> colors.success
        BryqoOptionState.WRONG -> colors.error
    }
    val result = when (state) {
        BryqoOptionState.CORRECT -> stringResource(R.string.core_designsystem_option_correct)
        BryqoOptionState.WRONG -> stringResource(R.string.core_designsystem_option_wrong)
        else -> null
    }
    val idle = state == BryqoOptionState.IDLE
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(
                when (state) {
                    BryqoOptionState.IDLE -> OptionBackground
                    BryqoOptionState.WRONG -> colors.error.copy(alpha = 0.10f)
                    else -> OptionSelected
                },
            )
            .border(if (idle) 1.dp else 2.dp, if (idle) OptionBorder else accent, shape)
            .selectable(
                selected = state == BryqoOptionState.SELECTED || state == BryqoOptionState.WRONG,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .semantics { result?.let { stateDescription = it } }
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Icon(
            when (state) {
                BryqoOptionState.IDLE -> Icons.Rounded.RadioButtonUnchecked
                BryqoOptionState.SELECTED -> Icons.Rounded.RadioButtonChecked
                BryqoOptionState.CORRECT -> Icons.Rounded.TaskAlt
                BryqoOptionState.WRONG -> Icons.Rounded.Cancel
            },
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = colors.textPrimary,
        )
    }
}
