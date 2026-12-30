package pl.mojealterego.gradlapar.domain

// Punkt 23 AAA: „Kości Czułości" i „Randka tygodnia" — mechaniki kości
// zadaniowych i planu randek (52 tygodnie) z raportu „Sto Gier", w wersji
// subtelnej i oryginalnej: kombinacja czynność + uwaga + czas, prawo weta
// (przerzut maks. 2 razy), deterministyczny pomysł na randkę z numeru
// tygodnia. Bez śledzenia intymnych danych, bez zmiany schematu v9.

object TendernessDice {
    val actions: List<String> = listOf("Masaż", "Pocałunki", "Przytulenie", "Szeptane komplementy", "Głaskanie", "Wspólny taniec")
    val focuses: List<String> = listOf("ramiona", "plecy", "dłonie", "szyja", "włosy", "twarz")
    val durations: List<Int> = listOf(30, 60, 90, 120, 180, 240)
    val dateIdeas: List<String> = listOf(
        "Spacer o zachodzie słońca z ulubioną muzyką w słuchawkach na spółkę.",
        "Kolacja w domu z menu wymyślonym tylko z tego, co jest w lodówce.",
        "Wieczór zwiastunów: oglądacie zwiastuny i wybieracie film na następny tydzień.",
        "Piknik na kocu w salonie ze świecami i owocami.",
        "Wspólne gotowanie nowego dania z przepisu, którego nie znacie.",
        "Domowe spa: maseczki, herbata ziołowa i masaż dłoni na zmianę.",
        "Sesja zdjęciowa telefonem: portrety siebie nawzajem.",
        "Czytanie sobie na głos jednego rozdziału książki.",
        "Turniej mini-gier: trzy krótkie gry, zwycięzca wybiera deser.",
        "Taniec w kuchni do playlisty z Waszych początków.",
        "Wycieczka rowerowa lub spacer w miejsce, gdzie jeszcze nie byliście.",
        "Wieczór wspomnień: przeglądacie stare zdjęcia i opowiadacie historie."
    )

    data class Combo(val action: String, val focus: String, val seconds: Int) {
        val text: String get() = "$action • uwaga: $focus • $seconds sekund"
    }

    fun roll(seed: Long): Combo {
        fun pick(size: Int, salt: Long): Int = (((seed + salt) % size) + size).toInt() % size
        return Combo(actions[pick(actions.size, 0)], focuses[pick(focuses.size, 7)], durations[pick(durations.size, 13)])
    }

    fun dateIdea(weekOfYear: Int): String {
        val index = ((weekOfYear % dateIdeas.size) + dateIdeas.size) % dateIdeas.size
        return dateIdeas[index]
    }
}

data class DiceSession(
    val combo: TendernessDice.Combo? = null,
    val vetoesLeft: Int = 2,
    val accepted: Int = 0,
    val currentPlayer: Int = 0
) {
    val canVeto: Boolean get() = combo != null && vetoesLeft > 0

    fun roll(seed: Long): DiceSession = copy(combo = TendernessDice.roll(seed), vetoesLeft = 2)

    // Weto: przerzut bez kary, maks. 2 razy na kombinację; potem akceptacja
    // albo pominięcie całego zadania (skip) — zgoda zawsze wygrywa.
    fun veto(seed: Long): DiceSession =
        if (canVeto) copy(combo = TendernessDice.roll(seed), vetoesLeft = vetoesLeft - 1) else this

    fun accept(): DiceSession = copy(combo = null, accepted = accepted + 1, currentPlayer = 1 - currentPlayer)
    fun skip(): DiceSession = copy(combo = null, currentPlayer = 1 - currentPlayer)
    fun reset(): DiceSession = DiceSession()
}
