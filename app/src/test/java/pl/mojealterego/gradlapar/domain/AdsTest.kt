package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Punkt 95/144/147: polityka reklam i zgoda RODO. Placeholder z punktu
 * 95 usunięty w punkcie 147 — nagrodę nadaje wyłącznie
 * [RewardedGrant144] po prawdziwym callbacku SDK AdMob.
 */
class AdsTest {
    private val now = 1_700_000_000_000L
    private val history = AdHistory(roundsPlayedThisSession = 5)

    private fun blockReason(
        plan: Plan = Plan.FREE,
        placement: AdPlacement = AdPlacement.MENU_BANNER,
        consent: AdConsent = AdConsent.NON_PERSONALIZED,
        hist: AdHistory = history,
        age18: Boolean = true
    ): String? = AdPolicy.blockReason(
        Entitlements(plan), placement, consent, hist, now, age18
    )

    @Test fun menuBannerAllowedForFreeWithConsentState() {
        assertNull(blockReason())
        assertNull(blockReason(plan = Plan.BASIC))
    }

    @Test fun noAdsFromPro() {
        for (plan in listOf(Plan.PRO, Plan.ULTRA, Plan.MAX)) {
            assertEquals("plan_ad_free", blockReason(plan = plan))
        }
    }

    @Test fun consentRequiredBeforeAdsAndPersonalizationOnlyWithConsent() {
        assertEquals("consent_unknown", blockReason(consent = AdConsent.UNKNOWN))
        assertFalse(AdPolicy.isPersonalized(AdConsent.UNKNOWN))
        assertFalse(AdPolicy.isPersonalized(AdConsent.NON_PERSONALIZED))
        assertTrue(AdPolicy.isPersonalized(AdConsent.PERSONALIZED))
    }

    @Test fun ageGate18() {
        assertEquals("age_not_confirmed", blockReason(age18 = false))
    }

    @Test fun interstitialFrequencyCaps() {
        assertEquals(
            "too_early_in_session",
            blockReason(
                placement = AdPlacement.BETWEEN_SESSIONS,
                hist = AdHistory(roundsPlayedThisSession = 1)
            )
        )
        assertEquals(
            "frequency_cap",
            blockReason(
                placement = AdPlacement.BETWEEN_SESSIONS,
                hist = history.copy(interstitialShownAt = listOf(now - 60_000))
            )
        )
        assertEquals(
            "daily_cap",
            blockReason(
                placement = AdPlacement.BETWEEN_SESSIONS,
                hist = history.copy(
                    interstitialShownAt = List(4) { now - (it + 1) * 3_600_000L }
                )
            )
        )
        assertNull(
            blockReason(
                placement = AdPlacement.BETWEEN_SESSIONS,
                hist = history.copy(
                    interstitialShownAt = listOf(now - 11 * 60_000L)
                )
            )
        )
    }

    @Test fun rewardedGrantUnlocksFeatureFor24h() {
        // Wywoływane wyłącznie po callbacku nagrody SDK (punkt 144).
        assertTrue(RewardedGrant144.isEarned(1))
        val updated = RewardedGrant144.grant(
            Entitlements.FREE, Feature.ONLINE_PRIVATE_ROOM, now
        )
        assertTrue(updated.has(Feature.ONLINE_PRIVATE_ROOM, now))
        assertTrue(updated.has(Feature.ONLINE_PRIVATE_ROOM, now + 23 * 3_600_000L))
        assertFalse(updated.has(Feature.ONLINE_PRIVATE_ROOM, now + 25 * 3_600_000L))
    }

    @Test fun rewardedLlmBonusAndDailyCap() {
        val updated = RewardedGrant144.grant(
            Entitlements.FREE, Feature.LLM_CARDS, now
        )
        assertEquals(AdPolicy.REWARDED_LLM_BONUS, updated.llmBonusToday)
        assertTrue(updated.canUseLlm()) // Free + bonus
        assertEquals(
            "rewarded_daily_cap",
            blockReason(
                placement = AdPlacement.REWARDED_UNLOCK,
                hist = history.copy(
                    rewardedShownToday = AdPolicy.REWARDED_MAX_PER_DAY
                )
            )
        )
    }

    @Test fun noRewardCallbackMeansNoGrant() {
        // Zamknięcie reklamy bez nagrody (amount 0) niczego nie nadaje;
        // nie ma już adaptera-atrapy, który symulował obejrzenie.
        assertFalse(RewardedGrant144.isEarned(0))
        assertFalse(RewardedGrant144.isEarned(-1))
        assertEquals(0, Entitlements.FREE.llmBonusToday)
    }
}
