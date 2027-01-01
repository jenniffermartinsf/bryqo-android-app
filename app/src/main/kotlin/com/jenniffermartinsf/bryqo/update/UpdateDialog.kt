package com.jenniffermartinsf.bryqo.update

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.jenniffermartinsf.bryqo.R
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTextButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.LimitedFontScale
import com.jenniffermartinsf.bryqo.core.designsystem.component.LivingBrix
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

/** O convite para atualizar: o Brix chega com a versão nova, e dá para deixar para depois. */
@Composable
fun UpdateDialog(onUpdate: () -> Unit, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        // Um toque fora, sem querer, não pode valer como "Agora não".
        properties = DialogProperties(dismissOnClickOutside = false, usePlatformDefaultWidth = false),
    ) {
        UpdateCard(onUpdate, onDismiss)
    }
}

@Composable
private fun UpdateCard(onUpdate: () -> Unit, onDismiss: () -> Unit) {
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
                stringResource(R.string.update_command),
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
            stringResource(R.string.update_title),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            stringResource(R.string.update_message),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        BryqoPrimaryButton(
            stringResource(R.string.update_now),
            onUpdate,
            Modifier.padding(top = spacing.sm),
        )
        BryqoTextButton(stringResource(R.string.update_later), onDismiss)
    }
}

private const val MAX_COMMAND_FONT_SCALE = 1.3f

@Preview(widthDp = 390)
@Composable
private fun UpdateCardPreview() {
    BryqoTheme { UpdateCard(onUpdate = {}, onDismiss = {}) }
}
