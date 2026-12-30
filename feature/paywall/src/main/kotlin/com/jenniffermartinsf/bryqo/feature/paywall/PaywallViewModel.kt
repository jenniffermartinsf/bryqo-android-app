package com.jenniffermartinsf.bryqo.feature.paywall

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.analytics.UsageAnalytics
import com.jenniffermartinsf.bryqo.domain.auth.AuthRepository
import com.jenniffermartinsf.bryqo.domain.model.LearningGoal
import com.jenniffermartinsf.bryqo.domain.model.LearningObstacle
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.subscription.PlanPeriod
import com.jenniffermartinsf.bryqo.domain.subscription.PurchaseResult
import com.jenniffermartinsf.bryqo.domain.subscription.RestoreResult
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionPlans
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionRepository
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class PaywallViewModel @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository,
    progressRepository: ProgressRepository,
    preferencesRepository: PreferencesRepository,
    contentRepository: ContentRepository,
    authRepository: AuthRepository,
    analytics: UsageAnalytics,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    /** O que só esta tela sabe; o resto vem dos repositórios. */
    private data class Offer(
        val plans: PlansUi = PlansUi.Loading,
        val selected: PlanPeriod,
        val isBusy: Boolean = false,
        val message: PaywallMessage? = null,
    )

    private val offer = MutableStateFlow(
        Offer(
            selected = PlanPeriod.entries.firstOrNull { it.name == savedStateHandle.get<String>(KEY_SELECTED) }
                ?: PlanPeriod.ANNUAL,
        ),
    )

    val uiState: StateFlow<PaywallUiState?> = combine(
        offer,
        subscriptionRepository.status,
        progressRepository.userState,
        combine(preferencesRepository.learningObstacle, contentRepository.units, ::Pair),
        authRepository.account,
    ) { offer, status, user, (obstacle, units), account ->
        PaywallUiState(
            name = user.profile?.displayName.orEmpty(),
            goal = LearningGoal.entries.firstOrNull { it.key == user.profile?.goal },
            benefits = PaywallBenefit.orderFor(obstacle),
            trackCount = units.distinctBy { it.track.id }.size,
            unitCount = units.size,
            lessonCount = units.sumOf { it.lessons.size },
            completedLessons = user.progress.completedLessonIds.size,
            streakDays = user.progress.streakDays,
            status = status,
            plans = offer.plans,
            selected = offer.selected,
            isBusy = offer.isBusy,
            message = offer.message,
            isSignedIn = account != null,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        analytics.paywallViewed()
        loadPlans()
    }

    fun loadPlans() {
        offer.update { it.copy(plans = PlansUi.Loading) }
        viewModelScope.launch {
            val plans = subscriptionRepository.loadPlans()
            offer.update { it.copy(plans = if (plans == null) PlansUi.Unavailable else PlansUi.Ready(plans)) }
        }
    }

    fun onSelect(period: PlanPeriod) {
        savedStateHandle[KEY_SELECTED] = period.name
        offer.update { it.copy(selected = period) }
    }

    fun onSubscribe() {
        if (uiState.value?.canSubscribe != true) return
        runStoreAction {
            when (subscriptionRepository.purchase(offer.value.selected)) {
                PurchaseResult.FAILED -> PaywallMessage.PURCHASE_FAILED
                // Comprada ou pendente, o estado da assinatura já conta a história; desistir não é erro.
                PurchaseResult.PURCHASED, PurchaseResult.PENDING, PurchaseResult.CANCELLED -> null
            }
        }
    }

    fun onRestore() = runStoreAction {
        when (subscriptionRepository.restore()) {
            RestoreResult.RESTORED -> null
            RestoreResult.NOTHING_TO_RESTORE -> PaywallMessage.NOTHING_TO_RESTORE
            RestoreResult.FAILED -> PaywallMessage.RESTORE_FAILED
        }
    }

    /** Uma conversa com a loja por vez: toques repetidos não abrem duas compras. */
    private fun runStoreAction(action: suspend () -> PaywallMessage?) {
        if (offer.value.isBusy) return
        offer.update { it.copy(isBusy = true, message = null) }
        viewModelScope.launch {
            val message = action()
            offer.update { it.copy(isBusy = false, message = message) }
        }
    }

    private companion object {
        const val KEY_SELECTED = "selected"
    }
}

sealed interface PlansUi {
    data object Loading : PlansUi

    data object Unavailable : PlansUi

    data class Ready(val plans: SubscriptionPlans) : PlansUi
}

enum class PaywallMessage { PURCHASE_FAILED, NOTHING_TO_RESTORE, RESTORE_FAILED }

enum class PaywallBenefit {
    CHALLENGES,
    DAILY_TRAINING,
    FUNDAMENTALS,
    REVIEWS,
    ;

    companion object {
        /** Três bastam para decidir. O primeiro responde ao que travou a pessoa. */
        private const val SHOWN = 3

        fun orderFor(obstacle: LearningObstacle?): List<PaywallBenefit> {
            val first = when (obstacle) {
                LearningObstacle.KEEPS_STOPPING -> DAILY_TRAINING
                LearningObstacle.FORGETS -> REVIEWS
                LearningObstacle.NOT_STARTED -> FUNDAMENTALS
                LearningObstacle.CANT_DO_ALONE, null -> CHALLENGES
            }
            return (listOf(first) + (entries - first)).take(SHOWN)
        }
    }
}

data class PaywallUiState(
    val name: String,
    val goal: LearningGoal?,
    val benefits: List<PaywallBenefit>,
    val trackCount: Int,
    val unitCount: Int,
    val lessonCount: Int,
    val completedLessons: Int,
    val streakDays: Int,
    val status: SubscriptionStatus,
    val plans: PlansUi,
    val selected: PlanPeriod,
    val isBusy: Boolean,
    val message: PaywallMessage?,
    val isSignedIn: Boolean,
) {
    val isPending: Boolean get() = status == SubscriptionStatus.Pending
    val isExpired: Boolean get() = status == SubscriptionStatus.Inactive(expired = true)
    val canSubscribe: Boolean get() = plans is PlansUi.Ready && !isBusy && !isPending && !status.isActive
}
