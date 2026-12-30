package pl.mojealterego.gradlapar.domain

// Punkt 18 AAA: „Nigdy Przenigdy" — port gry imprezowej z Ultimate Edition
// (NEVER_CARDS, 5 kart) rozbudowany do 20 kart w wersji dla dwojga:
// każde odpowiada „było / nie było", wspólne „było" to odkrycie. Czysta
// logika, bez zmiany schematu v9. Każde wyznanie dobrowolne — można pominąć.

object NeverGame {
    val cards: List<String> = listOf(
        "Nigdy przenigdy nie wysłałem/am gorącego zdjęcia w najmniej odpowiednim momencie.",
        "Nigdy przenigdy nie fantazjowałem/am o kimś z tego pokoju.",
        "Nigdy przenigdy nie udawałem/am, że śpię, żeby coś podsłuchać.",
        "Nigdy przenigdy nie pocałowałem/am kogoś w miejscu publicznym z ryzykiem przyłapania.",
        "Nigdy przenigdy nie miałem/am tajemnicy, którą bałem/am się zdradzić partnerowi.",
        "Nigdy przenigdy nie tańczyłem/am sam/a w kuchni do ulubionej piosenki.",
        "Nigdy przenigdy nie zjadłem/am całego deseru przeznaczonego dla dwojga.",
        "Nigdy przenigdy nie zgubiłem/am się w obcym mieście i nie udawałem/am, że tak miało być.",
        "Nigdy przenigdy nie zasnąłem/am podczas filmu, który sam/a wybrałem/am.",
        "Nigdy przenigdy nie śpiewałem/am pod prysznicem tak głośno, że słyszeli sąsiedzi.",
        "Nigdy przenigdy nie kupiłem/am czegoś tylko dlatego, że było w promocji.",
        "Nigdy przenigdy nie pomyliłem/am imion dwóch bliskich osób.",
        "Nigdy przenigdy nie płakałem/am na reklamie albo piosence.",
        "Nigdy przenigdy nie próbowałem/am ugotować czegoś, co skończyło się zamówieniem pizzy.",
        "Nigdy przenigdy nie wysłałem/am wiadomości do złej osoby.",
        "Nigdy przenigdy nie udawałem/am, że znam film, o którym wszyscy rozmawiali.",
        "Nigdy przenigdy nie spałem/am do południa w dzień wolny i nie żałowałem/am ani minuty.",
        "Nigdy przenigdy nie zakochałem/am się od pierwszego wejrzenia.",
        "Nigdy przenigdy nie marzyłem/am o ucieczce we dwoje bez planu i bez telefonów.",
        "Nigdy przenigdy nie powiedziałem/am „kocham Cię” pierwszy/a.",
        // Punkt 114: talia 20 -> 24 autorskich kart.
        "Nigdy przenigdy nie tańczyłem/am z partnerem w kuchni bez muzyki.",
        "Nigdy przenigdy nie zostawiłem/am partnerowi kartki z niespodzianką.",
        "Nigdy przenigdy nie śmiałem/am się tak, że bolał mnie brzuch, przy partnerze.",
        "Nigdy przenigdy nie planowałem/am wspólnej podróży, która nigdy nie doszła do skutku."
    )
}

data class NeverSession(
    val index: Int = 0,
    val answers: List<Boolean?> = listOf(null, null),
    val discoveries: Int = 0,
    val rounds: Int = 0
) {
    val currentCard: String get() = NeverGame.cards[index % NeverGame.cards.size]
    val bothAnswered: Boolean get() = answers.all { it != null }

    fun answer(player: Int, happened: Boolean): NeverSession {
        require(player in 0..1) { "player must be 0 or 1" }
        if (answers[player] != null) return this
        val next = answers.toMutableList().also { it[player] = happened }
        return copy(answers = next)
    }

    // Następna karta; wspólne „było" liczy się jako odkrycie. Bez odpowiedzi
    // obojga nie przechodzimy dalej (pominięcie robi skip()).
    fun next(): NeverSession {
        if (!bothAnswered) return this
        val shared = answers.all { it == true }
        return copy(
            index = index + 1,
            answers = listOf(null, null),
            discoveries = discoveries + if (shared) 1 else 0,
            rounds = rounds + 1
        )
    }

    fun skip(): NeverSession = copy(index = index + 1, answers = listOf(null, null))
}
