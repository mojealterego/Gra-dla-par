package pl.mojealterego.gradlapar.domain

// Punkt 42 AAA: „Royal Truth: Ekipa" — tryb imprezowy 3–8 graczy (oryginał
// z Ultimate Edition był grupowy; punkt 19 dał wersję dla dwojga).
// Czysta domena na istniejących taliach RoyalTruth (12 Prawda + 12 Wyzwanie),
// bez zmiany schematu v9, id kart ani nagród. Każde zadanie można pominąć
// bez kary; zgoda osoby, której zadanie dotyczy, zawsze wygrywa z punktami.

object RoyalPartyRules {
    const val MIN_PLAYERS = 3
    const val MAX_PLAYERS = 8
    const val MAX_NAME_LENGTH = 16
    const val MIN_ROUNDS = 1
    const val MAX_ROUNDS = 20

    /** Normalizuje imiona (trim) albo zwraca null, gdy skład jest niepoprawny. */
    fun normalizedNames(names: List<String>): List<String>? {
        if (names.size !in MIN_PLAYERS..MAX_PLAYERS) return null
        val trimmed = names.map { it.trim() }
        if (trimmed.any { it.isEmpty() || it.length > MAX_NAME_LENGTH }) return null
        if (trimmed.map { it.lowercase() }.distinct().size != trimmed.size) return null
        return trimmed
    }

    /** Komunikat błędu składu po polsku albo null, gdy skład jest poprawny. */
    fun namesError(names: List<String>): String? = when {
        names.size < MIN_PLAYERS -> "Ekipa potrzebuje co najmniej $MIN_PLAYERS graczy."
        names.size > MAX_PLAYERS -> "Ekipa może mieć najwyżej $MAX_PLAYERS graczy."
        names.any { it.isBlank() } -> "Każdy gracz musi mieć imię."
        names.any { it.trim().length > MAX_NAME_LENGTH } ->
            "Imię może mieć najwyżej $MAX_NAME_LENGTH znaków."
        names.map { it.trim().lowercase() }.distinct().size != names.size ->
            "Imiona muszą być różne, żeby było wiadomo, o kogo chodzi."
        else -> null
    }

    fun create(names: List<String>, maxRounds: Int = 3): RoyalPartySession? {
        val normalized = normalizedNames(names) ?: return null
        if (maxRounds !in MIN_ROUNDS..MAX_ROUNDS) return null
        return RoyalPartySession(names = normalized, maxRounds = maxRounds)
    }
}

data class RoyalPartySession(
    val names: List<String>,
    val scores: List<Int> = List(names.size) { 0 },
    val currentPlayer: Int = 0,
    val targetPlayer: Int = -1,
    val taskType: RoyalTaskType? = null,
    val taskIndex: Int = 0,
    val verdict: PolygraphVerdict? = null,
    val seriesLeft: Int = 0,
    val takenOver: Boolean = false,
    val turnsCompleted: Int = 0,
    val maxRounds: Int = 3
) {
    val playerCount: Int get() = names.size
    val hasTask: Boolean get() = taskType != null

    /** Runda = pełny obrót tury przez wszystkich graczy (1-based). */
    val currentRound: Int get() = minOf(maxRounds, turnsCompleted / playerCount + 1)
    val finished: Boolean get() = turnsCompleted >= maxRounds * playerCount

    /** Ranking: indeksy graczy od najwyższego wyniku; remis rozstrzyga imię. */
    fun ranking(): List<Int> =
        names.indices.sortedWith(compareByDescending<Int> { scores[it] }.thenBy { names[it] })

    /** Zwycięzcy po zakończeniu gry; więcej niż jeden oznacza remis. */
    fun winners(): List<Int> {
        if (!finished) return emptyList()
        val best = scores.max()
        return names.indices.filter { scores[it] == best }
    }

    val isDraw: Boolean get() = winners().size > 1

    fun taskText(): String? {
        val type = taskType ?: return null
        if (targetPlayer !in names.indices) return null
        val cards = RoyalTruth.cards(type)
        return cards[Math.floorMod(taskIndex, cards.size)]
            .replace("{target}", names[targetPlayer])
    }

    // {target} deterministycznie: inny gracz niż aktywny, zależny od karty,
    // więc ten sam przebieg gry zawsze wskazuje tę samą osobę.
    private fun pickTarget(forPlayer: Int, index: Int): Int =
        (forPlayer + 1 + Math.floorMod(index, playerCount - 1)) % playerCount

    fun draw(type: RoyalTaskType, index: Int): RoyalPartySession {
        if (hasTask || finished) return this
        return copy(
            taskType = type,
            taskIndex = index,
            targetPlayer = pickTarget(currentPlayer, index),
            verdict = null,
            takenOver = false
        )
    }

    // Rzut serią jak w wersji dla dwojga: 6 oznacza 3 zadania z rzędu.
    fun diceSeries(roll: Int): RoyalPartySession {
        require(roll in 1..6) { "roll must be 1..6" }
        return if (roll == 6 && !finished) copy(seriesLeft = 3) else this
    }

    fun runPolygraph(seed: Long): RoyalPartySession =
        if (taskType == RoyalTaskType.TRUTH) copy(verdict = RoyalTruth.polygraph(seed)) else this

    /**
     * Przejęcie zadania przez innego gracza: punkty x2 dla przejmującego.
     * Gdy przejmuje osoba wskazana jako {target}, celem zostaje poprzedni
     * aktywny gracz, żeby zadanie nadal dotyczyło kogoś innego.
     */
    fun takeoverBy(player: Int): RoyalPartySession {
        if (!hasTask || takenOver || player !in names.indices || player == currentPlayer) return this
        return copy(
            currentPlayer = player,
            targetPlayer = if (player == targetPlayer) currentPlayer else targetPlayer,
            takenOver = true,
            verdict = null
        )
    }

    fun complete(): RoyalPartySession = finish(points = if (takenOver) 10 else 5)
    fun fail(): RoyalPartySession = finish(points = -5)

    /** Pominięcie bez kary i bez punktów; tura przechodzi dalej. */
    fun skip(): RoyalPartySession = finish(points = 0)

    private fun finish(points: Int): RoyalPartySession {
        if (!hasTask) return this
        val nextScores = scores.toMutableList().also { it[currentPlayer] += points }
        val series = if (seriesLeft > 0) seriesLeft - 1 else 0
        val turns = turnsCompleted + 1
        val nextPlayer = when {
            turns >= maxRounds * playerCount -> currentPlayer
            series > 0 -> currentPlayer
            else -> (currentPlayer + 1) % playerCount
        }
        return copy(
            scores = nextScores,
            taskType = null,
            targetPlayer = -1,
            verdict = null,
            takenOver = false,
            seriesLeft = series,
            currentPlayer = nextPlayer,
            turnsCompleted = turns
        )
    }

    /** Edycja imienia przed startem; niepoprawna zmiana nic nie zmienia. */
    fun rename(player: Int, name: String): RoyalPartySession {
        if (turnsCompleted > 0 || hasTask || player !in names.indices) return this
        val updated = names.toMutableList().also { it[player] = name }
        val normalized = RoyalPartyRules.normalizedNames(updated) ?: return this
        return copy(names = normalized)
    }

    fun reset(): RoyalPartySession =
        RoyalPartySession(names = names, maxRounds = maxRounds)
}
