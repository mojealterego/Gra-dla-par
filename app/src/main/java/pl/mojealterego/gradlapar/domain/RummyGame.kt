package pl.mojealterego.gradlapar.domain

// Punkt 31 AAA: remik uproszczony dla par i grup (2–6), offline i online
// (rejestr punkt 32). Meldunki: trójki/czwórki figur i sekwencje koloru;
// tura = dobranie (talia lub stos), opcjonalne meldunki, odrzucenie.
// Punktacja: zwycięzca rundy dostaje sumę martwych kart rywali.
// Bez stawek pieniężnych. Czysta domena, bez schematu v9.

object RummyRules {
    fun cardPoints(card: PlayingCard): Int = when {
        card.rank == 14 -> 11
        card.rank >= 11 -> 10
        else -> card.rank
    }

    fun deadwood(hand: List<PlayingCard>): Int = hand.sumOf { cardPoints(it) }

    fun isSet(cards: List<PlayingCard>): Boolean =
        cards.size in 3..4 &&
        cards.all { it.rank == cards[0].rank } &&
        cards.map { it.suit }.distinct().size == cards.size

    fun isRun(cards: List<PlayingCard>): Boolean {
        if (cards.size < 3) return false
        if (cards.any { it.suit != cards[0].suit }) return false
        val ranks = cards.map { it.rank }.sorted()
        if (ranks.distinct().size != ranks.size) return false
        if (ranks.zipWithNext().all { (a, b) -> b - a == 1 }) return true
        // Sekwencja z asem nisko: A-2-3(-4...).
        val aceLow = ranks.map { if (it == 14) 1 else it }.sorted()
        return aceLow.zipWithNext().all { (a, b) -> b - a == 1 }
    }

    fun isMeld(cards: List<PlayingCard>): Boolean = isSet(cards) || isRun(cards)

    // Punkty rundy: zwycięzca + suma martwych kart pozostałych,
    // pozostali − własne martwe karty.
    fun roundScores(hands: List<List<PlayingCard>>, winner: Int): List<Int> {
        val dead = hands.map { deadwood(it) }
        return hands.indices.map { i ->
            if (i == winner) dead.sum() - dead[i] else -dead[i] }
    }
}

enum class RummyPhase { DRAW, ACTION, DONE }

data class RummyPlayer(
    val name: String,
    val hand: List<PlayingCard> = emptyList(),
    val melds: List<List<PlayingCard>> = emptyList(),
    val score: Int = 0
)

data class RummyGame(
    val players: List<RummyPlayer>,
    val drawPile: List<PlayingCard> = emptyList(),
    val discardPile: List<PlayingCard> = emptyList(),
    val turnIndex: Int = 0,
    val phase: RummyPhase = RummyPhase.DRAW,
    val winner: Int? = null,
    val lastAction: String = ""
) {
    val finished: Boolean get() = phase == RummyPhase.DONE
    val topDiscard: PlayingCard? get() = discardPile.lastOrNull()

    fun drawFromDeck(): RummyGame = draw(fromDiscard = false)
    fun drawFromDiscard(): RummyGame = draw(fromDiscard = true)

    private fun draw(fromDiscard: Boolean): RummyGame {
        if (phase != RummyPhase.DRAW) return this
        var pile = drawPile
        var discard = discardPile
        if (!fromDiscard && pile.isEmpty() && discard.size > 1) {
            pile = discard.dropLast(1).reversed()
            discard = listOf(discard.last())
        }
        val card = (if (fromDiscard) discard.lastOrNull() else pile.firstOrNull())
            ?: return this
        val updated = players.mapIndexed { i, p ->
            if (i == turnIndex) p.copy(hand = p.hand + card) else p }
        return copy(players = updated,
            drawPile = if (fromDiscard) pile else pile.drop(1),
            discardPile = if (fromDiscard) discard.dropLast(1) else discard,
            phase = RummyPhase.ACTION,
            lastAction = "${players[turnIndex].name} dobiera ${card.label}")
    }

    fun meld(cards: List<PlayingCard>): RummyGame {
        if (phase != RummyPhase.ACTION) return this
        val me = players[turnIndex]
        if (!RummyRules.isMeld(cards)) return this
        if (!cards.all { it in me.hand }) return this
        var hand = me.hand
        for (card in cards) hand = hand - card
        val updated = players.mapIndexed { i, p ->
            if (i == turnIndex) p.copy(hand = hand, melds = p.melds + listOf(cards))
            else p }
        val game = copy(players = updated,
            lastAction = "${me.name} melduje ${cards.joinToString(" ") { it.label }}")
        return if (hand.isEmpty()) game.finish(turnIndex) else game
    }

    fun discard(card: PlayingCard): RummyGame {
        if (phase != RummyPhase.ACTION) return this
        val me = players[turnIndex]
        if (card !in me.hand) return this
        val hand = me.hand - card
        val updated = players.mapIndexed { i, p ->
            if (i == turnIndex) p.copy(hand = hand) else p }
        val game = copy(players = updated, discardPile = discardPile + card,
            lastAction = "${me.name} odrzuca ${card.label}")
        return if (hand.isEmpty()) game.finish(turnIndex)
            else game.copy(turnIndex = (turnIndex + 1) % players.size,
                phase = RummyPhase.DRAW)
    }

    private fun finish(winnerIndex: Int): RummyGame {
        val scores = RummyRules.roundScores(players.map { it.hand }, winnerIndex)
        return copy(
            players = players.mapIndexed { i, p ->
                p.copy(score = p.score + scores[i]) },
            phase = RummyPhase.DONE, winner = winnerIndex,
            lastAction = "${players[winnerIndex].name} kończy rundę!")
    }

    companion object {
        fun newGame(names: List<String>, seed: Long): RummyGame {
            require(names.size in 2..6) { "remik: 2–6 graczy" }
            val shuffled = Deck.shuffled(seed)
            val cardsEach = if (names.size == 2) 10 else 7
            val (hands, rest) = Deck.deal(shuffled, names.size, cardsEach)
            return RummyGame(
                players = names.mapIndexed { i, name -> RummyPlayer(name, hands[i]) },
                drawPile = rest.drop(1), discardPile = listOf(rest.first()))
        }
    }
}
