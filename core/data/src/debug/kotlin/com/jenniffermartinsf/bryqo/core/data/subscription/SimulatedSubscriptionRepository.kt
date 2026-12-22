package com.jenniffermartinsf.bryqo.core.data.subscription

import android.app.AlertDialog
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.jenniffermartinsf.bryqo.core.data.cloud.ForegroundActivity
import com.jenniffermartinsf.bryqo.core.data.di.ApplicationScope
import com.jenniffermartinsf.bryqo.domain.subscription.PlanPeriod
import com.jenniffermartinsf.bryqo.domain.subscription.Price
import com.jenniffermartinsf.bryqo.domain.subscription.PurchaseResult
import com.jenniffermartinsf.bryqo.domain.subscription.RestoreResult
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionPlan
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionPlans
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionRepository
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionStatus
import java.math.BigDecimal
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

/**
 * Loja de mentira das versões de desenvolvimento: nenhum dinheiro é cobrado. Cada ação pergunta o
 * que simular, para percorrer todos os estados sem depender do Google Play.
 */
@Singleton
class SimulatedSubscriptionRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val foregroundActivity: ForegroundActivity,
    private val clock: Clock,
    @ApplicationScope private val scope: CoroutineScope,
) : SubscriptionRepository {
    override val status: Flow<SubscriptionStatus> = dataStore.data.map(::readStatus).distinctUntilChanged()

    init {
        // O app foi fechado durante a confirmação: ela termina na próxima abertura.
        scope.launch { if (status.first() == SubscriptionStatus.Pending) confirmPending() }
    }

    override suspend fun loadPlans(): SubscriptionPlans? {
        delay(LOADING_MILLIS)
        return SubscriptionPlans(
            annual = SubscriptionPlan(PlanPeriod.ANNUAL, Price(BigDecimal("99.90"), "BRL")),
            monthly = SubscriptionPlan(PlanPeriod.MONTHLY, Price(BigDecimal("19.90"), "BRL")),
        )
    }

    override suspend fun purchase(period: PlanPeriod): PurchaseResult =
        when (ask("Compra simulada", listOf("Aprovar", "Deixar pendente", "Recusar"))) {
            0 -> {
                activate(period)
                PurchaseResult.PURCHASED
            }
            1 -> {
                dataStore.edit {
                    it[PERIOD] = period.name
                    it[PENDING] = true
                }
                scope.launch { confirmPending() }
                PurchaseResult.PENDING
            }
            2 -> PurchaseResult.FAILED
            else -> PurchaseResult.CANCELLED
        }

    override suspend fun restore(): RestoreResult =
        when (ask("Restaurar (simulado)", listOf("Há uma assinatura anual", "Não há assinatura", "Falhar"))) {
            0 -> {
                activate(PlanPeriod.ANNUAL)
                RestoreResult.RESTORED
            }
            1 -> RestoreResult.NOTHING_TO_RESTORE
            else -> RestoreResult.FAILED
        }

    override fun openManagement() {
        scope.launch {
            when (ask("Assinatura simulada", listOf("Cancelar a renovação", "Vencer agora"))) {
                0 -> dataStore.edit { it[WILL_RENEW] = false }
                1 -> dataStore.edit {
                    it[WILL_RENEW] = false
                    it[UNTIL] = LocalDate.now(clock).minusDays(1).toEpochDay()
                }
            }
        }
    }

    private suspend fun confirmPending() {
        delay(PENDING_MILLIS)
        val period = dataStore.data.first()[PERIOD] ?: return
        activate(PlanPeriod.valueOf(period))
    }

    private suspend fun activate(period: PlanPeriod) {
        dataStore.edit {
            it[PERIOD] = period.name
            it[PENDING] = false
            it[WILL_RENEW] = true
            it[UNTIL] = LocalDate.now(clock).plusMonths(period.months.toLong()).toEpochDay()
        }
    }

    private fun readStatus(preferences: Preferences): SubscriptionStatus {
        if (preferences[PENDING] == true) return SubscriptionStatus.Pending
        val period = preferences[PERIOD]?.let(PlanPeriod::valueOf) ?: return SubscriptionStatus.Inactive()
        val willRenew = preferences[WILL_RENEW] ?: true
        val today = LocalDate.now(clock)
        var until = LocalDate.ofEpochDay(preferences[UNTIL] ?: return SubscriptionStatus.Inactive())
        if (until < today && !willRenew) return SubscriptionStatus.Inactive(expired = true)
        while (until < today) until = until.plusMonths(period.months.toLong())
        return SubscriptionStatus.Active(period, until, willRenew)
    }

    /** O índice escolhido, ou `null` se a pessoa fechou a janela. */
    private suspend fun ask(title: String, options: List<String>): Int? = withContext(Dispatchers.Main) {
        val activity = foregroundActivity.activity ?: return@withContext null
        suspendCancellableCoroutine { continuation ->
            val dialog = AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(title)
                .setItems(options.toTypedArray()) { _, index -> if (continuation.isActive) continuation.resume(index) }
                .setNegativeButton("Fechar", null)
                .setOnDismissListener { if (continuation.isActive) continuation.resume(null) }
                .show()
            continuation.invokeOnCancellation { dialog.dismiss() }
        }
    }

    private companion object {
        const val LOADING_MILLIS = 600L
        const val PENDING_MILLIS = 10_000L
        val PERIOD = stringPreferencesKey("simulated_subscription_period")
        val UNTIL = longPreferencesKey("simulated_subscription_until")
        val WILL_RENEW = booleanPreferencesKey("simulated_subscription_will_renew")
        val PENDING = booleanPreferencesKey("simulated_subscription_pending")
    }
}
