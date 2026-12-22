package com.jenniffermartinsf.bryqo.feature.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.learning.LessonUnlock
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** O rio com as trilhas: mostra o progresso de cada uma e guarda a escolhida. */
@HiltViewModel
class TrackMapViewModel @Inject constructor(
    contentRepository: ContentRepository,
    progressRepository: ProgressRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {
    private val done = MutableStateFlow(false)

    val uiState: StateFlow<TrackMapUiState?> = combine(
        contentRepository.units,
        progressRepository.userState,
        preferencesRepository.selectedTrackId,
        done,
    ) { units, user, selectedId, isDone ->
        val completed = user.progress.completedLessonIds
        TrackMapUiState(
            tracks = units.toTracks(completed, user.opensAllUnits),
            currentTrackId = LessonUnlock.currentTrackId(units, selectedId, completed, user.opensAllUnits),
            isDone = isDone,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** A tela só fecha depois de gravar: fechar antes cancelaria a gravação. */
    fun select(trackId: String) {
        if (uiState.value?.tracks?.any { it.id == trackId && !it.isLocked } != true) return
        viewModelScope.launch {
            preferencesRepository.setSelectedTrackId(trackId)
            done.value = true
        }
    }
}

data class TrackMapUiState(
    val tracks: List<TrackUi>,
    val currentTrackId: String?,
    /** A escolha foi gravada, e a tela pode fechar. */
    val isDone: Boolean = false,
) {
    val completedLessons: Int get() = tracks.sumOf { it.completedLessons }

    val totalLessons: Int get() = tracks.sumOf { it.totalLessons }
}
