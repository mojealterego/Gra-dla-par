package pl.mojealterego.gradlapar.domain

/**
 * Punkt 141 — czysta warstwa domenowa prawdziwego klienta Google Play
 * Billing (mapowania i polityki, bez zależności od Androida/Play, żeby
 * dało się je testować jednostkowo). Adapter Androida:
 * data/PlayBillingClient141.kt (Play Billing Library 9.2.1).
 *
 * Zasady (bez zmian względem punktów 96/131/135):
 *  - plan nadaje WYŁĄCZNIE backend po POST /billing/verify z Bearer
 *    konta; klient Play dostarcza tylko token zakupu;
 *  - mock (MockBillingClient) działa wyłącznie w jawnym trybie dev
 *    (BillingBuildFlag141.DEV_MOCK, tylko build debug) i jest oznaczony
 *    w UI; w produkcji brak produktów Play Console = uczciwy komunikat,
 *    nigdy udawany zakup ani lokalne nadanie planu.
 */

/** Tryb billingu aplikacji. */
enum class BillingMode141 {
    /** Prawdziwy Google Play Billing (produkcja/release). */
    PLAY,

    /** Jawny tryb testowy/dev: MockBillingClient, tokeny MOCK-. */
    DEV_MOCK
}

object BillingModePolicy141 {
    /**
     * Mock tylko, gdy build jawnie go włącza (debug). Release zawsze
     * PLAY — niezależnie od konta/serwera (brak konta = komunikat,
     * nie ciche przejście na mock jak przed punktem 141).
     */
    fun mode(devMockBuildFlag: Boolean): BillingMode141 =
        if (devMockBuildFlag) BillingMode141.DEV_MOCK else BillingMode141.PLAY
}

/**
 * Kody odpowiedzi Play Billing (BillingClient.BillingResponseCode) —
 * wartości liczbowe biblioteki, mapowane na stabilne kody błędów UI/logów
 * (bez treści wrażliwych). USER_CANCELED to osobny wynik, nie błąd.
 */
object PlayResponse141 {
    const val SERVICE_TIMEOUT = -3
    const val FEATURE_NOT_SUPPORTED = -2
    const val SERVICE_DISCONNECTED = -1
    const val OK = 0
    const val USER_CANCELED = 1
    const val SERVICE_UNAVAILABLE = 2
    const val BILLING_UNAVAILABLE = 3
    const val ITEM_UNAVAILABLE = 4
    const val DEVELOPER_ERROR = 5
    const val ERROR = 6
    const val ITEM_ALREADY_OWNED = 7
    const val ITEM_NOT_OWNED = 8
    const val NETWORK_ERROR = 12

    fun isUserCancelled(responseCode: Int): Boolean = responseCode == USER_CANCELED

    fun errorCode(responseCode: Int): String = when (responseCode) {
        OK -> "ok"
        USER_CANCELED -> "user_cancelled"
        SERVICE_DISCONNECTED, SERVICE_UNAVAILABLE, SERVICE_TIMEOUT -> "play_service_unavailable"
        BILLING_UNAVAILABLE -> "play_billing_unavailable"
        ITEM_UNAVAILABLE -> "play_item_unavailable"
        DEVELOPER_ERROR -> "play_developer_error"
        ITEM_ALREADY_OWNED -> "play_item_already_owned"
        ITEM_NOT_OWNED -> "play_item_not_owned"
        NETWORK_ERROR -> "play_network_error"
        FEATURE_NOT_SUPPORTED -> "play_feature_not_supported"
        else -> "play_error_$responseCode"
    }

    /** Czy warto ponowić połączenie z usługą Play po tym kodzie. */
    fun isRetryable(responseCode: Int): Boolean = responseCode in setOf(
        SERVICE_DISCONNECTED, SERVICE_UNAVAILABLE, SERVICE_TIMEOUT, NETWORK_ERROR
    )
}

/** Stany zakupu Play (Purchase.PurchaseState). */
object PlayPurchaseState141 {
    const val UNSPECIFIED = 0
    const val PURCHASED = 1
    const val PENDING = 2

    /**
     * PURCHASED -> ACTIVE, PENDING -> PENDING (plan jeszcze nie nadany),
     * UNSPECIFIED -> EXPIRED (nie nadaje planu; serwer i tak weryfikuje).
     */
    fun toDomain(playState: Int): PurchaseState = when (playState) {
        PURCHASED -> PurchaseState.ACTIVE
        PENDING -> PurchaseState.PENDING
        else -> PurchaseState.EXPIRED
    }
}

/**
 * Oferta subskrypcji z ProductDetails (base plan / oferta promocyjna).
 * [billingPeriod] to okres ostatniej (docelowej) fazy cenowej ISO 8601
 * z Play, np. "P1M"/"P1Y"; [formattedPrice] to cena sformatowana przez
 * Play dla kraju użytkownika (jedyna prawdziwa cena w UI produkcyjnym).
 */
data class PlayOffer141(
    val productId: String,
    val basePlanId: String?,
    val offerId: String?,
    val offerToken: String,
    val billingPeriod: String?,
    val formattedPrice: String?
)

object PlayOfferPolicy141 {
    fun expectedPeriod(period: BillingPeriod): String = when (period) {
        BillingPeriod.MONTHLY -> "P1M"
        BillingPeriod.YEARLY -> "P1Y"
    }

    /**
     * Wybór oferty do launchBillingFlow: preferowany base plan bez
     * oferty promocyjnej (offerId == null) o okresie zgodnym z produktem
     * katalogu; potem dowolna oferta o zgodnym okresie; potem pierwsza.
     * Null = brak ofert (produkt nieskonfigurowany w Play Console).
     */
    fun chooseOffer(product: SubscriptionProduct, offers: List<PlayOffer141>): PlayOffer141? {
        val own = offers.filter { it.productId == product.productId && it.offerToken.isNotBlank() }
        if (own.isEmpty()) return null
        val period = expectedPeriod(product.period)
        return own.firstOrNull { it.offerId == null && it.billingPeriod == period }
            ?: own.firstOrNull { it.billingPeriod == period }
            ?: own.firstOrNull { it.offerId == null }
            ?: own.first()
    }
}

/** Wynik pobrania katalogu produktów z Play (queryProductDetails). */
sealed interface PlayCatalogResult141 {
    /** Produkty znalezione w Play; [unfetchedProductIds] = brak w Play Console. */
    data class Available(
        val offersByProductId: Map<String, PlayOffer141>,
        val unfetchedProductIds: List<String>
    ) : PlayCatalogResult141 {
        fun offerFor(productId: String): PlayOffer141? = offersByProductId[productId]
        val isComplete: Boolean get() = unfetchedProductIds.isEmpty()
    }

    /** Połączenie/katalog niedostępne (brak Play, błąd usługi, brak produktów). */
    data class Unavailable(val errorCode: String) : PlayCatalogResult141
}

/** Zdarzenie z PurchasesUpdatedListener po zmapowaniu na domenę. */
sealed interface PlayPurchaseEvent141 {
    /** Zakupy do weryfikacji na serwerze (PURCHASED) / oczekujące (PENDING). */
    data class Updated(val purchases: List<Purchase>) : PlayPurchaseEvent141

    data object UserCancelled : PlayPurchaseEvent141
    data class Failed(val errorCode: String) : PlayPurchaseEvent141
}

object PlayPurchaseMapping141 {
    /**
     * Zakup Play -> domena. expiresAtMillis = 0: klient NIE zna końca
     * okresu (zna go tylko Play Developer API po stronie serwera), więc
     * lokalnie zakup nigdy sam nie nadaje planu (grantsPlanAt = false);
     * plan ustawia odpowiedź /billing/verify.
     */
    fun toDomain(
        productIds: List<String>,
        purchaseToken: String,
        playState: Int,
        acknowledged: Boolean
    ): Purchase? {
        val productId = productIds.firstOrNull { ProductCatalog.byId(it) != null } ?: return null
        if (purchaseToken.isBlank()) return null
        return Purchase(
            productId = productId,
            purchaseToken = purchaseToken,
            state = PlayPurchaseState141.toDomain(playState),
            expiresAtMillis = 0L,
            acknowledged = acknowledged
        )
    }

    /** Acknowledge tylko opłaconego, jeszcze niepotwierdzonego zakupu. */
    fun needsAcknowledge(purchase: Purchase): Boolean =
        purchase.state == PurchaseState.ACTIVE && !purchase.acknowledged
}

/**
 * Punkt 150 (audyt atrap): cache planu na urządzeniu.
 *
 * Luka przed punktem 150: GameScreen czytał plan z SharedPreferences
 * ("plan_mock") bez terminu i bez rewalidacji — plan z mocka debug
 * albo po wygaśnięciu/anulowaniu subskrypcji działał w release
 * bez końca (fałszywy zakup). Teraz:
 *  - PLAY (release): płatny plan z cache tylko z terminem
 *    planExpiresAt potwierdzonym przez serwer konta i tylko do
 *    tego terminu; legacy "plan_mock" bez terminu jest ignorowany;
 *  - DEV_MOCK (debug): jak dotąd, oznaczony w UI;
 *  - czasowe odblokowania rewarded przycinane do maks. 24 h od
 *    teraz, bonus LLM do limitu dobowego (15), liczniki nieujemne.
 */
object PlanCache150 {
    const val MAX_UNLOCK_AHEAD_MS: Long = 24L * 3_600_000L
    const val MAX_LLM_BONUS_TODAY: Int = 15

    fun initialPlan(
        mode: BillingMode141,
        storedPlan: Plan,
        storedExpiresAtMillis: Long?,
        nowMillis: Long
    ): Plan = when {
        storedPlan == Plan.FREE -> Plan.FREE
        mode == BillingMode141.DEV_MOCK -> storedPlan
        storedExpiresAtMillis != null && storedExpiresAtMillis > nowMillis -> storedPlan
        else -> Plan.FREE
    }

    /** Czy zapisany płatny plan odrzucono (UI pokazuje komunikat T699). */
    fun storedPlanRejected(
        mode: BillingMode141,
        storedPlan: Plan,
        storedExpiresAtMillis: Long?,
        nowMillis: Long
    ): Boolean = storedPlan != Plan.FREE &&
        initialPlan(mode, storedPlan, storedExpiresAtMillis, nowMillis) == Plan.FREE

    fun sanitizeUnlocks(
        unlocks: List<TemporaryUnlock>,
        nowMillis: Long
    ): List<TemporaryUnlock> = unlocks
        .filter { it.activeAt(nowMillis) }
        .map {
            if (it.expiresAtMillis > nowMillis + MAX_UNLOCK_AHEAD_MS)
                it.copy(expiresAtMillis = nowMillis + MAX_UNLOCK_AHEAD_MS)
            else it
        }

    fun sanitizeLlmBonus(bonus: Int): Int = bonus.coerceIn(0, MAX_LLM_BONUS_TODAY)

    fun sanitizeLlmUsed(used: Int): Int = used.coerceAtLeast(0)
}

/** Ponawianie połączenia z usługą Play: backoff wykładniczy z limitem. */
object PlayReconnectPolicy141 {
    const val MAX_ATTEMPTS = 5
    private val DELAYS_MS = listOf(1_000L, 2_000L, 4_000L, 8_000L, 16_000L)

    /** Opóźnienie przed próbą [attempt] (0-based) albo null = koniec prób. */
    fun delayBeforeRetryMs(attempt: Int): Long? = DELAYS_MS.getOrNull(attempt)
}
