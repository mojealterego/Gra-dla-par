package pl.mojealterego.gradlapar.domain

// Punkt 30 AAA: wojna karciana dla pary i grupy (2–8), offline i online
// (rejestr punkt 32). Wyższa karta bierze pulę; remis = wojna (3 karty
// zakryte + bitwa). Koniec, gdy jeden gracz ma wszystkie karty albo
// wyczerpie się limit bitew (wygrywa największy stos). Czysta domena.

data class WarPlayer(val name: String, val pile: List<PlayingCard> = emptyList()) {
    val alive: Boolean get() = pile.isNotEmpty()
}

data class WarGame(
    val players: List<WarPlayer>,
    val pot: List<PlayingCard> = emptyList(),
    val battles: Int = 0,
    val lastBattle: List<PlayingCard> = emptyList(),
    val lastWinner: Int? = null,
    val maxBattles: Int = 500
) {
    val finished: Boolean get() =
        players.count { it.alive } <= 1 || battles >= maxBattles
    val winner: Int? get() = when {
        players.count { it.alive } == 1 -> players.indexOfFirst { it.alive }
        battles >= maxBattles ->
            players.indices.maxByOrNull { players[it].pile.size }
                ?.takeIf { top -> players.count {
                    it.pile.size == players[top].pile.size } == 1 }
        else -> null
    }

    // Jedna bitwa; przy remisie najsilniejszych od razu rozgrywa wojnę.
    fun battle(): WarGame {
        if (finished) return this
        val contenders = players.indices.filter { players[it].alive }
        if (contenders.size < 2) return this
        var piles = players.map { it.pile }
        var table = pot
        var rounds = 0
        var fighting = contenders
        while (true) {
            rounds++
            // Karty bitewne: ostatnia karta stosu każdego walczącego.
            val played = fighting.associateWith { piles[it].last() }
            table = table + fighting.map { played.getValue(it) }
            piles = piles.mapIndexed { i, pile ->
                if (i in fighting) pile.dropLast(1) else pile }
            val best = played.values.maxOf { it.rank }
            val leaders = fighting.filter { played.getValue(it).rank == best }
            if (leaders.size == 1) {
                val w = leaders.first()
                // Zwycięzca dokłada pulę pod swój stos (kolejność deterministyczna).
                piles = piles.mapIndexed { i, pile ->
                    if (i == w) table + pile else pile }
                return copy(
                    players = players.mapIndexed { i, p -> p.copy(pile = piles[i]) },
                    pot = emptyList(), battles = battles + rounds,
                    lastBattle = fighting.map { played.getValue(it) },
                    lastWinner = w)
            }
            // Wojna: remisujący dokładają do 3 kart zakrytych (zostawiając
            // ostatnią na bitwę); kto nie ma kart, odpada z wojny.
            fighting = leaders.filter { piles[it].isNotEmpty() }
            if (fighting.isEmpty()) {
                // Wszyscy remisujący bez kart: pula zostaje, gra się kończy
                // remisem stosów (winner rozstrzygnie limit/stosy).
                return copy(
                    players = players.mapIndexed { i, p -> p.copy(pile = piles[i]) },
                    pot = table, battles = maxBattles,
                    lastBattle = leaders.map { played.getValue(it) },
                    lastWinner = null)
            }
            if (fighting.size == 1) {
                val w = fighting.first()
                piles = piles.mapIndexed { i, pile ->
                    if (i == w) table + pile else pile }
                return copy(
                    players = players.mapIndexed { i, p -> p.copy(pile = piles[i]) },
                    pot = emptyList(), battles = battles + rounds,
                    lastBattle = leaders.map { played.getValue(it) },
                    lastWinner = w)
            }
            for (i in fighting) {
                val faceDown = minOf(3, piles[i].size - 1).coerceAtLeast(0)
                table = table + piles[i].takeLast(faceDown)
                piles = piles.mapIndexed { j, pile ->
                    if (j == i) pile.dropLast(faceDown) else pile }
            }
        }
    }

    companion object {
        fun newGame(names: List<String>, seed: Long): WarGame {
            require(names.size in 2..8) { "wojna: 2–8 graczy" }
            val shuffled = Deck.shuffled(seed)
            val piles = List(names.size) { mutableListOf<PlayingCard>() }
            shuffled.forEachIndexed { index, card -> piles[index % names.size] += card }
            return WarGame(names.mapIndexed { i, name -> WarPlayer(name, piles[i]) })
        }
    }
}
