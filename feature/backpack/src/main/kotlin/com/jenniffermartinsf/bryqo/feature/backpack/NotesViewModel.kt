package com.jenniffermartinsf.bryqo.feature.backpack

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import com.jenniffermartinsf.bryqo.feature.backpack.navigation.BackpackNotesRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Os resumos de uma unidade, para ler sem internet. */
@HiltViewModel
class NotesViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    contentRepository: ContentRepository,
    progressRepository: ProgressRepository,
    reviewRepository: ReviewRepository,
    clock: Clock,
) : ViewModel() {
    private val unitId = savedStateHandle.toRoute<BackpackNotesRoute>().unitId

    val uiState: StateFlow<UnitNotes?> = combine(
        contentRepository.units,
        progressRepository.userState,
        reviewRepository.reviews,
    ) { units, user, reviews ->
        backpackUiState(units, user.progress.completedLessonIds, reviews, clock).notes.firstOrNull {
            it.unitId == unitId
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
