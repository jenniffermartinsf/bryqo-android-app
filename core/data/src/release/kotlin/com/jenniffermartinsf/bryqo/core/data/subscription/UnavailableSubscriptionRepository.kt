package com.jenniffermartinsf.bryqo.core.data.subscription

import com.jenniffermartinsf.bryqo.domain.subscription.PlanPeriod
import com.jenniffermartinsf.bryqo.domain.subscription.PurchaseResult
import com.jenniffermartinsf.bryqo.domain.subscription.RestoreResult
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionPlans
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionRepository
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionStatus
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Enquanto a cobrança real não existe, a versão de loja compila, mas não vende nem libera o app: a
 * loja simulada nunca pode chegar a quem usa de verdade.
 */
class UnavailableSubscriptionRepository @Inject constructor() : SubscriptionRepository {
    override val status: Flow<SubscriptionStatus> = flowOf(SubscriptionStatus.Inactive())

    override suspend fun loadPlans(): SubscriptionPlans? = null

    override suspend fun purchase(period: PlanPeriod) = PurchaseResult.FAILED

    override suspend fun restore() = RestoreResult.FAILED

    override fun openManagement() = Unit
}
