package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FiveSensesTest {
    @Test fun decksComplete() {
        assertEquals(5, FiveSenses.decks.size)
        for (sense in Sense.values()) {
            val deck = FiveSenses.decks.getValue(sense)
            assertEquals(6, deck.size)
            assertEquals(6, deck.toSet().size)
            assertTrue(deck.all { it.isNotBlank() })
        }
    }

    @Test fun cardWrapsIndex() {
        assertEquals(FiveSenses.card(Sense.SIGHT, 0), FiveSenses.card(Sense.SIGHT, 6))
        assertEquals(FiveSenses.card(Sense.TASTE, 5), FiveSenses.card(Sense.TASTE, -1))
        assertTrue(FiveSenses.card(Sense.SMELL, 2) in FiveSenses.decks.getValue(Sense.SMELL))
    }

    @Test fun startsAtSight() {
        val s = FiveSensesSession()
        assertEquals(Sense.SIGHT, s.currentSense)
        assertEquals(FiveSenses.card(Sense.SIGHT, 0), s.currentCard)
        assertEquals(0, s.progress)
        assertFalse(s.roundFinished)
    }

    @Test fun completeAdvancesThroughSenses() {
        var s = FiveSensesSession()
        val order = mutableListOf<Sense?>()
        repeat(5) {
            order.add(s.currentSense)
            s = s.completeCurrent()
        }
        assertEquals(Sense.values().toList(), order)
        assertTrue(s.roundFinished)
        assertNull(s.currentSense)
        assertNull(s.currentCard)
        assertEquals(5, s.done.size)
        assertEquals(5, s.progress)
    }

    @Test fun skipWithoutPenalty() {
        var s = FiveSensesSession().skipCurrent()
        assertEquals(Sense.HEARING, s.currentSense)
        assertEquals(setOf(Sense.SIGHT), s.skipped)
        assertTrue(s.done.isEmpty())
        repeat(4) { s = s.skipCurrent() }
        assertTrue(s.roundFinished)
        assertEquals(5, s.skipped.size)
    }

    @Test fun finishedRoundIgnoresActions() {
        var s = FiveSensesSession()
        repeat(5) { s = s.completeCurrent() }
        assertEquals(s, s.completeCurrent())
        assertEquals(s, s.skipCurrent())
    }

    @Test fun nextRoundRotatesCards() {
        var s = FiveSensesSession()
        val firstCard = s.currentCard
        repeat(5) { s = s.completeCurrent() }
        s = s.nextRound()
        assertEquals(1, s.roundsCompleted)
        assertEquals(Sense.SIGHT, s.currentSense)
        assertEquals(FiveSenses.card(Sense.SIGHT, 1), s.currentCard)
        assertFalse(firstCard == s.currentCard)
        assertEquals(0, s.progress)
    }

    @Test fun nextRoundOnlyWhenFinishedAndReset() {
        val s = FiveSensesSession()
        assertEquals(s, s.nextRound())
        val played = s.completeCurrent().skipCurrent()
        assertEquals(FiveSensesSession(), played.reset())
    }
}
