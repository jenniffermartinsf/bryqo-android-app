package com.jenniffermartinsf.bryqo.feature.lesson

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.algorithms.BinarySearchChoice
import com.jenniffermartinsf.bryqo.domain.analytics.UsageAnalytics
import com.jenniffermartinsf.bryqo.domain.gamification.GamificationRules
import com.jenniffermartinsf.bryqo.domain.model.Lesson
import com.jenniffermartinsf.bryqo.domain.model.LessonStep
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.findLesson
import com.jenniffermartinsf.bryqo.domain.usecase.CompleteLessonUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.CompleteReviewUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.LessonCompletion
import com.jenniffermartinsf.bryqo.domain.usecase.LoseHeartsUseCase
import com.jenniffermartinsf.bryqo.feature.lesson.navigation.LessonRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * A lição passo a passo. As regras ficam no [LessonFlow]; aqui a sessão vira estado da tela,
 * os erros viram corações cobrados e o fim da lição vira XP, sequência e revisão agendada.
 */
@HiltViewModel
class LessonViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    contentRepository: ContentRepository,
    progressRepository: ProgressRepository,
    private val completeLesson: CompleteLessonUseCase,
    private val completeReview: CompleteReviewUseCase,
    private val loseHearts: LoseHeartsUseCase,
    private val analytics: UsageAnalytics,
) : ViewModel() {
    // Os argumentos de [LessonRoute], lidos pelo nome: é assim que a navegação os guarda, e o
    // teste na JVM consegue montá-los sem Android.
    private val route = LessonRoute(
        lessonId = checkNotNull(savedStateHandle.get<String>("lessonId")),
        isReview = savedStateHandle.get<Boolean>("isReview") ?: false,
    )
    private val session = MutableStateFlow<LessonSession?>(null)
    private val completion = MutableStateFlow<LessonCompletion?>(null)
    private var completing = false

    init {
        analytics.lessonStarted(route.lessonId)
    }

    val uiState: StateFlow<LessonUiState> = combine(
        contentRepository.units,
        progressRepository.userState,
        session,
        completion,
    ) { units, user, current, done ->
        val lesson = units.findLesson(route.lessonId) ?: return@combine LessonUiState.NotFound
        val active = current ?: LessonFlow.start(lesson)
        when {
            done != null -> LessonUiState.Completed(lesson, done, active.correctCount, lesson.questionCount())
            else -> LessonUiState.InProgress(
                lesson = lesson,
                isReview = route.isReview,
                session = active,
                hearts = user.progress.hearts,
                nextHeartAt = GamificationRules.nextHeartAt(user.progress),
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LessonUiState.Loading)

    fun select(optionId: String) = edit { lesson, current ->
        SessionUpdate(LessonFlow.select(lesson, current, optionId))
    }

    fun verify() = edit { lesson, current ->
        LessonFlow.verify(lesson, current).also { update ->
            // Tocar de novo em uma pergunta já respondida não conta outra vez.
            if (update.session.hasAnswered && !current.hasAnswered) {
                analytics.exerciseAnswered(
                    lessonId = lesson.id,
                    stepId = LessonFlow.step(lesson, current).id,
                    correct = LessonFlow.isAnswerCorrect(lesson, current),
                )
            }
        }
    }

    fun advance() = edit { lesson, current -> SessionUpdate(LessonFlow.advance(lesson, current)) }

    fun traceSelect(answer: String) = edit { _, current -> SessionUpdate(LessonFlow.traceSelect(current, answer)) }

    fun traceVerify() = edit { lesson, current -> SessionUpdate(LessonFlow.traceVerify(lesson, current)) }

    fun traceAdvance() = edit(LessonFlow::traceAdvance)

    fun searchChoose(choice: BinarySearchChoice) =
        edit { _, current -> SessionUpdate(LessonFlow.searchChoose(current, choice)) }

    fun searchFinish() = edit(LessonFlow::searchFinish)

    private fun edit(action: (Lesson, LessonSession) -> SessionUpdate) {
        val state = uiState.value as? LessonUiState.InProgress ?: return
        var lost = 0
        session.update { current ->
            val update = action(state.lesson, current ?: state.session)
            lost = update.heartsLost
            update.session
        }
        // Nunca abaixo de zero: o caso de uso só tira os corações que existem.
        if (lost > 0) viewModelScope.launch { loseHearts(lost) }
        session.value?.takeIf { it.isComplete }?.let { finish(state.lesson, it.mistakeCount) }
    }

    private fun finish(lesson: Lesson, mistakeCount: Int) {
        if (completing) return
        completing = true
        viewModelScope.launch {
            val result = if (route.isReview) {
                completeReview(lesson.id, mistakeCount)
                val xp = if (mistakeCount == 0) GamificationRules.REVIEW_XP else 0
                LessonCompletion(xpEarned = xp, perfect = mistakeCount == 0, null, null)
            } else {
                completeLesson(lesson, mistakeCount)
            }
            completion.value = result
            analytics.lessonCompleted(lesson.id, result.xpEarned, result.perfect)
            result.streakMilestone?.let(analytics::streakMilestone)
        }
    }
}

/** Quantos acertos a lição permite: um por exercício, um por linha rastreada e um pela busca. */
internal fun Lesson.questionCount(): Int = steps.sumOf { step ->
    when (step) {
        is LessonStep.VariableTrace -> step.trace.steps.size
        is LessonStep.BinarySearch -> 1
        else -> if (step.exercise != null) 1 else 0
    }
}

sealed interface LessonUiState {
    data object Loading : LessonUiState

    data object NotFound : LessonUiState

    data class InProgress(
        val lesson: Lesson,
        val isReview: Boolean,
        val session: LessonSession,
        val hearts: Int,
        /** Quando o próximo coração volta; `null` com os corações cheios. */
        val nextHeartAt: Instant?,
    ) : LessonUiState {
        val step get() = LessonFlow.step(lesson, session)

        /**
         * Sem corações e nada para ler: a lição para aqui. Enquanto o retorno do erro que custou o
         * último coração está na tela, a pessoa ainda consegue lê-lo.
         */
        val isOutOfHearts: Boolean
            get() = hearts == 0 && !session.hasAnswered && session.trace?.hasAnswered != true && !session.isComplete
    }

    data class Completed(
        val lesson: Lesson,
        val result: LessonCompletion,
        val correctCount: Int,
        val questionCount: Int,
    ) : LessonUiState
}
