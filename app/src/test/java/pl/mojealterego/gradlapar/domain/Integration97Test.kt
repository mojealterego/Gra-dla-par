package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.mojealterego.gradlapar.data.DatingBotLlmClient

// Punkt 97: integracja 88–96 — jedna macierz LLM, bramkowanie, mock
// billing, nowe zdarzenia feedbacku, failover klienta CÉLESTE.
class Integration97Test {

    @Test fun llmMatrixIsTheAgreedOneFromPoint94() {
        assertEquals(
            mapOf(Plan.FREE to 0, Plan.BASIC to 10, Plan.PRO to 50,
                Plan.ULTRA to 200, Plan.MAX to 1000),
            Plan.entries.associateWith { PlanCatalog.limitsOf(it).llmCallsPerDay })
    }

    @Test fun freeBotWorksOfflineAndRewardedAddsThree() {
        val free = Entitlements.FREE
        assertFalse(free.canUseLlm()) // CÉLESTE regułowo offline
        assertEquals(3, free.copy(llmBonusToday = AdPolicy.REWARDED_LLM_BONUS)
            .llmRemainingToday())
        assertTrue(Entitlements(Plan.BASIC).canUseLlm())
    }

    @Test fun gatingOnlineCameraGroupsByPlan() {
        val now = 1_000_000L
        assertTrue(Entitlements.FREE.check(Feature.ONLINE_PRIVATE_ROOM, now)
            is GateResult.Locked)
        assertEquals(GateResult.Allowed,
            Entitlements(Plan.BASIC).check(Feature.ONLINE_PRIVATE_ROOM, now))
        assertTrue(Entitlements(Plan.BASIC).check(Feature.ONLINE_CAMERA, now)
            is GateResult.Locked)
        assertEquals(GateResult.Allowed,
            Entitlements(Plan.PRO).check(Feature.ONLINE_CAMERA, now))
        assertTrue(Entitlements(Plan.BASIC).check(Feature.ONLINE_GROUPS, now)
            is GateResult.Locked)
        assertEquals(GateResult.Allowed,
            Entitlements(Plan.PRO).check(Feature.ONLINE_GROUPS, now))
        // Reklamy tylko Free/Basic.
        assertTrue(Entitlements(Plan.BASIC).showAds)
        assertFalse(Entitlements(Plan.PRO).showAds)
    }

    @Test fun mockBillingChangesPlanLocally() {
        val billing = MockBillingClient()
        assertTrue(billing.isMock)
        val result = billing.purchase("plan.pro.monthly", 1_000L)
        assertTrue(result is BillingResult.Success)
        val purchase = (result as BillingResult.Success).purchase
        assertTrue(purchase.purchaseToken.startsWith("MOCK-"))
        assertEquals(Plan.PRO, BillingPolicy.effectivePlan(listOf(purchase), 2_000L))
    }

    @Test fun newFeedbackEventsRespectSwitchAndReducedMotion() {
        for (event in listOf(FeedbackEvent.PLAN_CHANGED,
            FeedbackEvent.REWARDED_EARNED, FeedbackEvent.CONSENT_SAVED)) {
            assertTrue(FeedbackPolicy.spec(event, true, false).haptic != HapticKind.NONE)
            assertTrue(FeedbackPolicy.spec(event, false, false).isSilent)
            assertTrue(FeedbackPolicy.spec(event, true, true).toneDurationMs <= 120)
        }
    }

    @Test fun datingClientFailoverBlankAndHttpReturnNull() {
        // Brak adresów/tokenu = offline fallback, bez wyjątku.
        assertNull(DatingBotLlmClient("", "").post("/llm", "{}", "token"))
        assertNull(DatingBotLlmClient("https://example.invalid")
            .post("/llm", "{}", null))
        // HTTP bez TLS odrzucany na obu węzłach (token tylko po HTTPS).
        assertNull(DatingBotLlmClient("http://example.com", "http://example.org")
            .post("/llm", "{}", "token"))
    }
}
