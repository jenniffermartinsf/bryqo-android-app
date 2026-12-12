package com.jenniffermartinsf.bryqo.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

/** Fundo do tema e uma coluna de leitura centralizada, que no tablet para em 640 dp. */
@Composable
fun BryqoScreen(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BryqoTheme.colors.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = BryqoLayout.readableWidth),
            content = content,
        )
    }
}
