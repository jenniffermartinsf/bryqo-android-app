package com.jenniffermartinsf.bryqo.privacy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.auth.AuthRepository
import com.jenniffermartinsf.bryqo.domain.privacy.PrivacyPolicy
import com.jenniffermartinsf.bryqo.domain.profile.ProfilePhotoRepository
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PolicyNotice(val hasPhoto: Boolean)

/**
 * O aviso de que a política de privacidade mudou, para quem já usava o app. Uma resposta basta; fechado
 * sem resposta, ele volta na próxima abertura, e até lá a foto não sai do aparelho.
 */
@HiltViewModel
class PolicyNoticeViewModel @Inject constructor(
    authRepository: AuthRepository,
    private val photoRepository: ProfilePhotoRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {
    private val isPostponed = MutableStateFlow(false)

    /** `null` quando não há o que avisar. */
    val notice: StateFlow<PolicyNotice?> = combine(
        authRepository.account,
        preferencesRepository.seenPolicyVersion,
        photoRepository.photo,
        isPostponed,
    ) { account, seen, photo, postponed ->
        val isDue = account != null && seen != PrivacyPolicy.CURRENT_VERSION && !postponed
        if (isDue) PolicyNotice(hasPhoto = photo != null) else null
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onUnderstood() {
        viewModelScope.launch { markSeen() }
    }

    /** A foto sai antes de a resposta liberar o envio: ela nunca chega à conta. */
    fun onRemovePhoto() {
        viewModelScope.launch {
            photoRepository.remove()
            markSeen()
        }
    }

    fun onPostpone() {
        isPostponed.value = true
    }

    private suspend fun markSeen() = preferencesRepository.setSeenPolicyVersion(PrivacyPolicy.CURRENT_VERSION)
}
