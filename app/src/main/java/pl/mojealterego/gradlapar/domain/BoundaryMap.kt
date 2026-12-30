package pl.mojealterego.gradlapar.domain

// Punkt 45 AAA: „Mapa Granic" — negocjowana zgoda (negotiated play z analizy
// PDF „Sto Gier", mechanika generyczna, treści oryginalne). Każda osoba
// osobno oznacza poziom komfortu dla 12 obszarów; wspólna mapa pokazuje
// wyłącznie przecięcie: obszar jest „zielony" tylko, gdy oboje powiedzieli
// TAK. Jedno STOP zawsze wygrywa, MOŻE oznacza „porozmawiajmy". Bez zapisu
// intymnych danych, bez zmiany schematu v9; odpowiedź można zmienić w każdej
// chwili, a pominięcie obszaru jest pełnoprawne.

enum class ComfortLevel(val label: String, val icon: String) {
    STOP("Stop", "🔴"),
    MAYBE("Może — porozmawiajmy", "🟡"),
    YES("Tak", "🟢")
}

object BoundaryMap {
    val areas: List<String> = listOf(
        "Przytulanie i trzymanie za ręce",
        "Pocałunki",
        "Masaż ramion i pleców",
        "Wspólny taniec w domu",
        "Komplementy i czułe słowa",
        "Wspólna kąpiel lub prysznic",
        "Zasypianie przytuleni",
        "Zdjęcia tylko dla Was dwojga",
        "Niespodzianki i drobne prezenty",
        "Rozmowy o fantazjach",
        "Przebieranki i odgrywanie ról",
        "Wyjście na randkę poza domem"
    )

    // Przecięcie zgód: słabszy poziom zawsze decyduje.
    fun common(a: ComfortLevel?, b: ComfortLevel?): ComfortLevel? = when {
        a == null || b == null -> null
        a == ComfortLevel.STOP || b == ComfortLevel.STOP -> ComfortLevel.STOP
        a == ComfortLevel.MAYBE || b == ComfortLevel.MAYBE -> ComfortLevel.MAYBE
        else -> ComfortLevel.YES
    }
}

data class BoundaryMapSession(
    val answers: List<List<ComfortLevel?>> = listOf(
        List(BoundaryMap.areas.size) { null },
        List(BoundaryMap.areas.size) { null }
    ),
    val currentPlayer: Int = 0
) {
    init {
        require(answers.size == 2)
        require(answers.all { it.size == BoundaryMap.areas.size })
        require(currentPlayer in 0..1)
    }

    fun answer(player: Int, area: Int, level: ComfortLevel): BoundaryMapSession {
        if (player !in 0..1 || area !in BoundaryMap.areas.indices) return this
        val next = answers.mapIndexed { p, row ->
            if (p == player) row.mapIndexed { i, v -> if (i == area) level else v } else row
        }
        return copy(answers = next)
    }

    // Pominięcie = brak odpowiedzi; obszar nie wejdzie do wspólnej mapy.
    fun skip(player: Int, area: Int): BoundaryMapSession {
        if (player !in 0..1 || area !in BoundaryMap.areas.indices) return this
        val next = answers.mapIndexed { p, row ->
            if (p == player) row.mapIndexed { i, v -> if (i == area) null else v } else row
        }
        return copy(answers = next)
    }

    fun switchPlayer(): BoundaryMapSession = copy(currentPlayer = 1 - currentPlayer)

    fun answeredCount(player: Int): Int =
        if (player in 0..1) answers[player].count { it != null } else 0

    val bothAnswered: Boolean
        get() = answeredCount(0) == BoundaryMap.areas.size &&
            answeredCount(1) == BoundaryMap.areas.size

    fun commonLevel(area: Int): ComfortLevel? =
        if (area in BoundaryMap.areas.indices) BoundaryMap.common(answers[0][area], answers[1][area]) else null

    fun areasAt(level: ComfortLevel): List<String> =
        BoundaryMap.areas.filterIndexed { i, _ -> commonLevel(i) == level }

    val greenAreas: List<String> get() = areasAt(ComfortLevel.YES)
    val talkAreas: List<String> get() = areasAt(ComfortLevel.MAYBE)
    val stopAreas: List<String> get() = areasAt(ComfortLevel.STOP)

    fun reset(): BoundaryMapSession = BoundaryMapSession()
}
