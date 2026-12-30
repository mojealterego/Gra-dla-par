package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Punkt 96: katalog produktów, mock billing, grace period, restore. */
class BillingTest {
    private val now = 1_700_000_000_000L
    private val day = 24L * 60 * 60 * 1000

    @Test fun catalogCoversPaidPlansBothPeriods() {
        assertEquals(8, ProductCatalog.products.size)
        for (plan in listOf(Plan.BASIC, Plan.PRO, Plan.ULTRA, Plan.MAX)) {
            assertEquals(2, ProductCatalog.forPlan(plan).size)
        }
        assertEquals(Plan.PRO, ProductCatalog.byId("plan.pro.monthly")?.plan)
        assertEquals(null, ProductCatalog.byId("plan.free.monthly"))
        // Ceny katalogu zgodne z propozycją z punktu 94.
        for (p in ProductCatalog.products) {
            val price = PlanCatalog.priceOf(p.plan)
            val expected = if (p.period == BillingPeriod.MONTHLY) {
                price.monthlyPln
            } else price.yearlyPln
            assertEquals(expected, p.proposedPricePln, 0.001)
        }
    }

    @Test fun mockPurchaseGrantsPlanAndIsMarkedMock() {
        val client = MockBillingClient()
        assertTrue(client.isMock)
        val result = client.purchase("plan.pro.monthly", now) as BillingResult.Success
        assertTrue(result.purchase.purchaseToken.startsWith("MOCK-"))
        assertEquals(Plan.PRO, result.purchase.plan)
        assertTrue(result.purchase.grantsPlanAt(now))
        assertEquals(
            Plan.PRO,
            BillingPolicy.effectivePlan(client.restorePurchases(now), now)
        )
        assertFalse(Entitlements(Plan.PRO).showAds)
    }

    @Test fun mockCancelAndFailureGrantNothing() {
        assertEquals(
            BillingResult.UserCancelled,
            MockBillingClient(cancelNextPurchase = true).purchase("plan.basic.monthly", now)
        )
        val failed = MockBillingClient(failNextPurchase = true)
            .purchase("plan.basic.monthly", now)
        assertTrue(failed is BillingResult.Error)
        val unknown = MockBillingClient().purchase("nie.ma", now)
        assertEquals(BillingResult.Error("unknown_product"), unknown)
    }

    @Test fun gracePeriodKeepsPlanThenExpiresToFree() {
        val grace = Purchase(
            "plan.ultra.monthly", "MOCK-grace", PurchaseState.GRACE_PERIOD,
            expiresAtMillis = now - day
        )
        assertTrue(grace.grantsPlanAt(now)) // w grace period działa
        assertTrue(grace.grantsPlanAt(now + 5 * day))
        assertFalse(grace.grantsPlanAt(now + 8 * day)) // po 7 dniach grace
        assertEquals(
            Plan.FREE,
            BillingPolicy.effectivePlan(listOf(grace), now + 8 * day)
        )
    }

    @Test fun pendingExpiredRevokedGrantNothing() {
        for (state in listOf(
            PurchaseState.PENDING, PurchaseState.EXPIRED, PurchaseState.REVOKED
        )) {
            val p = Purchase("plan.max.yearly", "MOCK-x", state, now + 30 * day)
            assertFalse(p.grantsPlanAt(now))
        }
    }

    @Test fun restorePicksHighestActivePlan() {
        val client = MockBillingClient()
        client.seed(
            Purchase("plan.basic.monthly", "MOCK-1", PurchaseState.ACTIVE, now + 30 * day)
        )
        client.seed(
            Purchase("plan.ultra.yearly", "MOCK-2", PurchaseState.ACTIVE, now + 300 * day)
        )
        client.seed(
            Purchase("plan.max.monthly", "MOCK-3", PurchaseState.EXPIRED, now - day)
        )
        val restored = client.restorePurchases(now)
        assertEquals(2, restored.size) // wygasły Max odfiltrowany
        assertEquals(Plan.ULTRA, BillingPolicy.effectivePlan(restored, now))
        assertEquals(
            Plan.ULTRA,
            BillingPolicy.entitlementsFrom(restored, now).plan
        )
        assertTrue(client.acknowledge("MOCK-1"))
        assertFalse(client.acknowledge("MOCK-nie-ma"))
    }
}
