package pl.mojealterego.gradlapar.domain

/**
 * Punkt 94 — entitlements: plan (+ czasowe odblokowania z reklam
 * rewarded, punkt 95) → co wolno. Bramkowanie jest miękkie: zablokowana
 * funkcja pokazuje ekran planów z jasną informacją i przyciskiem powrotu;
 * gra offline nigdy nie jest blokowana.
 */

/** Czasowe odblokowanie funkcji, np. po reklamie rewarded (punkt 95). */
data class TemporaryUnlock(
    val feature: Feature,
    val expiresAtMillis: Long
) {
    fun activeAt(nowMillis: Long): Boolean = nowMillis < expiresAtMillis
}

sealed interface GateResult {
    data object Allowed : GateResult

    /** Funkcja niedostępna; UI pokazuje ekran planów (bez dark patterns). */
    data class Locked(
        val feature: Feature,
        val requiredPlan: Plan,
        val currentPlan: Plan,
        /** Czy można odblokować czasowo reklamą rewarded (Free/Basic). */
        val rewardedUnlockAvailable: Boolean
    ) : GateResult
}

data class Entitlements(
    val plan: Plan = Plan.FREE,
    val temporaryUnlocks: List<TemporaryUnlock> = emptyList(),
    /** Zużycie LLM w bieżącej dobie (licznik po stronie aplikacji/serwera). */
    val llmUsedToday: Int = 0,
    /** Bonus LLM z reklam rewarded na dziś. */
    val llmBonusToday: Int = 0,
    /**
     * Punkt 150: termin planu potwierdzonego przez serwer konta
     * (planExpiresAt). Cache planu w aplikacji jest ważny tylko do
     * tego terminu; płatny plan bez terminu / po terminie = Free
     * (fail-closed, patrz PlanCache150 w PlayBilling141.kt).
     */
    val planExpiresAtMillis: Long? = null
) {
    val limits: PlanLimits get() = PlanCatalog.limitsOf(plan)

    fun has(feature: Feature, nowMillis: Long): Boolean =
        plan.atLeast(feature.minimumPlan) ||
            temporaryUnlocks.any { it.feature == feature && it.activeAt(nowMillis) }

    fun check(feature: Feature, nowMillis: Long): GateResult =
        if (has(feature, nowMillis)) GateResult.Allowed
        else GateResult.Locked(
            feature = feature,
            requiredPlan = feature.minimumPlan,
            currentPlan = plan,
            // Rewarded tylko tam, gdzie są reklamy (Free/Basic) i tylko
            // dla funkcji, które da się sensownie odblokować czasowo.
            rewardedUnlockAvailable = limits.ads && feature in REWARDED_UNLOCKABLE
        )

    /** Pozostałe wywołania LLM dziś (plan + bonus rewarded − zużycie). */
    fun llmRemainingToday(): Int =
        (limits.llmCallsPerDay + llmBonusToday - llmUsedToday).coerceAtLeast(0)

    fun canUseLlm(): Boolean = llmRemainingToday() > 0

    fun canAddCustomCard(currentCount: Int): Boolean =
        limits.customCards < 0 || currentCount < limits.customCards

    fun canUseCardPack(packIndex: Int): Boolean =
        limits.cardPacks < 0 || packIndex < limits.cardPacks

    fun canJoinRoom(playersInRoom: Int, withCamera: Boolean, nowMillis: Long): Boolean {
        if (playersInRoom <= 2) {
            if (!has(Feature.ONLINE_PRIVATE_ROOM, nowMillis)) return false
        } else {
            if (!has(Feature.ONLINE_GROUPS, nowMillis)) return false
            if (limits.groupPlayers in 1 until playersInRoom) return false
        }
        if (withCamera && !limits.camera &&
            !has(Feature.ONLINE_CAMERA, nowMillis)
        ) return false
        return true
    }

    val showAds: Boolean get() = limits.ads

    companion object {
        /** Funkcje odblokowywalne czasowo reklamą rewarded. */
        val REWARDED_UNLOCKABLE: Set<Feature> = setOf(
            Feature.PREMIUM_CARD_PACKS,
            Feature.LLM_CARDS,
            Feature.ONLINE_PRIVATE_ROOM
        )

        /** Domyślnie każdy startuje jako Free — pełna gra offline. */
        val FREE = Entitlements(Plan.FREE)
    }
}
