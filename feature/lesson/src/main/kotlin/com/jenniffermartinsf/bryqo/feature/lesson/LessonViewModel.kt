package com.jenniffermartinsf.bryqo.feature.lesson

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.core.scene.ValleyProject
import com.jenniffermartinsf.bryqo.domain.algorithms.BinarySearchChoice
import com.jenniffermartinsf.bryqo.domain.analytics.UsageAnalytics
import com.jenniffermartinsf.bryqo.domain.gamification.GamificationRules
import com.jenniffermartinsf.bryqo.domain.model.Lesson
import com.jenniffermartinsf.bryqo.domain.model.LessonStep
import com.jenniffermartinsf.bryqo.domain.reminder.ReminderScheduler
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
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
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * A lição passo a passo. As regras ficam no [LessonFlow]; aqui a sessão vira estado da tela,
 * os erros viram corações cobrados e o fim da lição vira XP, sequência e revisão agendada.
 */
@HiltViewModel
class LessonViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val contentRepository: ContentRepository,
    private val progressRepository: ProgressRepository,
    private val completeLesson: CompleteLessonUseCase,
    private val completeReview: CompleteReviewUseCase,
    private val loseHearts: LoseHeartsUseCase,
    private val analytics: UsageAnalytics,
    private val preferencesRepository: PreferencesRepository,
    private val reminderScheduler: ReminderScheduler,
) : ViewModel() {
    // Os argumentos de [LessonRoute], lidos pelo nome: é assim que a navegação os guarda, e o
    // teste na JVM consegue montá-los sem Android.
    private val route = LessonRoute(
        lessonId = checkNotNull(savedStateHandle.get<String>("lessonId")),
        isReview = savedStateHandle.get<Boolean>("isReview") ?: false,
    )
    private val session = MutableStateFlow<LessonSession?>(null)
    private val completion = MutableStateFlow<LessonUiState.Completed?>(null)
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
            done != null -> done
            else -> LessonUiState.InProgress(
                lesson = lesson,
                isReview = route.isReview,
                session = active,
                hearts = user.progress.hearts,
                nextHeartAt = GamificationRules.nextHeartAt(user.progress),
                xpToEarn = when {
                    route.isReview -> GamificationRules.REVIEW_XP
                    lesson.id in user.progress.completedLessonIds -> null
                    else -> lesson.xpReward
                },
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

    /** O convite apareceu: qualquer que seja a resposta, ele não volta. */
    fun onReminderOffered() = save { preferencesRepository.setReminderOffered(true) }

    fun enableReminder() = save {
        preferencesRepository.setDailyReminderEnabled(true)
        reminderScheduler.schedule()
    }

    /** A tela fecha logo depois da resposta: a gravação termina mesmo sem ela. */
    private fun save(action: suspend () -> Unit) {
        viewModelScope.launch { withContext(NonCancellable) { action() } }
    }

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
        session.value?.takeIf { it.isComplete }?.let { finish(state.lesson, it) }
    }

    private fun finish(lesson: Lesson, session: LessonSession) {
        if (completing) return
        completing = true
        val mistakeCount = session.mistakeCount
        viewModelScope.launch {
            val before = work(lesson)
            val result = if (route.isReview) {
                completeReview(lesson.id, mistakeCount)
                val xp = if (mistakeCount == 0) GamificationRules.REVIEW_XP else 0
                LessonCompletion(xpEarned = xp, perfect = mistakeCount == 0, null, null)
            } else {
                completeLesson(lesson, mistakeCount)
            }
            val streakDays = progressRepository.userState.first().progress.streakDays
            completion.value = LessonUiState.Completed(
                lesson = lesson,
                isReview = route.isReview,
                result = result,
                correctCount = session.correctCount,
                questionCount = lesson.questionCount(),
                streakDays = streakDays,
                offersReminder = streakDays > 0 &&
                    !preferencesRepository.dailyReminderEnabled.first() &&
                    !preferencesRepository.reminderOffered.first(),
                before = before,
                after = work(lesson),
            )
            analytics.lessonCompleted(lesson.id, result.xpEarned, result.perfect)
            result.streakMilestone?.let(analytics::streakMilestone)
        }
    }

    /** A obra do vale de que esta lição é uma peça, como está agora. */
    private suspend fun work(lesson: Lesson): ValleyProject? = ValleyProject.containing(
        lessonId = lesson.id,
        units = contentRepository.units.first(),
        completed = progressRepository.userState.first().progress.completedLessonIds,
    )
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
        /** Quanto vale terminar; `null` numa lição refeita, que não dá XP. */
        val xpToEarn: Int?,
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
        val isReview: Boolean,
        val result: LessonCompletion,
        val correctCount: Int,
        val questionCount: Int,
        val streakDays: Int,
        /** Ao continuar, a tela convida a ligar o lembrete diário. */
        val offersReminder: Boolean,
        /** A obra do vale antes e depois da lição. */
        val before: ValleyProject?,
        val after: ValleyProject?,
    ) : LessonUiState {
        /** A lição pôs uma peça nova no vale. */
        val hasBuilt: Boolean get() = before != after
    }
}
