package com.jenniffermartinsf.bryqo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.auth.AuthRepository
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.usecase.RefreshDayUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.SyncProgressUseCase
import com.jenniffermartinsf.bryqo.navigation.DeepLink
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    progressRepository: ProgressRepository,
    private val authRepository: AuthRepository,
    private val contentRepository: ContentRepository,
    private val refreshDay: RefreshDayUseCase,
    private val syncProgress: SyncProgressUseCase,
) : ViewModel() {
    val uiState: StateFlow<MainUiState> = combine(progressRepository.userState, authRepository.account) {
            user,
            account,
        ->
        MainUiState.Ready(hasCompletedOnboarding = user.hasCompletedOnboarding, isSignedIn = account != null)
    }.distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MainUiState.Loading)

    private val _pendingDeepLink = MutableStateFlow<DeepLink?>(null)
    val pendingDeepLink: StateFlow<DeepLink?> = _pendingDeepLink.asStateFlow()

    /** Ao abrir e ao voltar para o primeiro plano: novo dia, sequência, corações, conta e conteúdo novo. */
    fun onAppForeground() {
        viewModelScope.launch {
            refreshDay()
            // Quem confirmou o e-mail no app de e-mail volta e já vê o selo atualizado.
            authRepository.refreshAccount()
            // Progresso feito em outro aparelho (ou no iPhone) chega ao voltar para o app.
            syncProgress()
            contentRepository.refresh()
        }
    }

    fun onDeepLink(link: DeepLink?) {
        if (link != null) _pendingDeepLink.value = link
    }

    fun onDeepLinkHandled() {
        _pendingDeepLink.value = null
    }
}

sealed interface MainUiState {
    data object Loading : MainUiState

    data class Ready(val hasCompletedOnboarding: Boolean, val isSignedIn: Boolean) : MainUiState {
        /** Sem conta não se usa o app: primeiro o onboarding, depois o cadastro ou o login. */
        val startDestination: StartDestination = when {
            !hasCompletedOnboarding -> StartDestination.ONBOARDING
            !isSignedIn -> StartDestination.SIGN_IN
            else -> StartDestination.APP
        }
    }
}

enum class StartDestination { ONBOARDING, SIGN_IN, APP }
