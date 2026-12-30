package pl.mojealterego.gradlapar.domain

// Punkt 31 AAA: makao dla par i grup (2–8), offline pass-and-play i online
// (rejestr punkt 32). Dokładanie kolorem/figurą, karty funkcyjne: 2/3 kara
// dobrania, 4 stop, walet żądanie figury, as zmiana koloru; makao (1 karta)
// i po makale (0 kart = wygrana). Bez stawek pieniężnych. Czysta domena.

data class MakaoPlayer(val name: String, val hand: List<PlayingCard> = emptyList())

data class MakaoGame(
    val players: List<MakaoPlayer>,
    val drawPile: List<PlayingCard> = emptyList(),
    val discardPile: List<PlayingCard> = emptyList(),
    val turnIndex: Int = 0,
    val pendingDraw: Int = 0,
    val pendingSkip: Int = 0,
    val demandedRank: Int? = null,
    val demandedSuit: Suit? = null,
    val winner: Int? = null,
    val lastAction: String = ""
) {
    val topCard: PlayingCard? get() = discardPile.lastOrNull()
    val finished: Boolean get() = winner != null

    fun isLegal(card: PlayingCard): Boolean {
        if (finished) return false
        val top = topCard ?: return true
        return when {
            pendingDraw > 0 -> card.rank == 2 || card.rank == 3
            pendingSkip > 0 -> card.rank == 4
            demandedRank != null -> card.rank == demandedRank || card.rank == 11
            demandedSuit != null -> card.suit == demandedSuit || card.rank == 14
            else -> card.suit == top.suit || card.rank == top.rank ||
                card.rank == 11 || card.rank == 14
        }
    }

    fun legalCards(player: Int): List<PlayingCard> =
        if (player == turnIndex) players[player].hand.filter { isLegal(it) }
        else emptyList()

    // Zagranie karty; walet wymaga demandRank (5–10,12,13), as demandSuit.
    // declareMakao: zgłoszenie „makao" przy zostaniu z jedną kartą,
    // brak zgłoszenia = kara 2 kart.
    fun play(card: PlayingCard, demandRank: Int? = null,
             demandSuit: Suit? = null, declareMakao: Boolean = false): MakaoGame {
        if (finished) return this
        val me = players[turnIndex]
        if (card !in me.hand || !isLegal(card)) return this
        if (card.rank == 11 && demandRank !in setOf(5, 6, 7, 8, 9, 10, 12, 13)) return this
        if (card.rank == 14 && demandSuit == null) return this
        var hand = me.hand - card
        var pile = drawPile
        var action = "${me.name} gra ${card.label}"
        if (hand.size == 1) {
            if (declareMakao) action += " — MAKAO!"
            else {
                val penalty = pile.take(2)
                hand = hand + penalty; pile = pile.drop(penalty.size)
                action += " — brak zgłoszenia makao, kara ${penalty.size} kart"
            }
        }
        val updated = players.mapIndexed { i, p ->
            if (i == turnIndex) p.copy(hand = hand) else p }
        if (hand.isEmpty()) return copy(players = updated, drawPile = pile,
            discardPile = discardPile + card, winner = turnIndex,
            pendingDraw = 0, pendingSkip = 0, demandedRank = null,
            demandedSuit = null, lastAction = "$action — PO MAKALE!")
        return copy(
            players = updated, drawPile = pile,
            discardPile = discardPile + card,
            turnIndex = nextTurn(),
            pendingDraw = when (card.rank) {
                2 -> pendingDraw + 2; 3 -> pendingDraw + 3; else -> 0 },
            pendingSkip = if (card.rank == 4) pendingSkip + 1 else 0,
            demandedRank = if (card.rank == 11) demandRank else null,
            demandedSuit = if (card.rank == 14) demandSuit else null,
            lastAction = action)
    }

    // Dobranie: kara 2/3, przyjęcie stopu (4) albo zwykłe dobranie 1 karty.
    fun draw(): MakaoGame {
        if (finished) return this
        val me = players[turnIndex]
        if (pendingSkip > 0) return copy(turnIndex = nextTurn(),
            pendingSkip = 0, lastAction = "${me.name} stoi (stop)")
        val count = if (pendingDraw > 0) pendingDraw else 1
        var pile = drawPile
        var discard = discardPile
        if (pile.size < count && discard.size > 1) {
            // Przetasowanie stosu odrzuconych deterministycznie (odwrócenie).
            pile = pile + discard.dropLast(1).reversed()
            discard = listOf(discard.last())
        }
        val drawn = pile.take(count)
        val updated = players.mapIndexed { i, p ->
            if (i == turnIndex) p.copy(hand = p.hand + drawn) else p }
        return copy(players = updated, drawPile = pile.drop(drawn.size),
            discardPile = discard, turnIndex = nextTurn(), pendingDraw = 0,
            demandedRank = null, demandedSuit = null,
            lastAction = "${me.name} dobiera ${drawn.size} kart")
    }

    private fun nextTurn(): Int = (turnIndex + 1) % players.size

    companion object {
        fun newGame(names: List<String>, seed: Long): MakaoGame {
            require(names.size in 2..8) { "makao: 2–8 graczy" }
            val shuffled = Deck.shuffled(seed)
            val (hands, rest) = Deck.deal(shuffled, names.size, 5)
            // Pierwsza karta stosu nie może być funkcyjna.
            val startIndex = rest.indexOfFirst { it.rank !in setOf(2, 3, 4, 11, 14) }
                .coerceAtLeast(0)
            val start = rest[startIndex]
            val pile = rest.filterIndexed { i, _ -> i != startIndex }
            return MakaoGame(
                players = names.mapIndexed { i, name -> MakaoPlayer(name, hands[i]) },
                drawPile = pile, discardPile = listOf(start))
        }
    }
}
