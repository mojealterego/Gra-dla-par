package pl.mojealterego.gradlapar.domain

// Punkt 46 AAA: „Pięć Zmysłów" — gra uważności z analizy PDF „Sto Gier"
// (mechanika generyczna, treści oryginalne i subtelne). Pięć talii po
// 6 kart: wzrok, słuch, dotyk, smak, zapach. Runda = jedna karta z każdego
// zmysłu; każdą można wykonać razem albo pominąć bez kary. Bez zmiany
// schematu v9.

enum class Sense(val label: String, val icon: String) {
    SIGHT("Wzrok", "👀"),
    HEARING("Słuch", "👂"),
    TOUCH("Dotyk", "🤲"),
    TASTE("Smak", "🍓"),
    SMELL("Zapach", "🌸")
}

object FiveSenses {
    val decks: Map<Sense, List<String>> = mapOf(
        Sense.SIGHT to listOf(
            "Patrzcie sobie w oczy przez minutę, bez słów. Uśmiech dozwolony.",
            "Opisz partnerowi/partnerce, co najbardziej lubisz w jej/jego uśmiechu.",
            "Zapalcie świecę i przez chwilę obserwujcie tylko jej płomień.",
            "Pokażcie sobie nawzajem ulubione zdjęcie z telefonu i opowiedzcie dlaczego.",
            "Zauważcie trzy kolory w pokoju, które kojarzą Wam się z dobrym wspomnieniem.",
            "Usiądźcie naprzeciwko i naśladujcie mimikę drugiej osoby przez minutę."
        ),
        Sense.HEARING to listOf(
            "Posłuchajcie razem jednej piosenki z zamkniętymi oczami.",
            "Opowiedzcie sobie szeptem najmilszą rzecz z dzisiejszego dnia.",
            "Przez minutę słuchajcie tylko odgłosów domu i ulicy. Co słyszycie?",
            "Przeczytajcie sobie na głos krótki wiersz albo fragment książki.",
            "Zanućcie melodię, którą oboje znacie, i dokończcie ją razem.",
            "Powiedzcie sobie nawzajem jedno zdanie, które chcielibyście słyszeć częściej."
        ),
        Sense.TOUCH to listOf(
            "Trzymajcie się za ręce przez minutę, w ciszy.",
            "Delikatny masaż dłoni: najpierw jedna osoba, potem druga.",
            "Przytulcie się na pełną minutę, bez pośpiechu.",
            "Z zamkniętymi oczami zgadnijcie, jaki przedmiot partner/partnerka wkłada Wam do dłoni.",
            "Głaskanie włosów lub ramion przez minutę — tylko jeśli oboje chcecie.",
            "Usiądźcie plecami do siebie i poczujcie wspólny oddech."
        ),
        Sense.TASTE to listOf(
            "Spróbujcie razem czegoś słodkiego i opiszcie smak jak krytycy kulinarni.",
            "Zróbcie sobie nawzajem ulubiony ciepły napój.",
            "Z zamkniętymi oczami zgadnijcie owoc, który podaje druga osoba.",
            "Wspólnie przygotujcie małą przekąskę z tego, co jest w kuchni.",
            "Opowiedzcie o smaku, który przypomina Wam wspólne wakacje.",
            "Degustacja herbat lub soków: oceńcie każdy od 1 do 10."
        ),
        Sense.SMELL to listOf(
            "Powąchajcie razem ulubione perfumy lub olejek i opiszcie skojarzenia.",
            "Zaparzcie herbatę i przez chwilę wdychajcie tylko jej zapach.",
            "Znajdźcie w domu trzy zapachy, które lubicie, i pokażcie je sobie.",
            "Opowiedzcie o zapachu, który kojarzy się Wam z dzieciństwem.",
            "Zapalcie kadzidło lub świecę zapachową na czas jednej piosenki.",
            "Wyjdźcie na chwilę na balkon lub do okna i nazwijcie zapachy wieczoru."
        )
    )

    fun card(sense: Sense, index: Int): String {
        val deck = decks.getValue(sense)
        return deck[((index % deck.size) + deck.size) % deck.size]
    }
}

data class FiveSensesSession(
    val positions: Map<Sense, Int> = Sense.values().associateWith { 0 },
    val done: Set<Sense> = emptySet(),
    val skipped: Set<Sense> = emptySet(),
    val roundsCompleted: Int = 0
) {
    val currentSense: Sense? get() = Sense.values().firstOrNull { it !in done && it !in skipped }
    val roundFinished: Boolean get() = currentSense == null
    val currentCard: String? get() = currentSense?.let { FiveSenses.card(it, positions[it] ?: 0) }
    val progress: Int get() = done.size + skipped.size

    private fun advance(sense: Sense, complete: Boolean): FiveSensesSession {
        if (sense in done || sense in skipped) return this
        val nextPositions = positions + (sense to ((positions[sense] ?: 0) + 1))
        return copy(
            positions = nextPositions,
            done = if (complete) done + sense else done,
            skipped = if (complete) skipped else skipped + sense
        )
    }

    fun completeCurrent(): FiveSensesSession = currentSense?.let { advance(it, true) } ?: this

    // Pominięcie bez kary — zgoda zawsze wygrywa.
    fun skipCurrent(): FiveSensesSession = currentSense?.let { advance(it, false) } ?: this

    fun nextRound(): FiveSensesSession =
        if (roundFinished) copy(done = emptySet(), skipped = emptySet(), roundsCompleted = roundsCompleted + 1)
        else this

    fun reset(): FiveSensesSession = FiveSensesSession()
}
