package com.jenniffermartinsf.bryqo.update

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * O aviso de versão nova. Aparece cada vez que o app é aberto; depois do "Agora não", ir a outro app e voltar
 * não o repete. Quem nunca fecha o app vê de novo no dia seguinte.
 */
@HiltViewModel
class AppUpdateViewModel @Inject constructor(private val updater: AppUpdater, private val clock: Clock) : ViewModel() {
    private val _isPromptVisible = MutableStateFlow(false)
    val isPromptVisible: StateFlow<Boolean> = _isPromptVisible.asStateFlow()

    private var answeredOn: LocalDate? = null

    /** Ao abrir o app e ao voltar para ele. Devolve verdadeiro quando há uma atualização pela metade a retomar. */
    suspend fun check(): Boolean {
        val today = LocalDate.now(clock)
        if (answeredOn == today) return false
        val status = updater.check()
        _isPromptVisible.value = status == UpdateStatus.AVAILABLE
        // Retoma uma vez só: quem sair da tela da loja não pode ser levado de volta a ela sem parar.
        if (status == UpdateStatus.INTERRUPTED) answeredOn = today
        return status == UpdateStatus.INTERRUPTED
    }

    /** A pessoa escolheu atualizar ou deixar para depois. */
    fun onPromptAnswered() {
        answeredOn = LocalDate.now(clock)
        _isPromptVisible.value = false
    }
}
