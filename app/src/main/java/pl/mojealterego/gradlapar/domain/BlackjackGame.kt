package pl.mojealterego.gradlapar.domain

// Punkt 30 AAA: oczko/blackjack dla par i grup (2–8 graczy przeciw
// krupierowi-botowi), offline pass-and-play i online (rejestr punkt 32).
// Stawki symboliczne w sercach; blackjack płaci 3:2, krupier stoi na 17.
// Czysta domena, bez zmiany schematu v9.

data class BlackjackValue(val total: Int, val soft: Boolean) {
    val bust: Boolean get() = total > 21
    val blackjack: Boolean get() = total == 21
}

object BlackjackRules {
    // As liczy się jako 11, dopóki ręka nie przekracza 21 (miękka ręka).
    fun value(hand: List<PlayingCard>): BlackjackValue {
        var total = 0
        var aces = 0
        for (card in hand) {
            when {
                card.rank == 14 -> { aces++; total += 11 }
                card.rank >= 11 -> total += 10
                else -> total += card.rank
            }
        }
        var softAces = aces
        while (total > 21 && softAces > 0) { total -= 10; softAces-- }
        return BlackjackValue(total, softAces > 0)
    }

    fun isBlackjack(hand: List<PlayingCard>): Boolean =
        hand.size == 2 && value(hand).total == 21

    // Zysk netto w sercach przy stawce bet (stawka nie jest wcześniej pobrana).
    fun payout(playerHand: List<PlayingCard>, dealerHand: List<PlayingCard>, bet: Int): Int {
        val player = value(playerHand)
        val dealer = value(dealerHand)
        val playerBj = isBlackjack(playerHand)
        val dealerBj = isBlackjack(dealerHand)
        return when {
            player.bust -> -bet
            playerBj && dealerBj -> 0
            playerBj -> bet * 3 / 2
            dealerBj -> -bet
            dealer.bust -> bet
            player.total > dealer.total -> bet
            player.total < dealer.total -> -bet
            else -> 0
        }
    }
}

enum class BlackjackPhase { PLAYER_TURNS, DONE }

data class BlackjackPlayer(
    val name: String,
    val hand: List<PlayingCard> = emptyList(),
    val stack: Int = 100,
    val bet: Int = 10,
    val stood: Boolean = false,
    val doubled: Boolean = false
) {
    val value: BlackjackValue get() = BlackjackRules.value(hand)
    val done: Boolean get() = stood || value.bust ||
        BlackjackRules.isBlackjack(hand) || value.total == 21
}

data class BlackjackGame(
    val players: List<BlackjackPlayer>,
    val dealerHand: List<PlayingCard> = emptyList(),
    val deck: List<PlayingCard> = emptyList(),
    val turnIndex: Int = 0,
    val phase: BlackjackPhase = BlackjackPhase.PLAYER_TURNS,
    val stake: CardStake = CardStake.HEARTS
) {
    val dealerValue: BlackjackValue get() = BlackjackRules.value(dealerHand)
    val finished: Boolean get() = phase == BlackjackPhase.DONE
    // Karta krupiera odkryta dopiero po turach graczy.
    val dealerVisible: List<PlayingCard>
        get() = if (finished) dealerHand else dealerHand.take(1)

    fun hit(): BlackjackGame {
        if (finished || deck.isEmpty()) return this
        val updated = players.mapIndexed { i, p ->
            if (i == turnIndex) p.copy(hand = p.hand + deck.first()) else p }
        return copy(players = updated, deck = deck.drop(1)).advance()
    }

    fun stand(): BlackjackGame {
        if (finished) return this
        val updated = players.mapIndexed { i, p ->
            if (i == turnIndex) p.copy(stood = true) else p }
        return copy(players = updated).advance()
    }

    // Double: podwój stawkę, dobierz dokładnie jedną kartę i stań.
    fun double(): BlackjackGame {
        if (finished || deck.isEmpty()) return this
        val me = players[turnIndex]
        if (me.hand.size != 2 || me.doubled || me.stack < me.bet * 2) return this
        val updated = players.mapIndexed { i, p ->
            if (i == turnIndex) p.copy(hand = p.hand + deck.first(),
                bet = p.bet * 2, doubled = true, stood = true) else p }
        return copy(players = updated, deck = deck.drop(1)).advance()
    }

    private fun advance(): BlackjackGame {
        val next = players.indices.firstOrNull { it > turnIndex && !players[it].done }
            ?: players.indices.firstOrNull { !players[it].done }
        if (next != null && next != turnIndex) return copy(turnIndex = next)
        if (players.any { !it.done }) return this
        return playDealer()
    }

    // Krupier dobiera do 17 i stoi na każdej 17 (też miękkiej).
    private fun playDealer(): BlackjackGame {
        var hand = dealerHand
        var rest = deck
        val anyoneAlive = players.any { !it.value.bust }
        while (anyoneAlive && BlackjackRules.value(hand).total < 17 && rest.isNotEmpty()) {
            hand = hand + rest.first(); rest = rest.drop(1)
        }
        val settled = players.map { p ->
            p.copy(stack = p.stack + BlackjackRules.payout(p.hand, hand, p.bet)) }
        return copy(players = settled, dealerHand = hand, deck = rest,
            phase = BlackjackPhase.DONE)
    }

    companion object {
        fun newGame(names: List<String>, seed: Long, bet: Int = 10,
                    startingStack: Int = 100,
                    stake: CardStake = CardStake.HEARTS): BlackjackGame {
            require(names.size in 2..8) { "oczko: 2–8 graczy" }
            require(bet > 0 && startingStack >= bet)
            val shuffled = Deck.shuffled(seed)
            val (hands, rest) = Deck.deal(shuffled, names.size + 1, 2)
            val players = names.mapIndexed { i, name ->
                BlackjackPlayer(name, hands[i], startingStack, bet) }
            val game = BlackjackGame(players, hands.last(), rest, stake = stake)
            val first = players.indices.firstOrNull { !players[it].done }
            return if (first == null) game.playDealer()
                else game.copy(turnIndex = first)
        }
    }
}
