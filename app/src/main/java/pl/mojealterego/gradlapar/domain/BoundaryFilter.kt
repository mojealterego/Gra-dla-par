package pl.mojealterego.gradlapar.domain

// Punkt 49 AAA: integracja Mapy Granic (punkt 45) z filtrami gier.
// Wspólna mapa (przecięcie zgód) filtruje katalog kart: obszar oznaczony
// przez kogokolwiek jako STOP wyklucza karty z powiązanymi tagami, obszar
// MOŻE zostawia karty, ale oznacza je „najpierw porozmawiajcie".
// Bez ukończonej mapy filtr niczego nie usuwa (brak danych != zgoda ani
// zakaz — UI zachęca do wypełnienia mapy). Czysta domena, bez zmiany
// schematu v9, id kart ani nagród; pominięcie karty nadal zawsze możliwe.

data class FilteredCard(val card: GameCard, val discussFirst: Boolean)

object BoundaryFilter {
    // Tagi obszarów Mapy Granic w kolejności BoundaryMap.areas (12).
    val areaTags: List<Set<String>> = listOf(
        setOf("touch", "hug"),          // Przytulanie i trzymanie za ręce
        setOf("kiss"),                  // Pocałunki
        setOf("massage", "touch"),      // Masaż ramion i pleców
        setOf("dance"),                 // Wspólny taniec w domu
        setOf("words", "compliment"),   // Komplementy i czułe słowa
        setOf("bath", "spicy"),         // Wspólna kąpiel lub prysznic
        setOf("sleep", "hug"),          // Zasypianie przytuleni
        setOf("photo"),                 // Zdjęcia tylko dla Was dwojga
        setOf("surprise", "gift"),      // Niespodzianki i drobne prezenty
        setOf("fantasy", "words"),      // Rozmowy o fantazjach
        setOf("roleplay", "spicy"),     // Przebieranki i odgrywanie ról
        setOf("date", "outside")        // Wyjście na randkę poza domem
    )

    // Tagi karty wyprowadzone z kategorii i klimatu (deterministycznie,
    // bez analizy treści — katalog jest znany i subtelny).
    fun tagsFor(card: GameCard): Set<String> {
        val tags = mutableSetOf<String>()
        when (card.category) {
            CardCategory.QUESTION -> tags += setOf("words", "fantasy")
            CardCategory.AFFECTION -> tags += setOf("touch", "hug", "kiss", "massage")
            CardCategory.CHALLENGE -> tags += setOf("dance", "roleplay", "photo")
            CardCategory.TOGETHER -> tags += setOf("date", "sleep", "bath")
            CardCategory.COUPON -> tags += setOf("gift", "surprise", "date")
            CardCategory.SURPRISE -> tags += setOf("surprise", "gift")
        }
        when (card.mood) {
            Mood.SPICY -> tags += setOf("spicy", "bath", "roleplay")
            Mood.ROMANTIC -> tags += setOf("words", "compliment", "hug")
            Mood.PLAYFUL -> tags += setOf("dance", "photo", "surprise")
            Mood.MIXED -> Unit
        }
        return tags
    }

    private fun tagsAt(session: BoundaryMapSession, level: ComfortLevel): Set<String> =
        BoundaryMap.areas.indices
            .filter { session.commonLevel(it) == level }
            .flatMap { areaTags[it] }
            .toSet()

    fun stopTags(session: BoundaryMapSession): Set<String> = tagsAt(session, ComfortLevel.STOP)

    fun talkTags(session: BoundaryMapSession): Set<String> = tagsAt(session, ComfortLevel.MAYBE)

    fun isBlocked(card: GameCard, session: BoundaryMapSession): Boolean {
        if (!session.bothAnswered) return false
        val stop = stopTags(session)
        if (stop.isEmpty()) return false
        return tagsFor(card).any { it in stop }
    }

    fun needsTalk(card: GameCard, session: BoundaryMapSession): Boolean {
        if (!session.bothAnswered || isBlocked(card, session)) return false
        val talk = talkTags(session)
        return talk.isNotEmpty() && tagsFor(card).any { it in talk }
    }

    // Katalog po filtrze: STOP usunięte, MOŻE oznaczone do rozmowy.
    // Kolejność kart zachowana; pusty wynik jest możliwy i bezpieczny
    // (UI pokazuje wtedy zachętę do rozmowy zamiast losować na siłę).
    fun apply(
        cards: List<GameCard>,
        session: BoundaryMapSession
    ): List<FilteredCard> =
        cards.filterNot { isBlocked(it, session) }
            .map { FilteredCard(it, needsTalk(it, session)) }

    // Podsumowanie dla UI: ile kart zostało, ile do rozmowy, ile usunięto.
    data class Summary(val kept: Int, val discussFirst: Int, val removed: Int)

    fun summarize(cards: List<GameCard>, session: BoundaryMapSession): Summary {
        val filtered = apply(cards, session)
        return Summary(
            kept = filtered.size,
            discussFirst = filtered.count { it.discussFirst },
            removed = cards.size - filtered.size
        )
    }

    // Rekomendacja klimatu na wieczór wg zielonych obszarów: dużo zieleni
    // w obszarach fizycznych -> PLAYFUL/SPICY tylko gdy żaden z nich nie
    // jest STOP/MOŻE; w przeciwnym razie bezpieczny ROMANTIC/MIXED.
    fun recommendedMood(session: BoundaryMapSession): Mood {
        if (!session.bothAnswered) return Mood.MIXED
        val physical = listOf(0, 1, 2, 5, 10) // dotyk, pocałunki, masaż, kąpiel, role
        val levels = physical.map { session.commonLevel(it) }
        return when {
            levels.any { it == ComfortLevel.STOP } -> Mood.ROMANTIC
            levels.all { it == ComfortLevel.YES } -> Mood.PLAYFUL
            levels.any { it == ComfortLevel.MAYBE } -> Mood.MIXED
            else -> Mood.ROMANTIC
        }
    }
}
