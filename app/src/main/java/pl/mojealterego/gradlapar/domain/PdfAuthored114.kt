package pl.mojealterego.gradlapar.domain

// Punkt 114 AAA: autorskie, lepsze opracowania gier z PDF-ow Andrzeja.
// Kazda gra ma wlasna nazwe i tresc PL/EN (talia min. 48 kart (punkt 123)), warianty
// para/grupa/wieczor/kampania, negocjowana intensywnosc (Mapa Granic:
// stop zawsze wygrywa), punktacje z finalem, pominięcie bez kary i
// statystyki zasilajace osiagniecia (offline i online). Czysta domena,
// schema v9 / id kart / nagrody bez zmian.

enum class EditionVariant { COUPLE, GROUP, EVENING, CAMPAIGN }

data class AuthoredEdition(
    val gameId: String,
    val twistPl: String, val twistEn: String,
    val betterPl: String, val betterEn: String,
    val variants: Set<EditionVariant>,
    val finaleHearts: Int
) {
    fun twist(polish: Boolean) = if (polish) twistPl else twistEn
    fun better(polish: Boolean) = if (polish) betterPl else betterEn
}

object PdfAuthored114 {
    /** Standard punktu 123: talia kazdej gry z PDF-ow ma min. 48 kart. */
    const val MIN_DECK = 48

    // Autorski zwrot i konkretna przewaga nad rynkowym pierwowzorem,
    // per mechanika (wlasna tresc kart jest per gra, 48 kart PL/EN).
    private fun twist(m: PdfMechanic): Pair<String, String> = when (m) {
        PdfMechanic.BOARD -> "Plansza wieczoru z polami specjalnymi i ruletką finału zamiast samego rzutu kostką." to
            "An evening board with special squares and a finale roulette instead of a plain dice roll."
        PdfMechanic.CAMPAIGN -> "Kampania z sekretnymi misjami, kartami akcji i pamięcią poprzednich tur." to
            "A campaign with secret missions, action cards and memory of previous rounds."
        PdfMechanic.DAILY -> "Rytuał dzienny z serią dni i podsumowaniem tygodnia zamiast pojedynczego pytania." to
            "A daily ritual with a day streak and a weekly summary instead of a single question."
        PdfMechanic.DECK -> "Talia 48 autorskich kart z balansem łagodne–odważniejsze i prawem weta." to
            "A deck of 48 original cards balanced from gentle to bolder, with a veto right."
        PdfMechanic.DUEL -> "Pojedynek o serca z rundą rewanżową i finałem przy remisie." to
            "A duel for hearts with a rematch round and a tie-break finale."
        PdfMechanic.GRID -> "Siatka z ukrytymi polami, wskazówkami ciepło–zimno i limitem prób." to
            "A grid with hidden squares, warm–cold hints and a try limit."
        PdfMechanic.JUDGE -> "Sędzia rotacyjny: każdy ocenia, nikt nie jest sędzią dwa razy z rzędu." to
            "A rotating judge: everyone judges, nobody judges twice in a row."
        PdfMechanic.MINI -> "Mini-gra kooperacyjna: wspólny wynik zamiast rywalizacji o punkty." to
            "A co-op mini-game: a shared score instead of competing for points."
        PdfMechanic.NEGOTIATED -> "Negocjacja granic przed grą: mapa tak/może/stop, switch ról i słowo stop." to
            "Boundary negotiation before play: a yes/maybe/stop map, role switching and a stop word."
        PdfMechanic.QUIZ -> "Quiz ze zgodnością procentową i rozmową o powodach, nie tylko wynikiem." to
            "A quiz with a match percentage and a talk about reasons, not just a score."
        PdfMechanic.STORY -> "Opowieść z wyborami, statystykami postaci i zakończeniem zależnym od decyzji." to
            "A story with choices, character stats and an ending shaped by your decisions."
        PdfMechanic.SWIPE -> "Podwójna zgoda: dopasowanie widać dopiero, gdy oboje powiedzą tak." to
            "Double consent: a match shows only when both of you say yes."
    }

    private fun better(m: PdfMechanic): Pair<String, String> = when (m) {
        PdfMechanic.BOARD -> "Lepsze: finał i pola specjalne dają łuk wieczoru, którego czysta plansza rynkowa nie ma; pominięcie bez kary." to
            "Better: the finale and special squares give the evening an arc a plain market board lacks; skipping is free."
        PdfMechanic.CAMPAIGN -> "Lepsze: misje pamiętają poprzednie tury, więc kampania rośnie z parą zamiast resetować się co sesję." to
            "Better: missions remember previous rounds, so the campaign grows with the couple instead of resetting."
        PdfMechanic.DAILY -> "Lepsze: seria i podsumowanie tygodnia budują rytuał, a nie jednorazowe pytanie z aplikacji." to
            "Better: the streak and weekly summary build a ritual, not a one-off app question."
        PdfMechanic.DECK -> "Lepsze: 48 kart PL/EN z wetem i stopem zamiast talii bez wyjścia awaryjnego." to
            "Better: 48 PL/EN cards with a veto and a stop instead of a deck with no emergency exit."
        PdfMechanic.DUEL -> "Lepsze: rewanż i finał przy remisie kończą pojedynek sprawiedliwie, bez dogrywki w nieskończoność." to
            "Better: the rematch and tie-break finale end the duel fairly, with no endless overtime."
        PdfMechanic.GRID -> "Lepsze: wskazówki ciepło–zimno zamieniają losowość w dedukcję, a limit prób trzyma tempo." to
            "Better: warm–cold hints turn randomness into deduction, and the try limit keeps the pace."
        PdfMechanic.JUDGE -> "Lepsze: rotacja sędziego usuwa stronniczość jednej osoby przez całą grę." to
            "Better: judge rotation removes one person's bias across the whole game."
        PdfMechanic.MINI -> "Lepsze: kooperacja zamiast rywalizacji — wygrywacie albo uczycie się razem." to
            "Better: cooperation instead of rivalry — you win or learn together."
        PdfMechanic.NEGOTIATED -> "Lepsze: zgoda jest mechaniką gry, nie przypisem; stop działa natychmiast i bez kary." to
            "Better: consent is a game mechanic, not a footnote; stop works instantly and without penalty."
        PdfMechanic.QUIZ -> "Lepsze: procent zgodności plus rozmowa o powodach daje więcej niż sam wynik quizu." to
            "Better: a match percentage plus talking about reasons gives more than a quiz score alone."
        PdfMechanic.STORY -> "Lepsze: wybory zmieniają statystyki i zakończenie, więc druga rozgrywka jest inna." to
            "Better: choices change stats and the ending, so a second playthrough differs."
        PdfMechanic.SWIPE -> "Lepsze: double-blind chroni prywatność — odrzucenie nigdy nie jest widoczne." to
            "Better: double-blind protects privacy — a rejection is never visible."
    }

    private fun variants(m: PdfMechanic): Set<EditionVariant> = when (m) {
        PdfMechanic.CAMPAIGN, PdfMechanic.STORY ->
            setOf(EditionVariant.COUPLE, EditionVariant.GROUP, EditionVariant.EVENING, EditionVariant.CAMPAIGN)
        PdfMechanic.DAILY ->
            setOf(EditionVariant.COUPLE, EditionVariant.GROUP, EditionVariant.EVENING, EditionVariant.CAMPAIGN)
        PdfMechanic.JUDGE, PdfMechanic.DUEL ->
            setOf(EditionVariant.COUPLE, EditionVariant.GROUP, EditionVariant.EVENING)
        else -> setOf(EditionVariant.COUPLE, EditionVariant.GROUP, EditionVariant.EVENING)
    }

    val editions: Map<String, AuthoredEdition> = PdfGames112.games.associate { g ->
        val (twPl, twEn) = twist(g.mechanic)
        val (bePl, beEn) = better(g.mechanic)
        g.id to AuthoredEdition(
            gameId = g.id, twistPl = twPl, twistEn = twEn,
            betterPl = bePl, betterEn = beEn,
            variants = variants(g.mechanic),
            finaleHearts = when (g.mechanic) {
                PdfMechanic.CAMPAIGN -> 20
                PdfMechanic.BOARD, PdfMechanic.STORY -> 15
                else -> 10
            }
        )
    }

    fun edition(gameId: String): AuthoredEdition? = editions[gameId]

    /** Czy gra spelnia standard 123: talia >=48, PL/EN, warianty, final. */
    fun meetsStandard(game: PdfGame): Boolean {
        val e = editions[game.id] ?: return false
        return game.cards.size >= MIN_DECK &&
            game.cards.all { it.pl.isNotBlank() && it.en.isNotBlank() } &&
            game.cards.map { it.pl }.toSet().size == game.cards.size &&
            game.cards.map { it.en }.toSet().size == game.cards.size &&
            EditionVariant.COUPLE in e.variants && EditionVariant.GROUP in e.variants &&
            e.finaleHearts > 0
    }
}

/** Sesja autorskiego opracowania: wariant + negocjowana intensywnosc 1..3
 *  (Mapa Granic: wyzsza intensywnosc tylko za zgoda obojga; stop zawsze
 *  dziala). Final po osiagnieciu progu serc z edycji. */
data class AuthoredSession(
    val base: PdfGameSession,
    val variant: EditionVariant = EditionVariant.COUPLE,
    val intensity: Int = 1,
    val consentBoth: Boolean = false,
    val stopped: Boolean = false
) {
    init { require(intensity in 1..3) { "intensity 1..3" } }
    val edition: AuthoredEdition get() = PdfAuthored114.edition(base.gameId)!!
    val finaleReached: Boolean get() =
        (base.hearts.maxOrNull() ?: 0) >= edition.finaleHearts

    /** Podniesienie intensywnosci wymaga zgody obojga; obnizenie zawsze. */
    fun setIntensity(level: Int, bothConsent: Boolean): AuthoredSession {
        val target = level.coerceIn(1, 3)
        return if (target > intensity && !bothConsent) this
        else copy(intensity = target, consentBoth = bothConsent)
    }

    fun stop(): AuthoredSession = copy(stopped = true)
    fun resume(bothConsent: Boolean): AuthoredSession =
        if (bothConsent) copy(stopped = false) else this

    fun complete(): AuthoredSession =
        if (stopped) this else copy(base = base.complete(points = 1 + intensity))

    fun skip(): AuthoredSession =
        if (stopped) this else copy(base = base.skip())
}
