package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

class TherapyBridgeTest {
    @Test fun everyDeckHasTwelveUniqueNonBlankCards() {
        TherapyDeck.values().forEach { deck ->
            val cards = TherapyBridge.cards(deck)
            assertEquals(12, cards.size)
            assertEquals(cards.size, cards.distinct().size)
            assertTrue(cards.all { it.isNotBlank() })
        }
    }

    @Test fun originalUltimateCardsAreKept() {
        assertTrue(TherapyBridge.cards(TherapyDeck.LOVE_MAPS).any { it.contains("najbardziej Cię zmęczyło") })
        assertTrue(TherapyBridge.cards(TherapyDeck.NVC).any { it.contains("Dokończ zdanie (NVC)") })
        assertTrue(TherapyBridge.cards(TherapyDeck.REPAIR).any { it.contains("Stop & Reset") })
    }

    @Test fun completeAdvancesAndCounts() {
        val s = TherapySession().complete().complete()
        assertEquals(2, s.index)
        assertEquals(2, s.completed)
    }

    @Test fun skipAdvancesWithoutCounting() {
        val s = TherapySession().skip()
        assertEquals(1, s.index)
        assertEquals(0, s.completed)
    }

    @Test fun switchingDeckResetsIndexButKeepsCompleted() {
        val s = TherapySession().complete().switchDeck(TherapyDeck.NVC)
        assertEquals(TherapyDeck.NVC, s.deck)
        assertEquals(0, s.index)
        assertEquals(1, s.completed)
    }

    @Test fun switchingToSameDeckIsNoOp() {
        val s = TherapySession(index = 3)
        assertEquals(s, s.switchDeck(TherapyDeck.LOVE_MAPS))
    }

    @Test fun cardsWrapAroundDeck() {
        val s = TherapySession(index = 12)
        assertEquals(TherapyBridge.cards(TherapyDeck.LOVE_MAPS)[0], s.currentCard)
        assertEquals("1 / 12", s.positionLabel)
    }
}
