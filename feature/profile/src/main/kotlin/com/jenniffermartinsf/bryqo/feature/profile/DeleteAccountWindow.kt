package com.jenniffermartinsf.bryqo.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixAvatar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTextButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTextField
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTopicTitle
import com.jenniffermartinsf.bryqo.core.designsystem.component.HoldToConfirmButton
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import kotlinx.coroutines.flow.drop

/**
 * A confirmação de excluir a conta, em tela cheia. Primeiro a pessoa se identifica; depois segura o botão até
 * ele encher. Enquanto apaga, a janela não fecha: é preciso saber se deu certo.
 */
@Composable
internal fun DeleteAccountWindow(
    hasPassword: Boolean,
    isSubscribed: Boolean,
    onManageSubscription: () -> Unit,
    status: DeleteStatus,
    onConfirm: (password: String?) -> Unit,
    onPasswordChange: () -> Unit,
    onDismiss: () -> Unit,
) {
    val deleting = status == DeleteStatus.DELETING
    Dialog(
        onDismissRequest = { if (!deleting) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        DeleteAccountContent(
            hasPassword,
            isSubscribed,
            onManageSubscription,
            status,
            onConfirm,
            onPasswordChange,
            onDismiss,
        )
    }
}

@Composable
private fun DeleteAccountContent(
    hasPassword: Boolean,
    isSubscribed: Boolean,
    onManageSubscription: () -> Unit,
    status: DeleteStatus,
    onConfirm: (password: String?) -> Unit,
    onPasswordChange: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = BryqoTheme.colors
    val deleting = status == DeleteStatus.DELETING
    // `remember`, e não `rememberTextFieldState`: a senha não pode ir para o estado salvo da tela.
    val password = remember { TextFieldState() }
    var isPasswordMissing by remember { mutableStateOf(false) }
    LaunchedEffect(password) {
        snapshotFlow { password.text.toString() }.drop(1).collect {
            isPasswordMissing = false
            onPasswordChange()
        }
    }
    val confirm = {
        isPasswordMissing = hasPassword && password.text.isEmpty()
        if (!isPasswordMissing) onConfirm(if (hasPassword) password.text.toString() else null)
    }
    val error = if (isPasswordMissing) {
        stringResource(R.string.feature_profile_delete_password_missing)
    } else {
        deleteError(status, hasPassword)?.let { stringResource(it) }
    }
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier.fillMaxSize().background(colors.background).systemBarsPadding().imePadding(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier
                .widthIn(max = BryqoLayout.readableWidth)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
        ) {
            BrixAvatar(mood = BrixMood.NEUTRAL, size = 88.dp)
            BryqoTopicTitle(stringResource(R.string.feature_profile_delete_title))
            Text(
                stringResource(R.string.feature_profile_delete_message),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textSecondary,
            )
            if (isSubscribed) {
                Column {
                    Text(
                        stringResource(R.string.feature_profile_delete_subscription),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.sun,
                    )
                    BryqoTextButton(
                        stringResource(R.string.feature_profile_subscription_manage),
                        onManageSubscription,
                        enabled = !deleting,
                    )
                }
            }
            if (hasPassword) {
                BryqoTextField(
                    state = password,
                    label = stringResource(R.string.feature_profile_delete_password),
                    isPassword = true,
                    error = error,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                )
            } else {
                Text(
                    error ?: stringResource(R.string.feature_profile_delete_google),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (error != null) colors.error else colors.textPrimary,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            HoldToConfirmButton(
                text = stringResource(R.string.feature_profile_delete_hold),
                workingText = stringResource(R.string.feature_profile_deleting),
                confirmation = stringResource(R.string.feature_profile_delete_confirm),
                isWorking = deleting,
                onConfirm = confirm,
            )
            BryqoTextButton(
                stringResource(R.string.feature_profile_delete_cancel),
                onDismiss,
                Modifier.align(Alignment.CenterHorizontally),
                enabled = !deleting,
            )
        }
    }
}

private fun deleteError(status: DeleteStatus, hasPassword: Boolean): Int? = when (status) {
    DeleteStatus.IDLE, DeleteStatus.DELETING -> null
    DeleteStatus.NOT_CONFIRMED ->
        if (hasPassword) {
            R.string.feature_profile_delete_wrong_password
        } else {
            R.string.feature_profile_delete_wrong_google
        }
    DeleteStatus.TOO_MANY -> R.string.feature_profile_delete_too_many
    DeleteStatus.NETWORK -> R.string.feature_profile_delete_network
    DeleteStatus.ERROR -> R.string.feature_profile_delete_error
}

@Preview(widthDp = 390, heightDp = 860)
@Composable
private fun DeleteAccountPreview() {
    BryqoTheme {
        DeleteAccountContent(
            hasPassword = true,
            isSubscribed = true,
            onManageSubscription = {},
            status = DeleteStatus.IDLE,
            onConfirm = {},
            onPasswordChange = {},
            onDismiss = {},
        )
    }
}
