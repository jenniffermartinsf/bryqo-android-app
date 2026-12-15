package com.jenniffermartinsf.bryqo.feature.auth

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.auth.AccountRules
import com.jenniffermartinsf.bryqo.domain.auth.AuthError
import com.jenniffermartinsf.bryqo.domain.auth.AuthRepository
import com.jenniffermartinsf.bryqo.domain.auth.AuthResult
import com.jenniffermartinsf.bryqo.domain.gamification.DisplayName
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Erro de um campo, mostrado embaixo dele. */
enum class FieldError { REQUIRED, INVALID_EMAIL, SHORT_PASSWORD }

/** Aviso acima do botão: resposta da nuvem ou confirmação. */
enum class AuthMessage(val isError: Boolean) {
    UNAVAILABLE(isError = false),
    RESET_SENT(isError = false),
    INVALID_CREDENTIALS(isError = true),
    EMAIL_IN_USE(isError = true),
    WEAK_PASSWORD(isError = true),
    NETWORK(isError = true),
    TOO_MANY_REQUESTS(isError = true),
    UNKNOWN(isError = true),
}

data class AuthFormState(
    val nameError: FieldError? = null,
    val emailError: FieldError? = null,
    val passwordError: FieldError? = null,
    val message: AuthMessage? = null,
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
)

/**
 * O que login e cadastro têm em comum: os campos (donos do próprio texto, como pede a API de
 * texto do Compose), a validação local e a tradução das respostas da nuvem.
 */
abstract class AuthFormViewModel(protected val authRepository: AuthRepository) : ViewModel() {
    val email = TextFieldState()
    val password = TextFieldState()

    protected val mutableUiState = MutableStateFlow(AuthFormState())
    val uiState: StateFlow<AuthFormState> = mutableUiState.asStateFlow()

    init {
        watch(email) { copy(emailError = null) }
    }

    /** Ao editar um campo, o erro dele e o aviso somem: a pessoa já está corrigindo. */
    protected fun watch(field: TextFieldState, clear: AuthFormState.() -> AuthFormState) {
        viewModelScope.launch {
            snapshotFlow { field.text.toString() }
                .drop(1)
                .collect { mutableUiState.update { it.clear().copy(message = null) } }
        }
    }

    fun onGoogleClick() = submit { authRepository.signInWithGoogle() }

    protected fun emailError(): FieldError? {
        val value = email.text.toString()
        return when {
            value.isBlank() -> FieldError.REQUIRED
            !AccountRules.isValidEmail(value) -> FieldError.INVALID_EMAIL
            else -> null
        }
    }

    /** Roda a chamada à nuvem, ignorando toques repetidos enquanto uma já está em andamento. */
    protected fun submit(onSuccess: AuthMessage? = null, call: suspend () -> AuthResult) {
        if (mutableUiState.value.isLoading) return
        mutableUiState.update { it.copy(isLoading = true, message = null) }
        viewModelScope.launch {
            val result = call()
            mutableUiState.update { state ->
                when (result) {
                    AuthResult.Success ->
                        if (onSuccess != null) {
                            state.copy(isLoading = false, message = onSuccess)
                        } else {
                            state.copy(isLoading = false, isAuthenticated = true)
                        }
                    is AuthResult.Failure -> state.copy(isLoading = false, message = result.error.toMessage())
                }
            }
        }
    }
}

/** Fechar a janela do Google não é erro: nada aparece. */
internal fun AuthError.toMessage(): AuthMessage? = when (this) {
    AuthError.INVALID_CREDENTIALS -> AuthMessage.INVALID_CREDENTIALS
    AuthError.EMAIL_IN_USE -> AuthMessage.EMAIL_IN_USE
    AuthError.WEAK_PASSWORD -> AuthMessage.WEAK_PASSWORD
    AuthError.NETWORK -> AuthMessage.NETWORK
    AuthError.TOO_MANY_REQUESTS -> AuthMessage.TOO_MANY_REQUESTS
    AuthError.UNAVAILABLE -> AuthMessage.UNAVAILABLE
    AuthError.CANCELLED -> null
    AuthError.UNKNOWN -> AuthMessage.UNKNOWN
}

@HiltViewModel
class LoginViewModel @Inject constructor(authRepository: AuthRepository) : AuthFormViewModel(authRepository) {
    init {
        watch(password) { copy(passwordError = null) }
    }

    fun onSubmit() {
        val emailError = emailError()
        // No login só importa ter digitado algo: a regra de tamanho é do cadastro.
        val passwordError = if (password.text.isEmpty()) FieldError.REQUIRED else null
        mutableUiState.update { it.copy(emailError = emailError, passwordError = passwordError, message = null) }
        if (emailError != null || passwordError != null) return
        submit { authRepository.signInWithEmail(email.text.toString().trim(), password.text.toString()) }
    }

    /** "Esqueci a senha" usa o e-mail já digitado; sem ele, o campo pede. */
    fun onForgotPassword() {
        val emailError = emailError()
        mutableUiState.update { it.copy(emailError = emailError, passwordError = null, message = null) }
        if (emailError != null) return
        submit(onSuccess = AuthMessage.RESET_SENT) { authRepository.sendPasswordReset(email.text.toString().trim()) }
    }
}

@HiltViewModel
class SignUpViewModel @Inject constructor(authRepository: AuthRepository) : AuthFormViewModel(authRepository) {
    val name = TextFieldState()

    init {
        watch(name) { copy(nameError = null) }
        watch(password) { copy(passwordError = null) }
    }

    fun onSubmit() {
        val nameError = if (name.text.isBlank()) FieldError.REQUIRED else null
        val emailError = emailError()
        val passwordError = when {
            password.text.isEmpty() -> FieldError.REQUIRED
            !AccountRules.isValidPassword(password.text.toString()) -> FieldError.SHORT_PASSWORD
            else -> null
        }
        mutableUiState.update {
            it.copy(nameError = nameError, emailError = emailError, passwordError = passwordError, message = null)
        }
        if (nameError != null || emailError != null || passwordError != null) return
        submit {
            authRepository.signUpWithEmail(
                name = DisplayName.sanitize(name.text.toString()),
                email = email.text.toString().trim(),
                password = password.text.toString(),
            )
        }
    }
}
