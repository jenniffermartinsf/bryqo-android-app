package com.jenniffermartinsf.bryqo.update

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.jenniffermartinsf.bryqo.R
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTextButton
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.ui.BrixDialog
import com.jenniffermartinsf.bryqo.ui.BrixDialogCard

/** O convite para atualizar: o Brix chega com a versão nova, e dá para deixar para depois. */
@Composable
fun UpdateDialog(onUpdate: () -> Unit, onDismiss: () -> Unit) {
    BrixDialog(onDismiss) { UpdateCard(onUpdate, onDismiss) }
}

@Composable
private fun UpdateCard(onUpdate: () -> Unit, onDismiss: () -> Unit) {
    BrixDialogCard(
        command = stringResource(R.string.update_command),
        title = stringResource(R.string.update_title),
        message = stringResource(R.string.update_message),
    ) {
        BryqoPrimaryButton(
            stringResource(R.string.update_now),
            onUpdate,
            Modifier.padding(top = BryqoTheme.spacing.sm),
        )
        BryqoTextButton(stringResource(R.string.update_later), onDismiss)
    }
}

@Preview(widthDp = 390)
@Composable
private fun UpdateCardPreview() {
    BryqoTheme { UpdateCard(onUpdate = {}, onDismiss = {}) }
}
