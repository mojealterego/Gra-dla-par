package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.mojealterego.gradlapar.ui.GameStringsCatalog
import pl.mojealterego.gradlapar.ui.PanelText

/**
 * Punkt 150: audyt atrap/mocków/placeholderów w kodzie produkcyjnym.
 * Żadna ścieżka release nie udaje prawdziwej funkcji:
 *  - mock/offline LLM serwera nie jest odpowiedzią modelu Céleste;
 *  - cache planu bez ważnego terminu serwera = Free (legacy mock);
 *  - wygasły plan z konta/billingu = Free;
 *  - podgląd czatu/gadżetu i deklaracja 18+ mówią wprost, że nic
 *    nie wysyłają i nie zastępują weryfikacji (PL/EN).
 */
class NoFake150Test {

    private val now = 1_800_000_000_000L

    @Test fun mockLlmResponseIsNotModelReply() {
        val mock = """{"reply":"szablon (tryb offline)","profile":{},""" +
            """"text":"szablon","provider":"mock","model":"offline","mock":true}"""
        assertTrue(DatingLlmContract.isMockResponse(mock))
        assertNull(DatingLlmContract.parseConverseResponse(mock))
        assertNull(
            DatingLlmContract.parseExplainResponse(
                """{"explanation":"szablon","provider":"mock","mock":true}"""
            )
        )
        // Prawdziwa odpowiedź modelu nadal przechodzi.
        val real = """{"reply":"Bonsoir","profile":{},"provider":"groq","mock":false}"""
        assertFalse(DatingLlmContract.isMockResponse(real))
        assertEquals(
            ConciergeSource.MODEL,
            DatingLlmContract.parseConverseResponse(real)?.source
        )
    }

    @Test fun conciergeFallsBackToOfflineRulesOnMock() {
        val transport = DatingLlmTransport { _, _, _ ->
            """{"reply":"szablon","profile":{},"provider":"mock","mock":true}"""
        }
        val reply = CelesteConcierge(transport) { "token" }.converse(
            listOf(ConciergeTurn(ConciergeRole.USER, "Szukam kawy, 10 km")),
            languagePl = true
        )
        assertEquals(ConciergeSource.OFFLINE_RULES, reply.source)
    }

    @Test fun planCacheReleaseRequiresServerExpiry() {
        // Legacy plan_mock bez terminu: release ignoruje, dev trzyma.
        assertEquals(
            Plan.FREE,
            PlanCache150.initialPlan(BillingMode141.PLAY, Plan.MAX, null, now)
        )
        assertEquals(
            Plan.MAX,
            PlanCache150.initialPlan(BillingMode141.DEV_MOCK, Plan.MAX, null, now)
        )
        // Termin serwera w przyszłości działa, po terminie nie.
        assertEquals(
            Plan.PRO,
            PlanCache150.initialPlan(BillingMode141.PLAY, Plan.PRO, now + 1, now)
        )
        assertEquals(
            Plan.FREE,
            PlanCache150.initialPlan(BillingMode141.PLAY, Plan.PRO, now - 1, now)
        )
        assertTrue(
            PlanCache150.storedPlanRejected(BillingMode141.PLAY, Plan.PRO, null, now)
        )
        assertFalse(
            PlanCache150.storedPlanRejected(BillingMode141.PLAY, Plan.FREE, null, now)
        )
    }

    @Test fun planCacheSanitizesUnlocksAndBonus() {
        val unlocks = PlanCache150.sanitizeUnlocks(
            listOf(
                TemporaryUnlock(Feature.LLM_CARDS, now + 365L * 24 * 3_600_000L),
                TemporaryUnlock(Feature.PREMIUM_CARD_PACKS, now - 1)
            ),
            now
        )
        assertEquals(1, unlocks.size)
        assertEquals(now + PlanCache150.MAX_UNLOCK_AHEAD_MS, unlocks[0].expiresAtMillis)
        assertEquals(15, PlanCache150.sanitizeLlmBonus(999))
        assertEquals(0, PlanCache150.sanitizeLlmBonus(-3))
        assertEquals(0, PlanCache150.sanitizeLlmUsed(-1))
    }

    @Test fun expiredAccountAndBillingPlanIsFree() {
        assertEquals(Plan.FREE, AccountClient135.effectivePlan(Plan.MAX, null, now))
        assertEquals(Plan.FREE, AccountClient135.effectivePlan(Plan.MAX, now - 1, now))
        assertEquals(Plan.MAX, AccountClient135.effectivePlan(Plan.MAX, now + 1, now))
        val profile = AccountClient135.parseProfile(
            mapOf(
                "id" to "u1", "email" to "anna@example.com", "plan" to "max",
                "planExpiresAt" to (now - 1).toDouble(), "role" to "user",
                "status" to "active", "ageVerified" to false
            ),
            now
        )
        assertEquals(Plan.FREE, profile?.plan)
        val outcome = AccountClient135.parseBillingResponse(
            """{"plan":"MAX","planExpiresAtMillis":null,"account":null}""",
            now
        )
        assertEquals(Plan.FREE, outcome?.plan)
    }

    @Test fun previewPanelsDoNotClaimServerActions() {
        val pl = GameStringsCatalog.polish
        val en = GameStringsCatalog.english
        // SafeChat: podgląd, nic nie wysłano — nie „Zablokowano gracza".
        assertTrue(pl[PanelText.T274].contains("nic nie wysłano"))
        assertTrue(en[PanelText.T274].contains("Nothing was sent"))
        assertTrue(pl[PanelText.T276].contains("nic nie wysłano"))
        assertTrue(en[PanelText.T276].contains("Nothing was sent"))
        assertFalse(pl[PanelText.T274].startsWith("Zablokowano"))
        assertFalse(en[PanelText.T276].startsWith("Reported"))
        // Gadżet demo nie steruje urządzeniem; deklaracja != weryfikacja.
        assertTrue(pl[PanelText.T249].contains("nie steruje żadnym urządzeniem"))
        assertTrue(en[PanelText.T249].contains("controls no device"))
        assertTrue(pl[PanelText.T238].contains("nie zastępuje") ||
            pl[PanelText.T238].contains("tylko lokalna deklaracja"))
        assertTrue(en[PanelText.T238].contains("local declaration only"))
        // Billing: aplikacja sama planu nie nadaje; cache po terminie.
        assertTrue(pl[PanelText.T659].contains("sama planu nie nadaje"))
        assertTrue(en[PanelText.T659].contains("never grants a plan itself"))
        assertTrue(pl[PanelText.T699].contains("Free"))
        assertTrue(en[PanelText.T699].contains("Free"))
    }
}
