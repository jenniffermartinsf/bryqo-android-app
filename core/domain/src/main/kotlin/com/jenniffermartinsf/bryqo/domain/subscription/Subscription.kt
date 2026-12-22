package com.jenniffermartinsf.bryqo.domain.subscription

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

sealed interface SubscriptionStatus {
    val isActive: Boolean get() = this is Active

    /** Nunca assinou ou, com [expired], assinou e o período acabou. */
    data class Inactive(val expired: Boolean = false) : SubscriptionStatus

    /** A loja ainda está confirmando o pagamento: não libera o app. */
    data object Pending : SubscriptionStatus

    /**
     * [until] é a próxima renovação ou, sem [willRenew], o último dia de acesso; `null` quando a
     * loja não informa a data. Sem [period], o acesso foi liberado sem compra.
     */
    data class Active(val period: PlanPeriod?, val until: LocalDate?, val willRenew: Boolean = true) :
        SubscriptionStatus {
        val isPurchase: Boolean get() = period != null
    }
}

enum class PlanPeriod(val months: Int) { ANNUAL(12), MONTHLY(1) }

/** Um valor na moeda da loja. [currency] é o código ISO 4217, como "BRL". */
data class Price(val amount: BigDecimal, val currency: String)

data class SubscriptionPlan(val period: PlanPeriod, val price: Price) {
    /** Quanto sai por mês, arredondado para o centavo. Informação de apoio: a cobrança é [price]. */
    val monthlyPrice: Price
        get() = price.copy(amount = price.amount.divide(BigDecimal(period.months), 2, RoundingMode.HALF_UP))
}

data class SubscriptionPlans(val annual: SubscriptionPlan, val monthly: SubscriptionPlan) {
    operator fun get(period: PlanPeriod): SubscriptionPlan = when (period) {
        PlanPeriod.ANNUAL -> annual
        PlanPeriod.MONTHLY -> monthly
    }

    /**
     * Economia do anual sobre doze meses do mensal, arredondada para baixo: nunca promete mais do
     * que a conta dá. `null` quando não há vantagem.
     */
    val annualSavingsPercent: Int?
        get() {
            val yearOfMonthly = monthly.price.amount * BigDecimal(PlanPeriod.ANNUAL.months)
            if (yearOfMonthly.signum() <= 0) return null
            val saved = (yearOfMonthly - annual.price.amount) * BigDecimal(100)
            return saved.divide(yearOfMonthly, 0, RoundingMode.DOWN).toInt().takeIf { it > 0 }
        }
}
