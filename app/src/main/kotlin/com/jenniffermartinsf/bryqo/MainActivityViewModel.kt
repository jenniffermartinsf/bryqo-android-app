package com.jenniffermartinsf.bryqo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.model.AppearancePreference
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.usecase.RefreshDayUseCase
import com.jenniffermartinsf.bryqo.navigation.DeepLink
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    progressRepository: ProgressRepository,
    preferencesRepository: PreferencesRepository,
    private val contentRepository: ContentRepository,
    private val refreshDay: RefreshDayUseCase,
) : ViewModel() {
    val uiState: StateFlow<MainUiState> = combine(
        progressRepository.userState,
        preferencesRepository.appearance,
    ) { user, appearance ->
        MainUiState.Ready(hasCompletedOnboarding = user.hasCompletedOnboarding, appearance = appearance)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MainUiState.Loading)

    private val _pendingDeepLink = MutableStateFlow<DeepLink?>(null)
    val pendingDeepLink: StateFlow<DeepLink?> = _pendingDeepLink.asStateFlow()

    /** Ao abrir e ao voltar para o primeiro plano: novo dia, sequência, corações e conteúdo novo. */
    fun onAppForeground() {
        viewModelScope.launch {
            refreshDay()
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

    data class Ready(val hasCompletedOnboarding: Boolean, val appearance: AppearancePreference) : MainUiState
}
