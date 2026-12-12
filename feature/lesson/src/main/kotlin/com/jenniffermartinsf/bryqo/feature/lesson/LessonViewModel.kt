package com.jenniffermartinsf.bryqo.feature.lesson

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.jenniffermartinsf.bryqo.domain.model.Lesson
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.findLesson
import com.jenniffermartinsf.bryqo.domain.usecase.CompleteLessonUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.CompleteReviewUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.LessonCompletion
import com.jenniffermartinsf.bryqo.feature.lesson.navigation.LessonRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Esqueleto do ViewModel da lição: carrega a lição da rota e conclui. A Fase 4 adiciona a
 * progressão dos passos, a verificação das respostas e os corações cobrados por erro.
 */
@HiltViewModel
class LessonViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    contentRepository: ContentRepository,
    private val completeLesson: CompleteLessonUseCase,
    private val completeReview: CompleteReviewUseCase,
) : ViewModel() {
    private val route = savedStateHandle.toRoute<LessonRoute>()
    private val completion = MutableStateFlow<LessonCompletion?>(null)

    val uiState: StateFlow<LessonUiState> = combine(contentRepository.units, completion) { units, done ->
        val lesson = units.findLesson(route.lessonId)
        when {
            lesson == null -> LessonUiState.NotFound
            done != null -> LessonUiState.Completed(lesson, done)
            else -> LessonUiState.InProgress(lesson, route.isReview)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LessonUiState.Loading)

    fun complete(mistakeCount: Int = 0) {
        val state = uiState.value as? LessonUiState.InProgress ?: return
        viewModelScope.launch {
            completion.value = if (route.isReview) {
                completeReview(state.lesson.id, mistakeCount)
                LessonCompletion(xpEarned = if (mistakeCount == 0) 5 else 0, perfect = mistakeCount == 0, null, null)
            } else {
                completeLesson(state.lesson, mistakeCount)
            }
        }
    }
}

sealed interface LessonUiState {
    data object Loading : LessonUiState

    data object NotFound : LessonUiState

    data class InProgress(val lesson: Lesson, val isReview: Boolean) : LessonUiState

    data class Completed(val lesson: Lesson, val result: LessonCompletion) : LessonUiState
}
