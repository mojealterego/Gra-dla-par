package pl.mojealterego.gradlapar.domain

// Punkt 20 AAA: „CHEMIA: Heat & Chain" — port mechaniki CHEMIA z Ultimate
// Edition (HEAT 0–100%, CHAIN x1–x4: wykonane +12*chain, „więcej" +20,
// pominięcie resetuje chain, tury na zmianę) z treściami subtelnymi jak
// nastrój SPICY w katalogu i bez śledzenia orgazmu z oryginału (ryzyko
// sklepowe i prywatność). Talia 5 -> 12 kart. Czysta logika, bez zmiany v9.

object ChemiaGame {
    val cards: List<String> = listOf(
        "Powolny masaż pleców przez 2 minuty, z kontaktem wzrokowym przy każdej zmianie strony.",
        "Przejmij inicjatywę: przez minutę prowadź partnera wyłącznie dotykiem dłoni i szeptem.",
        "Kostka lodu wzdłuż kręgosłupa i ramion przez 60 sekund — partner mówi „stop”, kiedy chce.",
        "Opisz ze szczegółami swoją ulubioną fantazję na dzisiejszy wieczór. Partner tylko słucha.",
        "Rozbierzcie po jednej rzeczy, którą każde z Was samo wybierze, w rytm ulubionej piosenki.",
        "Pocałunki wyłącznie w szyję i ramiona przez 90 sekund. Bez pośpiechu.",
        "Zasłoń partnerowi oczy szalikiem i dotykaj wyłącznie opuszkami palców przez minutę.",
        "Wyszeptaj partnerowi do ucha, co najbardziej w nim/niej pragniesz dziś wieczorem.",
        "Tańczcie blisko siebie przez jedną piosenkę, bez słów.",
        "Masaż stóp z olejkiem przez 2 minuty, potem zamiana ról.",
        "Trzymajcie się za ręce i patrzcie sobie w oczy przez 60 sekund w ciszy.",
        "Wybierz miejsce na ciele partnera i obsyp je pocałunkami przez minutę.",
        // Punkt 114: talia 12 -> 24 autorskich kart.
        "Masaż karku i ramion przez 2 minuty, tempo ustala osoba masowana słowami „wolniej” albo „mocniej”.",
        "Przez minutę opisuj, co robisz, zanim to zrobisz. Partner może powiedzieć „stop” w każdej chwili.",
        "Pocałuj partnera w dłoń, nadgarstek i przedramię, po 20 sekund na każde miejsce.",
        "Zatańczcie powoli przy jednej piosence, czoło przy czole, bez słów.",
        "Narysuj palcem na plecach partnera słowo, które ma odgadnąć. Trzy próby, potem zamiana.",
        "Podaj partnerowi owoc do ust, patrząc mu w oczy. Potem partner odwzajemnia gest.",
        "Przez 90 sekund masuj dłonie partnera, każdą osobno, z olejkiem albo kremem.",
        "Wyszeptaj trzy rzeczy, które dziś w partnerze najbardziej Ci się podobają.",
        "Przytulcie się na stojąco przez pełną minutę, oddychając w tym samym rytmie.",
        "Partner wybiera: masaż głowy, masaż stóp albo pocałunki w szyję. Wykonujesz przez 2 minuty.",
        "Zasłoń oczy partnera i podaj mu trzy zapachy do odgadnięcia. Trafienie to serce.",
        "Na koniec rundy zapytaj: „więcej, mniej czy stop?” i uszanuj odpowiedź bez dyskusji."
    )

    fun heatLabel(heat: Int): String = when {
        heat < 25 -> "Rozgrzewka"
        heat < 50 -> "Iskrzenie"
        heat < 75 -> "Gorąco"
        heat < 100 -> "Bardzo gorąco"
        else -> "Maksimum 🔥"
    }
}

data class ChemiaSession(
    val heat: Int = 0,
    val chain: Int = 1,
    val currentPlayer: Int = 0,
    val cardIndex: Int = 0,
    val rounds: Int = 0
) {
    val currentCard: String get() = ChemiaGame.cards[cardIndex % ChemiaGame.cards.size]
    val heatLabel: String get() = ChemiaGame.heatLabel(heat)
    val finished: Boolean get() = heat >= 100

    // Wykonane: +12 * chain, chain rośnie do x4, tura przechodzi dalej.
    fun done(): ChemiaSession = copy(
        heat = minOf(100, heat + 12 * chain),
        chain = minOf(4, chain + 1),
        currentPlayer = 1 - currentPlayer,
        cardIndex = cardIndex + 1,
        rounds = rounds + 1
    )

    // „Więcej": stałe +20 HEAT bez wzrostu chain.
    fun more(): ChemiaSession = copy(
        heat = minOf(100, heat + 20),
        currentPlayer = 1 - currentPlayer,
        cardIndex = cardIndex + 1,
        rounds = rounds + 1
    )

    // Pominięcie resetuje chain do x1, bez kary w HEAT.
    fun skip(): ChemiaSession = copy(
        chain = 1,
        currentPlayer = 1 - currentPlayer,
        cardIndex = cardIndex + 1,
        rounds = rounds + 1
    )

    fun reset(): ChemiaSession = ChemiaSession()
}
