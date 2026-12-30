package pl.mojealterego.gradlapar.domain

// Punkt 91 AAA: CÉLESTE — prywatny concierge The Dating Game, połączony
// z modelem przez backend (router LLM z punktu 89; kontrakt klienta poniżej,
// gdy endpointu jeszcze nie ma). Offline działa dotychczasowy bot regułowy
// (DatingBot z punktu 27) wzbogacony o ekstrakcję regułową.
//
// Bezpieczeństwo bez zmian względem punktu 27: tylko 18+ (weryfikacja poza
// czatem — rozmowa NIGDY nie ustawia ageVerified18/photoVerification/zgody),
// zdjęcie weryfikacyjne nieudostępniane innym graczom, filtr kontaktów
// w czacie (SafeChat), pierwsze spotkanie publiczne, DPIA przed publicznym
// startem (docs/DATING_BOT_CELESTE.md). Schema v9/id kart/nagrody bez zmian.

/**
 * Punkt 98 (korekta Andrzeja): nazwa AURELIA ROYALE usunięta — aplikacja
 * nazywa się Gra dla Par, a gra THE DATING GAME zostaje. CÉLESTE zostaje
 * wyłącznie jako imię concierge'a wewnątrz The Dating Game.
 */
object MaisonBrand {
    const val APP_TRADE_NAME: String = "Gra dla Par"
    const val APP_SUBTITLE_PL: String = "Podróż we Dwoje • Gra dla par"
    const val APP_SUBTITLE_EN: String = "Journey for Two • A Game for Couples"
    const val MAISON_TAGLINE_PL: String = "GRA DLA PAR"
    const val MAISON_TAGLINE_EN: String = "GRA DLA PAR"
    const val DATING_GAME_NAME: String = "THE DATING GAME"

    // CÉLESTE (fr. „niebiańska") — imię concierge'a z pięciogwiazdkowego
    // hotelu, nie „bota": dyskretna, elegancka, godna zaufania. Concierge
    // zbiera oczekiwania, proponuje dopasowanie i wyjaśnia je — niczego
    // nie wymusza, „nie" kończy rozmowę bez konsekwencji.
    const val BOT_NAME: String = "CÉLESTE"
    const val BOT_TITLE_PL: String = "prywatny concierge The Dating Game"
    const val BOT_TITLE_EN: String = "private concierge of The Dating Game"
    const val BOT_SIGNATURE: String = "◆ CÉLESTE"
}

enum class ConciergeRole { USER, CELESTE }
enum class ConciergeSource { MODEL, OFFLINE_RULES }
enum class ConciergePace { CALM, SPONTANEOUS }

data class ConciergeTurn(val role: ConciergeRole, val text: String)

/**
 * Profil wyekstrahowany z rozmowy. Celowo NIE zawiera pól weryfikacji:
 * 18+, zdjęcie i zgoda pochodzą wyłącznie z osobnych, zweryfikowanych
 * przepływów (punkt 27), nigdy z tekstu czatu ani odpowiedzi modelu.
 */
data class ExtractedDatingProfile(
    val goal: DatingGoal? = null,
    val place: IntimatePlace? = null,
    val radiusKm: Int? = null,
    val expectations: Set<String> = emptySet(),
    val boundaries: Set<String> = emptySet(),
    val preferences: Set<String> = emptySet(),
    val pace: ConciergePace? = null
) {
    val isComplete: Boolean
        get() = goal != null && radiusKm != null &&
            (goal != DatingGoal.INTIMATE_DATE || place != null)

    /** Łączy ekstrakcję z profilem; flagi bezpieczeństwa zostają z [base]. */
    fun applyTo(base: DatingProfile): DatingProfile = base.copy(
        goal = goal ?: base.goal,
        place = if ((goal ?: base.goal) == DatingGoal.INTIMATE_DATE) place ?: base.place else null,
        radiusKm = (radiusKm ?: base.radiusKm).coerceIn(1, 100),
        expectations = base.expectations + expectations,
        dealBreakers = base.dealBreakers + boundaries
        // ageVerified18, photoVerification, consentToBlindDate: bez zmian.
    )
}

data class ConciergeReply(
    val text: String,
    val profile: ExtractedDatingProfile,
    val source: ConciergeSource
)

/** Transport HTTP do backendu; null = brak sieci/endpointu/błąd (fallback). */
fun interface DatingLlmTransport {
    fun post(path: String, jsonBody: String, bearerToken: String?): String?
}

/**
 * Kontrakt klienta routera LLM (punkt 89): POST /llm z tokenem sesji.
 * Żądanie:  {"task":"dating_bot","mode":"converse"|"explain","language":"pl"|"en",
 *            "bot":"CÉLESTE","history":[{"role":"user"|"celeste","text":"..."}],
 *            "draft":{...opcjonalny szkic profilu...}}
 * Odpowiedź (converse): {"reply":"...","profile":{"goal":"COFFEE|DATE|INTIMATE_DATE",
 *   "place":"AT_MY_PLACE|NOT_AT_MY_PLACE|HOTEL"|null,"radiusKm":10,
 *   "expectations":[...],"boundaries":[...],"preferences":[...],
 *   "pace":"CALM|SPONTANEOUS"|null}}
 * Odpowiedź (explain):  {"explanation":"..."}
 * Backend trzyma klucz modelu; aplikacja zna tylko adres serwera i token
 * sesji użytkownika. Koszt 0 zł po stronie aplikacji (limit po stronie routera).
 */
object DatingLlmContract {
    const val PATH: String = "/llm"
    const val TASK: String = "dating_bot"
    const val MAX_HISTORY_TURNS: Int = 24
    const val MAX_TURN_CHARS: Int = 1000

    fun buildConverseRequest(
        history: List<ConciergeTurn>, languagePl: Boolean, draft: ExtractedDatingProfile
    ): String {
        val turns = history.takeLast(MAX_HISTORY_TURNS).joinToString(",") { turn ->
            val role = if (turn.role == ConciergeRole.USER) "user" else "celeste"
            "{\"role\":\"$role\",\"text\":${jsonString(turn.text.take(MAX_TURN_CHARS))}}"
        }
        return "{\"task\":\"$TASK\",\"mode\":\"converse\"," +
            "\"language\":\"${if (languagePl) "pl" else "en"}\"," +
            "\"bot\":${jsonString(MaisonBrand.BOT_NAME)}," +
            "\"history\":[$turns],\"draft\":${profileJson(draft)}}"
    }

    fun buildExplainRequest(
        me: DatingProfile, other: DatingProfile, scorePercent: Int, languagePl: Boolean
    ): String {
        // Do modelu trafiają tylko wspólne oczekiwania i cel — żadnych zdjęć,
        // kontaktów ani dokładnej lokalizacji drugiej osoby.
        val common = (me.expectations intersect other.expectations).sorted()
        return "{\"task\":\"$TASK\",\"mode\":\"explain\"," +
            "\"language\":\"${if (languagePl) "pl" else "en"}\"," +
            "\"bot\":${jsonString(MaisonBrand.BOT_NAME)}," +
            "\"goal\":\"${me.goal.name}\",\"scorePercent\":$scorePercent," +
            "\"commonExpectations\":[${common.joinToString(",") { jsonString(it) }}]}"
    }

    fun profileJson(p: ExtractedDatingProfile): String =
        "{\"goal\":${p.goal?.let { jsonString(it.name) } ?: "null"}," +
            "\"place\":${p.place?.let { jsonString(it.name) } ?: "null"}," +
            "\"radiusKm\":${p.radiusKm?.toString() ?: "null"}," +
            "\"expectations\":[${p.expectations.sorted().joinToString(",") { jsonString(it) }}]," +
            "\"boundaries\":[${p.boundaries.sorted().joinToString(",") { jsonString(it) }}]," +
            "\"preferences\":[${p.preferences.sorted().joinToString(",") { jsonString(it) }}]," +
            "\"pace\":${p.pace?.let { jsonString(it.name) } ?: "null"}}"

    /**
     * Punkt 150: odpowiedź mock/offline routera (mock:true albo
     * provider:"mock") NIE jest odpowiedzią modelu — null wymusza
     * uczciwy fallback regułowy offline (źródło OFFLINE_RULES w UI,
     * bez liczenia wywołania LLM). Wcześniej szablon serwera był
     * pokazywany jako „Tryb z modelem".
     */
    fun isMockResponse(json: String): Boolean =
        Regex(""""mock"\s*:\s*true""").containsMatchIn(json) ||
            stringField(json, "provider") == "mock"

    /** Parsuje odpowiedź converse; null, gdy brak reply albo mock. */
    fun parseConverseResponse(json: String): ConciergeReply? {
        if (isMockResponse(json)) return null
        val reply = stringField(json, "reply")?.takeIf { it.isNotBlank() } ?: return null
        return ConciergeReply(reply, parseProfile(json), ConciergeSource.MODEL)
    }

    fun parseExplainResponse(json: String): String? =
        if (isMockResponse(json)) null
        else stringField(json, "explanation")?.takeIf { it.isNotBlank() }

    fun parseProfile(json: String): ExtractedDatingProfile = ExtractedDatingProfile(
        goal = stringField(json, "goal")?.let { runCatching { DatingGoal.valueOf(it) }.getOrNull() },
        place = stringField(json, "place")?.let { runCatching { IntimatePlace.valueOf(it) }.getOrNull() },
        radiusKm = intField(json, "radiusKm")?.coerceIn(1, 100),
        expectations = stringArrayField(json, "expectations"),
        boundaries = stringArrayField(json, "boundaries"),
        preferences = stringArrayField(json, "preferences"),
        pace = stringField(json, "pace")?.let { runCatching { ConciergePace.valueOf(it) }.getOrNull() }
    )

    internal fun jsonString(value: String): String = buildString {
        append('"')
        for (c in value) when (c) {
            '"' -> append("\\\""); '\\' -> append("\\\\")
            '\n' -> append("\\n"); '\r' -> append("\\r"); '\t' -> append("\\t")
            else -> if (c.code < 0x20) append("\\u%04x".format(c.code)) else append(c)
        }
        append('"')
    }

    internal fun stringField(json: String, field: String): String? {
        val match = Regex("\"$field\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"").find(json) ?: return null
        return unescape(match.groupValues[1])
    }

    internal fun intField(json: String, field: String): Int? =
        Regex("\"$field\"\\s*:\\s*(-?\\d+)").find(json)?.groupValues?.get(1)?.toIntOrNull()

    internal fun stringArrayField(json: String, field: String): Set<String> {
        val array = Regex("\"$field\"\\s*:\\s*\\[([^\\]]*)\\]").find(json)?.groupValues?.get(1)
            ?: return emptySet()
        return Regex("\"((?:\\\\.|[^\"\\\\])*)\"").findAll(array)
            .map { unescape(it.groupValues[1]).trim().lowercase() }
            .filter { it.isNotEmpty() }.toSet()
    }

    private fun unescape(s: String): String = s
        .replace("\\\"", "\"").replace("\\n", "\n").replace("\\r", "\r")
        .replace("\\t", "\t").replace("\\\\", "\\")
}

/** Ekstrakcja regułowa PL/EN — offline fallback i wstępny szkic dla modelu. */
object RuleExtractor {
    private val expectationTags: Map<String, List<String>> = mapOf(
        "rozmowa" to listOf("rozmow", "conversation", "talk"),
        "humor" to listOf("humor", "śmiesz", "funny"),
        "spacer" to listOf("spacer", "walk"),
        "muzyka" to listOf("muzyk", "music", "koncert"),
        "kino" to listOf("kino", "film", "cinema", "movie"),
        "taniec" to listOf("taniec", "tańcz", "danc"),
        "podróże" to listOf("podróż", "travel"),
        "gotowanie" to listOf("gotow", "kuchni", "cooking"),
        "sport" to listOf("sport", "rower", "bieg"),
        "książki" to listOf("książ", "czyta", "book")
    )

    fun extract(texts: List<String>): ExtractedDatingProfile {
        val text = texts.joinToString(" \n ").lowercase()
        val goal = when {
            listOf("intimate", "intym", "bliskoś", "bliskosc").any { it in text } ->
                DatingGoal.INTIMATE_DATE
            listOf("coffee", "kaw").any { it in text } -> DatingGoal.COFFEE
            listOf("randk", "date", "kolacj", "dinner").any { it in text } -> DatingGoal.DATE
            else -> null
        }
        val place = when {
            "hotel" in text -> IntimatePlace.HOTEL
            listOf("nie u mnie", "not at my place", "poza moim").any { it in text } ->
                IntimatePlace.NOT_AT_MY_PLACE
            listOf("u mnie", "at my place").any { it in text } -> IntimatePlace.AT_MY_PLACE
            else -> null
        }
        val radius = Regex("(\\d{1,3})\\s*km").find(text)?.groupValues?.get(1)
            ?.toIntOrNull()?.coerceIn(1, 100)
        val expectations = expectationTags.filterValues { keys -> keys.any { it in text } }.keys
        // Granice: fragmenty po „nie chcę / bez / no " do końca zdania.
        val boundaries = Regex("(?:nie chcę|nie chce|bez|no)\\s+([^.,;\\n]{2,40})")
            .findAll(text).map { it.groupValues[1].trim() }
            .filter { it.isNotEmpty() }.toSet()
        val pace = when {
            listOf("spokojn", "calm", "slow").any { it in text } -> ConciergePace.CALM
            listOf("spontaniczn", "spontaneous").any { it in text } -> ConciergePace.SPONTANEOUS
            else -> null
        }
        return ExtractedDatingProfile(
            goal = goal,
            place = if (goal == DatingGoal.INTIMATE_DATE) place else null,
            radiusKm = radius,
            expectations = expectations,
            boundaries = boundaries,
            preferences = expectations,
            pace = pace
        )
    }
}

/**
 * CÉLESTE: najpierw model przez backend (gdy transport i token dostępne),
 * przy dowolnym błędzie/braku — bot regułowy offline. Nigdy nie rzuca.
 */
class CelesteConcierge(
    private val transport: DatingLlmTransport? = null,
    private val tokenProvider: () -> String? = { null }
) {
    fun converse(
        history: List<ConciergeTurn>, languagePl: Boolean = true
    ): ConciergeReply {
        val userTexts = history.filter { it.role == ConciergeRole.USER }.map { it.text }
        val draft = RuleExtractor.extract(userTexts)
        val token = runCatching { tokenProvider() }.getOrNull()
        val activeTransport = transport
        if (activeTransport != null && !token.isNullOrBlank()) {
            val body = runCatching {
                activeTransport.post(
                    DatingLlmContract.PATH,
                    DatingLlmContract.buildConverseRequest(history, languagePl, draft),
                    token
                )
            }.getOrNull()
            val parsed = body?.let { DatingLlmContract.parseConverseResponse(it) }
            if (parsed != null) {
                // Model uzupełnia szkic regułowy; puste pola modelu nie kasują szkicu.
                return parsed.copy(profile = merge(draft, parsed.profile))
            }
        }
        return offlineReply(draft, languagePl)
    }

    /** Wyjaśnienie dopasowania: model, a przy braku — szablon. */
    fun explainMatch(
        me: DatingProfile, other: DatingProfile, scorePercent: Int,
        languagePl: Boolean = true
    ): Pair<String, ConciergeSource> {
        val token = runCatching { tokenProvider() }.getOrNull()
        val activeTransport = transport
        if (activeTransport != null && !token.isNullOrBlank()) {
            val body = runCatching {
                activeTransport.post(
                    DatingLlmContract.PATH,
                    DatingLlmContract.buildExplainRequest(me, other, scorePercent, languagePl),
                    token
                )
            }.getOrNull()
            val text = body?.let { DatingLlmContract.parseExplainResponse(it) }
            if (text != null) return text to ConciergeSource.MODEL
        }
        return MatchExplainer.template(me, other, scorePercent, languagePl) to
            ConciergeSource.OFFLINE_RULES
    }

    private fun merge(
        draft: ExtractedDatingProfile, model: ExtractedDatingProfile
    ): ExtractedDatingProfile = ExtractedDatingProfile(
        goal = model.goal ?: draft.goal,
        place = model.place ?: draft.place,
        radiusKm = model.radiusKm ?: draft.radiusKm,
        expectations = draft.expectations + model.expectations,
        boundaries = draft.boundaries + model.boundaries,
        preferences = draft.preferences + model.preferences,
        pace = model.pace ?: draft.pace
    )

    private fun offlineReply(
        profile: ExtractedDatingProfile, languagePl: Boolean
    ): ConciergeReply {
        val question = when {
            profile.goal == null -> DatingBot.expectationQuestions[0]
            profile.goal == DatingGoal.INTIMATE_DATE && profile.place == null ->
                if (languagePl) "Rozumiem. A miejsce: u Ciebie, nie u Ciebie czy hotel? " +
                    "Pierwsze spotkanie i tak zaproponuję w miejscu publicznym."
                else "Understood. And the place: at yours, not at yours, or a hotel? " +
                    "I will still suggest a public place for the first meeting."
            profile.expectations.isEmpty() -> DatingBot.expectationQuestions[1]
            profile.radiusKm == null -> DatingBot.expectationQuestions[4]
            else -> if (languagePl)
                "Dziękuję — mam komplet. Dopasowanie pokażę tylko, gdy druga osoba też się zgodzi; " +
                    "możesz w każdej chwili powiedzieć „nie” i kończymy bez konsekwencji."
            else "Thank you — I have everything. I will only show a match if the other person " +
                "also agrees; you can say \"no\" at any moment and we stop, no consequences."
        }
        val greeting = if (languagePl)
            "Bonsoir, jestem ${MaisonBrand.BOT_NAME}, ${MaisonBrand.BOT_TITLE_PL}. "
        else "Bonsoir, I am ${MaisonBrand.BOT_NAME}, ${MaisonBrand.BOT_TITLE_EN}. "
        return ConciergeReply(greeting + question, profile, ConciergeSource.OFFLINE_RULES)
    }
}

/** Szablonowe wyjaśnienie dopasowania (fallback bez modelu). */
object MatchExplainer {
    fun template(
        me: DatingProfile, other: DatingProfile, scorePercent: Int, languagePl: Boolean
    ): String {
        val common = (me.expectations intersect other.expectations).sorted()
        val commonText = if (common.isEmpty()) null else common.joinToString(", ")
        return if (languagePl) buildString {
            append("${MaisonBrand.BOT_NAME}: dopasowanie $scorePercent% — wspólny cel: ${me.goal.label}.")
            if (commonText != null) append(" Łączą Was: $commonText.")
            append(" Granice obojga zostały uszanowane. Pierwsze spotkanie proponuję " +
                "w miejscu publicznym; czat otworzę dopiero po zgodzie obojga, " +
                "a dane kontaktowe wymieniacie sami, kiedy będziecie gotowi.")
        } else buildString {
            append("${MaisonBrand.BOT_NAME}: a $scorePercent% match — shared goal: ${me.goal.label}.")
            if (commonText != null) append(" You share: $commonText.")
            append(" Both sets of boundaries were respected. I suggest a public place " +
                "for the first meeting; chat opens only after both agree, and you " +
                "exchange contact details yourselves when you are ready.")
        }
    }
}

/** Zasady bezpieczeństwa pokazywane w UI i docs (bez zmian z punktu 27). */
object DatingSafety {
    val rulesPl: List<String> = listOf(
        "Tylko osoby pełnoletnie (18+) po weryfikacji — rozmowa z CÉLESTE jej nie zastępuje.",
        "Zdjęcie weryfikacyjne widzi wyłącznie CÉLESTE i moderacja; nigdy inni gracze.",
        "Czat ma filtr kontaktów: numer telefonu i adres e-mail nie przejdą przed zgodą obojga.",
        "Pierwsze spotkanie zawsze w miejscu publicznym; dokładny adres dopiero po zgodzie obojga.",
        "„Nie” kończy rozmowę i dopasowanie w każdej chwili, bez konsekwencji i bez presji.",
        "Publiczny start usługi wymaga oceny skutków dla ochrony danych (DPIA)."
    )
    val rulesEn: List<String> = listOf(
        "Adults only (18+) after verification — chatting with CÉLESTE does not replace it.",
        "The verification photo is seen only by CÉLESTE and moderation; never other players.",
        "Chat filters contact details: phone numbers and e-mails do not pass before both agree.",
        "The first meeting is always in a public place; the exact address only after both agree.",
        "\"No\" ends the conversation and the match at any moment, with no consequences or pressure.",
        "A public launch requires a data protection impact assessment (DPIA)."
    )
}
