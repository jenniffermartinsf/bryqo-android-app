package com.jenniffermartinsf.bryqo.feature.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoSecondaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTextField
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.auth.AccountRules
import com.jenniffermartinsf.bryqo.domain.gamification.DisplayName

/** Avisa quem chamou assim que a conta entra, uma vez só. */
@Composable
private fun OnAuthenticated(isAuthenticated: Boolean, onAuthenticated: () -> Unit) {
    val current by rememberUpdatedState(onAuthenticated)
    LaunchedEffect(isAuthenticated) {
        if (isAuthenticated) current()
    }
}

@Composable
internal fun LoginScreen(
    onBack: () -> Unit,
    onSignUpClick: () -> Unit,
    onAuthenticated: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    OnAuthenticated(uiState.isAuthenticated, onAuthenticated)
    LoginContent(
        uiState = uiState,
        email = viewModel.email,
        password = viewModel.password,
        onBack = onBack,
        onGoogleClick = viewModel::onGoogleClick,
        onForgotPassword = viewModel::onForgotPassword,
        onSubmit = viewModel::onSubmit,
        onSignUpClick = onSignUpClick,
    )
}

@Composable
internal fun LoginContent(
    uiState: AuthFormState,
    email: TextFieldState,
    password: TextFieldState,
    onBack: () -> Unit,
    onGoogleClick: () -> Unit,
    onForgotPassword: () -> Unit,
    onSubmit: () -> Unit,
    onSignUpClick: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val passwordFocus = remember { FocusRequester() }
    AuthScaffold(
        command = stringResource(R.string.feature_auth_login_command),
        onBack = onBack,
        footer = {
            AuthFooter(
                question = stringResource(R.string.feature_auth_login_footer),
                action = stringResource(R.string.feature_auth_login_footer_action),
                onClick = onSignUpClick,
            )
        },
    ) {
        AuthHeader(
            title = stringResource(R.string.feature_auth_login_title),
            description = stringResource(R.string.feature_auth_login_description),
        )
        Spacer(Modifier.height(20.dp))
        BryqoSecondaryButton(
            text = stringResource(R.string.feature_auth_login_google),
            onClick = onGoogleClick,
            leadingPainter = painterResource(R.drawable.ic_google_logo),
            enabled = !uiState.isLoading,
        )
        Spacer(Modifier.height(16.dp))
        OrDivider()
        Spacer(Modifier.height(16.dp))
        EmailField(email, uiState.emailError, onNext = { passwordFocus.requestFocus() })
        Spacer(Modifier.height(16.dp))
        BryqoTextField(
            state = password,
            label = stringResource(R.string.feature_auth_password),
            isPassword = true,
            focusRequester = passwordFocus,
            error = when (uiState.passwordError) {
                null -> null
                else -> stringResource(R.string.feature_auth_error_password_required)
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            onKeyboardAction = {
                focusManager.clearFocus()
                onSubmit()
            },
            labelAction = { FieldLink(stringResource(R.string.feature_auth_login_forgot), onForgotPassword) },
        )
        Spacer(Modifier.height(24.dp))
        AuthMessageBanner(uiState.message)
        BryqoPrimaryButton(
            text = stringResource(R.string.feature_auth_login_submit),
            onClick = {
                focusManager.clearFocus()
                onSubmit()
            },
            enabled = !uiState.isLoading,
        )
        LegalNotice()
    }
}

@Composable
internal fun SignUpScreen(
    onBack: () -> Unit,
    onSignInClick: () -> Unit,
    onAuthenticated: () -> Unit,
    viewModel: SignUpViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    OnAuthenticated(uiState.isAuthenticated, onAuthenticated)
    SignUpContent(
        uiState = uiState,
        name = viewModel.name,
        email = viewModel.email,
        password = viewModel.password,
        onBack = onBack,
        onGoogleClick = viewModel::onGoogleClick,
        onSubmit = viewModel::onSubmit,
        onSignInClick = onSignInClick,
    )
}

@Composable
internal fun SignUpContent(
    uiState: AuthFormState,
    name: TextFieldState,
    email: TextFieldState,
    password: TextFieldState,
    onBack: () -> Unit,
    onGoogleClick: () -> Unit,
    onSubmit: () -> Unit,
    onSignInClick: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val emailFocus = remember { FocusRequester() }
    val passwordFocus = remember { FocusRequester() }
    AuthScaffold(
        command = stringResource(R.string.feature_auth_signup_command),
        onBack = onBack,
        footer = {
            AuthFooter(
                question = stringResource(R.string.feature_auth_signup_footer),
                action = stringResource(R.string.feature_auth_signup_footer_action),
                onClick = onSignInClick,
            )
        },
    ) {
        AuthHeader(
            title = stringResource(R.string.feature_auth_signup_title),
            description = stringResource(R.string.feature_auth_signup_description),
        )
        Spacer(Modifier.height(20.dp))
        BryqoSecondaryButton(
            text = stringResource(R.string.feature_auth_signup_google),
            onClick = onGoogleClick,
            leadingPainter = painterResource(R.drawable.ic_google_logo),
            enabled = !uiState.isLoading,
        )
        Spacer(Modifier.height(16.dp))
        OrDivider()
        Spacer(Modifier.height(16.dp))
        BryqoTextField(
            state = name,
            label = stringResource(R.string.feature_auth_name),
            placeholder = stringResource(R.string.feature_auth_signup_name_placeholder),
            error = if (uiState.nameError != null) stringResource(R.string.feature_auth_error_name_required) else null,
            // O nome segue o mesmo limite do onboarding e da nuvem.
            inputTransformation = InputTransformation.maxLengthTrim(DisplayName.MAX_LENGTH),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next,
            ),
            onKeyboardAction = { emailFocus.requestFocus() },
        )
        Spacer(Modifier.height(16.dp))
        EmailField(email, uiState.emailError, onNext = { passwordFocus.requestFocus() }, focusRequester = emailFocus)
        Spacer(Modifier.height(16.dp))
        BryqoTextField(
            state = password,
            label = stringResource(R.string.feature_auth_password),
            placeholder = stringResource(R.string.feature_auth_signup_password_placeholder),
            isPassword = true,
            focusRequester = passwordFocus,
            error = when (uiState.passwordError) {
                FieldError.REQUIRED -> stringResource(R.string.feature_auth_error_password_required)
                FieldError.SHORT_PASSWORD ->
                    stringResource(R.string.feature_auth_error_password_short, AccountRules.MIN_PASSWORD_LENGTH)
                else -> null
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            onKeyboardAction = {
                focusManager.clearFocus()
                onSubmit()
            },
        )
        Spacer(Modifier.height(24.dp))
        AuthMessageBanner(uiState.message)
        BryqoPrimaryButton(
            text = stringResource(R.string.feature_auth_signup_submit),
            onClick = {
                focusManager.clearFocus()
                onSubmit()
            },
            enabled = !uiState.isLoading,
        )
        LegalNotice()
    }
}

@Composable
private fun EmailField(
    state: TextFieldState,
    error: FieldError?,
    onNext: () -> Unit,
    focusRequester: FocusRequester? = null,
) {
    BryqoTextField(
        state = state,
        focusRequester = focusRequester,
        label = stringResource(R.string.feature_auth_email),
        placeholder = stringResource(R.string.feature_auth_login_email_placeholder),
        error = emailErrorText(error),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        onKeyboardAction = { onNext() },
    )
}

@Preview(widthDp = 390, heightDp = 884)
@Composable
private fun LoginPreview() {
    BryqoTheme {
        LoginContent(
            uiState = AuthFormState(message = AuthMessage.UNAVAILABLE),
            email = TextFieldState("jenni@bryqo.app"),
            password = TextFieldState("12345678"),
            onBack = {},
            onGoogleClick = {},
            onForgotPassword = {},
            onSubmit = {},
            onSignUpClick = {},
        )
    }
}

@Preview(widthDp = 390, heightDp = 884)
@Composable
private fun SignUpPreview() {
    BryqoTheme {
        SignUpContent(
            uiState = AuthFormState(passwordError = FieldError.SHORT_PASSWORD),
            name = TextFieldState("Jenni"),
            email = TextFieldState(),
            password = TextFieldState("123"),
            onBack = {},
            onGoogleClick = {},
            onSubmit = {},
            onSignInClick = {},
        )
    }
}
