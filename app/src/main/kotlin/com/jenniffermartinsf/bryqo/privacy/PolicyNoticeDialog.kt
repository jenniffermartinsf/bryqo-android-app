package com.jenniffermartinsf.bryqo.privacy

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.jenniffermartinsf.bryqo.R
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoSecondaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTextButton
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.ui.BrixDialog
import com.jenniffermartinsf.bryqo.ui.BrixDialogCard

/** O que mudou na política, com a saída para quem não quer a foto na conta. */
@Composable
fun PolicyNoticeDialog(
    notice: PolicyNotice,
    onUnderstood: () -> Unit,
    onRemovePhoto: () -> Unit,
    onDismiss: () -> Unit,
) {
    BrixDialog(onDismiss) { PolicyNoticeCard(notice, onUnderstood, onRemovePhoto) }
}

@Composable
private fun PolicyNoticeCard(notice: PolicyNotice, onUnderstood: () -> Unit, onRemovePhoto: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    val policyUrl = stringResource(R.string.policy_url)
    BrixDialogCard(
        command = stringResource(R.string.policy_command),
        title = stringResource(R.string.policy_title),
        message = stringResource(if (notice.hasPhoto) R.string.policy_message_photo else R.string.policy_message),
    ) {
        BryqoPrimaryButton(
            stringResource(R.string.policy_understood),
            onUnderstood,
            Modifier.padding(top = BryqoTheme.spacing.sm),
        )
        if (notice.hasPhoto) BryqoSecondaryButton(stringResource(R.string.policy_remove_photo), onRemovePhoto)
        // Sem navegador no aparelho não há o que abrir.
        BryqoTextButton(stringResource(R.string.policy_read), { runCatching { uriHandler.openUri(policyUrl) } })
    }
}

@Preview(widthDp = 390)
@Composable
private fun PolicyNoticeCardPreview() {
    BryqoTheme { PolicyNoticeCard(PolicyNotice(hasPhoto = true), onUnderstood = {}, onRemovePhoto = {}) }
}
