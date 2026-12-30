package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Punkt 141: mapowania/polityki prawdziwego klienta Play Billing. */
class PlayBilling141Test {

    @Test
    fun mockOnlyInExplicitDevBuild() {
        assertEquals(BillingMode141.DEV_MOCK, BillingModePolicy141.mode(true))
        assertEquals(BillingMode141.PLAY, BillingModePolicy141.mode(false))
    }

    @Test
    fun responseCodesMapToStableErrorCodes() {
        assertTrue(PlayResponse141.isUserCancelled(PlayResponse141.USER_CANCELED))
        assertFalse(PlayResponse141.isUserCancelled(PlayResponse141.OK))
        assertEquals("play_item_unavailable", PlayResponse141.errorCode(4))
        assertEquals("play_billing_unavailable", PlayResponse141.errorCode(3))
        assertEquals("play_network_error", PlayResponse141.errorCode(12))
        assertTrue(PlayResponse141.isRetryable(PlayResponse141.SERVICE_DISCONNECTED))
        assertFalse(PlayResponse141.isRetryable(PlayResponse141.ITEM_UNAVAILABLE))
    }

    @Test
    fun purchaseStatesMapPurchasedAndPending() {
        assertEquals(PurchaseState.ACTIVE, PlayPurchaseState141.toDomain(1))
        assertEquals(PurchaseState.PENDING, PlayPurchaseState141.toDomain(2))
        assertEquals(PurchaseState.EXPIRED, PlayPurchaseState141.toDomain(0))
    }

    @Test
    fun clientPurchaseNeverGrantsPlanLocally() {
        val purchase = PlayPurchaseMapping141.toDomain(
            listOf("plan.pro.monthly"), "real-token-123", 1, acknowledged = false
        )!!
        assertEquals(Plan.PRO, purchase.plan)
        // Koniec okresu zna tylko serwer (Play Developer API): lokalnie
        // zakup nie nadaje planu, dopóki /billing/verify nie potwierdzi.
        assertFalse(purchase.grantsPlanAt(System.currentTimeMillis()))
        assertTrue(PlayPurchaseMapping141.needsAcknowledge(purchase))
        assertFalse(
            PlayPurchaseMapping141.needsAcknowledge(purchase.copy(acknowledged = true))
        )
        val pending = PlayPurchaseMapping141.toDomain(
            listOf("plan.pro.monthly"), "real-token-124", 2, acknowledged = false
        )!!
        assertEquals(PurchaseState.PENDING, pending.state)
        assertFalse(PlayPurchaseMapping141.needsAcknowledge(pending))
    }

    @Test
    fun unknownProductOrBlankTokenRejected() {
        assertNull(PlayPurchaseMapping141.toDomain(listOf("plan.unknown"), "tok", 1, false))
        assertNull(PlayPurchaseMapping141.toDomain(listOf("plan.max.yearly"), " ", 1, false))
    }

    @Test
    fun offerChoicePrefersBasePlanWithMatchingPeriod() {
        val product = ProductCatalog.byId("plan.ultra.monthly")!!
        val promo = PlayOffer141(product.productId, "monthly", "promo", "tok-promo", "P1M", "0 zł")
        val base = PlayOffer141(product.productId, "monthly", null, "tok-base", "P1M", "34,99 zł")
        val yearly = PlayOffer141(product.productId, "yearly", null, "tok-year", "P1Y", "279,99 zł")
        assertEquals("tok-base", PlayOfferPolicy141.chooseOffer(product, listOf(promo, yearly, base))?.offerToken)
        assertEquals("tok-promo", PlayOfferPolicy141.chooseOffer(product, listOf(yearly, promo))?.offerToken)
        assertNull(PlayOfferPolicy141.chooseOffer(product, emptyList()))
        assertNull(
            PlayOfferPolicy141.chooseOffer(
                product,
                listOf(PlayOffer141("plan.max.monthly", "m", null, "tok", "P1M", null))
            )
        )
    }

    @Test
    fun catalogCoversAllPlanProducts() {
        // Basic/Pro/Ultra/Max x monthly/yearly — te same productId co serwer.
        assertEquals(8, ProductCatalog.products.size)
        assertEquals(
            setOf(Plan.BASIC, Plan.PRO, Plan.ULTRA, Plan.MAX),
            ProductCatalog.products.map { it.plan }.toSet()
        )
    }

    @Test
    fun reconnectBackoffIsBounded() {
        assertEquals(1_000L, PlayReconnectPolicy141.delayBeforeRetryMs(0))
        assertEquals(16_000L, PlayReconnectPolicy141.delayBeforeRetryMs(4))
        assertNull(PlayReconnectPolicy141.delayBeforeRetryMs(5))
        assertNull(PlayReconnectPolicy141.delayBeforeRetryMs(-1))
    }
}
