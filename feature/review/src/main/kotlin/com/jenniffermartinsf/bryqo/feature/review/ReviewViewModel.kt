package com.jenniffermartinsf.bryqo.feature.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class ReviewViewModel @Inject constructor(
    contentRepository: ContentRepository,
    reviewRepository: ReviewRepository,
    clock: Clock,
) : ViewModel() {
    /** Nulo enquanto carrega: a tela não pisca "nada para revisar" antes da hora. */
    val uiState: StateFlow<ReviewUiState?> =
        combine(contentRepository.units, reviewRepository.reviews) { units, reviews ->
            reviewUiState(units, reviews, clock)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
