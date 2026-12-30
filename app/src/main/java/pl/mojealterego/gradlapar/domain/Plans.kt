package pl.mojealterego.gradlapar.domain

/**
 * Punkt 94 — plany Free / Basic / Pro / Ultra / Max.
 *
 * Zasady (bez dark patterns):
 * - Free to pełnowartościowa gra offline: wszystkie podstawowe gry i
 *   podstawowy pakiet kart działają bez konta, bez sieci i bez limitu czasu.
 * - Płatne plany dokładają online, kamerę, grupy, LLM i pakiety premium;
 *   niczego z Free nie zabieramy wstecz.
 * - Reklamy tylko Free i Basic; od Pro brak reklam.
 * - Ceny poniżej to PROPOZYCJA do walidacji (rynek PL), nie oferta;
 *   prawdziwe ceny ustawi Google Play Console (punkt 96).
 *
 * Czysta domena, testowalna na JVM. Schema v9 / id kart / nagrody bez zmian.
 */
enum class Plan(val rank: Int) {
    FREE(0), BASIC(1), PRO(2), ULTRA(3), MAX(4);

    fun atLeast(other: Plan): Boolean = rank >= other.rank
}

/** Funkcje bramkowane planem. Offline podstawowe NIE są tu bramkowane. */
enum class Feature(val minimumPlan: Plan) {
    /** Dodatkowe pakiety kart premium (poza podstawowym). */
    PREMIUM_CARD_PACKS(Plan.BASIC),

    /** Generowanie kart / podpowiedzi przez LLM. */
    LLM_CARDS(Plan.BASIC),

    /** Prywatny pokój online dla dwojga (bez kamery). */
    ONLINE_PRIVATE_ROOM(Plan.BASIC),

    /** Rozmowa wideo WebRTC w pokoju. */
    ONLINE_CAMERA(Plan.PRO),

    /** Pokoje grupowe (więcej niż 2 osoby). */
    ONLINE_GROUPS(Plan.PRO),

    /** Brak reklam (od Pro). */
    AD_FREE(Plan.PRO),

    /** Kamera grupowa / wyższa jakość wideo. */
    GROUP_CAMERA_HD(Plan.ULTRA),

    /** Pakiety ekskluzywne i wczesny dostęp do nowych gier. */
    EXCLUSIVE_PACKS(Plan.ULTRA),

    /** Priorytet w matchmakingu / kolejce serwerowej. */
    PRIORITY_MATCHMAKING(Plan.ULTRA),

    /** Synchronizacja postępów między urządzeniami (konto). */
    MULTI_DEVICE_SYNC(Plan.MAX)
}

/**
 * Limity planu. -1 = bez limitu (fair use opisany w docs/PLANY.md).
 * offlineGamesAll = wszystkie podstawowe gry offline (każdy plan, też Free).
 */
data class PlanLimits(
    val offlineGamesAll: Boolean,
    val cardPacks: Int,          // liczba pakietów kart (podstawowy = 1)
    val customCards: Int,        // własne karty użytkownika
    val llmCallsPerDay: Int,     // wywołania LLM / dobę
    val onlineRoomPlayers: Int,  // 0 = brak online; 2 = pokój dla dwojga
    val groupPlayers: Int,       // maks. osób w pokoju grupowym (0 = brak)
    val camera: Boolean,         // WebRTC wideo
    val ads: Boolean             // czy pokazujemy reklamy
) {
    val adFree: Boolean get() = !ads
}

/** Proponowana cena (PLN, brutto z VAT) — propozycja, nie oferta. */
data class PlanPrice(
    val monthlyPln: Double,
    val yearlyPln: Double
) {
    /** Oszczędność rocznej względem 12× miesięcznej, w procentach. */
    val yearlySavingPercent: Int
        get() = if (monthlyPln <= 0.0) 0
        else ((1.0 - yearlyPln / (monthlyPln * 12)) * 100).toInt()
}

object PlanCatalog {

    val limits: Map<Plan, PlanLimits> = mapOf(
        Plan.FREE to PlanLimits(
            offlineGamesAll = true, cardPacks = 1, customCards = 20,
            llmCallsPerDay = 0, onlineRoomPlayers = 0, groupPlayers = 0,
            camera = false, ads = true
        ),
        Plan.BASIC to PlanLimits(
            offlineGamesAll = true, cardPacks = 3, customCards = 100,
            llmCallsPerDay = 10, onlineRoomPlayers = 2, groupPlayers = 0,
            camera = false, ads = true
        ),
        Plan.PRO to PlanLimits(
            offlineGamesAll = true, cardPacks = -1, customCards = -1,
            llmCallsPerDay = 50, onlineRoomPlayers = 2, groupPlayers = 4,
            camera = true, ads = false
        ),
        Plan.ULTRA to PlanLimits(
            offlineGamesAll = true, cardPacks = -1, customCards = -1,
            llmCallsPerDay = 200, onlineRoomPlayers = 2, groupPlayers = 8,
            camera = true, ads = false
        ),
        Plan.MAX to PlanLimits(
            offlineGamesAll = true, cardPacks = -1, customCards = -1,
            llmCallsPerDay = 1000, // fair use, komunikowane wprost
            onlineRoomPlayers = 2, groupPlayers = 16,
            camera = true, ads = false
        )
    )

    /**
     * PROPOZYCJA cen (do walidacji przed startem, patrz docs/PLANY.md):
     * progi psychologiczne rynku PL, roczna ≈ 8× miesięcznej (-33%).
     */
    val prices: Map<Plan, PlanPrice> = mapOf(
        Plan.FREE to PlanPrice(0.0, 0.0),
        Plan.BASIC to PlanPrice(9.99, 79.99),
        Plan.PRO to PlanPrice(19.99, 159.99),
        Plan.ULTRA to PlanPrice(34.99, 279.99),
        Plan.MAX to PlanPrice(54.99, 439.99)
    )

    fun limitsOf(plan: Plan): PlanLimits = limits.getValue(plan)
    fun priceOf(plan: Plan): PlanPrice = prices.getValue(plan)

    /** Najtańszy plan dający funkcję (do ekranu planów, bez przymusu). */
    fun minimumPlanFor(feature: Feature): Plan = feature.minimumPlan
}
