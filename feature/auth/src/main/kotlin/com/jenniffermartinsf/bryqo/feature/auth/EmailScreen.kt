package com.jenniffermartinsf.bryqo.feature.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoBackButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTextButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTextField
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTopicTitle
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.auth.AccountRules

/** Criar a conta ou entrar com e-mail e senha. */
@Composable
internal fun EmailScreen(onBack: () -> Unit, onAuthenticated: () -> Unit, viewModel: EmailViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isCreating by viewModel.isCreating.collectAsStateWithLifecycle()
    OnAuthenticated(uiState.isAuthenticated, onAuthenticated)
    EmailContent(
        uiState = uiState,
        isCreating = isCreating,
        email = viewModel.email,
        password = viewModel.password,
        actions = EmailActions(
            onBack = onBack,
            onForgotPassword = viewModel::onForgotPassword,
            onSubmit = viewModel::onSubmit,
            onModeSwitch = viewModel::onModeSwitch,
        ),
    )
}

internal data class EmailActions(
    val onBack: () -> Unit = {},
    val onForgotPassword: () -> Unit = {},
    val onSubmit: () -> Unit = {},
    val onModeSwitch: () -> Unit = {},
)

@Composable
internal fun EmailContent(
    uiState: AuthFormState,
    isCreating: Boolean,
    email: TextFieldState,
    password: TextFieldState,
    actions: EmailActions,
) {
    val spacing = BryqoTheme.spacing
    val focusManager = LocalFocusManager.current
    val emailFocus = remember { FocusRequester() }
    val passwordFocus = remember { FocusRequester() }
    val isBusy = uiState.isLoading || uiState.isAuthenticated
    val submit = {
        focusManager.clearFocus()
        actions.onSubmit()
    }
    // Abre pronta para digitar e, depois de um erro, volta para o primeiro campo a corrigir.
    LaunchedEffect(uiState.invalidTries) {
        when {
            uiState.invalidTries == 0 && email.text.isEmpty() -> emailFocus.requestFocus()
            uiState.emailError != null -> emailFocus.requestFocus()
            uiState.passwordError != null -> passwordFocus.requestFocus()
        }
    }
    BryqoScreen {
        Column(
            Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = EntryWidth)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = spacing.xl),
        ) {
            BryqoBackButton(
                onClick = { if (!isBusy) actions.onBack() },
                contentDescription = stringResource(R.string.feature_auth_back),
                modifier = Modifier.padding(start = 12.dp, top = spacing.xs),
            )
            Column(Modifier.padding(horizontal = spacing.xl)) {
                BryqoTopicTitle(
                    stringResource(
                        if (isCreating) R.string.feature_auth_create_title else R.string.feature_auth_sign_in_title,
                    ),
                    Modifier.padding(top = spacing.md, bottom = spacing.xl),
                    size = 34.sp,
                )
                BryqoTextField(
                    state = email,
                    label = stringResource(R.string.feature_auth_email),
                    placeholder = stringResource(R.string.feature_auth_email_placeholder),
                    error = emailErrorText(uiState.emailError),
                    focusRequester = emailFocus,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                    onKeyboardAction = { passwordFocus.requestFocus() },
                )
                BryqoTextField(
                    state = password,
                    label = stringResource(R.string.feature_auth_password),
                    placeholder = if (isCreating) {
                        stringResource(R.string.feature_auth_password_placeholder, AccountRules.MIN_PASSWORD_LENGTH)
                    } else {
                        null
                    },
                    isPassword = true,
                    error = passwordErrorText(uiState.passwordError),
                    focusRequester = passwordFocus,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    onKeyboardAction = { submit() },
                    modifier = Modifier.padding(top = spacing.lg),
                )
                if (!isCreating) ForgotPassword(enabled = !isBusy, onClick = actions.onForgotPassword)
                AuthMessageLabel(uiState.message, Modifier.padding(top = spacing.lg))
                BryqoPrimaryButton(
                    text = submitLabel(uiState, isCreating),
                    onClick = submit,
                    state = uiState.buttonState,
                    modifier = Modifier.padding(top = spacing.xl),
                )
                BryqoTextButton(
                    stringResource(
                        if (isCreating) {
                            R.string.feature_auth_switch_to_sign_in
                        } else {
                            R.string.feature_auth_switch_to_create
                        },
                    ),
                    onClick = actions.onModeSwitch,
                    enabled = !isBusy,
                    modifier = Modifier.padding(top = spacing.sm),
                )
            }
        }
    }
}

@Composable
private fun ForgotPassword(enabled: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .heightIn(min = BryqoLayout.minTouchTarget),
    ) {
        Text(
            stringResource(R.string.feature_auth_forgot),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = BryqoTheme.colors.primary,
        )
    }
}

@Composable
private fun submitLabel(uiState: AuthFormState, isCreating: Boolean): String = stringResource(
    when {
        uiState.isAuthenticated -> R.string.feature_auth_success
        uiState.isLoading && isCreating -> R.string.feature_auth_creating
        uiState.isLoading -> R.string.feature_auth_signing_in
        isCreating -> R.string.feature_auth_create_submit
        else -> R.string.feature_auth_sign_in_submit
    },
)

@Composable
private fun emailErrorText(error: FieldError?): String? = when (error) {
    FieldError.REQUIRED -> stringResource(R.string.feature_auth_error_email_required)
    FieldError.INVALID_EMAIL -> stringResource(R.string.feature_auth_error_email_invalid)
    else -> null
}

@Composable
private fun passwordErrorText(error: FieldError?): String? = when (error) {
    FieldError.REQUIRED -> stringResource(R.string.feature_auth_error_password_required)
    FieldError.SHORT_PASSWORD ->
        stringResource(R.string.feature_auth_error_password_short, AccountRules.MIN_PASSWORD_LENGTH)
    else -> null
}

@Preview(widthDp = 390, heightDp = 884)
@Composable
private fun EmailCreatePreview() {
    BryqoTheme {
        EmailContent(
            uiState = AuthFormState(passwordError = FieldError.SHORT_PASSWORD),
            isCreating = true,
            email = TextFieldState("voce@exemplo.com"),
            password = TextFieldState("123"),
            actions = EmailActions(),
        )
    }
}
