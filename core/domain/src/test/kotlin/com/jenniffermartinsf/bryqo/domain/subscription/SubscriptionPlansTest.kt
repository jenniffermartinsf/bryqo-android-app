package com.jenniffermartinsf.bryqo.domain.subscription

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SubscriptionPlansTest {
    private fun plans(annual: String, monthly: String) = SubscriptionPlans(
        annual = SubscriptionPlan(PlanPeriod.ANNUAL, Price(BigDecimal(annual), "BRL")),
        monthly = SubscriptionPlan(PlanPeriod.MONTHLY, Price(BigDecimal(monthly), "BRL")),
    )

    @Test
    fun `the annual plan shows the real saving and monthly cost`() {
        val plans = plans(annual = "99.90", monthly = "19.90")
        assertEquals(58, plans.annualSavingsPercent)
        assertEquals(BigDecimal("8.33"), plans.annual.monthlyPrice.amount)
    }

    @Test
    fun `no saving is announced when there is none`() {
        assertNull(plans(annual = "240.00", monthly = "19.90").annualSavingsPercent)
        assertNull(plans(annual = "99.90", monthly = "0").annualSavingsPercent)
    }
}
