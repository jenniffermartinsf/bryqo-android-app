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
import androidx.compose.runtime.remember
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
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoButtonState
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTextButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTextField
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTopicTitle
import com.jenniffermartinsf.bryqo.core.designsystem.component.HoldToConfirmButton
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import kotlinx.coroutines.flow.drop

/** O que a janela de excluir a conta repassa para o ViewModel. */
internal data class DeletionActions(
    val onConfirmIdentity: (password: String?) -> Unit = {},
    val onDelete: () -> Unit = {},
    val onPasswordChange: () -> Unit = {},
    val onCancel: () -> Unit = {},
)

/**
 * A confirmação de excluir a conta, em tela cheia e em dois passos: primeiro a pessoa se identifica; depois
 * segura o botão até ele encher. Enquanto apaga, a janela não fecha: é preciso saber se deu certo.
 */
@Composable
internal fun DeleteAccountWindow(
    hasPassword: Boolean,
    isSubscribed: Boolean,
    onManageSubscription: () -> Unit,
    deletion: AccountDeletion,
    actions: DeletionActions,
) {
    Dialog(
        onDismissRequest = { if (!deletion.isBusy) actions.onCancel() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        DeleteAccountContent(hasPassword, isSubscribed, onManageSubscription, deletion, actions)
    }
}

@Composable
private fun DeleteAccountContent(
    hasPassword: Boolean,
    isSubscribed: Boolean,
    onManageSubscription: () -> Unit,
    deletion: AccountDeletion,
    actions: DeletionActions,
) {
    val colors = BryqoTheme.colors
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
                        enabled = !deletion.isBusy,
                    )
                }
            }
            if (deletion.isConfirmed) {
                FinalStep(deletion.status, actions.onDelete)
            } else {
                IdentityStep(hasPassword, deletion.status, actions)
            }
            BryqoTextButton(
                stringResource(R.string.feature_profile_delete_cancel),
                actions.onCancel,
                Modifier.align(Alignment.CenterHorizontally),
                enabled = !deletion.isBusy,
            )
        }
    }
}

@Composable
private fun IdentityStep(hasPassword: Boolean, status: DeletionStatus, actions: DeletionActions) {
    // `remember`, e não `rememberTextFieldState`: a senha não pode ir para o estado salvo da tela.
    // Confirmada a pessoa, este passo sai da tela e a senha digitada vai junto.
    val password = remember { TextFieldState() }
    val confirming = status == DeletionStatus.CONFIRMING
    val error = identityError(status, hasPassword)?.let { stringResource(it) }
    LaunchedEffect(password) {
        snapshotFlow { password.text.toString() }.drop(1).collect { actions.onPasswordChange() }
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
        Message(error ?: stringResource(R.string.feature_profile_delete_google), isError = error != null)
    }
    BryqoPrimaryButton(
        stringResource(
            if (hasPassword) {
                R.string.feature_profile_delete_continue
            } else {
                R.string.feature_profile_delete_continue_google
            },
        ),
        onClick = { actions.onConfirmIdentity(if (hasPassword) password.text.toString() else null) },
        state = when {
            confirming -> BryqoButtonState.Loading
            hasPassword && password.text.isEmpty() ->
                BryqoButtonState.Disabled(stringResource(R.string.feature_profile_delete_password_missing))
            error != null -> BryqoButtonState.Error
            else -> BryqoButtonState.Normal
        },
    )
}

@Composable
private fun FinalStep(status: DeletionStatus, onDelete: () -> Unit) {
    val failed = status == DeletionStatus.NOT_DELETED
    Message(
        stringResource(if (failed) R.string.feature_profile_delete_failed else R.string.feature_profile_delete_final),
        isError = failed,
    )
    HoldToConfirmButton(
        text = stringResource(R.string.feature_profile_delete_hold),
        workingText = stringResource(R.string.feature_profile_deleting),
        confirmation = stringResource(R.string.feature_profile_delete_confirm),
        isWorking = status == DeletionStatus.DELETING,
        onConfirm = onDelete,
    )
}

@Composable
private fun Message(text: String, isError: Boolean) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = if (isError) BryqoTheme.colors.error else BryqoTheme.colors.textPrimary,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

private fun identityError(status: DeletionStatus, hasPassword: Boolean): Int? = when (status) {
    DeletionStatus.WRONG_IDENTITY ->
        if (hasPassword) {
            R.string.feature_profile_delete_wrong_password
        } else {
            R.string.feature_profile_delete_wrong_google
        }
    DeletionStatus.TOO_MANY -> R.string.feature_profile_delete_too_many
    DeletionStatus.NETWORK -> R.string.feature_profile_delete_network
    DeletionStatus.ERROR -> R.string.feature_profile_delete_error
    DeletionStatus.EXPIRED -> R.string.feature_profile_delete_expired
    DeletionStatus.IDLE, DeletionStatus.CONFIRMING, DeletionStatus.DELETING, DeletionStatus.NOT_DELETED -> null
}

@Preview(widthDp = 390, heightDp = 860)
@Composable
private fun DeleteAccountPreview() {
    BryqoTheme {
        DeleteAccountContent(
            hasPassword = true,
            isSubscribed = true,
            onManageSubscription = {},
            deletion = AccountDeletion(),
            actions = DeletionActions(),
        )
    }
}
