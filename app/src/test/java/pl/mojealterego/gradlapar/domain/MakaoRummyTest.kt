package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MakaoRummyTest {
    private fun c(rank: Int, suit: Suit) = PlayingCard(suit, rank)

    private fun makao(hand0: List<PlayingCard>, hand1: List<PlayingCard>,
                      top: PlayingCard, pile: List<PlayingCard> = Deck.full) =
        MakaoGame(listOf(MakaoPlayer("Ala", hand0), MakaoPlayer("Olek", hand1)),
            drawPile = pile, discardPile = listOf(top))

    @Test fun makaoLegalMovesBySuitRankAndWild() {
        val game = makao(listOf(c(9, Suit.HEARTS), c(7, Suit.CLUBS),
            c(11, Suit.SPADES), c(14, Suit.DIAMONDS), c(5, Suit.SPADES)),
            listOf(c(6, Suit.CLUBS)), c(9, Suit.CLUBS))
        assertTrue(game.isLegal(c(9, Suit.HEARTS)))   // figura
        assertTrue(game.isLegal(c(7, Suit.CLUBS)))    // kolor
        assertTrue(game.isLegal(c(11, Suit.SPADES)))  // walet zawsze
        assertTrue(game.isLegal(c(14, Suit.DIAMONDS))) // as zawsze
        assertFalse(game.isLegal(c(5, Suit.SPADES)))
        assertEquals(4, game.legalCards(0).size)
        assertTrue(game.legalCards(1).isEmpty()) // nie jego tura
    }

    @Test fun makaoPenaltyCardsStack() {
        var game = makao(listOf(c(2, Suit.HEARTS), c(8, Suit.CLUBS)),
            listOf(c(3, Suit.CLUBS), c(8, Suit.DIAMONDS)), c(9, Suit.HEARTS))
        game = game.play(c(2, Suit.HEARTS))
        assertEquals(2, game.pendingDraw)
        assertEquals(1, game.turnIndex)
        assertFalse(game.isLegal(c(8, Suit.DIAMONDS))) // tylko 2/3 bronią
        game = game.play(c(3, Suit.CLUBS)) // dokłada karę
        assertEquals(5, game.pendingDraw)
        val before = game.players[0].hand.size
        game = game.draw() // Ala przyjmuje karę 5
        assertEquals(before + 5, game.players[0].hand.size)
        assertEquals(0, game.pendingDraw)
    }

    @Test fun makaoStopJackAceAndWin() {
        var game = makao(listOf(c(4, Suit.HEARTS), c(8, Suit.CLUBS)),
            listOf(c(4, Suit.CLUBS), c(8, Suit.DIAMONDS)), c(9, Suit.HEARTS))
        game = game.play(c(4, Suit.HEARTS))
        assertEquals(1, game.pendingSkip)
        game = game.draw() // Olek stoi
        assertEquals(0, game.turnIndex)
        assertEquals(0, game.pendingSkip)

        var jack = makao(listOf(c(11, Suit.SPADES), c(8, Suit.CLUBS)),
            listOf(c(7, Suit.CLUBS), c(8, Suit.DIAMONDS)), c(9, Suit.HEARTS))
        assertEquals(jack, jack.play(c(11, Suit.SPADES))) // bez żądania odrzucone
        jack = jack.play(c(11, Suit.SPADES), demandRank = 7)
        assertEquals(7, jack.demandedRank)
        assertTrue(jack.isLegal(c(7, Suit.CLUBS)))
        assertFalse(jack.isLegal(c(8, Suit.DIAMONDS)))

        var ace = makao(listOf(c(14, Suit.SPADES), c(8, Suit.CLUBS)),
            listOf(c(7, Suit.DIAMONDS), c(8, Suit.HEARTS)), c(9, Suit.HEARTS))
        ace = ace.play(c(14, Suit.SPADES), demandSuit = Suit.DIAMONDS)
        assertEquals(Suit.DIAMONDS, ace.demandedSuit)
        assertTrue(ace.isLegal(c(7, Suit.DIAMONDS)))
        assertFalse(ace.isLegal(c(8, Suit.HEARTS)))

        val win = makao(listOf(c(9, Suit.HEARTS)),
            listOf(c(7, Suit.CLUBS), c(8, Suit.DIAMONDS)), c(9, Suit.CLUBS))
            .play(c(9, Suit.HEARTS))
        assertEquals(0, win.winner) // po makale
    }

    @Test fun makaoDeclarationPenalty() {
        val game = makao(listOf(c(9, Suit.HEARTS), c(8, Suit.CLUBS)),
            listOf(c(7, Suit.CLUBS), c(8, Suit.DIAMONDS)), c(9, Suit.CLUBS))
        val declared = game.play(c(9, Suit.HEARTS), declareMakao = true)
        assertEquals(1, declared.players[0].hand.size)
        val silent = game.play(c(9, Suit.HEARTS), declareMakao = false)
        assertEquals(3, silent.players[0].hand.size) // 1 + kara 2
    }

    @Test fun rummyMeldsSetsAndRuns() {
        assertTrue(RummyRules.isSet(listOf(c(9, Suit.SPADES), c(9, Suit.HEARTS),
            c(9, Suit.CLUBS))))
        assertFalse(RummyRules.isSet(listOf(c(9, Suit.SPADES), c(9, Suit.SPADES),
            c(9, Suit.CLUBS)))) // ten sam kolor dwa razy
        assertTrue(RummyRules.isRun(listOf(c(5, Suit.HEARTS), c(6, Suit.HEARTS),
            c(7, Suit.HEARTS), c(8, Suit.HEARTS))))
        assertTrue(RummyRules.isRun(listOf(c(14, Suit.CLUBS), c(2, Suit.CLUBS),
            c(3, Suit.CLUBS)))) // as nisko
        assertTrue(RummyRules.isRun(listOf(c(12, Suit.CLUBS), c(13, Suit.CLUBS),
            c(14, Suit.CLUBS)))) // as wysoko
        assertFalse(RummyRules.isRun(listOf(c(5, Suit.HEARTS), c(7, Suit.HEARTS),
            c(8, Suit.HEARTS))))
        assertFalse(RummyRules.isMeld(listOf(c(5, Suit.HEARTS), c(6, Suit.HEARTS))))
    }

    @Test fun rummyScoring() {
        assertEquals(11, RummyRules.cardPoints(c(14, Suit.SPADES)))
        assertEquals(10, RummyRules.cardPoints(c(12, Suit.SPADES)))
        assertEquals(7, RummyRules.cardPoints(c(7, Suit.SPADES)))
        val scores = RummyRules.roundScores(listOf(
            emptyList(),
            listOf(c(13, Suit.SPADES), c(5, Suit.HEARTS)),
            listOf(c(14, Suit.CLUBS))), winner = 0)
        assertEquals(listOf(26, -15, -11), scores)
    }

    @Test fun rummyTurnFlowDrawMeldDiscard() {
        var game = RummyGame(
            players = listOf(
                RummyPlayer("Ala", listOf(c(9, Suit.SPADES), c(9, Suit.HEARTS),
                    c(9, Suit.CLUBS), c(4, Suit.DIAMONDS))),
                RummyPlayer("Olek", listOf(c(13, Suit.SPADES), c(5, Suit.HEARTS)))),
            drawPile = listOf(c(2, Suit.CLUBS)),
            discardPile = listOf(c(8, Suit.DIAMONDS)))
        assertEquals(game, game.meld(game.players[0].hand.take(3))) // najpierw dobranie
        game = game.drawFromDeck()
        assertEquals(RummyPhase.ACTION, game.phase)
        game = game.meld(listOf(c(9, Suit.SPADES), c(9, Suit.HEARTS), c(9, Suit.CLUBS)))
        assertEquals(1, game.players[0].melds.size)
        game = game.discard(c(4, Suit.DIAMONDS))
        assertEquals(1, game.turnIndex)
        assertEquals(RummyPhase.DRAW, game.phase)
        game = game.drawFromDiscard() // bierze 4 karo ze stosu
        assertTrue(c(4, Suit.DIAMONDS) in game.players[1].hand)
    }

    @Test fun rummyGoingOutScoresRound() {
        var game = RummyGame(
            players = listOf(
                RummyPlayer("Ala", listOf(c(9, Suit.SPADES), c(9, Suit.HEARTS),
                    c(9, Suit.CLUBS))),
                RummyPlayer("Olek", listOf(c(13, Suit.SPADES), c(5, Suit.HEARTS)))),
            drawPile = listOf(c(2, Suit.CLUBS)),
            discardPile = listOf(c(8, Suit.DIAMONDS)))
        game = game.drawFromDeck()
            .meld(listOf(c(9, Suit.SPADES), c(9, Suit.HEARTS), c(9, Suit.CLUBS)))
            .discard(c(2, Suit.CLUBS))
        assertTrue(game.finished)
        assertEquals(0, game.winner)
        assertEquals(15, game.players[0].score)
        assertEquals(-15, game.players[1].score)
    }

    @Test fun newGamesDealCorrectly() {
        val makao = MakaoGame.newGame(listOf("A", "B", "C"), seed = 4)
        assertTrue(makao.players.all { it.hand.size == 5 })
        assertTrue(makao.topCard!!.rank !in setOf(2, 3, 4, 11, 14))
        val rummy = RummyGame.newGame(listOf("A", "B"), seed = 4)
        assertTrue(rummy.players.all { it.hand.size == 10 })
        val rummy4 = RummyGame.newGame(listOf("A", "B", "C", "D"), seed = 4)
        assertTrue(rummy4.players.all { it.hand.size == 7 })
    }
}
