package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.domain.age.AgeCheck
import com.jenniffermartinsf.bryqo.domain.auth.AuthError
import com.jenniffermartinsf.bryqo.domain.auth.AuthRepository
import com.jenniffermartinsf.bryqo.domain.auth.AuthResult
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.profile.ProfilePhotoRepository
import com.jenniffermartinsf.bryqo.domain.reminder.ReminderScheduler
import com.jenniffermartinsf.bryqo.domain.repository.CloudBackup
import com.jenniffermartinsf.bryqo.domain.repository.PracticeRepository
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import javax.inject.Inject
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Exclui a conta e tudo o que é dela, na ordem que não deixa sobras:
 *
 * 1. [confirmIdentity] confirma a pessoa, sem apagar nada se a senha estiver errada ou faltar internet;
 * 2. apaga o backup, enquanto ainda há uma conta com permissão para isso;
 * 3. apaga o login;
 * 4. limpa o aparelho: progresso, revisões, treinos, foto e lembrete.
 *
 * Se parar no 2 ou no 3, o progresso continua no aparelho e dá para tentar de novo.
 */
class DeleteAccountUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val cloudBackup: CloudBackup,
    private val progressRepository: ProgressRepository,
    private val reviewRepository: ReviewRepository,
    private val practiceRepository: PracticeRepository,
    private val photoRepository: ProfilePhotoRepository,
    private val preferencesRepository: PreferencesRepository,
    private val reminderScheduler: ReminderScheduler,
) {
    /** Com [password] `null`, a confirmação é pela conta Google. O Firebase só apaga o login pouco depois dela. */
    suspend fun confirmIdentity(password: String?): AuthResult = authRepository.reauthenticate(password)

    /** A tela some quando a conta sai: a limpeza precisa terminar mesmo sem ela. */
    suspend operator fun invoke(): AuthResult =
        withContext(NonCancellable) { cloudAccountMutex.withLock { deleteEverything() } }

    private suspend fun deleteEverything(): AuthResult {
        if (!cloudBackup.deleteAll()) return AuthResult.Failure(AuthError.NETWORK)
        val deleted = authRepository.deleteAccount()
        if (deleted is AuthResult.Success) {
            reminderScheduler.cancel()
            preferencesRepository.setDailyReminderEnabled(false)
            preferencesRepository.setReminderOffered(false)
            preferencesRepository.setSyncedAccountId(null)
            preferencesRepository.setLearningObstacle(null)
            // O próximo a usar o aparelho pode ser outra pessoa.
            preferencesRepository.setAgeCheck(AgeCheck.PENDING)
            reviewRepository.deleteAll()
            practiceRepository.deleteAll()
            photoRepository.remove()
            progressRepository.update { UserState() }
        }
        return deleted
    }
}
