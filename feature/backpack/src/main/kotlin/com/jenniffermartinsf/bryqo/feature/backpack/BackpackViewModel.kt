package com.jenniffermartinsf.bryqo.feature.backpack

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class BackpackViewModel @Inject constructor(progressRepository: ProgressRepository) : ViewModel() {
    val uiState: StateFlow<BackpackUiState> = progressRepository.userState
        .map { user ->
            // Um material repetido vira uma linha com a quantidade.
            BackpackUiState(
                user.progress.earnedMaterials.groupingBy {
                    it
                }.eachCount().map { (name, count) -> Material(name, count) },
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BackpackUiState())
}

data class BackpackUiState(val materials: List<Material> = emptyList())

data class Material(val name: String, val count: Int)
