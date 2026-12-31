package com.jenniffermartinsf.bryqo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.age.AgeCheck
import com.jenniffermartinsf.bryqo.domain.auth.AuthRepository
import com.jenniffermartinsf.bryqo.domain.repository.ChallengeRepository
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.QuestionRepository
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionRepository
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
    subscriptionRepository: SubscriptionRepository,
    preferencesRepository: PreferencesRepository,
    private val authRepository: AuthRepository,
    private val contentRepository: ContentRepository,
    private val questionRepository: QuestionRepository,
    private val challengeRepository: ChallengeRepository,
    private val refreshDay: RefreshDayUseCase,
    private val syncProgress: SyncProgressUseCase,
) : ViewModel() {
    val uiState: StateFlow<MainUiState> = combine(
        progressRepository.userState,
        authRepository.account,
        subscriptionRepository.status,
        preferencesRepository.ageCheck,
    ) { user, account, subscription, ageCheck ->
        MainUiState.Ready(
            isAdult = ageCheck == AgeCheck.ADULT,
            hasCompletedOnboarding = user.hasCompletedOnboarding,
            isSubscribed = subscription.isActive,
            isSignedIn = account != null,
        )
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
            questionRepository.refresh()
            challengeRepository.refresh()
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

    data class Ready(
        val isAdult: Boolean,
        val hasCompletedOnboarding: Boolean,
        val isSubscribed: Boolean,
        val isSignedIn: Boolean,
    ) : MainUiState {
        /** O app abre com quatro coisas, nesta ordem: idade, onboarding feito, conta e assinatura ativa. */
        val startDestination: StartDestination = when {
            !isAdult -> StartDestination.AGE
            !hasCompletedOnboarding -> StartDestination.ONBOARDING
            // A conta vem antes do preço: a compra já nasce ligada a ela.
            !isSignedIn -> StartDestination.ACCOUNT
            !isSubscribed -> StartDestination.PAYWALL
            else -> StartDestination.APP
        }
    }
}

enum class StartDestination { AGE, ONBOARDING, ACCOUNT, PAYWALL, APP }
