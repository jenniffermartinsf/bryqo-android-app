package com.jenniffermartinsf.bryqo.core.data.subscription

import com.jenniffermartinsf.bryqo.domain.subscription.PlanPeriod
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionStatus
import com.superwall.sdk.models.customer.SubscriptionTransaction
import com.superwall.sdk.models.entitlements.Entitlement
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class StorePlansTest {
    private val zone = ZoneId.of("America/Sao_Paulo")
    private val today = LocalDate.of(2026, 12, 22)
    private val access = Entitlement("bryqo")

    private fun date(year: Int, month: Int, day: Int) =
        Date.from(LocalDate.of(year, month, day).atTime(12, 0).atZone(zone).toInstant())

    private fun purchase(
        productId: String,
        isActive: Boolean = true,
        willRenew: Boolean = true,
        purchasedAt: Date = date(2026, 12, 1),
        expiresAt: Date? = null,
    ) = SubscriptionTransaction.empty().copy(
        productId = productId,
        purchaseDate = purchasedAt,
        willRenew = willRenew,
        isActive = isActive,
        expirationDate = expiresAt,
    )

    private fun status(vararg purchases: SubscriptionTransaction, entitlement: Entitlement = access) =
        activeStatus(setOf(entitlement), purchases.toList(), today, zone)

    @Test
    fun `recognizes the plan by the full id and by the subscription id alone`() {
        PlanPeriod.entries.forEach { period ->
            assertEquals(period, planPeriodOf(period.productId))
            assertEquals(period, planPeriodOf(period.productId.substringBefore(':')))
        }
        assertNull(planPeriodOf("outro_produto:anual"))
    }

    @Test
    fun `a purchase without a date keeps the plan and invents nothing`() {
        assertEquals(SubscriptionStatus.Active(PlanPeriod.MONTHLY, null), status(purchase("bryqo_mensal")))
    }

    @Test
    fun `uses the date of the purchase when there is one`() {
        val renewal = date(2027, 12, 1)
        assertEquals(
            SubscriptionStatus.Active(PlanPeriod.ANNUAL, LocalDate.of(2027, 12, 1), willRenew = false),
            status(purchase("bryqo_anual:anual", willRenew = false, expiresAt = renewal)),
        )
    }

    @Test
    fun `an old date is not shown`() {
        assertNull(status(purchase("bryqo_anual", expiresAt = date(2026, 12, 21))).until)
        assertEquals(today, status(purchase("bryqo_anual", expiresAt = date(2026, 12, 22))).until)
    }

    @Test
    fun `ignores expired purchases and prefers the latest active one`() {
        val current = status(
            purchase("bryqo_anual", isActive = false, purchasedAt = date(2026, 12, 20)),
            purchase("bryqo_anual", purchasedAt = date(2026, 1, 1)),
            purchase("bryqo_mensal", purchasedAt = date(2026, 12, 10)),
        )
        assertEquals(PlanPeriod.MONTHLY, current.period)
    }

    @Test
    fun `access granted without a purchase has no plan and does not renew`() {
        val granted = status(entitlement = access.copy(expiresAt = date(2027, 1, 31)))
        assertEquals(SubscriptionStatus.Active(null, LocalDate.of(2027, 1, 31), willRenew = false), granted)
        assertFalse(granted.isPurchase)
    }
}
