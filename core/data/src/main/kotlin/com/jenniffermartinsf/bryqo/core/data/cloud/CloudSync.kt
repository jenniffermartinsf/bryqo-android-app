package com.jenniffermartinsf.bryqo.core.data.cloud

import com.jenniffermartinsf.bryqo.domain.auth.AuthRepository
import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeProgress
import com.jenniffermartinsf.bryqo.domain.profile.ProfilePhotoRepository
import com.jenniffermartinsf.bryqo.domain.repository.CloudBackup
import com.jenniffermartinsf.bryqo.domain.repository.PracticeRepository
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import com.jenniffermartinsf.bryqo.domain.usecase.SyncProfilePhotoUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.SyncProgressUseCase
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Mantém a nuvem em dia enquanto o app roda: sincroniza quando uma conta entra e espelha cada
 * mudança do progresso (lição, revisão, nome, corações). O espelho só grava depois da
 * sincronização, quem garante é o [CloudBackup].
 */
@Singleton
class CloudSync @Inject constructor(
    private val authRepository: AuthRepository,
    private val progressRepository: ProgressRepository,
    private val reviewRepository: ReviewRepository,
    private val practiceRepository: PracticeRepository,
    private val photoRepository: ProfilePhotoRepository,
    private val preferencesRepository: PreferencesRepository,
    private val cloudBackup: CloudBackup,
    private val syncProgress: SyncProgressUseCase,
    private val syncPhoto: SyncProfilePhotoUseCase,
) {
    @OptIn(FlowPreview::class)
    fun start(scope: CoroutineScope) {
        scope.launch {
            authRepository.account.map { it?.uid }.distinctUntilChanged().filterNotNull().collect { syncProgress() }
        }
        scope.launch {
            progressRepository.userState
                .drop(1)
                // Uma lição muda o progresso várias vezes seguidas: uma gravação basta.
                .debounce(MIRROR_DELAY_MILLIS)
                .collect { cloudBackup.save(it) }
        }
        scope.launch {
            reviewRepository.reviews.drop(1).debounce(MIRROR_DELAY_MILLIS).collect { cloudBackup.saveReviews(it) }
        }
        scope.launch {
            practiceRepository.mastery.distinctUntilChanged().drop(1).debounce(MIRROR_DELAY_MILLIS)
                .collect { cloudBackup.saveMastery(it) }
        }
        scope.launch {
            practiceRepository.challenges
                .map { all -> all.values.filter(ChallengeProgress::isSolved).map { it.challengeId }.toSet() }
                .distinctUntilChanged().drop(1).debounce(MIRROR_DELAY_MILLIS)
                .collect { cloudBackup.saveSolvedChallenges(it) }
        }
        scope.launch {
            // A resposta ao aviso da política também libera o envio. Uma foto nova não espera o da anterior.
            combine(photoRepository.photo, preferencesRepository.seenPolicyVersion, ::Pair).drop(1).collectLatest {
                authRepository.account.first()?.let { syncPhoto.upload(it.uid) }
            }
        }
    }

    private companion object {
        const val MIRROR_DELAY_MILLIS = 1_500L
    }
}
