package com.jenniffermartinsf.bryqo.domain.subscription

import kotlinx.coroutines.flow.Flow

/** A assinatura do Bryqo. As telas não sabem qual loja está por trás. */
interface SubscriptionRepository {
    /** Só emite quando a situação é conhecida; sem internet, vale a última. */
    val status: Flow<SubscriptionStatus>

    /** Os planos com o preço da loja, ou `null` se ela não respondeu. */
    suspend fun loadPlans(): SubscriptionPlans?

    /** Abre a compra da loja. Quem libera o app é o [status], não a resposta. */
    suspend fun purchase(period: PlanPeriod): PurchaseResult

    suspend fun restore(): RestoreResult

    /** Abre a tela da loja em que a pessoa muda ou cancela a assinatura. */
    fun openManagement()
}

enum class PurchaseResult { PURCHASED, PENDING, CANCELLED, FAILED }

enum class RestoreResult { RESTORED, NOTHING_TO_RESTORE, FAILED }
