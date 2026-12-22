package com.jenniffermartinsf.bryqo.feature.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.QuestionRepository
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
    questionRepository: QuestionRepository,
    clock: Clock,
) : ViewModel() {
    /** Nulo enquanto carrega: a tela não pisca "nada para revisar" antes da hora. */
    val uiState: StateFlow<ReviewUiState?> =
        combine(
            contentRepository.units,
            reviewRepository.reviews,
            questionRepository.questions,
        ) { units, reviews, questions ->
            reviewUiState(units, reviews, questions.map { it.lessonId }.toSet(), clock)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
