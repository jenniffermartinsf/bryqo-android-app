package com.jenniffermartinsf.bryqo.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.auth.Account
import com.jenniffermartinsf.bryqo.domain.auth.AuthError
import com.jenniffermartinsf.bryqo.domain.auth.AuthRepository
import com.jenniffermartinsf.bryqo.domain.auth.AuthResult
import com.jenniffermartinsf.bryqo.domain.gamification.DisplayName
import com.jenniffermartinsf.bryqo.domain.model.Level
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.profile.PersonalDataExporter
import com.jenniffermartinsf.bryqo.domain.profile.ProfilePhoto
import com.jenniffermartinsf.bryqo.domain.profile.ProfilePhotoRepository
import com.jenniffermartinsf.bryqo.domain.reminder.ReminderScheduler
import com.jenniffermartinsf.bryqo.domain.repository.CloudBackup
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionRepository
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionStatus
import com.jenniffermartinsf.bryqo.domain.usecase.DeleteAccountUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** A tela só desenha e repassa toques; as decisões (nome, foto, lembrete) ficam aqui. */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val progressRepository: ProgressRepository,
    private val reviewRepository: ReviewRepository,
    private val cloudBackup: CloudBackup,
    private val photoRepository: ProfilePhotoRepository,
    private val preferencesRepository: PreferencesRepository,
    private val reminderScheduler: ReminderScheduler,
    private val authRepository: AuthRepository,
    private val subscriptionRepository: SubscriptionRepository,
    private val deleteAccountUseCase: DeleteAccountUseCase,
    private val dataExporter: PersonalDataExporter,
    private val clock: Clock,
) : ViewModel() {
    private val photoStatus = MutableStateFlow(PhotoStatus.IDLE)
    private val reminderBlocked = MutableStateFlow(false)
    private val verificationStatus = MutableStateFlow(VerificationStatus.IDLE)

    init {
        // Abrir o Perfil confere se o e-mail foi confirmado desde a última vez.
        viewModelScope.launch { authRepository.refreshAccount() }
    }

    val uiState: StateFlow<ProfileUiState?> = combine(
        progressRepository.userState,
        authRepository.account,
        photoRepository.photo,
        preferencesRepository.dailyReminderEnabled,
        combine(photoStatus, reminderBlocked, verificationStatus, ::Triple),
    ) { user, account, photo, reminder, (status, blocked, verification) ->
        profileUiState(user, account, photo, status, reminder, blocked, clock).copy(verificationStatus = verification)
    }.combine(subscriptionRepository.status) { state, subscription ->
        state.copy(subscription = subscription as? SubscriptionStatus.Active)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Nome aparado e limitado como no onboarding. Um nome vazio não troca nada. */
    fun rename(name: String) {
        if (name.isBlank()) return
        val clean = DisplayName.sanitize(name)
        viewModelScope.launch {
            progressRepository.update { user ->
                user.profile?.let { user.copy(profile = it.copy(displayName = clean)) } ?: user
            }
        }
    }

    /** `null` quando a pessoa fecha o seletor sem escolher: não é erro. */
    fun onPhotoPicked(uri: String?) {
        if (uri == null || photoStatus.value == PhotoStatus.LOADING) return
        photoStatus.value = PhotoStatus.LOADING
        viewModelScope.launch {
            photoStatus.value = if (photoRepository.save(uri)) PhotoStatus.IDLE else PhotoStatus.ERROR
        }
    }

    /** Toques repetidos enquanto um envio está em andamento são ignorados. */
    fun resendVerification() {
        if (verificationStatus.value == VerificationStatus.SENDING) return
        verificationStatus.value = VerificationStatus.SENDING
        viewModelScope.launch {
            verificationStatus.value = when (val result = authRepository.sendEmailVerification()) {
                AuthResult.Success -> VerificationStatus.SENT
                is AuthResult.Failure ->
                    if (result.error ==
                        AuthError.TOO_MANY_REQUESTS
                    ) {
                        VerificationStatus.TOO_MANY
                    } else {
                        VerificationStatus.ERROR
                    }
            }
        }
    }

    /** Limpa a agenda no aparelho e na nuvem; lições e XP não mudam. */
    fun resetReviews() {
        viewModelScope.launch {
            reviewRepository.deleteAll()
            cloudBackup.deleteReviews()
        }
    }

    /** Trocar de plano e cancelar acontecem na loja, não aqui. */
    fun manageSubscription() = subscriptionRepository.openManagement()

    /** O app percebe a conta saindo e volta sozinho para o login. */
    fun signOut() {
        viewModelScope.launch { authRepository.signOut() }
    }

    private val _deletion = MutableStateFlow(AccountDeletion())
    val deletion: StateFlow<AccountDeletion> = _deletion.asStateFlow()
    private var confirmedAt: Instant? = null

    /** Primeiro passo de excluir a conta. Com [password] `null`, a confirmação é pela conta Google. */
    fun confirmIdentity(password: String?) {
        if (_deletion.value.isBusy) return
        _deletion.value = AccountDeletion(status = DeletionStatus.CONFIRMING)
        viewModelScope.launch {
            _deletion.value = when (val result = deleteAccountUseCase.confirmIdentity(password)) {
                AuthResult.Success -> {
                    confirmedAt = clock.instant()
                    AccountDeletion(isConfirmed = true)
                }
                is AuthResult.Failure -> AccountDeletion(status = result.error.toDeletionStatus())
            }
        }
    }

    /** Segundo passo, só com a confirmação recente. O app volta sozinho para o começo. */
    fun deleteAccount() {
        val current = _deletion.value
        if (current.isBusy || !current.isConfirmed) return
        if (confirmedAt?.plus(CONFIRMATION_VALIDITY)?.isAfter(clock.instant()) != true) {
            _deletion.value = AccountDeletion(status = DeletionStatus.EXPIRED)
            return
        }
        _deletion.value = current.copy(status = DeletionStatus.DELETING)
        viewModelScope.launch {
            _deletion.value = when (deleteAccountUseCase()) {
                AuthResult.Success -> AccountDeletion()
                is AuthResult.Failure -> current.copy(status = DeletionStatus.NOT_DELETED)
            }
        }
    }

    /** Voltou a digitar: o erro anterior não vale mais. */
    fun clearDeletionError() {
        if (!_deletion.value.isBusy) _deletion.update { it.copy(status = DeletionStatus.IDLE) }
    }

    /** Fechou a janela: na próxima vez, a confirmação começa do zero. */
    fun cancelDeletion() {
        if (_deletion.value.isBusy) return
        confirmedAt = null
        _deletion.value = AccountDeletion()
    }

    private val _exportStatus = MutableStateFlow(ExportStatus.IDLE)
    val exportStatus: StateFlow<ExportStatus> = _exportStatus.asStateFlow()

    /** A cópia reunida, só enquanto a pessoa escolhe onde salvar. */
    private var exportContent: String? = null

    fun gatherExport() {
        if (_exportStatus.value.isBusy) return
        _exportStatus.value = ExportStatus.GATHERING
        viewModelScope.launch {
            exportContent = dataExporter.gather()
            _exportStatus.value = if (exportContent == null) ExportStatus.NETWORK else ExportStatus.READY
        }
    }

    /** A janela de salvar abriu; `false` quando o aparelho não tem um app de arquivos para isso. */
    fun onExportPickerShown(opened: Boolean) {
        _exportStatus.value = if (opened) ExportStatus.CHOOSING else ExportStatus.ERROR
    }

    /** `null` quando a pessoa fecha a janela sem escolher onde salvar: não é erro. */
    fun saveExport(uri: String?) {
        if (uri == null) {
            exportContent = null
            _exportStatus.value = ExportStatus.IDLE
            return
        }
        _exportStatus.value = ExportStatus.SAVING
        viewModelScope.launch {
            // O sistema pode ter encerrado o app enquanto a pessoa escolhia a pasta: reúne outra vez.
            val content = exportContent ?: dataExporter.gather()
            exportContent = null
            _exportStatus.value = when {
                content == null -> ExportStatus.NETWORK
                dataExporter.save(uri, content) -> ExportStatus.SAVED
                else -> ExportStatus.ERROR
            }
        }
    }

    fun removePhoto() {
        photoStatus.value = PhotoStatus.IDLE
        viewModelScope.launch { photoRepository.remove() }
    }

    /** A tela pede a permissão de notificação antes de ligar; aqui chega só o resultado. */
    fun setReminderEnabled(enabled: Boolean) {
        reminderBlocked.value = false
        viewModelScope.launch {
            preferencesRepository.setDailyReminderEnabled(enabled)
            if (enabled) reminderScheduler.schedule() else reminderScheduler.cancel()
        }
    }

    /** Permissão negada: a opção continua desligada e a tela explica onde liberar. */
    fun onNotificationPermissionDenied() {
        reminderBlocked.value = true
        setReminderEnabledSilently(false)
    }

    private fun setReminderEnabledSilently(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDailyReminderEnabled(enabled)
            reminderScheduler.cancel()
        }
    }
}

enum class PhotoStatus { IDLE, LOADING, ERROR }

/** Reenvio do link de confirmação. [TOO_MANY]: o Firebase limita os envios seguidos. */
enum class VerificationStatus { IDLE, SENDING, SENT, TOO_MANY, ERROR }

/** A cópia dos dados que a pessoa pediu. [READY]: falta só escolher onde salvar. */
enum class ExportStatus {
    IDLE,
    GATHERING,
    READY,
    CHOOSING,
    SAVING,
    SAVED,
    NETWORK,
    ERROR,
    ;

    val isBusy: Boolean get() = this == GATHERING || this == READY || this == SAVING
}

/** Excluir a conta em dois passos: confirmar quem é e, só depois, segurar o botão. */
data class AccountDeletion(val isConfirmed: Boolean = false, val status: DeletionStatus = DeletionStatus.IDLE) {
    val isBusy: Boolean get() = status == DeletionStatus.CONFIRMING || status == DeletionStatus.DELETING
}

/**
 * [WRONG_IDENTITY]: senha errada ou outra conta Google. [EXPIRED]: a confirmação ficou velha.
 * [NOT_DELETED]: a pessoa foi confirmada, mas a conta continua ativa.
 */
enum class DeletionStatus {
    IDLE,
    CONFIRMING,
    WRONG_IDENTITY,
    TOO_MANY,
    NETWORK,
    ERROR,
    EXPIRED,
    DELETING,
    NOT_DELETED,
}

/** O Firebase aceita apagar o login até 5 minutos depois da confirmação; aqui sobra uma folga. */
private val CONFIRMATION_VALIDITY = Duration.ofMinutes(4)

private fun AuthError.toDeletionStatus(): DeletionStatus = when (this) {
    AuthError.INVALID_CREDENTIALS -> DeletionStatus.WRONG_IDENTITY
    AuthError.TOO_MANY_REQUESTS -> DeletionStatus.TOO_MANY
    AuthError.NETWORK -> DeletionStatus.NETWORK
    // Fechou a janela do Google: nada a explicar.
    AuthError.CANCELLED -> DeletionStatus.IDLE
    else -> DeletionStatus.ERROR
}

data class ProfileUiState(
    val displayName: String,
    /** Mês em que a conta foi criada; `null` antes do onboarding. */
    val memberSince: YearMonth?,
    val currentMonth: YearMonth,
    val level: Level,
    val xp: Int,
    val streakDays: Int,
    val completedLessons: Int,
    val account: Account?,
    val photo: ProfilePhoto?,
    val photoStatus: PhotoStatus,
    val reminderEnabled: Boolean,
    /** A pessoa negou a permissão de notificação. */
    val reminderBlocked: Boolean,
    val verificationStatus: VerificationStatus = VerificationStatus.IDLE,
    /** `null` sem assinatura ativa. */
    val subscription: SubscriptionStatus.Active? = null,
)

internal fun profileUiState(
    user: UserState,
    account: Account?,
    photo: ProfilePhoto?,
    photoStatus: PhotoStatus,
    reminderEnabled: Boolean,
    reminderBlocked: Boolean,
    clock: Clock,
): ProfileUiState {
    val progress = user.progress
    return ProfileUiState(
        displayName = user.profile?.displayName.orEmpty(),
        memberSince = user.profile?.accountCreatedAt?.let { YearMonth.from(it.atZone(clock.zone)) },
        currentMonth = YearMonth.now(clock),
        level = Level.forXp(progress.xp),
        xp = progress.xp,
        streakDays = progress.streakDays,
        completedLessons = progress.completedLessonIds.size,
        account = account,
        photo = photo,
        photoStatus = photoStatus,
        reminderEnabled = reminderEnabled,
        reminderBlocked = reminderBlocked,
    )
}
