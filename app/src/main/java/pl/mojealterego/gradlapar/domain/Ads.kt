package pl.mojealterego.gradlapar.domain

/**
 * Punkt 95/144/147 — polityka reklam. Od punktu 144 działa prawdziwy
 * klient AdMob (data/AdMobClient144.kt); punkt 147 usunął martwy
 * placeholder z punktu 95 (adapter, baner i stringi atrapy), więc
 * żadna reklama ani nagroda nie jest udawana: release bez ID
 * właściciela = reklamy wyłączone (fail-closed w AdMob144).
 *
 * Zasady:
 * - reklamy tylko Free/Basic (od Pro brak — punkt 94),
 * - nigdy w trakcie rozgrywki: tylko ekrany przejść / menu / rewarded
 *   na wyraźne życzenie użytkownika,
 * - limity częstotliwości (bez psucia gry),
 * - RODO: bez zgody tylko reklamy niespersonalizowane; zgoda zbierana
 *   przed pierwszą reklamą, możliwa do wycofania; aplikacja 18+.
 */

/** Miejsca reklamowe w aplikacji. */
enum class AdPlacement {
    /** Baner w menu głównym (nie na ekranie gry). */
    MENU_BANNER,

    /** Pełnoekranowa między sesjami, max wg polityki częstotliwości. */
    BETWEEN_SESSIONS,

    /** Rewarded: użytkownik sam wybiera, w zamian czasowe odblokowanie. */
    REWARDED_UNLOCK
}

/** Stan zgody RODO na reklamy spersonalizowane. */
enum class AdConsent {
    /** Jeszcze nie zapytano — nie pokazujemy reklam spersonalizowanych. */
    UNKNOWN,

    /** Zgoda na spersonalizowane. */
    PERSONALIZED,

    /** Tylko niespersonalizowane (odmowa lub brak zgody). */
    NON_PERSONALIZED
}

/** Historia pokazów do limitów częstotliwości (czasy w ms). */
data class AdHistory(
    val interstitialShownAt: List<Long> = emptyList(),
    val rewardedShownToday: Int = 0,
    val sessionStartedAtMillis: Long = 0L,
    val roundsPlayedThisSession: Int = 0
)

object AdPolicy {
    /** Minimalny odstęp między reklamami pełnoekranowymi. */
    const val INTERSTITIAL_MIN_GAP_MINUTES: Long = 10

    /** Maks. reklam pełnoekranowych na dobę. */
    const val INTERSTITIAL_MAX_PER_DAY: Int = 4

    /** Maks. rewarded na dobę (ochrona przed farmingiem odblokowań). */
    const val REWARDED_MAX_PER_DAY: Int = 5

    /** Czasowe odblokowanie po rewarded. */
    const val REWARDED_UNLOCK_HOURS: Int = 24

    /** Bonus wywołań LLM po rewarded na LLM (Free/Basic). */
    const val REWARDED_LLM_BONUS: Int = 3

    /** Pierwsza reklama dopiero po tylu rundach w sesji. */
    const val MIN_ROUNDS_BEFORE_INTERSTITIAL: Int = 3

    /**
     * Decyzja, czy wolno pokazać reklamę. Zwraca null = wolno,
     * inaczej kod powodu dla UI/logów.
     */
    fun blockReason(
        entitlements: Entitlements,
        placement: AdPlacement,
        consent: AdConsent,
        history: AdHistory,
        nowMillis: Long,
        ageConfirmed18: Boolean
    ): String? {
        if (!entitlements.showAds) return "plan_ad_free"       // Pro+
        if (!ageConfirmed18) return "age_not_confirmed"        // 18+
        if (consent == AdConsent.UNKNOWN &&
            placement != AdPlacement.REWARDED_UNLOCK
        ) return "consent_unknown" // najpierw ekran zgody
        when (placement) {
            AdPlacement.MENU_BANNER -> Unit // baner tylko w menu, bez limitu
            AdPlacement.BETWEEN_SESSIONS -> {
                if (history.roundsPlayedThisSession < MIN_ROUNDS_BEFORE_INTERSTITIAL) {
                    return "too_early_in_session"
                }
                val dayAgo = nowMillis - 24L * 60 * 60 * 1000
                val today = history.interstitialShownAt.count { it >= dayAgo }
                if (today >= INTERSTITIAL_MAX_PER_DAY) return "daily_cap"
                val last = history.interstitialShownAt.maxOrNull()
                if (last != null &&
                    nowMillis - last < INTERSTITIAL_MIN_GAP_MINUTES * 60_000
                ) return "frequency_cap"
            }
            AdPlacement.REWARDED_UNLOCK -> {
                if (history.rewardedShownToday >= REWARDED_MAX_PER_DAY) {
                    return "rewarded_daily_cap"
                }
            }
        }
        return null
    }

    /** Personalizacja tylko przy wyraźnej zgodzie (RODO). */
    fun isPersonalized(consent: AdConsent): Boolean =
        consent == AdConsent.PERSONALIZED

}
