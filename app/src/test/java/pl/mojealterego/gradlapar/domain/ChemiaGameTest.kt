package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

class ChemiaGameTest {
    @Test fun deckHasTwelveUniqueNonBlankCards() {
        assertEquals(24, ChemiaGame.cards.size)
        assertEquals(24, ChemiaGame.cards.distinct().size)
        assertTrue(ChemiaGame.cards.all { it.isNotBlank() })
    }

    @Test fun doneAddsHeatByChainAndGrowsChain() {
        val s = ChemiaSession().done()
        assertEquals(12, s.heat)
        assertEquals(2, s.chain)
        assertEquals(1, s.currentPlayer)
        assertEquals(1, s.rounds)
        val s2 = s.done()
        assertEquals(12 + 24, s2.heat)
        assertEquals(3, s2.chain)
    }

    @Test fun chainCapsAtFourAndHeatAtHundred() {
        var s = ChemiaSession()
        repeat(10) { s = s.done() }
        assertEquals(4, s.chain)
        assertEquals(100, s.heat)
        assertTrue(s.finished)
    }

    @Test fun moreAddsFlatTwentyWithoutChainGrowth() {
        val s = ChemiaSession(chain = 3).more()
        assertEquals(20, s.heat)
        assertEquals(3, s.chain)
    }

    @Test fun skipResetsChainWithoutHeatPenalty() {
        val s = ChemiaSession(heat = 40, chain = 4).skip()
        assertEquals(40, s.heat)
        assertEquals(1, s.chain)
        assertEquals(1, s.currentPlayer)
    }

    @Test fun heatLabelsCoverAllRanges() {
        assertEquals("Rozgrzewka", ChemiaGame.heatLabel(0))
        assertEquals("Iskrzenie", ChemiaGame.heatLabel(25))
        assertEquals("Gorąco", ChemiaGame.heatLabel(50))
        assertEquals("Bardzo gorąco", ChemiaGame.heatLabel(75))
        assertEquals("Maksimum 🔥", ChemiaGame.heatLabel(100))
    }

    @Test fun resetReturnsFreshSessionAndCardsWrap() {
        assertEquals(ChemiaSession(), ChemiaSession(heat = 80, chain = 4, rounds = 5).reset())
        assertEquals(ChemiaGame.cards[0], ChemiaSession(cardIndex = 24).currentCard)
    }
}
