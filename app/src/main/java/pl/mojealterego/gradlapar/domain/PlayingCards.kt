package pl.mojealterego.gradlapar.domain

import kotlin.random.Random

// Punkt 29 AAA: klasyczna talia 52 kart dla gier karcianych (poker, oczko,
// wojna, makao, remik). Czysta domena, tasowanie deterministyczne z seeda
// (ten sam seed = ta sama talia, ważne dla gry online i testów).
// Stawki w grach karcianych są wyłącznie symboliczne (serca/żetony).

enum class Suit(val symbol: String, val label: String) {
    SPADES("♠", "pik"), HEARTS("♥", "kier"),
    DIAMONDS("♦", "karo"), CLUBS("♣", "trefl")
}

// rank: 2..10, 11=walet, 12=dama, 13=król, 14=as.
data class PlayingCard(val suit: Suit, val rank: Int) {
    init { require(rank in 2..14) { "rank poza zakresem 2..14" } }
    val rankLabel: String get() = rankLabel(english = false)
    /** Punkt 129: PL W/D/K, EN J/Q/K (wcześniej EN pokazywało polskie figury). */
    fun rankLabel(english: Boolean): String = when (rank) {
        11 -> if (english) "J" else "W"
        12 -> if (english) "Q" else "D"
        13 -> "K"; 14 -> "A"; else -> rank.toString()
    }
    val label: String get() = label(english = false)
    fun label(english: Boolean): String = rankLabel(english) + suit.symbol
    val isRed: Boolean get() = suit == Suit.HEARTS || suit == Suit.DIAMONDS
}

object Deck {
    val full: List<PlayingCard> =
        Suit.values().flatMap { suit -> (2..14).map { rank -> PlayingCard(suit, rank) } }

    fun shuffled(seed: Long): List<PlayingCard> = full.shuffled(Random(seed))

    // Rozdaje po jednej karcie na gracza w kółko; zwraca ręce i resztę talii.
    fun deal(deck: List<PlayingCard>, players: Int, cardsEach: Int):
        Pair<List<List<PlayingCard>>, List<PlayingCard>> {
        require(players >= 1 && cardsEach >= 0 && deck.size >= players * cardsEach)
        val hands = List(players) { mutableListOf<PlayingCard>() }
        var index = 0
        repeat(cardsEach) {
            for (p in 0 until players) hands[p] += deck[index++]
        }
        return hands.map { it.toList() } to deck.drop(index)
    }
}

// Opcjonalna stawka-zadanie zamiast serc: tylko za zgodą wszystkich graczy
// i zawsze z prawem pominięcia zadania bez kary. Bez pieniędzy i hazardu.
enum class CardStake { HEARTS, TASK_WITH_CONSENT }

object CardStakeRules {
    fun taskStakeAllowed(consents: List<Boolean>): Boolean =
        consents.isNotEmpty() && consents.all { it }
}
