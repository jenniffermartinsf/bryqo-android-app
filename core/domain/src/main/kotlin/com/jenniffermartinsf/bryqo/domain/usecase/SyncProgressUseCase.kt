package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.domain.auth.AuthRepository
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.repository.CloudBackup
import com.jenniffermartinsf.bryqo.domain.repository.CloudLoadResult
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import com.jenniffermartinsf.bryqo.domain.sync.ProgressMerge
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
 *   do zero se a conta nova ainda não tem backup; as revisões agendadas também recomeçam.
 * - Nuvem indisponível: nada muda e nada é gravado, até a próxima tentativa.
 */
class SyncProgressUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val progressRepository: ProgressRepository,
    private val reviewRepository: ReviewRepository,
    private val preferencesRepository: PreferencesRepository,
    private val cloudBackup: CloudBackup,
    private val clock: Clock,
) {
    suspend operator fun invoke(): SyncResult = mutex.withLock {
        val uid = authRepository.account.first()?.uid ?: return SyncResult.SIGNED_OUT
        val owner = preferencesRepository.syncedAccountId.first()
        val sameOwner = owner == null || owner == uid
        val today = LocalDate.now(clock)

        val reconciled = when (val remote = cloudBackup.load()) {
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
        if (!sameOwner) reviewRepository.deleteAll()
        cloudBackup.saveReconciled(reconciled)
        preferencesRepository.setSyncedAccountId(uid)
        SyncResult.SYNCED
    }

    private companion object {
        /** Abrir o app e voltar para ele quase juntos não rodam duas sincronizações ao mesmo tempo. */
        val mutex = Mutex()
    }
}

enum class SyncResult { SYNCED, UNAVAILABLE, SIGNED_OUT }
