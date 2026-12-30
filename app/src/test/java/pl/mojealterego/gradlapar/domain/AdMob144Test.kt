package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Punkt 144: konfiguracja AdMob, tryb test/produkcja, zgoda UMP, nagroda. */
class AdMob144Test {
    private val testConfig = AdMobConfig144(
        AdMobPolicy144.TEST_APP_ID,
        AdMobPolicy144.TEST_BANNER_UNIT_ID,
        AdMobPolicy144.TEST_INTERSTITIAL_UNIT_ID,
        AdMobPolicy144.TEST_REWARDED_UNIT_ID
    )
    private val realConfig = AdMobConfig144(
        "ca-app-pub-1234567890123456~1234567890",
        "ca-app-pub-1234567890123456/1111111111",
        "ca-app-pub-1234567890123456/2222222222",
        "ca-app-pub-1234567890123456/3333333333"
    )

    @Test fun emptyConfigDisablesAds() {
        assertEquals(
            AdsMode144.DISABLED,
            AdMobPolicy144.mode(AdMobConfig144.EMPTY, debugBuild = false)
        )
        assertEquals(
            AdsMode144.DISABLED,
            AdMobPolicy144.mode(AdMobConfig144.EMPTY, debugBuild = true)
        )
        assertFalse(AdMobPolicy144.canInitialize(AdMobConfig144.EMPTY, true))
        assertEquals(
            "ads_app_id_invalid",
            AdMobPolicy144.configError(AdMobConfig144.EMPTY)
        )
    }

    @Test fun testIdsOnlyInDebug() {
        assertNull(AdMobPolicy144.configError(testConfig))
        assertEquals(
            AdsMode144.TEST_DEBUG,
            AdMobPolicy144.mode(testConfig, debugBuild = true)
        )
        // Release z testowymi ID: fail-closed, zero reklam.
        assertEquals(
            AdsMode144.DISABLED,
            AdMobPolicy144.mode(testConfig, debugBuild = false)
        )
        assertFalse(AdMobPolicy144.canInitialize(testConfig, debugBuild = false))
    }

    @Test fun realIdsAreProduction() {
        assertNull(AdMobPolicy144.configError(realConfig))
        assertEquals(
            AdsMode144.PRODUCTION,
            AdMobPolicy144.mode(realConfig, debugBuild = false)
        )
        assertTrue(AdMobPolicy144.canInitialize(realConfig, debugBuild = false))
        assertFalse(AdMobPolicy144.isTestId(realConfig.appId))
        assertTrue(AdMobPolicy144.isTestId(AdMobPolicy144.TEST_APP_ID))
    }

    @Test fun partialOrMismatchedConfigRejected() {
        val missingUnit = realConfig.copy(rewardedUnitId = "")
        assertEquals("ads_unit_id_invalid", AdMobPolicy144.configError(missingUnit))
        assertEquals(
            AdsMode144.DISABLED,
            AdMobPolicy144.mode(missingUnit, debugBuild = false)
        )
        val otherPublisher = realConfig.copy(
            bannerUnitId = "ca-app-pub-9999999999999999/1111111111"
        )
        assertEquals(
            "ads_publisher_mismatch",
            AdMobPolicy144.configError(otherPublisher)
        )
        val swapped = realConfig.copy(appId = realConfig.bannerUnitId)
        assertEquals("ads_app_id_invalid", AdMobPolicy144.configError(swapped))
        val garbage = realConfig.copy(appId = "ca-app-pub-123~456")
        assertEquals("ads_app_id_invalid", AdMobPolicy144.configError(garbage))
    }

    @Test fun unitIdPerPlacement() {
        assertEquals(
            realConfig.bannerUnitId,
            realConfig.unitIdFor(AdPlacement.MENU_BANNER)
        )
        assertEquals(
            realConfig.interstitialUnitId,
            realConfig.unitIdFor(AdPlacement.BETWEEN_SESSIONS)
        )
        assertEquals(
            realConfig.rewardedUnitId,
            realConfig.unitIdFor(AdPlacement.REWARDED_UNLOCK)
        )
    }

    @Test fun umpConsentMapping() {
        assertEquals(
            AdConsent.PERSONALIZED,
            UmpConsent144.toDomain(UmpConsent144.STATUS_OBTAINED)
        )
        assertEquals(
            AdConsent.NON_PERSONALIZED,
            UmpConsent144.toDomain(UmpConsent144.STATUS_NOT_REQUIRED)
        )
        assertEquals(
            AdConsent.UNKNOWN,
            UmpConsent144.toDomain(UmpConsent144.STATUS_REQUIRED)
        )
        assertEquals(
            AdConsent.UNKNOWN,
            UmpConsent144.toDomain(UmpConsent144.STATUS_UNKNOWN)
        )
        assertEquals(AdConsent.UNKNOWN, UmpConsent144.toDomain(99))
    }

    @Test fun canRequestAdsOnlyAfterConsent() {
        assertTrue(
            UmpConsent144.canRequestAds(true, UmpConsent144.STATUS_OBTAINED)
        )
        assertTrue(
            UmpConsent144.canRequestAds(true, UmpConsent144.STATUS_NOT_REQUIRED)
        )
        assertFalse(
            UmpConsent144.canRequestAds(true, UmpConsent144.STATUS_REQUIRED)
        )
        assertFalse(
            UmpConsent144.canRequestAds(false, UmpConsent144.STATUS_OBTAINED)
        )
        assertTrue(
            UmpConsent144.privacyOptionsRequired(
                UmpConsent144.PRIVACY_OPTIONS_REQUIRED
            )
        )
        assertFalse(UmpConsent144.privacyOptionsRequired(2))
    }

    @Test fun loadErrorMapping() {
        assertEquals("ads_no_fill", AdLoadError144.errorCode(3))
        assertEquals("ads_network_error", AdLoadError144.errorCode(2))
        assertEquals("ads_app_id_missing", AdLoadError144.errorCode(8))
        assertEquals("ads_error_42", AdLoadError144.errorCode(42))
    }

    @Test fun rewardOnlyWhenEarnedAndGrantsUnlock() {
        assertFalse(RewardedGrant144.isEarned(0))
        assertFalse(RewardedGrant144.isEarned(-1))
        assertTrue(RewardedGrant144.isEarned(1))
        val now = 1_700_000_000_000L
        val updated = RewardedGrant144.grant(
            Entitlements.FREE, Feature.ONLINE_PRIVATE_ROOM, now
        )
        assertTrue(updated.has(Feature.ONLINE_PRIVATE_ROOM, now))
        assertTrue(updated.has(Feature.ONLINE_PRIVATE_ROOM, now + 23 * 3_600_000L))
        assertFalse(updated.has(Feature.ONLINE_PRIVATE_ROOM, now + 25 * 3_600_000L))
        val llm = RewardedGrant144.grant(Entitlements.FREE, Feature.LLM_CARDS, now)
        assertEquals(AdPolicy.REWARDED_LLM_BONUS, llm.llmBonusToday)
    }

    @Test fun paidPlansStayAdFreeWithRealAds() {
        // Punkt 95 bez zmian: od Pro brak reklam także przy prawdziwym SDK.
        val now = 1_700_000_000_000L
        for (plan in listOf(Plan.PRO, Plan.ULTRA, Plan.MAX)) {
            assertEquals(
                "plan_ad_free",
                AdPolicy.blockReason(
                    Entitlements(plan), AdPlacement.MENU_BANNER,
                    AdConsent.PERSONALIZED, AdHistory(), now, ageConfirmed18 = true
                )
            )
        }
        assertNull(
            AdPolicy.blockReason(
                Entitlements(Plan.FREE), AdPlacement.MENU_BANNER,
                AdConsent.NON_PERSONALIZED, AdHistory(), now,
                ageConfirmed18 = true
            )
        )
    }
}
