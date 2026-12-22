package com.jenniffermartinsf.bryqo.feature.practice.workshop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.challenge.Workshop
import com.jenniffermartinsf.bryqo.domain.usecase.ObserveWorkshopUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class WorkshopViewModel @Inject constructor(observeWorkshop: ObserveWorkshopUseCase) : ViewModel() {
    /** `null` enquanto carrega. */
    val workshop: StateFlow<Workshop?> =
        observeWorkshop().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
