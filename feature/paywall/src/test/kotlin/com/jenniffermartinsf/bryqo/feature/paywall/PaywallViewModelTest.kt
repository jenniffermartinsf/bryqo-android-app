package com.jenniffermartinsf.bryqo.feature.paywall

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.jenniffermartinsf.bryqo.core.testing.FakeContentRepository
import com.jenniffermartinsf.bryqo.core.testing.FakePreferencesRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeProgressRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeSubscriptionRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeUsageAnalytics
import com.jenniffermartinsf.bryqo.core.testing.MainDispatcherRule
import com.jenniffermartinsf.bryqo.core.testing.TestContent
import com.jenniffermartinsf.bryqo.domain.model.LearningObstacle
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.model.Track
import com.jenniffermartinsf.bryqo.domain.subscription.PlanPeriod
import com.jenniffermartinsf.bryqo.domain.subscription.Price
import com.jenniffermartinsf.bryqo.domain.subscription.PurchaseResult
import com.jenniffermartinsf.bryqo.domain.subscription.RestoreResult
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionStatus
import java.math.BigDecimal
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PaywallViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val store = FakeSubscriptionRepository()
    private val analytics = FakeUsageAnalytics()

    private fun viewModel(
        handle: SavedStateHandle = SavedStateHandle(),
        units: List<LearningUnit> = TestContent.units,
    ) = PaywallViewModel(
        subscriptionRepository = store,
        progressRepository = FakeProgressRepository(),
        preferencesRepository = FakePreferencesRepository(),
        contentRepository = FakeContentRepository(units),
        analytics = analytics,
        savedStateHandle = handle,
    )

    @Test
    fun `opening the paywall counts one view`() = runTest {
        viewModel().loadPlans()
        assertEquals(listOf("paywall_view"), analytics.events)
    }

    @Test
    fun `the annual plan comes selected and buying uses the chosen one`() = runTest {
        val handle = SavedStateHandle()
        val viewModel = viewModel(handle)
        viewModel.uiState.test {
            assertEquals(PlanPeriod.ANNUAL, expectMostRecentItem()?.selected)
            viewModel.onSelect(PlanPeriod.MONTHLY)
            viewModel.onSubscribe()
            assertEquals(listOf("plans", "purchase:MONTHLY"), store.calls)
            cancelAndIgnoreRemainingEvents()
        }
        viewModel(handle).uiState.test {
            assertEquals(PlanPeriod.MONTHLY, expectMostRecentItem()?.selected)
        }
    }

    @Test
    fun `it counts every track the subscription opens`() = runTest {
        val ai = LearningUnit("ai1", "IA 1", "", listOf(TestContent.lesson("a1")), Track("ia", "IA", ""))
        listOf(TestContent.units to (1 to 3), TestContent.units + ai to (2 to 4)).forEach { (units, expected) ->
            viewModel(units = units).uiState.test {
                val state = expectMostRecentItem()!!
                assertEquals(expected, state.trackCount to state.lessonCount)
            }
        }
    }

    @Test
    fun `without prices nothing can be bought until a retry works`() = runTest {
        val plans = store.plans
        store.plans = null
        val viewModel = viewModel()
        viewModel.uiState.test {
            assertEquals(PlansUi.Unavailable, expectMostRecentItem()?.plans)
            viewModel.onSubscribe()
            assertEquals(listOf("plans"), store.calls)

            store.plans = plans
            viewModel.loadPlans()
            assertTrue(expectMostRecentItem()!!.canSubscribe)
        }
    }

    @Test
    fun `giving up is not an error but a refused payment is`() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            store.purchaseResult = PurchaseResult.CANCELLED
            viewModel.onSubscribe()
            assertNull(expectMostRecentItem()?.message)

            store.purchaseResult = PurchaseResult.FAILED
            viewModel.onSubscribe()
            assertEquals(PaywallMessage.PURCHASE_FAILED, expectMostRecentItem()?.message)
        }
    }

    @Test
    fun `restoring without a purchase explains what happened`() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            viewModel.onRestore()
            assertEquals(PaywallMessage.NOTHING_TO_RESTORE, expectMostRecentItem()?.message)

            store.restoreResult = RestoreResult.RESTORED
            viewModel.onRestore()
            assertEquals(PaywallMessage.RESTORED, expectMostRecentItem()?.message)
        }
    }

    @Test
    fun `a pending or active subscription cannot be bought again`() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            store.state.value = SubscriptionStatus.Pending
            assertFalse(expectMostRecentItem()!!.canSubscribe)
            store.state.value = SubscriptionStatus.Active(PlanPeriod.ANNUAL, LocalDate.of(2027, 12, 22))
            assertFalse(expectMostRecentItem()!!.canSubscribe)
        }
    }

    @Test
    fun `the first of three benefits answers what held the learner back`() {
        val first = LearningObstacle.entries.associateWith { PaywallBenefit.orderFor(it).first() }
        assertEquals(PaywallBenefit.CHALLENGES, first[LearningObstacle.CANT_DO_ALONE])
        assertEquals(PaywallBenefit.DAILY_TRAINING, first[LearningObstacle.KEEPS_STOPPING])
        assertEquals(PaywallBenefit.REVIEWS, first[LearningObstacle.FORGETS])
        assertEquals(PaywallBenefit.FUNDAMENTALS, first[LearningObstacle.NOT_STARTED])
        assertEquals(3, PaywallBenefit.orderFor(LearningObstacle.FORGETS).distinct().size)
    }

    @Test
    fun `prices follow the brazilian format`() {
        val price = Price(BigDecimal("99.90"), "BRL").format().replace('\u00A0', ' ')
        assertEquals("R$ 99,90", price)
    }
}
