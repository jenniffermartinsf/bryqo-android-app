package com.jenniffermartinsf.bryqo.feature.auth

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.auth.AccountRules
import com.jenniffermartinsf.bryqo.domain.auth.AuthError
import com.jenniffermartinsf.bryqo.domain.auth.AuthRepository
import com.jenniffermartinsf.bryqo.domain.auth.AuthResult
import com.jenniffermartinsf.bryqo.domain.auth.SignInMethod
import com.jenniffermartinsf.bryqo.domain.privacy.PrivacyPolicy
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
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
    val emailError: FieldError? = null,
    val passwordError: FieldError? = null,
    /** Tentativas de enviar com algum campo errado: cada uma leva a pessoa de volta ao campo. */
    val invalidTries: Int = 0,
    val message: AuthMessage? = null,
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
)

/** Uma chamada à nuvem por vez e a tradução da resposta: vale para o Google e para o e-mail. */
abstract class AuthFormViewModel(
    protected val authRepository: AuthRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {
    protected val mutableUiState = MutableStateFlow(AuthFormState())
    val uiState: StateFlow<AuthFormState> = mutableUiState.asStateFlow()

    /** Entra na conta e, se der certo, lembra por onde foi. Toques repetidos não abrem uma segunda chamada. */
    protected fun authenticate(method: SignInMethod, call: suspend () -> AuthResult) {
        var isFirstAccount = false
        request({
            isFirstAccount = preferencesRepository.lastSignInMethod.first() == null &&
                preferencesRepository.syncedAccountId.first() == null
            call()
        }) { state ->
            // Quem começa agora aceitou a política atual nesta tela: o aviso de mudança é para quem já usava o app.
            if (isFirstAccount) preferencesRepository.setSeenPolicyVersion(PrivacyPolicy.CURRENT_VERSION)
            preferencesRepository.setLastSignInMethod(method)
            state.copy(isAuthenticated = true)
        }
    }

    protected fun request(call: suspend () -> AuthResult, onSuccess: suspend (AuthFormState) -> AuthFormState) {
        val current = mutableUiState.value
        if (current.isLoading || current.isAuthenticated) return
        mutableUiState.update { it.copy(isLoading = true, message = null) }
        viewModelScope.launch {
            val state = when (val result = call()) {
                AuthResult.Success -> onSuccess(mutableUiState.value)
                is AuthResult.Failure -> mutableUiState.value.copy(message = result.error.toMessage())
            }
            mutableUiState.value = state.copy(isLoading = false)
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

/** O que este aparelho lembra das contas que já passaram por ele. */
data class SignInHistory(val lastUsed: SignInMethod? = null, val hasHadAccount: Boolean = false)

@HiltViewModel
class EntryViewModel @Inject constructor(
    authRepository: AuthRepository,
    preferencesRepository: PreferencesRepository,
) : AuthFormViewModel(authRepository, preferencesRepository) {
    val history: StateFlow<SignInHistory> = combine(
        preferencesRepository.lastSignInMethod,
        preferencesRepository.syncedAccountId,
    ) { lastUsed, syncedAccount ->
        // Quem entrou antes de o app lembrar o jeito só tem a conta sincronizada.
        SignInHistory(lastUsed, hasHadAccount = lastUsed != null || syncedAccount != null)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SignInHistory())

    fun onGoogleClick() = authenticate(SignInMethod.GOOGLE) { authRepository.signInWithGoogle() }

    /** Quem segue para o e-mail deixa o aviso do Google para trás. */
    fun onMessageShown() = mutableUiState.update { it.copy(message = null) }
}

/** Os campos são donos do próprio texto, como pede a API de texto do Compose. */
@HiltViewModel
class EmailViewModel @Inject constructor(
    authRepository: AuthRepository,
    preferencesRepository: PreferencesRepository,
    private val progressRepository: ProgressRepository,
    private val savedStateHandle: SavedStateHandle,
) : AuthFormViewModel(authRepository, preferencesRepository) {
    val email = TextFieldState()
    val password = TextFieldState()

    val isCreating: StateFlow<Boolean> = savedStateHandle.getStateFlow(KEY_IS_CREATING, true)

    init {
        watch(email) { copy(emailError = null) }
        watch(password) { copy(passwordError = null) }
    }

    /** Ao editar um campo, o erro dele e o aviso somem: a pessoa já está corrigindo. */
    private fun watch(field: TextFieldState, clear: AuthFormState.() -> AuthFormState) {
        viewModelScope.launch {
            snapshotFlow { field.text.toString() }
                .drop(1)
                .collect { mutableUiState.update { it.clear().copy(message = null) } }
        }
    }

    fun onModeSwitch() {
        savedStateHandle[KEY_IS_CREATING] = !isCreating.value
        mutableUiState.update { AuthFormState() }
    }

    fun onSubmit() {
        val typedEmail = email.text.toString().trim()
        val typedPassword = password.text.toString()
        val creating = isCreating.value
        val passwordError = when {
            typedPassword.isEmpty() -> FieldError.REQUIRED
            // Ao entrar só importa ter digitado algo: a regra de tamanho é de quem cria a conta.
            creating && !AccountRules.isValidPassword(typedPassword) -> FieldError.SHORT_PASSWORD
            else -> null
        }
        if (!accept(emailError(), passwordError)) return
        authenticate(SignInMethod.EMAIL) {
            if (creating) {
                // O nome já foi dito no onboarding; não se pergunta de novo.
                val name = progressRepository.userState.first().profile?.displayName.orEmpty()
                authRepository.signUpWithEmail(name, typedEmail, typedPassword)
            } else {
                authRepository.signInWithEmail(typedEmail, typedPassword)
            }
        }
    }

    /** "Esqueci a senha" usa o e-mail já digitado; sem ele, o campo pede. */
    fun onForgotPassword() {
        if (!accept(emailError(), passwordError = null)) return
        request({ authRepository.sendPasswordReset(email.text.toString().trim()) }) {
            it.copy(message = AuthMessage.RESET_SENT)
        }
    }

    private fun emailError(): FieldError? {
        val value = email.text.toString()
        return when {
            value.isBlank() -> FieldError.REQUIRED
            !AccountRules.isValidEmail(value) -> FieldError.INVALID_EMAIL
            else -> null
        }
    }

    /** Mostra os erros dos campos e diz se dá para seguir. */
    private fun accept(emailError: FieldError?, passwordError: FieldError?): Boolean {
        val isValid = emailError == null && passwordError == null
        mutableUiState.update {
            it.copy(
                emailError = emailError,
                passwordError = passwordError,
                invalidTries = if (isValid) it.invalidTries else it.invalidTries + 1,
                message = null,
            )
        }
        return isValid
    }

    private companion object {
        /** O mesmo nome do parâmetro de `EmailRoute`: a navegação já entrega o valor aqui. */
        const val KEY_IS_CREATING = "isCreating"
    }
}
