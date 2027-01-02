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
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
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

    private val _deleteStatus = MutableStateFlow(DeleteStatus.IDLE)
    val deleteStatus: StateFlow<DeleteStatus> = _deleteStatus.asStateFlow()

    /** Com [password] `null`, a confirmação é pela conta Google. O app volta sozinho para o começo. */
    fun deleteAccount(password: String?) {
        if (_deleteStatus.value == DeleteStatus.DELETING) return
        _deleteStatus.value = DeleteStatus.DELETING
        viewModelScope.launch { _deleteStatus.value = deleteAccountUseCase(password).toDeleteStatus() }
    }

    /** Fechou a confirmação ou voltou a digitar: o erro anterior não vale mais. */
    fun clearDeleteError() {
        if (_deleteStatus.value != DeleteStatus.DELETING) _deleteStatus.value = DeleteStatus.IDLE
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

/** Exclusão da conta. [NOT_CONFIRMED]: senha errada ou outra conta Google. */
enum class DeleteStatus { IDLE, DELETING, NOT_CONFIRMED, TOO_MANY, NETWORK, ERROR }

private fun AuthResult.toDeleteStatus(): DeleteStatus = when (this) {
    AuthResult.Success -> DeleteStatus.IDLE
    is AuthResult.Failure -> when (error) {
        AuthError.INVALID_CREDENTIALS -> DeleteStatus.NOT_CONFIRMED
        AuthError.TOO_MANY_REQUESTS -> DeleteStatus.TOO_MANY
        AuthError.NETWORK -> DeleteStatus.NETWORK
        // Fechou a janela do Google: nada a explicar.
        AuthError.CANCELLED -> DeleteStatus.IDLE
        else -> DeleteStatus.ERROR
    }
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
