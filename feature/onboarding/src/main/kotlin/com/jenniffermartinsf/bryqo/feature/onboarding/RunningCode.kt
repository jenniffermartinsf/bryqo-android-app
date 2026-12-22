package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

/** Um instante da execução: a linha em destaque e o que `maior` vale nela. */
private data class Frame(val line: Int, val biggest: Int)

private val Numbers = listOf(3, 8, 5)

/** A execução de verdade do código mostrado, linha por linha; o último quadro é o resultado. */
private val Frames: List<Frame> = buildList {
    var biggest = 0
    add(Frame(line = 0, biggest = biggest))
    Numbers.forEach { number ->
        add(Frame(line = 1, biggest = biggest))
        biggest = maxOf(biggest, number)
        add(Frame(line = 2, biggest = biggest))
    }
    repeat(RESULT_FRAMES) { add(Frame(line = 3, biggest = biggest)) }
}

/** O resultado fica na tela por mais tempo que uma linha comum. */
private const val RESULT_FRAMES = 4
private const val FRAME_MILLIS = 650

private val CodeStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 18.sp)

/** Um trecho curto que executa em laço. Com as animações desligadas, mostra só o resultado. */
@Composable
internal fun RunningCode(modifier: Modifier = Modifier) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(12.dp)
    val description = stringResource(R.string.feature_onboarding_promise_code_description)
    val transition = rememberInfiniteTransition(label = "code")
    val position by transition.animateFloat(
        initialValue = 0f,
        targetValue = Frames.size.toFloat(),
        animationSpec = infiniteRepeatable(tween(Frames.size * FRAME_MILLIS, easing = LinearEasing)),
        label = "line",
    )
    val frame by remember { derivedStateOf { Frames[position.toInt().coerceAtMost(Frames.lastIndex)] } }
    val lines = listOf(
        "maior = 0",
        "para cada n em $Numbers:",
        "  se n > maior: maior = n",
        "devolva maior",
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(OnboardingColors.Inset, shape)
            .border(1.dp, OnboardingColors.InsetBorder, shape)
            .padding(vertical = 8.dp)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        lines.forEachIndexed { index, line ->
            val active = index == frame.line
            Text(
                line,
                style = CodeStyle,
                color = if (active) colors.textPrimary else colors.textSecondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (active) colors.selectedSurface else Color.Transparent)
                    .padding(horizontal = 12.dp),
            )
        }
        HorizontalDivider(color = OnboardingColors.InsetBorder, modifier = Modifier.padding(vertical = 6.dp))
        Text(
            "maior = ${frame.biggest}",
            style = CodeStyle,
            color = colors.primary,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
    }
}
