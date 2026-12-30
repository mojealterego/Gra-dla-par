package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlackjackWarTest {
    private fun c(rank: Int, suit: Suit = Suit.SPADES) = PlayingCard(suit, rank)

    @Test fun handValuesAndAces() {
        assertEquals(BlackjackValue(21, true),
            BlackjackRules.value(listOf(c(14), c(13, Suit.HEARTS))))
        assertEquals(BlackjackValue(17, true),
            BlackjackRules.value(listOf(c(14), c(6, Suit.HEARTS))))
        // As spada do 1, gdy 11 przekraczałoby 21.
        assertEquals(BlackjackValue(17, false),
            BlackjackRules.value(listOf(c(14), c(6, Suit.HEARTS), c(10, Suit.CLUBS))))
        assertEquals(BlackjackValue(12, false),
            BlackjackRules.value(listOf(c(14), c(14, Suit.HEARTS), c(10, Suit.CLUBS))))
        assertTrue(BlackjackRules.value(listOf(c(13), c(12, Suit.HEARTS), c(5, Suit.CLUBS))).bust)
        assertTrue(BlackjackRules.isBlackjack(listOf(c(14), c(11, Suit.HEARTS))))
        assertFalse(BlackjackRules.isBlackjack(listOf(c(7), c(7, Suit.HEARTS), c(7, Suit.CLUBS))))
    }

    @Test fun payoutsIncludingBlackjackThreeToTwo() {
        val bj = listOf(c(14), c(13, Suit.HEARTS))
        val twenty = listOf(c(13, Suit.CLUBS), c(12, Suit.CLUBS))
        val bust = listOf(c(13, Suit.DIAMONDS), c(9, Suit.DIAMONDS), c(5, Suit.CLUBS))
        assertEquals(15, BlackjackRules.payout(bj, twenty, 10)) // 3:2
        assertEquals(0, BlackjackRules.payout(bj, bj, 10))
        assertEquals(-10, BlackjackRules.payout(twenty, bj, 10))
        assertEquals(10, BlackjackRules.payout(twenty, bust, 10))
        assertEquals(-10, BlackjackRules.payout(bust, twenty, 10))
        assertEquals(0, BlackjackRules.payout(twenty, twenty, 10))
    }

    @Test fun dealerStandsOnSeventeenAndSettles() {
        var game = BlackjackGame(
            players = listOf(
                BlackjackPlayer("Ala", listOf(c(13), c(9, Suit.HEARTS)), 100, 10),
                BlackjackPlayer("Olek", listOf(c(10, Suit.CLUBS), c(8, Suit.CLUBS)), 100, 10)),
            dealerHand = listOf(c(14, Suit.DIAMONDS), c(6, Suit.DIAMONDS)),
            deck = listOf(c(5, Suit.CLUBS)))
        assertEquals(1, game.dealerVisible.size) // druga karta zakryta
        game = game.stand().stand()
        assertTrue(game.finished)
        assertEquals(2, game.dealerHand.size) // miękka 17: krupier stoi
        assertEquals(110, game.players[0].stack) // 19 > 17
        assertEquals(110, game.players[1].stack) // 18 > 17
    }

    @Test fun hitDoubleAndBustFlow() {
        var game = BlackjackGame(
            players = listOf(
                BlackjackPlayer("Ala", listOf(c(5), c(6, Suit.HEARTS)), 100, 10),
                BlackjackPlayer("Olek", listOf(c(13, Suit.CLUBS), c(9, Suit.CLUBS)), 100, 10)),
            dealerHand = listOf(c(10, Suit.DIAMONDS), c(7, Suit.DIAMONDS)),
            deck = listOf(c(10, Suit.HEARTS), c(2, Suit.CLUBS)))
        game = game.double() // 11 + 10 = 21, stawka 20
        assertEquals(21, game.players[0].value.total)
        assertEquals(20, game.players[0].bet)
        assertEquals(1, game.turnIndex)
        game = game.hit() // 19 + 2 = 21, koniec tur, krupier 17 stoi
        assertTrue(game.finished)
        assertEquals(120, game.players[0].stack)
        assertEquals(110, game.players[1].stack)

        var bustGame = BlackjackGame(
            players = listOf(
                BlackjackPlayer("Ala", listOf(c(13), c(9, Suit.HEARTS)), 100, 10),
                BlackjackPlayer("Olek", listOf(c(10, Suit.CLUBS), c(8, Suit.CLUBS)), 100, 10)),
            dealerHand = listOf(c(10, Suit.DIAMONDS), c(7, Suit.DIAMONDS)),
            deck = listOf(c(5, Suit.CLUBS)))
        bustGame = bustGame.hit() // 24 = fura
        assertTrue(bustGame.players[0].value.bust)
        bustGame = bustGame.stand()
        assertEquals(90, bustGame.players[0].stack)
    }

    @Test fun newBlackjackGameDealsEveryone() {
        val game = BlackjackGame.newGame(listOf("A", "B", "C", "D"), seed = 3)
        assertEquals(4, game.players.size)
        assertTrue(game.players.all { it.hand.size == 2 })
        assertEquals(2, game.dealerHand.size)
        assertEquals(52 - 10, game.deck.size)
    }

    @Test fun warHigherCardTakesPot() {
        var game = WarGame(listOf(
            WarPlayer("Ala", listOf(c(3), c(14, Suit.HEARTS))),
            WarPlayer("Olek", listOf(c(4), c(9, Suit.HEARTS)))))
        game = game.battle() // as bije 9
        assertEquals(0, game.lastWinner)
        assertEquals(3, game.players[0].pile.size)
        assertEquals(1, game.players[1].pile.size)
        assertTrue(game.pot.isEmpty())
    }

    @Test fun warTiePlaysWarAndEndsDeck() {
        var game = WarGame(listOf(
            WarPlayer("Ala", listOf(c(2), c(3, Suit.HEARTS), c(4, Suit.CLUBS),
                c(5, Suit.DIAMONDS), c(9, Suit.SPADES))),
            WarPlayer("Olek", listOf(c(6), c(7, Suit.HEARTS), c(8, Suit.CLUBS),
                c(10, Suit.DIAMONDS), c(9, Suit.HEARTS)))))
        game = game.battle() // 9 = 9, wojna: 3 zakryte, potem 2 < 6
        assertEquals(1, game.lastWinner)
        assertEquals(0, game.players[0].pile.size)
        assertEquals(10, game.players[1].pile.size)
        assertTrue(game.finished)
        assertEquals(1, game.winner)
    }

    @Test fun warGroupAndFullDeckDeal() {
        val game = WarGame.newGame(listOf("A", "B", "C", "D"), seed = 11)
        assertEquals(52, game.players.sumOf { it.pile.size })
        val after = game.battle()
        assertEquals(52, after.players.sumOf { it.pile.size } + after.pot.size)
        assertTrue(after.battles >= 1)
    }
}
