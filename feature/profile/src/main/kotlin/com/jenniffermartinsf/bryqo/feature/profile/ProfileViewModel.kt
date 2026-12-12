package com.jenniffermartinsf.bryqo.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.model.Level
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * A tela só desenha e repassa toques; as decisões ficam aqui. A Fase 5 adiciona o vínculo de
 * conta (Google e Apple), a foto de perfil e o lembrete diário.
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(progressRepository: ProgressRepository) : ViewModel() {
    val uiState: StateFlow<ProfileUiState?> = progressRepository.userState
        .map { user ->
            ProfileUiState(
                displayName = user.profile?.displayName.orEmpty(),
                level = Level.forXp(user.progress.xp),
                xp = user.progress.xp,
                streakDays = user.progress.streakDays,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

data class ProfileUiState(val displayName: String, val level: Level, val xp: Int, val streakDays: Int)
