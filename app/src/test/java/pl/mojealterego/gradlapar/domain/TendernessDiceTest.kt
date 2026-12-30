package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TendernessDiceTest {
    @Test fun facesComplete() {
        assertEquals(6, TendernessDice.actions.size)
        assertEquals(6, TendernessDice.focuses.size)
        assertEquals(6, TendernessDice.durations.size)
        assertEquals(12, TendernessDice.dateIdeas.size)
        assertEquals(12, TendernessDice.dateIdeas.toSet().size)
    }
    @Test fun rollDeterministicAndValid() {
        assertEquals(TendernessDice.roll(42), TendernessDice.roll(42))
        val c = TendernessDice.roll(-5)
        assertTrue(c.action in TendernessDice.actions)
        assertTrue(c.focus in TendernessDice.focuses)
        assertTrue(c.seconds in TendernessDice.durations)
        assertTrue(c.text.contains(c.action))
    }
    @Test fun differentSeedsVaryCombo() {
        val combos = (0L..11L).map { TendernessDice.roll(it) }.toSet()
        assertTrue(combos.size > 1)
    }
    @Test fun dateIdeaWrapsWeeks() {
        assertEquals(TendernessDice.dateIdeas[0], TendernessDice.dateIdea(12))
        assertEquals(TendernessDice.dateIdeas[1], TendernessDice.dateIdea(13))
        assertEquals(TendernessDice.dateIdeas[11], TendernessDice.dateIdea(-1))
    }
    @Test fun rollResetsVetoes() {
        val s = DiceSession().roll(1).veto(2).roll(3)
        assertEquals(2, s.vetoesLeft); assertTrue(s.canVeto)
    }
    @Test fun vetoLimitedToTwo() {
        var s = DiceSession().roll(1)
        s = s.veto(2); assertEquals(1, s.vetoesLeft)
        s = s.veto(3); assertEquals(0, s.vetoesLeft); assertFalse(s.canVeto)
        val same = s.veto(4); assertEquals(s.combo, same.combo)
    }
    @Test fun vetoWithoutComboDoesNothing() {
        val s = DiceSession().veto(1)
        assertNull(s.combo); assertEquals(2, s.vetoesLeft)
    }
    @Test fun acceptAndSkipSwitchPlayer() {
        val a = DiceSession().roll(1).accept()
        assertEquals(1, a.accepted); assertEquals(1, a.currentPlayer); assertNull(a.combo)
        val b = a.roll(2).skip()
        assertEquals(1, b.accepted); assertEquals(0, b.currentPlayer)
        assertEquals(DiceSession(), b.reset())
    }
}
