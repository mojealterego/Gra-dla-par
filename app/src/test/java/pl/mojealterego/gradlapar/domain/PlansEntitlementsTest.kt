package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Punkt 94: macierz planów, entitlements, bramkowanie. */
class PlansEntitlementsTest {
    private val now = 1_700_000_000_000L

    @Test fun freeIsCompleteOfflineGame() {
        val free = Entitlements.FREE
        assertTrue(free.limits.offlineGamesAll)
        assertEquals(1, free.limits.cardPacks) // podstawowy pakiet
        assertTrue(free.canUseCardPack(0))
        assertTrue(free.canAddCustomCard(19))
        assertFalse(free.canAddCustomCard(20))
        assertTrue(free.showAds)
    }

    @Test fun adsOnlyFreeAndBasic() {
        assertTrue(PlanCatalog.limitsOf(Plan.FREE).ads)
        assertTrue(PlanCatalog.limitsOf(Plan.BASIC).ads)
        assertFalse(PlanCatalog.limitsOf(Plan.PRO).ads)
        assertFalse(PlanCatalog.limitsOf(Plan.ULTRA).ads)
        assertFalse(PlanCatalog.limitsOf(Plan.MAX).ads)
    }

    @Test fun limitsGrowWithPlan() {
        val plans = Plan.entries
        for (i in 1 until plans.size) {
            val prev = PlanCatalog.limitsOf(plans[i - 1])
            val cur = PlanCatalog.limitsOf(plans[i])
            assertTrue(cur.llmCallsPerDay >= prev.llmCallsPerDay)
            assertTrue(cur.groupPlayers >= prev.groupPlayers)
        }
        assertEquals(0, PlanCatalog.limitsOf(Plan.FREE).llmCallsPerDay)
        assertEquals(10, PlanCatalog.limitsOf(Plan.BASIC).llmCallsPerDay)
        assertEquals(50, PlanCatalog.limitsOf(Plan.PRO).llmCallsPerDay)
        assertEquals(200, PlanCatalog.limitsOf(Plan.ULTRA).llmCallsPerDay)
        assertEquals(1000, PlanCatalog.limitsOf(Plan.MAX).llmCallsPerDay)
    }

    @Test fun cameraFromProGroupsFromPro() {
        assertFalse(Entitlements(Plan.BASIC).has(Feature.ONLINE_CAMERA, now))
        assertTrue(Entitlements(Plan.PRO).has(Feature.ONLINE_CAMERA, now))
        assertTrue(Entitlements(Plan.BASIC).has(Feature.ONLINE_PRIVATE_ROOM, now))
        assertFalse(Entitlements(Plan.FREE).has(Feature.ONLINE_PRIVATE_ROOM, now))
        assertEquals(4, PlanCatalog.limitsOf(Plan.PRO).groupPlayers)
        assertEquals(8, PlanCatalog.limitsOf(Plan.ULTRA).groupPlayers)
        assertEquals(16, PlanCatalog.limitsOf(Plan.MAX).groupPlayers)
    }

    @Test fun gatingLockedShowsRequiredPlanAndRewardedOption() {
        val locked = Entitlements.FREE.check(Feature.ONLINE_PRIVATE_ROOM, now)
            as GateResult.Locked
        assertEquals(Plan.BASIC, locked.requiredPlan)
        assertEquals(Plan.FREE, locked.currentPlan)
        assertTrue(locked.rewardedUnlockAvailable)
        // Kamera nie jest odblokowywalna reklamą.
        val camera = Entitlements.FREE.check(Feature.ONLINE_CAMERA, now)
            as GateResult.Locked
        assertEquals(Plan.PRO, camera.requiredPlan)
        assertFalse(camera.rewardedUnlockAvailable)
        // Plan bez reklam nie dostaje opcji rewarded.
        val sync = Entitlements(Plan.PRO).check(Feature.MULTI_DEVICE_SYNC, now)
            as GateResult.Locked
        assertFalse(sync.rewardedUnlockAvailable)
        assertEquals(
            GateResult.Allowed,
            Entitlements(Plan.PRO).check(Feature.ONLINE_CAMERA, now)
        )
    }

    @Test fun temporaryUnlockExpires() {
        val e = Entitlements(
            Plan.FREE,
            temporaryUnlocks = listOf(
                TemporaryUnlock(Feature.ONLINE_PRIVATE_ROOM, now + 3_600_000)
            )
        )
        assertTrue(e.has(Feature.ONLINE_PRIVATE_ROOM, now))
        assertFalse(e.has(Feature.ONLINE_PRIVATE_ROOM, now + 3_600_001))
    }

    @Test fun llmQuotaAndBonus() {
        val basic = Entitlements(Plan.BASIC, llmUsedToday = 10)
        assertEquals(0, basic.llmRemainingToday())
        assertFalse(basic.canUseLlm())
        val withBonus = basic.copy(llmBonusToday = 3)
        assertEquals(3, withBonus.llmRemainingToday())
        assertTrue(withBonus.canUseLlm())
        // Free bez bonusu: 0, z bonusem rewarded działa.
        assertFalse(Entitlements.FREE.canUseLlm())
        assertTrue(Entitlements.FREE.copy(llmBonusToday = 3).canUseLlm())
    }

    @Test fun roomRules() {
        assertFalse(Entitlements.FREE.canJoinRoom(2, false, now))
        assertTrue(Entitlements(Plan.BASIC).canJoinRoom(2, false, now))
        assertFalse(Entitlements(Plan.BASIC).canJoinRoom(2, true, now)) // kamera od Pro
        assertTrue(Entitlements(Plan.PRO).canJoinRoom(2, true, now))
        assertTrue(Entitlements(Plan.PRO).canJoinRoom(4, true, now))
        assertFalse(Entitlements(Plan.PRO).canJoinRoom(5, false, now))
        assertTrue(Entitlements(Plan.ULTRA).canJoinRoom(8, true, now))
    }

    @Test fun proposedPrices() {
        assertEquals(0.0, PlanCatalog.priceOf(Plan.FREE).monthlyPln, 0.001)
        assertEquals(9.99, PlanCatalog.priceOf(Plan.BASIC).monthlyPln, 0.001)
        assertEquals(19.99, PlanCatalog.priceOf(Plan.PRO).monthlyPln, 0.001)
        assertEquals(34.99, PlanCatalog.priceOf(Plan.ULTRA).monthlyPln, 0.001)
        assertEquals(54.99, PlanCatalog.priceOf(Plan.MAX).monthlyPln, 0.001)
        // Roczna tańsza niż 12x miesięczna, oszczędność ok. 33%.
        for (plan in listOf(Plan.BASIC, Plan.PRO, Plan.ULTRA, Plan.MAX)) {
            val p = PlanCatalog.priceOf(plan)
            assertTrue(p.yearlyPln < p.monthlyPln * 12)
            assertTrue(p.yearlySavingPercent in 30..36)
        }
    }

    @Test fun unlimitedLimits() {
        val pro = Entitlements(Plan.PRO)
        assertTrue(pro.canAddCustomCard(10_000))
        assertTrue(pro.canUseCardPack(99))
    }
}
