package com.jenniffermartinsf.bryqo.feature.practice

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.gamification.GamificationRules
import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.usecase.AnswerPracticeQuestionUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.CompleteReviewUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.CompleteTrainingUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.StartPracticeUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.Training
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** O treino do dia ou, com uma lição na rota, a revisão daquele conceito. */
@HiltViewModel
class PracticeViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val contentRepository: ContentRepository,
    private val startPractice: StartPracticeUseCase,
    private val answerQuestion: AnswerPracticeQuestionUseCase,
    private val completeTraining: CompleteTrainingUseCase,
    private val completeReview: CompleteReviewUseCase,
) : ViewModel() {
    /** O argumento da rota da revisão, lido pelo nome; o treino não tem nenhum. */
    private val reviewLessonId: String? = savedStateHandle["lessonId"]
    private val firmed = mutableListOf<FirmedConcept>()
    private var saving: Job? = null

    private val _uiState = MutableStateFlow<PracticeUiState>(PracticeUiState.Loading)
    val uiState: StateFlow<PracticeUiState> = _uiState.asStateFlow()

    init {
        start()
    }

    /** Também é o "Treinar mais": monta outro treino, com o que ainda não apareceu. */
    fun start() {
        firmed.clear()
        _uiState.value = PracticeUiState.Loading
        viewModelScope.launch {
            val training =
                reviewLessonId?.let { Training(startPractice.review(it), challenge = null) } ?: startPractice.training()
            _uiState.value = if (training.questions.isEmpty()) {
                PracticeUiState.NoQuestions(reviewLessonId)
            } else {
                PracticeUiState.InProgress(
                    session = PracticeSession(training.questions),
                    lessonTitles = titles(),
                    challengeId = training.challenge?.id,
                    isReview = reviewLessonId != null,
                    xpPerCorrect = training.xpPerCorrect,
                )
            }
        }
    }

    fun select(optionId: String) = edit { it.select(optionId) }

    fun verify() {
        val before = inProgress()?.session ?: return
        edit(PracticeSession::verify)
        val after = inProgress()?.session ?: return
        if (before.hasAnswered || !after.hasAnswered) return
        val previous = saving
        saving = viewModelScope.launch {
            // Uma resposta de cada vez: a firmeza é calculada com as anteriores já salvas.
            previous?.join()
            val level = answerQuestion(after.question, after.isCorrect) ?: return@launch
            titles()[after.question.lessonId]?.let { firmed += FirmedConcept(it, level) }
        }
    }

    fun advance() {
        val state = inProgress() ?: return
        if (!state.session.hasAnswered) return
        val challengeId = state.challengeId
        when {
            !state.session.isLast -> edit(PracticeSession::next)
            challengeId != null -> _uiState.value = PracticeUiState.Challenge(challengeId, state.session)
            else -> finish(state.session)
        }
    }

    /** O fim do desafio, resolvido ou pulado. O XP dele já foi salvo na hora; aqui só entra no total. */
    fun finishChallenge(solved: Boolean, xpEarned: Int) {
        val state = _uiState.value as? PracticeUiState.Challenge ?: return
        finish(state.session, solved, xpEarned)
    }

    private fun finish(session: PracticeSession, challengeSolved: Boolean = false, challengeXp: Int = 0) {
        // Trocar o estado antes de gravar: um segundo toque não conclui de novo.
        _uiState.value = PracticeUiState.Loading
        viewModelScope.launch {
            saving?.join()
            val lessonId = reviewLessonId
            _uiState.value = if (lessonId != null) {
                completeReview(lessonId, session.mistakeCount)
                PracticeUiState.Completed(
                    correctCount = session.correctCount,
                    questionCount = session.questions.size,
                    xpEarned = if (session.mistakeCount == 0) GamificationRules.REVIEW_XP else 0,
                    firmed = firmed.toList(),
                    reviewedLessonId = lessonId,
                    reviewedLessonTitle = titles()[lessonId],
                )
            } else {
                val result = completeTraining(session.correctCount)
                PracticeUiState.Completed(
                    correctCount = session.correctCount,
                    questionCount = session.questions.size,
                    xpEarned = result.xpEarned + challengeXp,
                    challengeSolved = challengeSolved,
                    firmed = firmed.toList(),
                    streakDays = result.streakDays,
                    isPastDailyReward = result.trainingNumber > GamificationRules.REWARDED_TRAININGS_PER_DAY,
                )
            }
        }
    }

    private suspend fun titles(): Map<String, String> =
        contentRepository.units.first().flatMap { it.lessons }.associate { it.id to it.title }

    private fun inProgress() = _uiState.value as? PracticeUiState.InProgress

    private fun edit(change: (PracticeSession) -> PracticeSession) {
        val state = inProgress() ?: return
        _uiState.value = state.copy(session = change(state.session))
    }
}

/** Um conceito que acabou de firmar um nível. */
data class FirmedConcept(val lessonTitle: String, val level: MasteryLevel)

sealed interface PracticeUiState {
    data object Loading : PracticeUiState

    /** Ainda não há perguntas: uma revisão ([lessonId]) segue pela própria lição. */
    data class NoQuestions(val lessonId: String?) : PracticeUiState

    data class InProgress(
        val session: PracticeSession,
        val lessonTitles: Map<String, String>,
        /** O desafio que vem depois das perguntas do treino, se houver. */
        val challengeId: String? = null,
        val isReview: Boolean = false,
        /** Quanto vale cada acerto; zero quando não há XP a ganhar. */
        val xpPerCorrect: Int = 0,
    ) : PracticeUiState {
        val stepCount: Int get() = session.questions.size + if (challengeId == null) 0 else 1
    }

    /** O último passo do treino, com as perguntas já respondidas. */
    data class Challenge(val challengeId: String, val session: PracticeSession) : PracticeUiState

    data class Completed(
        val correctCount: Int,
        val questionCount: Int,
        val xpEarned: Int,
        val firmed: List<FirmedConcept> = emptyList(),
        /** Só no treino: a revisão não mexe na sequência. */
        val streakDays: Int? = null,
        val isPastDailyReward: Boolean = false,
        val challengeSolved: Boolean = false,
        /** Só na revisão: a lição que dá para reler. */
        val reviewedLessonId: String? = null,
        val reviewedLessonTitle: String? = null,
    ) : PracticeUiState
}
