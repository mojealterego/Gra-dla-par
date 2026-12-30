package pl.mojealterego.gradlapar.domain

// Punkt 24 AAA: „Aksamitna Sieć dla Dwojga" — kooperacyjna adaptacja
// projektu z PDF „Projektowanie gry planszowej z NLP", celowo odwrócona
// etycznie: zamiast kompulsji i manipulacji — jawne zasady, transparentna
// losowość Wieży Szeptów, limit rzutów na sesję (anty-kompulsja), Protokół
// Zgody, w którym „nie" jest pełnoprawną odpowiedzią, oraz karty komunikacji
// (lustrzane odbicie, kotwiczenie dobrych wspomnień, wdzięczność) używane
// jawnie i za zgodą. Cel wspólny: spleść 12 węzłów sieci. Bez schematu v9.
// Punkt 148: talia 12 -> 24 autorskich kart PL/EN (audyt: najkrótsza
// obok RoyalTruth; klasyki 36/48 i talie PDF 48 nie są krótkie).

object VelvetLattice {
    const val NODES_TO_WIN = 12
    const val MAX_DROPS = 12

    val cards: List<String> = listOf(
        "Lustrzane odbicie: powtórz własnymi słowami, co partner przed chwilą powiedział.",
        "Kotwica wspomnienia: przypomnijcie sobie moment, w którym było Wam razem wyjątkowo dobrze.",
        "Wdzięczność: powiedz partnerowi jedną rzecz, za którą dziś dziękujesz.",
        "Ciekawość: zadaj pytanie zaczynające się od „Co sprawia, że…?”.",
        "Docenienie: nazwij mocną stronę partnera, którą widzisz w trudnych chwilach.",
        "Wspólny oddech: trzy powolne oddechy razem, patrząc sobie w oczy.",
        "Marzenie: opowiedz o jednym wspólnym marzeniu na ten rok.",
        "Wsparcie: zapytaj „Jak mogę Cię dziś wesprzeć?” i tylko słuchaj.",
        "Humor: przypomnijcie sobie sytuację, w której śmialiście się do łez.",
        "Bliskość: przytulcie się na 30 sekund bez słów.",
        "Plan: wybierzcie jedną małą rzecz, którą zrobicie razem w tym tygodniu.",
        "Zakończenie: powiedz partnerowi, co w nim/niej najbardziej cenisz.",
        // Punkt 148: +12 kart komunikacji (zgoda, odmowa bez kary).
        "Słuchanie: przez minutę tylko słuchaj, bez rad i bez przerywania.",
        "Pamięć: opowiedz o dniu, w którym partner był dla Ciebie oparciem.",
        "Ciekawość łagodna: zapytaj, co dziś było dla partnera najtrudniejsze.",
        "Docenienie drobiazgu: nazwij małą rzecz, którą partner zrobił w tym tygodniu.",
        "Wspólny plan: wybierzcie jeden wieczór tylko dla Was w najbliższych dniach.",
        "Przeprosiny: jeśli coś ciąży, powiedz to wprost i zapytaj, co pomoże.",
        "Radość: przypomnijcie sobie drobiazg, który ostatnio Was rozśmieszył.",
        "Bliskość słowna: powiedz partnerowi zdanie, które chcesz, by pamiętał.",
        "Wsparcie praktyczne: zapytaj, jaką jedną sprawę możecie załatwić razem jutro.",
        "Marzenie małe: opowiedz o drobnej przyjemności, którą chcesz dzielić częściej.",
        "Granica: nazwij jedną granicę, którą chcesz, by partner znał i szanował.",
        "Zamknięcie wieczoru: podziękujcie sobie nawzajem za jedną konkretną rzecz."
    )

    // Transparentna Wieża Szeptów: wynik 0–3 żetonów, reguła jawna i
    // deterministyczna z seeda; brak „bliskiej wygranej" i ukrytych szans.
    fun towerDrop(seed: Long): Int {
        val value = ((seed % 4) + 4) % 4
        return value.toInt()
    }
}

data class VelvetSession(
    val nodes: Int = 0,
    val tokens: Int = 0,
    val drops: Int = 0,
    val cardIndex: Int = 0,
    val currentPlayer: Int = 0,
    val agreements: Int = 0,
    val refusals: Int = 0
) {
    val currentCard: String get() = VelvetLattice.cards[cardIndex % VelvetLattice.cards.size]
    val won: Boolean get() = nodes >= VelvetLattice.NODES_TO_WIN
    val dropsLeft: Int get() = VelvetLattice.MAX_DROPS - drops
    val finished: Boolean get() = won || dropsLeft <= 0

    // Rzut do Wieży: żetony trafiają do wspólnej puli; limit rzutów chroni
    // przed pętlą kompulsji znaną z projektu źródłowego.
    fun drop(seed: Long): VelvetSession =
        if (finished) this else copy(
            tokens = tokens + VelvetLattice.towerDrop(seed),
            drops = drops + 1,
            currentPlayer = 1 - currentPlayer
        )

    // Protokół Zgody: węzeł splata się tylko, gdy oboje się zgadzacie
    // (koszt 1 żetonu). Odmowa jest pełnoprawna i bez kary — zmienia kartę.
    fun agree(): VelvetSession =
        if (won || tokens < 1) this else copy(
            nodes = minOf(VelvetLattice.NODES_TO_WIN, nodes + 1),
            tokens = tokens - 1,
            cardIndex = cardIndex + 1,
            agreements = agreements + 1,
            currentPlayer = 1 - currentPlayer
        )

    fun refuse(): VelvetSession =
        if (won) this else copy(
            cardIndex = cardIndex + 1,
            refusals = refusals + 1,
            currentPlayer = 1 - currentPlayer
        )

    fun reset(): VelvetSession = VelvetSession()
}
