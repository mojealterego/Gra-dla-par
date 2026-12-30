package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PokerGameTest {
    private fun c(rank: Int, suit: Suit) = PlayingCard(suit, rank)
    private fun hand(vararg cards: PlayingCard) = PokerEvaluator.evaluate(cards.toList())

    @Test fun deckIsFullAndShuffleDeterministic() {
        assertEquals(52, Deck.full.size)
        assertEquals(52, Deck.full.toSet().size)
        assertEquals(Deck.shuffled(42), Deck.shuffled(42))
        assertTrue(Deck.shuffled(42) != Deck.shuffled(43))
        val (hands, rest) = Deck.deal(Deck.shuffled(7), 4, 2)
        assertEquals(listOf(2, 2, 2, 2), hands.map { it.size })
        assertEquals(44, rest.size)
    }

    @Test fun everyCategoryEvaluated() {
        assertEquals(PokerCategory.ROYAL_FLUSH, hand(
            c(14, Suit.SPADES), c(13, Suit.SPADES), c(12, Suit.SPADES),
            c(11, Suit.SPADES), c(10, Suit.SPADES)).category)
        assertEquals(PokerCategory.STRAIGHT_FLUSH, hand(
            c(9, Suit.HEARTS), c(8, Suit.HEARTS), c(7, Suit.HEARTS),
            c(6, Suit.HEARTS), c(5, Suit.HEARTS)).category)
        assertEquals(PokerCategory.FOUR_OF_A_KIND, hand(
            c(9, Suit.SPADES), c(9, Suit.HEARTS), c(9, Suit.DIAMONDS),
            c(9, Suit.CLUBS), c(2, Suit.SPADES)).category)
        assertEquals(PokerCategory.FULL_HOUSE, hand(
            c(9, Suit.SPADES), c(9, Suit.HEARTS), c(9, Suit.DIAMONDS),
            c(2, Suit.CLUBS), c(2, Suit.SPADES)).category)
        assertEquals(PokerCategory.FLUSH, hand(
            c(14, Suit.CLUBS), c(9, Suit.CLUBS), c(7, Suit.CLUBS),
            c(4, Suit.CLUBS), c(2, Suit.CLUBS)).category)
        assertEquals(PokerCategory.STRAIGHT, hand(
            c(9, Suit.SPADES), c(8, Suit.HEARTS), c(7, Suit.DIAMONDS),
            c(6, Suit.CLUBS), c(5, Suit.SPADES)).category)
        // Strit as–5 jest najniższym stritem.
        val wheel = hand(c(14, Suit.SPADES), c(5, Suit.HEARTS), c(4, Suit.DIAMONDS),
            c(3, Suit.CLUBS), c(2, Suit.SPADES))
        assertEquals(PokerCategory.STRAIGHT, wheel.category)
        assertEquals(listOf(5), wheel.tiebreakers)
        assertEquals(PokerCategory.THREE_OF_A_KIND, hand(
            c(9, Suit.SPADES), c(9, Suit.HEARTS), c(9, Suit.DIAMONDS),
            c(4, Suit.CLUBS), c(2, Suit.SPADES)).category)
        assertEquals(PokerCategory.TWO_PAIR, hand(
            c(9, Suit.SPADES), c(9, Suit.HEARTS), c(4, Suit.DIAMONDS),
            c(4, Suit.CLUBS), c(2, Suit.SPADES)).category)
        assertEquals(PokerCategory.PAIR, hand(
            c(9, Suit.SPADES), c(9, Suit.HEARTS), c(7, Suit.DIAMONDS),
            c(4, Suit.CLUBS), c(2, Suit.SPADES)).category)
        assertEquals(PokerCategory.HIGH_CARD, hand(
            c(14, Suit.SPADES), c(9, Suit.HEARTS), c(7, Suit.DIAMONDS),
            c(4, Suit.CLUBS), c(2, Suit.SPADES)).category)
    }

    @Test fun kickersAndBestOfSeven() {
        val aceKicker = hand(c(9, Suit.SPADES), c(9, Suit.HEARTS), c(14, Suit.DIAMONDS),
            c(4, Suit.CLUBS), c(2, Suit.SPADES))
        val kingKicker = hand(c(9, Suit.DIAMONDS), c(9, Suit.CLUBS), c(13, Suit.SPADES),
            c(4, Suit.HEARTS), c(2, Suit.DIAMONDS))
        assertTrue(aceKicker > kingKicker)
        // 7 kart: najlepsza piątka wygrywa, słabe karty ignorowane.
        val seven = PokerEvaluator.evaluate(listOf(
            c(14, Suit.SPADES), c(14, Suit.HEARTS), c(14, Suit.DIAMONDS),
            c(13, Suit.CLUBS), c(13, Suit.SPADES), c(2, Suit.CLUBS), c(3, Suit.DIAMONDS)))
        assertEquals(PokerCategory.FULL_HOUSE, seven.category)
        assertEquals(listOf(14, 13), seven.tiebreakers)
    }

    @Test fun holdemBlindsAndFoldEndsHand() {
        var game = PokerGame.newGame(listOf("Ala", "Olek"), seed = 1)
        assertEquals(2, game.currentBet)
        assertEquals(3, game.pot) // blindy 1 + 2
        assertEquals(0, game.turnIndex) // heads-up: dealer działa pierwszy
        game = game.act(PokerAction.FOLD)
        assertTrue(game.finished)
        assertEquals(listOf(1), game.winners)
        assertEquals(101, game.players[1].stack) // 98 + pula 3
        assertEquals(99, game.players[0].stack)
    }

    @Test fun callCheckThroughStreetsToShowdown() {
        var game = PokerGame.newGame(listOf("Ala", "Olek", "Ewa"), seed = 5)
        var guard = 0
        while (!game.finished && guard++ < 100) {
            val me = game.players[game.turnIndex]
            game = if (me.bet < game.currentBet) game.act(PokerAction.CALL)
                else game.act(PokerAction.CHECK)
        }
        assertTrue(game.finished)
        assertEquals(5, game.board.size)
        assertTrue(game.winners.isNotEmpty())
        // Żetony serc zachowane: suma stosów bez zmian.
        assertEquals(300, game.players.sumOf { it.stack })
    }

    @Test fun raiseReopensActionAndPotGrows() {
        var game = PokerGame.newGame(listOf("Ala", "Olek", "Ewa"), seed = 9)
        val first = game.turnIndex
        game = game.act(PokerAction.RAISE, raiseTo = 10)
        assertEquals(10, game.currentBet)
        assertEquals(13, game.pot) // blindy 3 + podbicie do 10
        assertTrue(game.turnIndex != first)
        // Check przy niedopłaconym zakładzie jest odrzucany.
        val before = game
        assertEquals(before, game.act(PokerAction.CHECK))
    }

    @Test fun splitPotOnTie() {
        // Obaj grają stołem: poker królewski na boardzie = remis.
        val board = listOf(c(14, Suit.SPADES), c(13, Suit.SPADES), c(12, Suit.SPADES),
            c(11, Suit.SPADES), c(10, Suit.SPADES))
        var game = PokerGame(
            players = listOf(
                PokerPlayer("Ala", listOf(c(2, Suit.CLUBS), c(3, Suit.CLUBS)), 90, 5),
                PokerPlayer("Olek", listOf(c(4, Suit.CLUBS), c(5, Suit.CLUBS)), 90, 5)),
            board = board, street = PokerStreet.RIVER, turnIndex = 0,
            acted = setOf(1), currentBet = 5)
        game = game.act(PokerAction.CHECK)
        assertTrue(game.finished)
        assertEquals(listOf(0, 1), game.winners)
        assertEquals(95, game.players[0].stack)
        assertEquals(95, game.players[1].stack)
    }

    @Test fun drawPokerExchangeAndPayout() {
        var game = DrawPokerGame(
            hands = listOf(
                listOf(c(14, Suit.SPADES), c(13, Suit.SPADES), c(12, Suit.SPADES),
                    c(11, Suit.SPADES), c(2, Suit.CLUBS)),
                listOf(c(9, Suit.HEARTS), c(9, Suit.DIAMONDS), c(7, Suit.CLUBS),
                    c(4, Suit.SPADES), c(2, Suit.HEARTS))),
            deck = listOf(c(10, Suit.SPADES), c(3, Suit.CLUBS)), pot = 10)
        game = game.exchange(0, setOf(4)) // dobiera 10♠ = poker królewski
        assertEquals(PokerCategory.ROYAL_FLUSH, game.values[0].category)
        assertFalse(game.finished)
        game = game.exchange(1, emptySet())
        assertTrue(game.finished)
        assertEquals(listOf(0), game.winners)
        assertEquals(10, game.payout(0)); assertEquals(0, game.payout(1))
        // Druga wymiana tego samego gracza jest ignorowana.
        assertEquals(game, game.exchange(0, setOf(0)))
    }

    @Test fun taskStakeNeedsEveryonesConsent() {
        assertTrue(CardStakeRules.taskStakeAllowed(listOf(true, true)))
        assertFalse(CardStakeRules.taskStakeAllowed(listOf(true, false)))
        assertFalse(CardStakeRules.taskStakeAllowed(emptyList()))
    }
}
