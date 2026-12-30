package pl.mojealterego.gradlapar.ui

import pl.mojealterego.gradlapar.domain.Feature
import pl.mojealterego.gradlapar.domain.Plan

/**
 * Punkt 94 — teksty ekranu planów PL/EN. Osobny plik (integracja z
 * GameStrings przy składaniu APK): ceny oznaczone jako propozycja,
 * język bez dark patterns — jasno, co daje każdy plan i że Free
 * zostaje pełną grą offline.
 */
object PlanStrings {

    fun planName(plan: Plan): String = when (plan) {
        Plan.FREE -> "Free"
        Plan.BASIC -> "Basic"
        Plan.PRO -> "Pro"
        Plan.ULTRA -> "Ultra"
        Plan.MAX -> "Max"
    }

    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.PL -> "Plany"
        AppLanguage.EN -> "Plans"
    }

    fun subtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.PL ->
            "Free to pełna gra offline — bez konta i bez limitu czasu. " +
                "Płatne plany dokładają online, kamerę i więcej kart."
        AppLanguage.EN ->
            "Free is a complete offline game — no account, no time limit. " +
                "Paid plans add online play, camera and more cards."
    }

    fun currentPlan(lang: AppLanguage): String = when (lang) {
        AppLanguage.PL -> "Twój plan"
        AppLanguage.EN -> "Your plan"
    }

    fun perMonth(lang: AppLanguage): String = when (lang) {
        AppLanguage.PL -> "zł / mies."
        AppLanguage.EN -> "PLN / month"
    }

    fun perYear(lang: AppLanguage): String = when (lang) {
        AppLanguage.PL -> "zł / rok"
        AppLanguage.EN -> "PLN / year"
    }

    /**
     * Punkt 129: cena w formacie języka UI — PL przecinek dziesiętny,
     * EN kropka (wcześniej PlansScreen zawsze zamieniał kropkę na
     * przecinek, więc EN pokazywało „9,99 PLN"). Ceny proponowane.
     */
    fun priceText(plan: Plan, lang: AppLanguage): String {
        if (plan == Plan.FREE) return freePrice(lang)
        val price = pl.mojealterego.gradlapar.domain.PlanCatalog.priceOf(plan)
        fun amount(value: Double): String {
            val raw = "%.2f".format(java.util.Locale.US, value)
            return if (lang == AppLanguage.PL) raw.replace('.', ',') else raw
        }
        return "${amount(price.monthlyPln)} ${perMonth(lang)} · " +
            "${amount(price.yearlyPln)} ${perYear(lang)}"
    }

    fun freePrice(lang: AppLanguage): String = when (lang) {
        AppLanguage.PL -> "0 zł — na zawsze"
        AppLanguage.EN -> "0 PLN — forever"
    }

    fun priceNote(lang: AppLanguage): String = when (lang) {
        AppLanguage.PL ->
            "Ceny proponowane; ostateczne pokaże Google Play przed zakupem. " +
                "Subskrypcję możesz anulować w każdej chwili."
        AppLanguage.EN ->
            "Proposed prices; Google Play will show the final price before " +
                "purchase. You can cancel anytime."
    }

    fun choose(lang: AppLanguage): String = when (lang) {
        AppLanguage.PL -> "Wybieram"
        AppLanguage.EN -> "Choose"
    }

    fun back(lang: AppLanguage): String = when (lang) {
        AppLanguage.PL -> "Wróć do gry"
        AppLanguage.EN -> "Back to the game"
    }

    fun restore(lang: AppLanguage): String = when (lang) {
        AppLanguage.PL -> "Przywróć zakupy"
        AppLanguage.EN -> "Restore purchases"
    }

    fun featureName(feature: Feature, lang: AppLanguage): String = when (lang) {
        AppLanguage.PL -> when (feature) {
            Feature.PREMIUM_CARD_PACKS -> "Pakiety kart premium"
            Feature.LLM_CARDS -> "Karty generowane przez AI (LLM)"
            Feature.ONLINE_PRIVATE_ROOM -> "Prywatny pokój online"
            Feature.ONLINE_CAMERA -> "Kamera w pokoju (WebRTC)"
            Feature.ONLINE_GROUPS -> "Pokoje grupowe"
            Feature.AD_FREE -> "Bez reklam"
            Feature.GROUP_CAMERA_HD -> "Kamera grupowa HD"
            Feature.EXCLUSIVE_PACKS -> "Pakiety ekskluzywne, wczesny dostęp"
            Feature.PRIORITY_MATCHMAKING -> "Priorytet online"
            Feature.MULTI_DEVICE_SYNC -> "Synchronizacja urządzeń"
        }
        AppLanguage.EN -> when (feature) {
            Feature.PREMIUM_CARD_PACKS -> "Premium card packs"
            Feature.LLM_CARDS -> "AI-generated cards (LLM)"
            Feature.ONLINE_PRIVATE_ROOM -> "Private online room"
            Feature.ONLINE_CAMERA -> "In-room camera (WebRTC)"
            Feature.ONLINE_GROUPS -> "Group rooms"
            Feature.AD_FREE -> "No ads"
            Feature.GROUP_CAMERA_HD -> "Group HD camera"
            Feature.EXCLUSIVE_PACKS -> "Exclusive packs, early access"
            Feature.PRIORITY_MATCHMAKING -> "Online priority"
            Feature.MULTI_DEVICE_SYNC -> "Multi-device sync"
        }
    }

    /** Komunikat bramkowania: co, od jakiego planu, bez przymusu. */
    fun lockedMessage(feature: Feature, required: Plan, lang: AppLanguage): String =
        when (lang) {
            AppLanguage.PL ->
                "${featureName(feature, lang)} jest dostępne od planu " +
                    "${planName(required)}. Możesz grać dalej offline w planie Free."
            AppLanguage.EN ->
                "${featureName(feature, lang)} is available from the " +
                    "${planName(required)} plan. You can keep playing offline on Free."
        }

    fun rewardedOption(lang: AppLanguage): String = when (lang) {
        AppLanguage.PL -> "Albo odblokuj czasowo, oglądając reklamę"
        AppLanguage.EN -> "Or unlock temporarily by watching an ad"
    }

    fun adsLabel(ads: Boolean, lang: AppLanguage): String = when (lang) {
        AppLanguage.PL -> if (ads) "Z reklamami" else "Bez reklam"
        AppLanguage.EN -> if (ads) "With ads" else "No ads"
    }

    /** Punkt 97: uczciwe oznaczenie mock billingu w tej wersji APK. */
    fun mockNote(lang: AppLanguage): String = when (lang) {
        AppLanguage.PL ->
            "Wersja testowa: zakup jest symulowany lokalnie (mock) — " +
                "bez prawdziwej płatności. Plan zmienia się tylko na tym " +
                "urządzeniu, do testów bramkowania."
        AppLanguage.EN ->
            "Test build: purchases are simulated locally (mock) — no real " +
                "payment. The plan changes only on this device, for gating tests."
    }

    /** Limit LLM/dobę wg uzgodnionej macierzy (punkt 97 = punkt 94). */
    fun llmLimitLabel(plan: Plan, lang: AppLanguage): String {
        val limit = pl.mojealterego.gradlapar.domain.PlanCatalog
            .limitsOf(plan).llmCallsPerDay
        return when (lang) {
            AppLanguage.PL -> if (plan == Plan.FREE)
                "AI (LLM): 0/dobę (+3 za reklamę rewarded); bot CÉLESTE działa offline"
            else "AI (LLM): $limit wywołań/dobę"
            AppLanguage.EN -> if (plan == Plan.FREE)
                "AI (LLM): 0/day (+3 per rewarded ad); CÉLESTE works offline"
            else "AI (LLM): $limit calls/day"
        }
    }

    fun rewardedLlm(lang: AppLanguage): String = when (lang) {
        AppLanguage.PL -> "Reklama z nagrodą: +3 wywołania AI na dziś"
        AppLanguage.EN -> "Rewarded ad: +3 AI calls today"
    }

    fun unlimited(lang: AppLanguage): String = when (lang) {
        AppLanguage.PL -> "bez limitu"
        AppLanguage.EN -> "unlimited"
    }
}
