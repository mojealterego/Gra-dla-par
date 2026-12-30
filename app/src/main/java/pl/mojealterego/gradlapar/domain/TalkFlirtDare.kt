package pl.mojealterego.gradlapar.domain

// Punkt 22 AAA: „Rozmawiaj • Flirtuj • Wyzwij" — mechanika trzech talii
// o rosnącej intensywności (znana m.in. z raportu „Sto Gier"), z oryginalnymi
// kartami PL. Zasada głębokiego słuchania: osoba pytana ma czas, pytający nie
// przerywa ani nie ocenia. Każdą kartę można pominąć bez kary. Bez v9.

enum class TalkDeck(val label: String, val listeningSeconds: Int) {
    TALK("💬 Rozmawiaj", 120),
    FLIRT("💋 Flirtuj", 60),
    DARE("🔥 Wyzwij", 60)
}

object TalkFlirtDare {
    val talkCards: List<String> = listOf(
        "Jakie jest Twoje ulubione wspomnienie o nas?",
        "Co ostatnio sprawiło, że poczułaś/poczułeś się przeze mnie zauważona/zauważony?",
        "O czym marzysz, a jeszcze mi nie powiedziałaś/powiedziałeś?",
        "Kiedy czujesz się najbardziej kochana/kochany?",
        "Co w naszym związku działa najlepiej?",
        "Jaką małą rzecz mogę robić częściej?",
        "Co Cię ostatnio wzruszyło?",
        "Jak wyobrażasz sobie nasz idealny weekend?",
        "Za co jesteś mi wdzięczna/wdzięczny w tym miesiącu?",
        "Co chciałabyś/chciałbyś, żebym o Tobie lepiej rozumiał/rozumiała?",
        "Jakie miejsce na świecie chcesz odwiedzić ze mną i dlaczego?",
        "Co sprawia, że czujesz się przy mnie bezpiecznie?"
    )
    val flirtCards: List<String> = listOf(
        "Powiedz partnerowi komplement, patrząc mu w oczy.",
        "Wyszeptaj, co najbardziej lubisz w jego/jej uśmiechu.",
        "Trzymajcie się za ręce i opowiedzcie o pierwszym pocałunku.",
        "Zatańczcie powoli przez jedną piosenkę.",
        "Narysuj palcem na plecach partnera serce — niech zgadnie kształt.",
        "Powiedz, w czym partner jest dziś szczególnie atrakcyjny.",
        "Przytulcie się na 60 sekund bez słów.",
        "Wybierz piosenkę, która przypomina Ci partnera, i powiedz dlaczego.",
        "Pocałuj partnera w miejsce, które sam/a wybierze.",
        "Opowiedz o fantazji na wspólną randkę.",
        "Zrób partnerowi herbatę dokładnie tak, jak lubi.",
        "Powiedz trzy rzeczy, które w partnerze podziwiasz."
    )
    val dareCards: List<String> = listOf(
        "Przez minutę masuj ramiona partnera.",
        "Wymyślcie wspólny taniec i pokażcie go sobie nawzajem.",
        "Karmcie się nawzajem owocami przez 2 minuty.",
        "Przez 90 sekund patrzcie sobie w oczy i oddychajcie razem.",
        "Zasłoń partnerowi oczy i daj mu zgadnąć trzy zapachy.",
        "Wybierzcie razem miejsce na pocałunek i pocałujcie się tam.",
        "Przez minutę mów partnerowi tylko miłe rzeczy szeptem.",
        "Ułóżcie z poduszek przytulne gniazdo i poleżcie w nim 3 minuty.",
        "Wymyślcie wspólne hasło na „potrzebuję przytulenia”.",
        "Przez 2 minuty naśladujcie nawzajem swoje gesty.",
        "Zróbcie sobie nawzajem zdjęcie, na którym oboje się śmiejecie.",
        "Wybierzcie kartę z katalogu gry i wykonajcie ją razem."
    )

    fun cards(deck: TalkDeck): List<String> = when (deck) {
        TalkDeck.TALK -> talkCards
        TalkDeck.FLIRT -> flirtCards
        TalkDeck.DARE -> dareCards
    }
}

data class TalkFlirtDareSession(
    val deck: TalkDeck = TalkDeck.TALK,
    val indices: Map<TalkDeck, Int> = emptyMap(),
    val done: Int = 0,
    val skipped: Int = 0,
    val currentPlayer: Int = 0
) {
    val currentCard: String
        get() {
            val cards = TalkFlirtDare.cards(deck)
            return cards[(indices[deck] ?: 0) % cards.size]
        }
    val listeningSeconds: Int get() = deck.listeningSeconds
    val total: Int get() = done + skipped

    fun chooseDeck(value: TalkDeck): TalkFlirtDareSession = copy(deck = value)

    private fun advance(): TalkFlirtDareSession =
        copy(indices = indices + (deck to ((indices[deck] ?: 0) + 1)), currentPlayer = 1 - currentPlayer)

    fun complete(): TalkFlirtDareSession = advance().copy(done = done + 1)
    fun skip(): TalkFlirtDareSession = advance().copy(skipped = skipped + 1)
    fun reset(): TalkFlirtDareSession = TalkFlirtDareSession()
}
