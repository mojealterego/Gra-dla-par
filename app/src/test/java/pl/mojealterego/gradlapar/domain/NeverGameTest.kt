package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

class NeverGameTest {
    @Test fun deckHasTwentyUniqueCardsStartingWithNever() {
        assertEquals(24, NeverGame.cards.size)
        assertEquals(24, NeverGame.cards.distinct().size)
        assertTrue(NeverGame.cards.all { it.startsWith("Nigdy przenigdy") })
    }

    @Test fun originalUltimateCardsAreKept() {
        assertTrue(NeverGame.cards.any { it.contains("gorącego zdjęcia") })
        assertTrue(NeverGame.cards.any { it.contains("tajemnicy") })
    }

    @Test fun answeringTwiceIsIgnored() {
        val s = NeverSession().answer(0, true).answer(0, false)
        assertEquals(true, s.answers[0])
        assertFalse(s.bothAnswered)
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidPlayerThrows() {
        NeverSession().answer(2, true)
    }

    @Test fun nextRequiresBothAnswers() {
        val s = NeverSession().answer(0, true).next()
        assertEquals(0, s.index)
        assertEquals(0, s.rounds)
    }

    @Test fun sharedHappenedCountsAsDiscovery() {
        val s = NeverSession().answer(0, true).answer(1, true).next()
        assertEquals(1, s.discoveries)
        assertEquals(1, s.rounds)
        assertEquals(1, s.index)
        assertEquals(listOf(null, null), s.answers)
    }

    @Test fun differingAnswersAreNotDiscovery() {
        val s = NeverSession().answer(0, true).answer(1, false).next()
        assertEquals(0, s.discoveries)
        assertEquals(1, s.rounds)
    }

    @Test fun skipClearsAnswersWithoutRound() {
        val s = NeverSession().answer(0, true).skip()
        assertEquals(1, s.index)
        assertEquals(0, s.rounds)
        assertEquals(listOf(null, null), s.answers)
    }

    @Test fun cardsWrapAround() {
        assertEquals(NeverGame.cards[0], NeverSession(index = 24).currentCard)
    }
}
