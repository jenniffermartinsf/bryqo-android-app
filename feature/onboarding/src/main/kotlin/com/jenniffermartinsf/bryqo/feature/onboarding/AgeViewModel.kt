package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.age.AgeCheck
import com.jenniffermartinsf.bryqo.domain.age.AgeRules
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Pergunta a data de nascimento e guarda só a resposta: maior de idade ou não. */
@HiltViewModel
class AgeViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val clock: Clock,
) : ViewModel() {
    private val form = MutableStateFlow(AgeUiState())

    val uiState: StateFlow<AgeUiState> = combine(form, preferencesRepository.ageCheck) { form, check ->
        form.copy(isBlocked = check == AgeCheck.UNDERAGE)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AgeUiState())

    fun onDateChange(digits: String) {
        if (digits != form.value.digits) form.update { AgeUiState(digits = digits) }
    }

    fun onContinue() {
        val today = LocalDate.now(clock)
        val birthDate = AgeRules.parseBirthDate(form.value.digits, today)
        when {
            birthDate == null -> form.update { it.copy(isInvalid = true) }
            AgeRules.isAdult(birthDate, today) -> save(AgeCheck.ADULT)
            // Um ano digitado errado fecharia o app para um adulto: a pessoa confere antes.
            else -> form.update { it.copy(confirming = birthDate) }
        }
    }

    fun onFixDate() = form.update { it.copy(confirming = null) }

    fun onConfirmDate() {
        if (form.value.confirming != null) save(AgeCheck.UNDERAGE)
    }

    private fun save(check: AgeCheck) {
        form.value = AgeUiState()
        viewModelScope.launch { preferencesRepository.setAgeCheck(check) }
    }
}

data class AgeUiState(
    val digits: String = "",
    val isInvalid: Boolean = false,
    /** A data que a pessoa precisa conferir antes de o app se fechar para ela. */
    val confirming: LocalDate? = null,
    val isBlocked: Boolean = false,
) {
    val canContinue: Boolean get() = digits.length == AgeRules.DATE_DIGITS
}
