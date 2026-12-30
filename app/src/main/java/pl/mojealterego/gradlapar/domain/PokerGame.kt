package pl.mojealterego.gradlapar.domain

// Punkt 29 AAA: poker dla par i grup, offline (pass-and-play) i online
// (rejestr w punkcie 32). Texas Hold'em uproszczony 2–8 graczy: 2 karty,
// flop/turn/river, fold/check/call/raise żetonami serc (symbolicznie, bez
// pieniędzy), ewaluacja najlepszych 5 z 7 kart, podział puli przy remisie.
// Plus poker 5-kartowy dobierany dla pary. Czysta domena, bez schematu v9.

enum class PokerCategory(val strength: Int, val label: String) {
    HIGH_CARD(0, "Wysoka karta"), PAIR(1, "Para"), TWO_PAIR(2, "Dwie pary"),
    THREE_OF_A_KIND(3, "Trójka"), STRAIGHT(4, "Strit"), FLUSH(5, "Kolor"),
    FULL_HOUSE(6, "Ful"), FOUR_OF_A_KIND(7, "Kareta"),
    STRAIGHT_FLUSH(8, "Poker"), ROYAL_FLUSH(9, "Poker królewski")
}

data class PokerHandValue(
    val category: PokerCategory,
    val tiebreakers: List<Int>
) : Comparable<PokerHandValue> {
    override fun compareTo(other: PokerHandValue): Int {
        if (category.strength != other.category.strength)
            return category.strength - other.category.strength
        for (i in 0 until maxOf(tiebreakers.size, other.tiebreakers.size)) {
            val a = tiebreakers.getOrElse(i) { 0 }
            val b = other.tiebreakers.getOrElse(i) { 0 }
            if (a != b) return a - b
        }
        return 0
    }
}

object PokerEvaluator {
    // Najlepszy układ 5 kart z 5–7 kart (Hold'em: 2 własne + 5 wspólnych).
    fun evaluate(cards: List<PlayingCard>): PokerHandValue {
        require(cards.size in 5..7) { "ewaluacja wymaga 5–7 kart" }
        return combinations(cards, 5).map { evaluate5(it) }.maxOrNull()!!
    }

    fun evaluate5(cards: List<PlayingCard>): PokerHandValue {
        require(cards.size == 5)
        val ranksDesc = cards.map { it.rank }.sortedDescending()
        val flush = cards.all { it.suit == cards[0].suit }
        val distinct = ranksDesc.distinct()
        val straightHigh = when {
            distinct.size == 5 && distinct.first() - distinct.last() == 4 -> distinct.first()
            distinct == listOf(14, 5, 4, 3, 2) -> 5 // strit as–5
            else -> null
        }
        // Grupy: najpierw liczniejsze, przy remisie wyższa ranga.
        val groups = ranksDesc.groupBy { it }.entries
            .map { it.key to it.value.size }
            .sortedWith(compareByDescending<Pair<Int, Int>> { it.second }
                .thenByDescending { it.first })
        val counts = groups.map { it.second }
        val groupRanks = groups.map { it.first }
        return when {
            straightHigh != null && flush && straightHigh == 14 ->
                PokerHandValue(PokerCategory.ROYAL_FLUSH, listOf(14))
            straightHigh != null && flush ->
                PokerHandValue(PokerCategory.STRAIGHT_FLUSH, listOf(straightHigh))
            counts == listOf(4, 1) ->
                PokerHandValue(PokerCategory.FOUR_OF_A_KIND, groupRanks)
            counts == listOf(3, 2) ->
                PokerHandValue(PokerCategory.FULL_HOUSE, groupRanks)
            flush -> PokerHandValue(PokerCategory.FLUSH, ranksDesc)
            straightHigh != null ->
                PokerHandValue(PokerCategory.STRAIGHT, listOf(straightHigh))
            counts == listOf(3, 1, 1) ->
                PokerHandValue(PokerCategory.THREE_OF_A_KIND, groupRanks)
            counts == listOf(2, 2, 1) ->
                PokerHandValue(PokerCategory.TWO_PAIR, groupRanks)
            counts == listOf(2, 1, 1, 1) ->
                PokerHandValue(PokerCategory.PAIR, groupRanks)
            else -> PokerHandValue(PokerCategory.HIGH_CARD, ranksDesc)
        }
    }

    private fun combinations(cards: List<PlayingCard>, k: Int): List<List<PlayingCard>> {
        if (k == 0) return listOf(emptyList())
        if (cards.size < k) return emptyList()
        if (cards.size == k) return listOf(cards)
        val head = cards.first()
        val rest = cards.drop(1)
        return combinations(rest, k - 1).map { listOf(head) + it } + combinations(rest, k)
    }
}

enum class PokerStreet { PREFLOP, FLOP, TURN, RIVER, SHOWDOWN, FINISHED }
enum class PokerAction { FOLD, CHECK, CALL, RAISE }

data class PokerPlayer(
    val name: String,
    val hole: List<PlayingCard> = emptyList(),
    val stack: Int = 100,
    val bet: Int = 0,
    val folded: Boolean = false
) {
    val allIn: Boolean get() = !folded && stack == 0 && bet > 0
    val active: Boolean get() = !folded
}

data class PokerGame(
    val players: List<PokerPlayer>,
    val deck: List<PlayingCard> = emptyList(),
    val board: List<PlayingCard> = emptyList(),
    val collectedPot: Int = 0,
    val currentBet: Int = 0,
    val turnIndex: Int = 0,
    val dealerIndex: Int = 0,
    val street: PokerStreet = PokerStreet.PREFLOP,
    val acted: Set<Int> = emptySet(),
    val winners: List<Int> = emptyList(),
    val stake: CardStake = CardStake.HEARTS
) {
    val pot: Int get() = collectedPot + players.sumOf { it.bet }
    val finished: Boolean get() = street == PokerStreet.FINISHED ||
        street == PokerStreet.SHOWDOWN
    val currentPlayer: PokerPlayer? get() = players.getOrNull(turnIndex)

    fun act(action: PokerAction, raiseTo: Int = 0): PokerGame {
        if (finished) return this
        val me = players[turnIndex]
        if (me.folded || me.stack == 0) return advance()
        val updated = when (action) {
            PokerAction.FOLD -> players.mapIndexed { i, p ->
                if (i == turnIndex) p.copy(folded = true) else p }
            PokerAction.CHECK -> {
                if (me.bet < currentBet) return this
                players
            }
            PokerAction.CALL -> {
                val pay = minOf(currentBet - me.bet, me.stack)
                if (pay <= 0) return this
                players.mapIndexed { i, p ->
                    if (i == turnIndex) p.copy(stack = p.stack - pay, bet = p.bet + pay) else p }
            }
            PokerAction.RAISE -> {
                val target = raiseTo.coerceAtMost(me.bet + me.stack)
                if (target <= currentBet) return this
                val pay = target - me.bet
                players.mapIndexed { i, p ->
                    if (i == turnIndex) p.copy(stack = p.stack - pay, bet = target) else p }
            }
        }
        val newBet = maxOf(currentBet, updated[turnIndex].bet)
        val newActed = if (action == PokerAction.RAISE) setOf(turnIndex)
            else acted + turnIndex
        return copy(players = updated, currentBet = newBet, acted = newActed).advance()
    }

    private fun needsAction(index: Int): Boolean {
        val p = players[index]
        return !p.folded && p.stack > 0 && (p.bet < currentBet || index !in acted)
    }

    private fun advance(): PokerGame {
        val alive = players.indices.filter { !players[it].folded }
        if (alive.size == 1) return finish(listOf(alive.first()))
        val next = (1..players.size).map { (turnIndex + it) % players.size }
            .firstOrNull { needsAction(it) }
        if (next != null) return copy(turnIndex = next)
        // Koniec rundy licytacji: zbierz zakłady i odkryj kolejną ulicę.
        val collected = collectedPot + players.sumOf { it.bet }
        val reset = players.map { it.copy(bet = 0) }
        val base = copy(players = reset, collectedPot = collected,
            currentBet = 0, acted = emptySet())
        // Gdy wszyscy aktywni są all-in, odkrywamy resztę stołu od razu.
        val canBet = reset.count { !it.folded && it.stack > 0 }
        return when (street) {
            PokerStreet.PREFLOP -> base.dealBoard(3, PokerStreet.FLOP, canBet)
            PokerStreet.FLOP -> base.dealBoard(1, PokerStreet.TURN, canBet)
            PokerStreet.TURN -> base.dealBoard(1, PokerStreet.RIVER, canBet)
            PokerStreet.RIVER -> base.showdown()
            else -> base
        }
    }

    private fun dealBoard(count: Int, nextStreet: PokerStreet, canBet: Int): PokerGame {
        val newBoard = board + deck.take(count)
        val rest = deck.drop(count)
        val dealt = copy(board = newBoard, deck = rest, street = nextStreet)
        if (canBet <= 1) {
            // Brak dalszej licytacji: dopełnij stół i pokaż karty.
            val full = newBoard + rest.take(5 - newBoard.size)
            return dealt.copy(board = full, deck = rest.drop(5 - newBoard.size)).showdown()
        }
        val first = (1..players.size).map { (dealerIndex + it) % players.size }
            .first { !players[it].folded && players[it].stack > 0 }
        return dealt.copy(turnIndex = first)
    }

    private fun showdown(): PokerGame {
        val alive = players.indices.filter { !players[it].folded }
        val values = alive.associateWith {
            PokerEvaluator.evaluate(players[it].hole + board) }
        val best = values.values.maxOrNull()!!
        return finish(alive.filter { values[it] == best }, PokerStreet.SHOWDOWN)
    }

    // Podział puli po równo; reszta z dzielenia trafia do pierwszego zwycięzcy.
    private fun finish(winnerIndexes: List<Int>,
                       endStreet: PokerStreet = PokerStreet.FINISHED): PokerGame {
        val total = pot
        val share = if (winnerIndexes.isEmpty()) 0 else total / winnerIndexes.size
        val remainder = if (winnerIndexes.isEmpty()) 0 else total % winnerIndexes.size
        val settled = players.mapIndexed { i, p ->
            val prize = when {
                i !in winnerIndexes -> 0
                i == winnerIndexes.first() -> share + remainder
                else -> share
            }
            p.copy(stack = p.stack + prize, bet = 0)
        }
        return copy(players = settled, collectedPot = 0, currentBet = 0,
            winners = winnerIndexes, street = endStreet)
    }

    companion object {
        // Hold'em 2–8 graczy; blindy symboliczne (1/2 serca), stos 100.
        fun newGame(names: List<String>, seed: Long, startingStack: Int = 100,
                    dealerIndex: Int = 0, stake: CardStake = CardStake.HEARTS): PokerGame {
            require(names.size in 2..8) { "poker: 2–8 graczy" }
            require(startingStack >= 10)
            val shuffled = Deck.shuffled(seed)
            val (hands, rest) = Deck.deal(shuffled, names.size, 2)
            val dealer = ((dealerIndex % names.size) + names.size) % names.size
            // Heads-up: dealer jest small blindem; inaczej blindy za dealerem.
            val smallBlind = if (names.size == 2) dealer else (dealer + 1) % names.size
            val bigBlind = (smallBlind + 1) % names.size
            val players = names.mapIndexed { i, name ->
                val blind = when (i) { smallBlind -> 1; bigBlind -> 2; else -> 0 }
                PokerPlayer(name, hands[i], startingStack - blind, blind)
            }
            val firstTurn = if (names.size == 2) dealer else (bigBlind + 1) % names.size
            return PokerGame(players, rest, currentBet = 2, turnIndex = firstTurn,
                dealerIndex = dealer, stake = stake)
        }
    }
}

// Poker 5-kartowy dobierany dla pary: wymiana dowolnych kart raz, potem
// porównanie układów; stawka symboliczna (serca albo zadanie za zgodą).
data class DrawPokerGame(
    val hands: List<List<PlayingCard>>,
    val deck: List<PlayingCard>,
    val exchanged: List<Boolean> = listOf(false, false),
    val pot: Int = 10,
    val stake: CardStake = CardStake.HEARTS
) {
    val finished: Boolean get() = exchanged.all { it }
    val values: List<PokerHandValue> get() = hands.map { PokerEvaluator.evaluate(it) }
    val winners: List<Int> get() {
        if (!finished) return emptyList()
        val best = values.maxOrNull()!!
        return values.indices.filter { values[it] == best }
    }
    // Wypłata z puli: zwycięzca bierze całość, remis dzieli po równo.
    fun payout(player: Int): Int {
        val w = winners
        if (player !in w) return 0
        val share = pot / w.size
        return if (player == w.first()) share + pot % w.size else share
    }

    fun exchange(player: Int, indexes: Set<Int>): DrawPokerGame {
        if (player !in hands.indices || exchanged[player]) return this
        val valid = indexes.filter { it in hands[player].indices }.toSet()
        if (deck.size < valid.size) return this
        var drawIndex = 0
        val newHand = hands[player].mapIndexed { i, card ->
            if (i in valid) deck[drawIndex++] else card
        }
        return copy(
            hands = hands.mapIndexed { i, h -> if (i == player) newHand else h },
            deck = deck.drop(valid.size),
            exchanged = exchanged.mapIndexed { i, done -> if (i == player) true else done }
        )
    }

    companion object {
        fun newGame(seed: Long, pot: Int = 10,
                    stake: CardStake = CardStake.HEARTS): DrawPokerGame {
            val (hands, rest) = Deck.deal(Deck.shuffled(seed), 2, 5)
            return DrawPokerGame(hands, rest, pot = pot, stake = stake)
        }
    }
}
