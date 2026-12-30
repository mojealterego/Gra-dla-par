package pl.mojealterego.gradlapar.domain

/**
 * Punkt 144 — prawdziwy Google Mobile Ads (AdMob) + UMP: czysta warstwa
 * domenowa (walidacja konfiguracji, tryb reklam, mapowanie zgody UMP,
 * nagroda rewarded), bez zależności od Androida/SDK, żeby dało się ją
 * testować jednostkowo. Adapter Androida: data/AdMobClient144.kt
 * (play-services-ads 24.4.0 + user-messaging-platform 4.0.0).
 *
 * Zasady (bez zmian względem punktu 95):
 *  - reklamy tylko Free/Basic (od Pro brak), nigdy w trakcie rozgrywki,
 *    limity częstotliwości z [AdPolicy], aplikacja 18+;
 *  - inicjalizacja SDK tylko przy poprawnej konfiguracji: brak App ID /
 *    jednostek = reklamy wyłączone i uczciwy komunikat w UI, nigdy
 *    udawana reklama ani udawana nagroda;
 *  - testowe ID Google wyłącznie w buildzie debug; w release testowe ID
 *    są odrzucane (fail-closed), prawdziwe ID właściciela wchodzą przez
 *    manifestPlaceholders z właściwości Gradle, nie z repozytorium;
 *  - zgoda UMP przed personalizacją; rewarded odblokowuje wyłącznie po
 *    prawdziwym callbacku nagrody z SDK.
 */

/** Konfiguracja AdMob z meta-data manifestu (placeholdery Gradle). */
data class AdMobConfig144(
    val appId: String,
    val bannerUnitId: String,
    val interstitialUnitId: String,
    val rewardedUnitId: String
) {
    fun unitIdFor(placement: AdPlacement): String = when (placement) {
        AdPlacement.MENU_BANNER -> bannerUnitId
        AdPlacement.BETWEEN_SESSIONS -> interstitialUnitId
        AdPlacement.REWARDED_UNLOCK -> rewardedUnitId
    }

    companion object {
        val EMPTY = AdMobConfig144("", "", "", "")
    }
}

/** Tryb reklam aplikacji po walidacji konfiguracji. */
enum class AdsMode144 {
    /** Brak/błędna konfiguracja albo testowe ID w release: zero reklam. */
    DISABLED,

    /** Testowe ID Google w buildzie debug (reklamy testowe). */
    TEST_DEBUG,

    /** Prawdziwe ID właściciela (konto AdMob): reklamy produkcyjne. */
    PRODUCTION
}

object AdMobPolicy144 {
    /** Oficjalne testowe ID Google (dokumentacja AdMob). */
    const val TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val TEST_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
    const val TEST_INTERSTITIAL_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    const val TEST_REWARDED_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

    /** Numer wydawcy testowych ID Google. */
    const val TEST_PUBLISHER = "3940256099942544"

    private val APP_ID_REGEX = Regex("""ca-app-pub-(\d{16})~(\d{10})""")
    private val UNIT_ID_REGEX = Regex("""ca-app-pub-(\d{16})/(\d{10})""")

    fun isValidAppId(appId: String): Boolean = APP_ID_REGEX.matches(appId.trim())

    fun isValidUnitId(unitId: String): Boolean = UNIT_ID_REGEX.matches(unitId.trim())

    private fun publisherOf(id: String): String? =
        (APP_ID_REGEX.matchEntire(id.trim()) ?: UNIT_ID_REGEX.matchEntire(id.trim()))
            ?.groupValues?.get(1)

    fun isTestId(id: String): Boolean = publisherOf(id) == TEST_PUBLISHER

    /**
     * Powód odrzucenia konfiguracji albo null = konfiguracja poprawna.
     * Komplet: App ID + 3 jednostki, ten sam wydawca we wszystkich ID.
     */
    fun configError(config: AdMobConfig144): String? {
        if (!isValidAppId(config.appId)) return "ads_app_id_invalid"
        val units = listOf(
            config.bannerUnitId, config.interstitialUnitId, config.rewardedUnitId
        )
        if (units.any { !isValidUnitId(it) }) return "ads_unit_id_invalid"
        val publisher = publisherOf(config.appId)
        if (units.any { publisherOf(it) != publisher }) {
            return "ads_publisher_mismatch"
        }
        return null
    }

    /**
     * Tryb reklam: poprawna konfiguracja testowa działa tylko w debug;
     * testowe ID w release = DISABLED (nigdy nie wysyłamy testowych ID
     * do produkcji). Prawdziwe ID działają w obu buildach, ale build
     * debug dostaje testowe ID z placeholderów, więc produkcyjne ID
     * trafiają do debug wyłącznie po świadomej zmianie konfiguracji.
     */
    fun mode(config: AdMobConfig144, debugBuild: Boolean): AdsMode144 {
        if (configError(config) != null) return AdsMode144.DISABLED
        return if (isTestId(config.appId)) {
            if (debugBuild) AdsMode144.TEST_DEBUG else AdsMode144.DISABLED
        } else {
            AdsMode144.PRODUCTION
        }
    }

    /** Czy wolno w ogóle inicjalizować SDK (tylko poprawna konfiguracja). */
    fun canInitialize(config: AdMobConfig144, debugBuild: Boolean): Boolean =
        mode(config, debugBuild) != AdsMode144.DISABLED
}

/**
 * Mapowanie zgody UMP (User Messaging Platform) na domenę.
 * Wartości statusów = ConsentInformation.ConsentStatus z SDK UMP 4.0.0:
 * UNKNOWN=0, REQUIRED=1, NOT_REQUIRED=2, OBTAINED=3.
 */
object UmpConsent144 {
    const val STATUS_UNKNOWN = 0
    const val STATUS_REQUIRED = 1
    const val STATUS_NOT_REQUIRED = 2
    const val STATUS_OBTAINED = 3

    // PrivacyOptionsRequirementStatus: UNKNOWN=0, REQUIRED=1, NOT_REQUIRED=2.
    const val PRIVACY_OPTIONS_REQUIRED = 1

    /**
     * Zgoda domenowa: OBTAINED = użytkownik zgodził się w formularzu UMP
     * (personalizacja wg wyborów UMP). NOT_REQUIRED (poza EOG, formularz
     * niepotrzebny) mapujemy zachowawczo na niespersonalizowane.
     * REQUIRED/UNKNOWN = jeszcze nie wolno pokazywać reklam.
     */
    fun toDomain(consentStatus: Int): AdConsent = when (consentStatus) {
        STATUS_OBTAINED -> AdConsent.PERSONALIZED
        STATUS_NOT_REQUIRED -> AdConsent.NON_PERSONALIZED
        else -> AdConsent.UNKNOWN
    }

    /**
     * Czy wolno żądać reklam: SDK UMP mówi canRequestAds i status nie
     * wymaga formularza. Bez tego nie inicjalizujemy MobileAds ani nie
     * ładujemy żadnej reklamy (wymóg Google: zgoda przed personalizacją).
     */
    fun canRequestAds(canRequestAds: Boolean, consentStatus: Int): Boolean =
        canRequestAds && toDomain(consentStatus) != AdConsent.UNKNOWN

    /** Czy UI ma pokazać przycisk opcji prywatności UMP. */
    fun privacyOptionsRequired(requirementStatus: Int): Boolean =
        requirementStatus == PRIVACY_OPTIONS_REQUIRED
}

/** Mapowanie błędów ładowania reklam (LoadAdError.code z SDK). */
object AdLoadError144 {
    // AdRequest.ERROR_CODE_*: INTERNAL_ERROR=0, INVALID_REQUEST=1,
    // NETWORK_ERROR=2, NO_FILL=3, APP_ID_MISSING=8, MEDIATION_NO_FILL=9.
    fun errorCode(sdkCode: Int): String = when (sdkCode) {
        0 -> "ads_internal_error"
        1 -> "ads_invalid_request"
        2 -> "ads_network_error"
        3 -> "ads_no_fill"
        8 -> "ads_app_id_missing"
        9 -> "ads_mediation_no_fill"
        else -> "ads_error_$sdkCode"
    }
}

/**
 * Nagroda rewarded z prawdziwego callbacku SDK (OnUserEarnedReward).
 * Odblokowanie wyłącznie, gdy SDK zgłosił nagrodę o dodatniej wartości;
 * zamknięcie reklamy bez nagrody niczego nie odblokowuje.
 */
object RewardedGrant144 {
    fun isEarned(rewardAmount: Int): Boolean = rewardAmount > 0

    /**
     * Nadanie czasowego odblokowania po prawdziwej nagrodzie — ta sama
     * logika polityki z punktu 95 (24 h, bonus LLM),
     * ale wywoływana asynchronicznie z callbacku SDK.
     */
    fun grant(
        entitlements: Entitlements,
        feature: Feature,
        nowMillis: Long
    ): Entitlements = entitlements.copy(
        temporaryUnlocks = entitlements.temporaryUnlocks + TemporaryUnlock(
            feature,
            nowMillis + AdPolicy.REWARDED_UNLOCK_HOURS * 3_600_000L
        ),
        llmBonusToday = entitlements.llmBonusToday +
            if (feature == Feature.LLM_CARDS) AdPolicy.REWARDED_LLM_BONUS else 0
    )
}
