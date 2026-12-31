package com.jenniffermartinsf.bryqo.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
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

@Preview
@Composable
private fun BrixPreview() {
    BryqoTheme { BrixAvatar(Modifier.background(BryqoTheme.colors.background), size = 72.dp) }
}
