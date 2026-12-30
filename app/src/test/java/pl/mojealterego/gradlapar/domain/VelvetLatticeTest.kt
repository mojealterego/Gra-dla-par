package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VelvetLatticeTest {
    @Test fun cardsComplete() {
        // Punkt 148: 12 -> 24 karty.
        assertEquals(24, VelvetLattice.cards.size)
        assertEquals(24, VelvetLattice.cards.toSet().size)
        assertTrue(VelvetLattice.cards.all { it.isNotBlank() })
    }
    @Test fun towerIsTransparentAndBounded() {
        (0L..20L).forEach { assertTrue(VelvetLattice.towerDrop(it) in 0..3) }
        assertEquals(0, VelvetLattice.towerDrop(4))
        assertEquals(3, VelvetLattice.towerDrop(-1))
        assertEquals(VelvetLattice.towerDrop(7), VelvetLattice.towerDrop(7))
    }
    @Test fun dropAddsTokensAndSwitchesPlayer() {
        val s = VelvetSession().drop(3)
        assertEquals(3, s.tokens); assertEquals(1, s.drops)
        assertEquals(1, s.currentPlayer); assertEquals(11, s.dropsLeft)
    }
    @Test fun dropLimitPreventsCompulsionLoop() {
        var s = VelvetSession()
        repeat(VelvetLattice.MAX_DROPS) { s = s.drop(1) }
        assertEquals(0, s.dropsLeft); assertTrue(s.finished)
        val after = s.drop(3)
        assertEquals(s.tokens, after.tokens); assertEquals(s.drops, after.drops)
    }
    @Test fun agreeNeedsTokenAndWeavesNode() {
        val noToken = VelvetSession().agree()
        assertEquals(0, noToken.nodes); assertEquals(0, noToken.agreements)
        val s = VelvetSession(tokens = 2).agree()
        assertEquals(1, s.nodes); assertEquals(1, s.tokens)
        assertEquals(1, s.agreements); assertEquals(1, s.currentPlayer)
    }
    @Test fun refuseIsFreeAndChangesCard() {
        val s = VelvetSession(tokens = 5).refuse()
        assertEquals(0, s.nodes); assertEquals(5, s.tokens)
        assertEquals(1, s.refusals)
        assertEquals(VelvetLattice.cards[1], s.currentCard)
    }
    @Test fun winAtTwelveNodes() {
        var s = VelvetSession(tokens = 20)
        repeat(12) { s = s.agree() }
        assertTrue(s.won); assertTrue(s.finished)
        assertEquals(12, s.nodes)
        assertEquals(s, s.agree()); assertEquals(s, s.refuse()); assertEquals(s, s.drop(3))
    }
    @Test fun cardWrapsAround() {
        var s = VelvetSession()
        repeat(24) { s = s.refuse() }
        assertEquals(VelvetLattice.cards[0], s.currentCard)
        assertEquals(24, s.refusals)
    }
    @Test fun resetRestoresStart() {
        val s = VelvetSession().drop(3).agree().reset()
        assertEquals(VelvetSession(), s); assertFalse(s.finished)
    }
}
