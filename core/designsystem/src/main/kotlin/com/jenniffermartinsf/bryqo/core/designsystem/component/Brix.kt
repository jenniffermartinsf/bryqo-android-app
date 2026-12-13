package com.jenniffermartinsf.bryqo.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.jenniffermartinsf.bryqo.core.designsystem.R
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

/** As reações do Brix: comemorar um acerto, pensar junto num erro, consolar quando algo dá errado. */
enum class BrixMood(internal val drawable: Int) {
    NEUTRAL(R.drawable.brix_neutral),
    HAPPY(R.drawable.brix_happy),
    THINKING(R.drawable.brix_thinking),
    SAD(R.drawable.brix_sad),
}

/** O mascote Brix. Decorativo: o leitor de tela ignora a imagem. */
@Composable
fun BrixAvatar(modifier: Modifier = Modifier, mood: BrixMood = BrixMood.NEUTRAL, size: Dp = 96.dp) {
    Image(painter = painterResource(mood.drawable), contentDescription = null, modifier = modifier.size(size))
}

/** Balão de fala do Brix, com a ponta apontando para a esquerda (onde fica o mascote). */
@Composable
fun BrixSpeechBubble(text: String, modifier: Modifier = Modifier) {
    val shape = SpeechBubbleShape(cornerRadius = 16.dp, tailWidth = 10.dp)
    Box(
        modifier = modifier
            .background(BryqoTheme.colors.surface, shape)
            .border(1.dp, BryqoTheme.colors.border, shape)
            .padding(start = 10.dp + BryqoTheme.spacing.md, end = BryqoTheme.spacing.md, top = 10.dp, bottom = 10.dp),
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge, color = BryqoTheme.colors.textPrimary)
    }
}

class SpeechBubbleShape(private val cornerRadius: Dp, private val tailWidth: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val radius = with(density) { cornerRadius.toPx() }
        val tail = with(density) { tailWidth.toPx() }
        val path = Path().apply {
            addRoundRect(RoundRect(tail, 0f, size.width, size.height, CornerRadius(radius)))
            val tailY = (size.height / 2).coerceAtMost(radius + tail * 1.5f)
            moveTo(tail, tailY - tail)
            lineTo(0f, tailY)
            lineTo(tail, tailY + tail)
            close()
        }
        return Outline.Generic(path)
    }
}

@Preview
@Composable
private fun BrixPreview() {
    BryqoTheme {
        androidx.compose.foundation.layout.Row(Modifier.background(BryqoTheme.colors.background).padding(16.dp)) {
            BrixAvatar(size = 72.dp)
            BrixSpeechBubble("Oi! Eu sou o Brix.")
        }
    }
}
