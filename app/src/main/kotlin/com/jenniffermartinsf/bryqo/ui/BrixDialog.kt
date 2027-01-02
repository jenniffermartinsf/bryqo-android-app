package com.jenniffermartinsf.bryqo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.LimitedFontScale
import com.jenniffermartinsf.bryqo.core.designsystem.component.LivingBrix
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

/** Um aviso por cima do app, trazido pelo Brix. */
@Composable
fun BrixDialog(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        // Um toque fora, sem querer, não pode valer como resposta.
        properties = DialogProperties(dismissOnClickOutside = false, usePlatformDefaultWidth = false),
        content = content,
    )
}

@Composable
fun BrixDialogCard(command: String, title: String, message: String, actions: @Composable ColumnScope.() -> Unit) {
    val colors = BryqoTheme.colors
    val spacing = BryqoTheme.spacing
    val shape = RoundedCornerShape(BryqoTheme.radius.card)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.md),
        modifier = Modifier
            .padding(spacing.xl)
            .widthIn(max = 400.dp)
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.border, shape)
            .verticalScroll(rememberScrollState())
            .padding(spacing.xl),
    ) {
        LivingBrix(mood = BrixMood.HAPPY, size = 112.dp)
        val pill = RoundedCornerShape(percent = 50)
        // É só enfeite: com a letra maior, o comando quebraria no meio.
        LimitedFontScale(MAX_COMMAND_FONT_SCALE) {
            Text(
                command,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = FontFamily.Monospace),
                color = colors.primary,
                modifier = Modifier
                    .clip(pill)
                    .background(colors.elevatedSurface)
                    .border(1.dp, colors.border, pill)
                    .padding(horizontal = spacing.md, vertical = 6.dp)
                    .clearAndSetSemantics {},
            )
        }
        Text(
            title,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            message,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        actions()
    }
}

private const val MAX_COMMAND_FONT_SCALE = 1.3f
