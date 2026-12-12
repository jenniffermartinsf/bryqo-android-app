package com.jenniffermartinsf.bryqo.feature.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import com.jenniffermartinsf.bryqo.domain.repository.findLesson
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
    private val clock: Clock,
) : ViewModel() {
    val uiState: StateFlow<ReviewUiState> = combine(contentRepository.units, reviewRepository.reviews) {
            units,
            reviews,
        ->
        val now = clock.instant()
        ReviewUiState(
            due = reviews.filter { it.isDue(now) }.mapNotNull { review ->
                units.findLesson(review.lessonId)?.let { DueReview(it.id, it.title) }
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReviewUiState())
}

data class ReviewUiState(val due: List<DueReview> = emptyList())

data class DueReview(val lessonId: String, val title: String)
