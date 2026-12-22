package com.jenniffermartinsf.bryqo.core.data.subscription

import com.jenniffermartinsf.bryqo.domain.subscription.PlanPeriod
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionStatus
import com.superwall.sdk.models.customer.SubscriptionTransaction
import com.superwall.sdk.models.entitlements.Entitlement
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date

/**
 * Uma assinatura do Google Play para cada plano. Dois planos dentro da mesma assinatura não
 * serviriam: ao consultar uma compra, o Google só informa a assinatura, e não daria para saber se
 * a pessoa tem o anual ou o mensal.
 */
private val PlanPeriod.subscriptionId: String
    get() = when (this) {
        PlanPeriod.ANNUAL -> "bryqo_anual"
        PlanPeriod.MONTHLY -> "bryqo_mensal"
    }

private val PlanPeriod.basePlanId: String
    get() = when (this) {
        PlanPeriod.ANNUAL -> "anual"
        PlanPeriod.MONTHLY -> "mensal"
    }

/** `sw-none` compra o plano pelo preço cheio, o mesmo que a tela mostra, sem oferta escondida. */
internal val PlanPeriod.productId: String get() = "$subscriptionId:$basePlanId:sw-none"

/** Aceita o id completo ou só o da assinatura, que é o que o Google devolve em outro aparelho. */
internal fun planPeriodOf(productId: String): PlanPeriod? =
    PlanPeriod.entries.firstOrNull { it.subscriptionId == productId.substringBefore(':') }

/** Junta o que a pessoa pode usar ([entitlements]) com o que ela comprou ([subscriptions]). */
internal fun activeStatus(
    entitlements: Set<Entitlement>,
    subscriptions: List<SubscriptionTransaction>,
    today: LocalDate,
    zone: ZoneId,
): SubscriptionStatus.Active {
    val purchase = subscriptions
        .filter { it.isActive && planPeriodOf(it.productId) != null }
        .maxByOrNull { it.purchaseDate }
    val end = purchase?.expirationDate ?: entitlements.mapNotNull { it.expiresAt }.maxOrNull()
    return SubscriptionStatus.Active(
        period = purchase?.let { planPeriodOf(it.productId) },
        // Sem internet, a data guardada pode já ter passado: melhor nenhuma do que uma errada.
        until = end?.toLocalDate(zone)?.takeIf { it >= today },
        willRenew = purchase?.willRenew ?: false,
    )
}

private fun Date.toLocalDate(zone: ZoneId): LocalDate = toInstant().atZone(zone).toLocalDate()
