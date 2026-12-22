package com.jenniffermartinsf.bryqo.feature.practice.challenge

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.challenge.Challenge
import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeStatus
import com.jenniffermartinsf.bryqo.domain.challenge.CodeBlock
import com.jenniffermartinsf.bryqo.domain.challenge.PlacedBlock
import com.jenniffermartinsf.bryqo.domain.challenge.RunResult
import com.jenniffermartinsf.bryqo.domain.repository.PracticeRepository
import com.jenniffermartinsf.bryqo.domain.usecase.AttemptChallengeUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.ObserveWorkshopUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.RunChallengeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Um desafio sendo resolvido, aberto pela Oficina ou no fim do treino do dia. */
@HiltViewModel
class ChallengeViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val observeWorkshop: ObserveWorkshopUseCase,
    private val practiceRepository: PracticeRepository,
    private val runChallenge: RunChallengeUseCase,
    private val attemptChallenge: AttemptChallengeUseCase,
) : ViewModel() {
    private var openedId: String? = null

    private val _uiState = MutableStateFlow<ChallengeUiState>(ChallengeUiState.Loading)
    val uiState: StateFlow<ChallengeUiState> = _uiState.asStateFlow()

    fun open(challengeId: String) {
        if (openedId == challengeId) return
        openedId = challengeId
        viewModelScope.launch {
            val item = observeWorkshop().first().items.firstOrNull { it.challenge.id == challengeId }
            if (item == null || item.status == ChallengeStatus.LOCKED) {
                _uiState.value = ChallengeUiState.Unavailable
                return@launch
            }
            val progress = practiceRepository.challenges.first()[challengeId]
            _uiState.value = ChallengeUiState.Building(
                workspace = Workspace.decode(item.challenge, savedStateHandle[DRAFT]),
                // Embaralhados sempre do mesmo jeito: reabrir o desafio não muda os blocos de lugar.
                tray = item.challenge.blocks.shuffled(Random(challengeId.hashCode())),
                canSeeHint = progress?.canSeeHint == true,
                canSeeSolution = progress?.canSeeSolution == true,
            )
        }
    }

    /** Mudar o código apaga o resultado anterior, que já não vale. */
    fun edit(change: (Workspace) -> Workspace) {
        val state = building()?.takeIf { !it.isRunning } ?: return
        val workspace = change(state.workspace)
        savedStateHandle[DRAFT] = workspace.encode()
        _uiState.value = state.copy(
            workspace = workspace,
            result = state.result.takeIf { workspace.lines == state.workspace.lines },
        )
    }

    fun showHint() = update { it.copy(isHintVisible = true) }

    fun run() {
        val state = building()?.takeIf { !it.isRunning } ?: return
        // Trocar o estado antes de executar: um segundo toque não conta outra tentativa.
        _uiState.value = state.copy(isRunning = true)
        viewModelScope.launch {
            val challenge = state.workspace.challenge
            val lines = state.workspace.lines
            when (val result = runChallenge(challenge, lines)) {
                is RunResult.Passed -> {
                    val completion = attemptChallenge.solved(challenge.id)
                    finish(
                        challenge,
                        lines,
                        if (completion.comesBackTomorrow) ChallengeOutcome.COPIED else ChallengeOutcome.SOLVED,
                        completion.xpEarned,
                    )
                }
                is RunResult.NotReady -> update { it.copy(isRunning = false, result = result) }
                is RunResult.Wrong, is RunResult.Crashed -> {
                    val progress = attemptChallenge.failed(challenge.id)
                    update {
                        it.copy(
                            isRunning = false,
                            result = result,
                            canSeeHint = progress.canSeeHint,
                            canSeeSolution = progress.canSeeSolution,
                        )
                    }
                }
            }
        }
    }

    fun reveal() {
        val state = building()?.takeIf { it.canSeeSolution && !it.isRunning } ?: return
        _uiState.value = state.copy(isRunning = true)
        viewModelScope.launch {
            val challenge = state.workspace.challenge
            attemptChallenge.reveal(challenge.id)
            finish(challenge, challenge.solution, ChallengeOutcome.REVEALED, xpEarned = 0)
        }
    }

    private fun finish(challenge: Challenge, code: List<PlacedBlock>, outcome: ChallengeOutcome, xpEarned: Int) {
        savedStateHandle.remove<ArrayList<String>>(DRAFT)
        _uiState.value = ChallengeUiState.Done(challenge, code, outcome, xpEarned)
    }

    private fun building() = _uiState.value as? ChallengeUiState.Building

    private fun update(change: (ChallengeUiState.Building) -> ChallengeUiState.Building) {
        building()?.let { _uiState.value = change(it) }
    }

    private companion object {
        const val DRAFT = "draft"
    }
}

enum class ChallengeOutcome {
    SOLVED,

    /** A pessoa pediu para ver a solução. */
    REVEALED,

    /** Montou o código certo no mesmo dia em que viu a solução: ainda não vale. */
    COPIED,
}

sealed interface ChallengeUiState {
    data object Loading : ChallengeUiState

    /** O desafio saiu do conteúdo ou ainda não abriu. */
    data object Unavailable : ChallengeUiState

    data class Building(
        val workspace: Workspace,
        /** Todos os blocos, na ordem da bandeja; os já usados continuam aqui. */
        val tray: List<CodeBlock>,
        val result: RunResult? = null,
        val isRunning: Boolean = false,
        val canSeeHint: Boolean = false,
        val canSeeSolution: Boolean = false,
        val isHintVisible: Boolean = false,
    ) : ChallengeUiState

    data class Done(
        val challenge: Challenge,
        val code: List<PlacedBlock>,
        val outcome: ChallengeOutcome,
        val xpEarned: Int,
    ) : ChallengeUiState
}
