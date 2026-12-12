package com.jenniffermartinsf.bryqo.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

/** Cartão padrão: superfície com borda fina e cantos arredondados. */
@Composable
fun BryqoCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(BryqoTheme.radius.card)
    val border = BorderStroke(1.dp, BryqoTheme.colors.border)
    val inner: @Composable () -> Unit = { Column(Modifier.padding(BryqoTheme.spacing.lg), content = content) }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = BryqoTheme.colors.surface,
            border = border,
        ) {
            inner()
        }
    } else {
        Surface(modifier = modifier, shape = shape, color = BryqoTheme.colors.surface, border = border) { inner() }
    }
}
