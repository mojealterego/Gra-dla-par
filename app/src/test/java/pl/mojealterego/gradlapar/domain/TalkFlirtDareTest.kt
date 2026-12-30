package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TalkFlirtDareTest {
    @Test fun decksHave12UniqueCardsEach() {
        TalkDeck.values().forEach { deck ->
            val cards = TalkFlirtDare.cards(deck)
            assertEquals(12, cards.size); assertEquals(12, cards.toSet().size)
            assertTrue(cards.all { it.isNotBlank() })
        }
    }
    @Test fun listeningTimeLongestForTalk() {
        assertEquals(120, TalkFlirtDareSession(TalkDeck.TALK).listeningSeconds)
        assertEquals(60, TalkFlirtDareSession(TalkDeck.FLIRT).listeningSeconds)
        assertEquals(60, TalkFlirtDareSession(TalkDeck.DARE).listeningSeconds)
    }
    @Test fun completeAdvancesCardAndPlayer() {
        val s = TalkFlirtDareSession().complete()
        assertEquals(1, s.done); assertEquals(1, s.currentPlayer)
        assertEquals(TalkFlirtDare.talkCards[1], s.currentCard)
    }
    @Test fun skipCountsWithoutDone() {
        val s = TalkFlirtDareSession().skip()
        assertEquals(0, s.done); assertEquals(1, s.skipped); assertEquals(1, s.total)
    }
    @Test fun deckIndicesAreIndependent() {
        var s = TalkFlirtDareSession().complete().complete()
        s = s.chooseDeck(TalkDeck.FLIRT)
        assertEquals(TalkFlirtDare.flirtCards[0], s.currentCard)
        s = s.complete().chooseDeck(TalkDeck.TALK)
        assertEquals(TalkFlirtDare.talkCards[2], s.currentCard)
    }
    @Test fun deckWrapsAround() {
        var s = TalkFlirtDareSession()
        repeat(12) { s = s.complete() }
        assertEquals(TalkFlirtDare.talkCards[0], s.currentCard)
        assertEquals(12, s.done); assertEquals(0, s.currentPlayer)
    }
    @Test fun chooseDeckKeepsCounts() {
        val s = TalkFlirtDareSession().complete().skip().chooseDeck(TalkDeck.DARE)
        assertEquals(1, s.done); assertEquals(1, s.skipped)
        assertEquals(TalkFlirtDare.dareCards[0], s.currentCard)
    }
    @Test fun resetRestoresStart() {
        val s = TalkFlirtDareSession().complete().chooseDeck(TalkDeck.FLIRT).reset()
        assertEquals(TalkDeck.TALK, s.deck); assertEquals(0, s.total)
        assertEquals(TalkFlirtDare.talkCards[0], s.currentCard)
    }
}
