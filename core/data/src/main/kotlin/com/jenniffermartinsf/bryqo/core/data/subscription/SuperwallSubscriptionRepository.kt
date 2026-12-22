package com.jenniffermartinsf.bryqo.core.data.subscription

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import com.jenniffermartinsf.bryqo.core.data.cloud.ForegroundActivity
import com.jenniffermartinsf.bryqo.core.data.di.ApplicationScope
import com.jenniffermartinsf.bryqo.domain.age.AgeCheck
import com.jenniffermartinsf.bryqo.domain.auth.AuthRepository
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import com.jenniffermartinsf.bryqo.domain.subscription.PlanPeriod
import com.jenniffermartinsf.bryqo.domain.subscription.Price
import com.jenniffermartinsf.bryqo.domain.subscription.PurchaseResult
import com.jenniffermartinsf.bryqo.domain.subscription.RestoreResult
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionPlan
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionPlans
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionRepository
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionStatus
import com.superwall.sdk.Superwall
import com.superwall.sdk.config.options.AdConsent
import com.superwall.sdk.config.options.AdConsentStatus
import com.superwall.sdk.config.options.EventTrackingBehavior
import com.superwall.sdk.config.options.SuperwallOptions
import com.superwall.sdk.delegate.PurchaseResult as StorePurchaseResult
import com.superwall.sdk.delegate.RestorationResult
import com.superwall.sdk.identity.identify
import com.superwall.sdk.misc.ActivityProvider
import com.superwall.sdk.models.entitlements.SubscriptionStatus as StoreStatus
import com.superwall.sdk.store.abstractions.product.StoreProduct
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Assinatura pelo Google Play, com a Superwall conferindo as compras e os acessos liberados no
 * painel dela. A tela de preço é a do próprio app: nenhuma tela da Superwall é aberta.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class SuperwallSubscriptionRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    @param:SuperwallPublicKey private val publicKey: String,
    private val dataStore: DataStore<Preferences>,
    private val foregroundActivity: ForegroundActivity,
    private val authRepository: AuthRepository,
    private val preferencesRepository: PreferencesRepository,
    private val clock: Clock,
    @ApplicationScope private val scope: CoroutineScope,
) : SubscriptionRepository {
    /** A Superwall recebe dados do aparelho assim que liga: só depois de a pessoa dizer que é maior de idade. */
    private val superwall: Deferred<Superwall> = scope.async {
        preferencesRepository.ageCheck.first { it == AgeCheck.ADULT }
        withContext(Dispatchers.Main.immediate) { start() }
    }

    init {
        scope.launch { followAccount(superwall.await()) }
        scope.launch { rememberAccess(superwall.await()) }
    }

    private fun start(): Superwall {
        Superwall.configure(
            applicationContext = context.applicationContext as Application,
            apiKey = publicKey,
            options = SuperwallOptions {
                // Só o necessário para conferir compras e listar a pessoa no painel. Nada para anúncios.
                eventTrackingBehavior = EventTrackingBehavior.SUPERWALL_ONLY
                adConsent = AdConsent.Custom(AdConsentStatus.Denied, AdConsentStatus.Denied)
                paywalls.shouldPreload = false
            },
            activityProvider = object : ActivityProvider {
                override fun getCurrentActivity(): Activity? = foregroundActivity.activity
            },
        )
        return Superwall.instance
    }

    /**
     * Na primeira abertura a situação leva um instante para chegar, e sem internet pode não chegar:
     * depois de um tempo o app segue como não assinante, e muda sozinho se a resposta vier.
     */
    private fun storeStatus(superwall: Superwall): Flow<StoreStatus> =
        superwall.subscriptionStatus.transformLatest { status ->
            if (status is StoreStatus.Unknown) {
                delay(FIRST_ANSWER_TIMEOUT)
                emit(StoreStatus.Inactive)
            } else {
                emit(status)
            }
        }

    override val status: Flow<SubscriptionStatus> = preferencesRepository.ageCheck.flatMapLatest { age ->
        if (age ==
            AgeCheck.ADULT
        ) {
            knownStatus(superwall.await())
        } else {
            flowOf(SubscriptionStatus.Inactive(expired = false))
        }
    }.distinctUntilChanged()

    private fun knownStatus(superwall: Superwall): Flow<SubscriptionStatus> =
        combine(storeStatus(superwall), superwall.customerInfo, dataStore.data) { status, customer, preferences ->
            when {
                status is StoreStatus.Active ->
                    activeStatus(status.entitlements, customer.subscriptions, LocalDate.now(clock), clock.zone)
                isPending(preferences) -> SubscriptionStatus.Pending
                else -> SubscriptionStatus.Inactive(expired = preferences[HAD_ACCESS] == true)
            }
        }

    override suspend fun loadPlans(): SubscriptionPlans? {
        val products = superwall.await().getProducts(PlanPeriod.ANNUAL.productId, PlanPeriod.MONTHLY.productId)
            .getOrNull()
            ?: return null
        return SubscriptionPlans(
            annual = products[PlanPeriod.ANNUAL.productId]?.toPlan(PlanPeriod.ANNUAL) ?: return null,
            monthly = products[PlanPeriod.MONTHLY.productId]?.toPlan(PlanPeriod.MONTHLY) ?: return null,
        )
    }

    override suspend fun purchase(period: PlanPeriod): PurchaseResult =
        when (superwall.await().purchase(period.productId).getOrNull()) {
            is StorePurchaseResult.Purchased -> PurchaseResult.PURCHASED
            is StorePurchaseResult.Pending -> {
                dataStore.edit { it[PENDING_SINCE] = clock.millis() }
                PurchaseResult.PENDING
            }
            is StorePurchaseResult.Cancelled -> PurchaseResult.CANCELLED
            is StorePurchaseResult.Failed, null -> PurchaseResult.FAILED
        }

    /** Também desfaz uma espera de pagamento que o Google recusou, para a pessoa poder tentar de novo. */
    override suspend fun restore(): RestoreResult {
        val superwall = superwall.await()
        if (superwall.restorePurchases().getOrNull() !is RestorationResult.Restored) return RestoreResult.FAILED
        dataStore.edit { it.remove(PENDING_SINCE) }
        // "Restored" só quer dizer que a consulta deu certo, não que havia assinatura.
        return if (storeStatus(superwall).first() is StoreStatus.Active) {
            RestoreResult.RESTORED
        } else {
            RestoreResult.NOTHING_TO_RESTORE
        }
    }

    override fun openManagement() {
        val page = "https://play.google.com/store/account/subscriptions?package=${context.packageName}".toUri()
        // Sem Google Play nem navegador não há o que abrir: melhor nada do que fechar o app.
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, page).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    /** O acesso liberado no painel vale para a conta do Bryqo, então a Superwall precisa saber qual é. */
    private suspend fun followAccount(superwall: Superwall) {
        authRepository.account.map { it?.uid }.distinctUntilChanged().collect { uid ->
            when {
                uid != null -> superwall.identify(uid)
                superwall.isLoggedIn -> superwall.reset()
            }
        }
    }

    /** Guarda que houve acesso: o Google não conta que uma assinatura existiu depois que ela vence. */
    private suspend fun rememberAccess(superwall: Superwall) {
        superwall.subscriptionStatus.collect { status ->
            if (status is StoreStatus.Active) {
                dataStore.edit {
                    it[HAD_ACCESS] = true
                    it.remove(PENDING_SINCE)
                }
            }
        }
    }

    private fun isPending(preferences: Preferences): Boolean {
        val since = preferences[PENDING_SINCE] ?: return false
        return clock.millis() - since < PENDING_LIMIT.inWholeMilliseconds
    }

    private fun StoreProduct.toPlan(period: PlanPeriod): SubscriptionPlan? =
        currencyCode?.let { SubscriptionPlan(period, Price(price, it)) }

    private companion object {
        val FIRST_ANSWER_TIMEOUT = 4.seconds
        val PENDING_LIMIT = 3.days
        val HAD_ACCESS = booleanPreferencesKey("subscription_had_access")
        val PENDING_SINCE = longPreferencesKey("subscription_pending_since")
    }
}
