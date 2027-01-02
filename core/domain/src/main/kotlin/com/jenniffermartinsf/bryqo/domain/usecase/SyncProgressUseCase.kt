package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.domain.auth.AuthRepository
import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeProgress
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.practice.MasteryRules
import com.jenniffermartinsf.bryqo.domain.profile.ProfilePhotoRepository
import com.jenniffermartinsf.bryqo.domain.repository.CloudBackup
import com.jenniffermartinsf.bryqo.domain.repository.CloudLoadResult
import com.jenniffermartinsf.bryqo.domain.repository.PracticeRepository
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import com.jenniffermartinsf.bryqo.domain.review.ReviewState
import com.jenniffermartinsf.bryqo.domain.sync.ProgressMerge
import com.jenniffermartinsf.bryqo.domain.sync.ReviewMerge
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Junta o progresso do aparelho com o backup da conta conectada, na abertura, ao voltar para o
 * primeiro plano e ao entrar. O aparelho é a fonte da verdade; a nuvem é o backup.
 *
 * - Mesma conta (ou progresso que ainda não tem dono): os dois lados se somam pelo [ProgressMerge].
 * - Outra conta: o progresso de quem saiu não entra na conta nova. Vale o da nuvem, ou um começo
 *   do zero se a conta nova ainda não tem backup; as revisões, a firmeza e os desafios seguem a mesma regra.
 *   A foto de quem saiu é apagada do aparelho.
 * - Nuvem indisponível: nada muda e nada é gravado, até a próxima tentativa.
 */
class SyncProgressUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val progressRepository: ProgressRepository,
    private val reviewRepository: ReviewRepository,
    private val practiceRepository: PracticeRepository,
    private val preferencesRepository: PreferencesRepository,
    private val photoRepository: ProfilePhotoRepository,
    private val syncPhoto: SyncProfilePhotoUseCase,
    private val cloudBackup: CloudBackup,
    private val clock: Clock,
) {
    suspend operator fun invoke(): SyncResult {
        val uid = authRepository.account.first()?.uid ?: return SyncResult.SIGNED_OUT
        val result = cloudAccountMutex.withLock { sync(uid) }
        // Fora da trava: este envio espera o servidor e não pode segurar a exclusão da conta.
        if (result == SyncResult.SYNCED) syncPhoto.upload(uid)
        return result
    }

    private suspend fun sync(uid: String): SyncResult {
        val owner = preferencesRepository.syncedAccountId.first()
        val sameOwner = owner == null || owner == uid
        val today = LocalDate.now(clock)

        var photoRevision = photoRepository.copy().revision
        val remote = cloudBackup.load()
        val reconciled = when (remote) {
            CloudLoadResult.Unavailable -> return SyncResult.UNAVAILABLE
            is CloudLoadResult.Found -> progressRepository.update { local ->
                if (sameOwner) {
                    ProgressMerge.merge(local, remote.state, today)
                } else {
                    // Da nuvem vem tudo; o nome de quem saiu só fica se a conta nova não tiver um.
                    ProgressMerge.merge(UserState(), remote.state, today)
                        .copy(profile = remote.state.profile ?: local.profile)
                }
            }
            CloudLoadResult.NotFound -> progressRepository.update { local ->
                if (sameOwner) local else UserState(profile = local.profile, progress = UserProgress())
            }
        }
        if (!sameOwner) {
            reviewRepository.deleteAll()
            practiceRepository.deleteAll()
            photoRepository.erase()
            photoRevision = photoRepository.copy().revision
        }
        val found = remote as? CloudLoadResult.Found
        val reviews = mergeReviews(found?.reviews.orEmpty())
        val mastery = MasteryRules.merge(practiceRepository.mastery.first(), found?.mastery.orEmpty())
        practiceRepository.setMastery(mastery)
        val solved = mergeSolvedChallenges(found?.solvedChallengeIds.orEmpty())
        cloudBackup.saveReconciled(reconciled, reviews, mastery, solved)
        syncPhoto.reconcile(found?.photo, uid, photoRevision)
        preferencesRepository.setSyncedAccountId(uid)
        return SyncResult.SYNCED
    }

    /** Um desafio resolvido em qualquer aparelho está resolvido; o XP dele já veio junto com o progresso. */
    private suspend fun mergeSolvedChallenges(remote: Set<String>): Set<String> {
        val local = practiceRepository.challenges.first()
        val solved = local.values.filter(ChallengeProgress::isSolved).map { it.challengeId }.toSet()
        (remote - solved).forEach { id ->
            practiceRepository.saveChallenge(
                (local[id] ?: ChallengeProgress(id)).copy(failures = 0, solvedAt = clock.instant()),
            )
        }
        return solved + remote
    }

    private suspend fun mergeReviews(remote: List<ReviewState>): List<ReviewState> {
        val local = reviewRepository.reviews.first()
        val merged = ReviewMerge.merge(local, remote)
        // Só o que veio mais novo da nuvem muda no aparelho.
        (merged - local.toSet()).forEach { reviewRepository.upsert(it) }
        return merged
    }
}

/**
 * Abrir o app e voltar para ele quase juntos não rodam duas sincronizações ao mesmo tempo, e uma
 * sincronização no meio da exclusão da conta não recria o backup que acabou de ser apagado.
 */
internal val cloudAccountMutex = Mutex()

enum class SyncResult { SYNCED, UNAVAILABLE, SIGNED_OUT }
