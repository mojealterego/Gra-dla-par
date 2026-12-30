package pl.mojealterego.gradlapar.data

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import pl.mojealterego.gradlapar.AdsBuildFlag144
import pl.mojealterego.gradlapar.domain.AdConsent
import pl.mojealterego.gradlapar.domain.AdLoadError144
import pl.mojealterego.gradlapar.domain.AdMobConfig144
import pl.mojealterego.gradlapar.domain.AdMobPolicy144
import pl.mojealterego.gradlapar.domain.AdsMode144
import pl.mojealterego.gradlapar.domain.RewardedGrant144
import pl.mojealterego.gradlapar.domain.UmpConsent144

/**
 * Punkt 144 — prawdziwy klient Google Mobile Ads (AdMob) 24.4.0 + UMP
 * 4.0.0 za polityką domenową z punktów 95/144.
 *
 * Konfiguracja wyłącznie z meta-data manifestu (placeholdery Gradle:
 * debug = testowe ID Google, release = ID właściciela z właściwości
 * admob*, brak = puste). Brak/błędna konfiguracja albo testowe ID
 * w release = [AdsMode144.DISABLED]: SDK nie jest inicjalizowane,
 * UMP nie jest wołane, żadna reklama nie jest udawana — UI pokazuje
 * uczciwy komunikat o niedostępności.
 *
 * Kolejność zgodna z wymogami Google: najpierw zgoda UMP
 * (requestConsentInfoUpdate + formularz, gdy wymagany), dopiero gdy
 * canRequestAds — MobileAds.initialize i ładowanie reklam. Aplikacja
 * 18+: tagi child-directed/under-age = false, max content rating MA.
 * Bez zgody na personalizację żądania mają extras npa=1.
 *
 * Rewarded odblokowuje wyłącznie w callbacku nagrody SDK
 * (OnUserEarnedRewardListener) po walidacji [RewardedGrant144];
 * zamknięcie reklamy bez nagrody niczego nie nadaje. Plany od Pro
 * nie widzą reklam (bramka AdPolicy/Entitlements w UI, punkt 95).
 */
class AdMobClient144(context: Context) {

    private val appContext = context.applicationContext

    /** Konfiguracja z meta-data manifestu (pusta, gdy nieskonfigurowana). */
    val config: AdMobConfig144 = readConfig(appContext)

    /** Tryb reklam po walidacji domenowej (testowe ID tylko w debug). */
    val mode: AdsMode144 = AdMobPolicy144.mode(config, AdsBuildFlag144.DEBUG)

    val isEnabled: Boolean get() = mode != AdsMode144.DISABLED

    @Volatile private var initialized = false
    @Volatile private var consent: AdConsent = AdConsent.UNKNOWN
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var loadingInterstitial = false
    private var loadingRewarded = false

    /** Aktualna zgoda domenowa z UMP (UNKNOWN do czasu gatherConsent). */
    val adConsent: AdConsent get() = consent

    /** Czy UMP wymaga przycisku opcji prywatności w UI. */
    fun privacyOptionsRequired(): Boolean {
        if (!isEnabled) return false
        val info = UserMessagingPlatform.getConsentInformation(appContext)
        // UMP 4.0.0: status to enum; domena trzyma wartość liczbową.
        return UmpConsent144.privacyOptionsRequired(
            when (info.privacyOptionsRequirementStatus) {
                com.google.android.ump.ConsentInformation
                    .PrivacyOptionsRequirementStatus.REQUIRED ->
                    UmpConsent144.PRIVACY_OPTIONS_REQUIRED
                com.google.android.ump.ConsentInformation
                    .PrivacyOptionsRequirementStatus.NOT_REQUIRED -> 2
                else -> 0
            }
        )
    }

    /**
     * Zbieranie zgody UMP: aktualizacja informacji, formularz zgody,
     * gdy wymagany (EOG), potem — tylko przy canRequestAds —
     * inicjalizacja SDK i preload interstitial/rewarded. Callback
     * zawsze wołany (też przy błędzie UMP: zgoda UNKNOWN, zero reklam).
     * Przy wyłączonych reklamach callback od razu, bez wołania SDK.
     */
    fun gatherConsent(activity: Activity, onDone: (AdConsent) -> Unit) {
        if (!isEnabled) {
            onDone(AdConsent.UNKNOWN)
            return
        }
        val consentInformation =
            UserMessagingPlatform.getConsentInformation(appContext)
        val params = ConsentRequestParameters.Builder()
            // Aplikacja 18+: formularz dla dorosłych, bez tagu UAC.
            .setTagForUnderAgeOfConsent(false)
            .build()
        consentInformation.requestConsentInfoUpdate(
            activity, params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(
                    activity
                ) {
                    // Błąd formularza też kończy przepływ: decyduje
                    // canRequestAds + status, nie sam formularz.
                    finishConsentGathering(onDone)
                }
            },
            {
                // Błąd UMP (np. brak sieci): jeśli wcześniejsza zgoda
                // pozwala żądać reklam, SDK działa; inaczej UNKNOWN.
                finishConsentGathering(onDone)
            }
        )
    }

    private fun finishConsentGathering(onDone: (AdConsent) -> Unit) {
        val info = UserMessagingPlatform.getConsentInformation(appContext)
        consent = UmpConsent144.toDomain(info.consentStatus)
        if (UmpConsent144.canRequestAds(info.canRequestAds(), info.consentStatus)) {
            initializeSdk()
            preloadInterstitial()
            preloadRewarded()
        }
        onDone(consent)
    }

    /** Formularz opcji prywatności UMP (wycofanie/zmiana zgody). */
    fun showPrivacyOptions(activity: Activity, onDone: (AdConsent) -> Unit) {
        if (!isEnabled) {
            onDone(consent)
            return
        }
        UserMessagingPlatform.showPrivacyOptionsForm(activity) {
            finishConsentGathering(onDone)
        }
    }

    private fun initializeSdk() {
        if (initialized || !isEnabled) return
        initialized = true
        MobileAds.setRequestConfiguration(
            RequestConfiguration.Builder()
                .setTagForChildDirectedTreatment(
                    RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_FALSE
                )
                .setTagForUnderAgeOfConsent(
                    RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_FALSE
                )
                // Odbiorcy dorośli (18+): dopuszczalna treść MA.
                .setMaxAdContentRating(
                    RequestConfiguration.MAX_AD_CONTENT_RATING_MA
                )
                .build()
        )
        MobileAds.initialize(appContext) { }
    }

    /** Żądanie reklamy; bez zgody na personalizację extras npa=1. */
    private fun adRequest(): AdRequest {
        val builder = AdRequest.Builder()
        if (consent != AdConsent.PERSONALIZED) {
            val extras = Bundle().apply { putString("npa", "1") }
            builder.addNetworkExtrasBundle(AdMobAdapter::class.java, extras)
        }
        return builder.build()
    }

    private fun canLoad(): Boolean =
        isEnabled && initialized && consent != AdConsent.UNKNOWN

    // --- Baner (menu główne, nigdy ekran gry) ---

    /**
     * Prawdziwy AdView banera adaptacyjnego albo null, gdy reklamy
     * wyłączone/brak zgody (UI pokazuje wtedy komunikat, nie atrapę).
     */
    fun createBannerView(
        activity: Activity,
        widthDp: Int,
        onLoaded: () -> Unit,
        onFailed: (String) -> Unit
    ): AdView? {
        if (!canLoad()) return null
        val adView = AdView(activity)
        adView.adUnitId = config.bannerUnitId
        adView.setAdSize(
            AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
                activity, widthDp.coerceAtLeast(320)
            )
        )
        adView.adListener = object : AdListener() {
            override fun onAdLoaded() = onLoaded()
            override fun onAdFailedToLoad(error: LoadAdError) =
                onFailed(AdLoadError144.errorCode(error.code))
        }
        adView.loadAd(adRequest())
        return adView
    }

    // --- Interstitial (między sesjami, limity AdPolicy w UI) ---

    fun preloadInterstitial() {
        if (!canLoad() || interstitialAd != null || loadingInterstitial) return
        loadingInterstitial = true
        InterstitialAd.load(
            appContext, config.interstitialUnitId, adRequest(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    loadingInterstitial = false
                    interstitialAd = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    loadingInterstitial = false
                    interstitialAd = null
                }
            }
        )
    }

    val isInterstitialReady: Boolean get() = interstitialAd != null

    /**
     * Pokazanie interstitial, jeśli załadowana. [onShown] wołane
     * dopiero z callbacku SDK (wtedy UI zapisuje czas do limitów);
     * brak reklamy/błąd = [onUnavailable] i preload kolejnej.
     */
    fun showInterstitial(
        activity: Activity,
        onShown: () -> Unit,
        onUnavailable: (String) -> Unit
    ) {
        val ad = interstitialAd
        if (!canLoad() || ad == null) {
            preloadInterstitial()
            onUnavailable(if (isEnabled) "ads_not_loaded" else "ads_disabled")
            return
        }
        interstitialAd = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() = onShown()
            override fun onAdDismissedFullScreenContent() = preloadInterstitial()
            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                preloadInterstitial()
                onUnavailable(AdLoadError144.errorCode(error.code))
            }
        }
        ad.show(activity)
    }

    // --- Rewarded (na wyraźne życzenie, nagroda tylko z callbacka) ---

    fun preloadRewarded() {
        if (!canLoad() || rewardedAd != null || loadingRewarded) return
        loadingRewarded = true
        RewardedAd.load(
            appContext, config.rewardedUnitId, adRequest(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    loadingRewarded = false
                    rewardedAd = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    loadingRewarded = false
                    rewardedAd = null
                }
            }
        )
    }

    val isRewardedReady: Boolean get() = rewardedAd != null

    /**
     * Pokazanie rewarded. [onRewardEarned] wyłącznie po prawdziwym
     * callbacku nagrody SDK o dodatniej wartości; zamknięcie bez
     * nagrody = [onClosedWithoutReward], brak reklamy/błąd =
     * [onUnavailable]. Żadna ścieżka nie nadaje odblokowania sama.
     */
    fun showRewarded(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onClosedWithoutReward: () -> Unit,
        onUnavailable: (String) -> Unit
    ) {
        val ad = rewardedAd
        if (!canLoad() || ad == null) {
            preloadRewarded()
            onUnavailable(if (isEnabled) "ads_not_loaded" else "ads_disabled")
            return
        }
        rewardedAd = null
        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                preloadRewarded()
                if (!earned) onClosedWithoutReward()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                preloadRewarded()
                onUnavailable(AdLoadError144.errorCode(error.code))
            }
        }
        ad.show(activity) { rewardItem ->
            if (RewardedGrant144.isEarned(rewardItem.amount)) {
                earned = true
                onRewardEarned()
            }
        }
    }

    companion object {
        private const val META_APP_ID = "com.google.android.gms.ads.APPLICATION_ID"
        private const val META_BANNER =
            "pl.mojealterego.gradlapar.ADMOB_BANNER_UNIT_ID"
        private const val META_INTERSTITIAL =
            "pl.mojealterego.gradlapar.ADMOB_INTERSTITIAL_UNIT_ID"
        private const val META_REWARDED =
            "pl.mojealterego.gradlapar.ADMOB_REWARDED_UNIT_ID"

        /** Odczyt konfiguracji z meta-data; błąd odczytu = pusta (wyłączone). */
        fun readConfig(context: Context): AdMobConfig144 = try {
            val info = context.packageManager.getApplicationInfo(
                context.packageName, PackageManager.GET_META_DATA
            )
            val meta = info.metaData
            fun value(key: String): String =
                meta?.getString(key)?.trim() ?: ""
            AdMobConfig144(
                appId = value(META_APP_ID),
                bannerUnitId = value(META_BANNER),
                interstitialUnitId = value(META_INTERSTITIAL),
                rewardedUnitId = value(META_REWARDED)
            )
        } catch (e: Exception) {
            AdMobConfig144.EMPTY
        }
    }
}
