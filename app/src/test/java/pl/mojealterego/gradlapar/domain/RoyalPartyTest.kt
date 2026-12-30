package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

class RoyalPartyTest {
    private val trio = listOf("Ala", "Bartek", "Celina")

    @Test fun createAcceptsThreeToEightUniqueNames() {
        assertNotNull(RoyalPartyRules.create(trio))
        assertNotNull(RoyalPartyRules.create((1..8).map { "Gracz $it" }))
        val trimmed = RoyalPartyRules.create(listOf(" Ala ", "Bartek", "Celina"))!!
        assertEquals("Ala", trimmed.names[0])
        assertEquals(listOf(0, 0, 0), trimmed.scores)
    }

    @Test fun createRejectsTooFewTooManyBlankLongAndDuplicateNames() {
        assertNull(RoyalPartyRules.create(listOf("Ala", "Bartek")))
        assertNull(RoyalPartyRules.create((1..9).map { "Gracz $it" }))
        assertNull(RoyalPartyRules.create(listOf("Ala", " ", "Celina")))
        assertNull(RoyalPartyRules.create(listOf("Ala", "B".repeat(17), "Celina")))
        assertNull(RoyalPartyRules.create(listOf("Ala", "ala", "Celina")))
        assertNull(RoyalPartyRules.create(trio, maxRounds = 0))
        assertNull(RoyalPartyRules.create(trio, maxRounds = 21))
        assertNotNull(RoyalPartyRules.namesError(listOf("Ala", "Bartek")))
        assertNull(RoyalPartyRules.namesError(trio))
    }

    @Test fun targetIsDeterministicAndNeverTheActivePlayer() {
        val session = RoyalPartyRules.create(trio)!!
        for (index in 0..23) {
            val drawn = session.draw(RoyalTaskType.TRUTH, index)
            assertTrue(drawn.targetPlayer in trio.indices)
            assertNotEquals(drawn.currentPlayer, drawn.targetPlayer)
            assertEquals(drawn.targetPlayer, session.draw(RoyalTaskType.TRUTH, index).targetPlayer)
            assertFalse(drawn.taskText()!!.contains("{target}"))
            assertTrue(drawn.taskText()!!.contains(trio[drawn.targetPlayer]))
        }
    }

    @Test fun turnRotatesThroughAllPlayers() {
        var session = RoyalPartyRules.create(trio, maxRounds = 2)!!
        val order = mutableListOf<Int>()
        repeat(6) { turn ->
            order += session.currentPlayer
            session = session.draw(RoyalTaskType.DARE, turn).complete()
        }
        assertEquals(listOf(0, 1, 2, 0, 1, 2), order)
        assertTrue(session.finished)
    }

    @Test fun completeScoresFiveFailMinusFiveSkipIsFree() {
        val base = RoyalPartyRules.create(trio)!!
        assertEquals(5, base.draw(RoyalTaskType.TRUTH, 0).complete().scores[0])
        assertEquals(-5, base.draw(RoyalTaskType.TRUTH, 0).fail().scores[0])
        val skipped = base.draw(RoyalTaskType.TRUTH, 0).skip()
        assertEquals(listOf(0, 0, 0), skipped.scores)
        assertEquals(1, skipped.currentPlayer)
        assertEquals(1, skipped.turnsCompleted)
        assertFalse(skipped.hasTask)
    }

    @Test fun takeoverDoublesPointsAndRetargetsWhenTargetTakesOver() {
        val base = RoyalPartyRules.create(trio)!!
        val drawn = base.draw(RoyalTaskType.DARE, 0)
        val other = trio.indices.first { it != drawn.currentPlayer && it != drawn.targetPlayer }
        val taken = drawn.takeoverBy(other)
        assertTrue(taken.takenOver)
        assertEquals(other, taken.currentPlayer)
        assertEquals(drawn.targetPlayer, taken.targetPlayer)
        assertEquals(10, taken.complete().scores[other])
        // Przejęcie przez osobę z {target}: celem zostaje poprzedni aktywny.
        val byTarget = drawn.takeoverBy(drawn.targetPlayer)
        assertEquals(drawn.currentPlayer, byTarget.targetPlayer)
        assertNotEquals(byTarget.currentPlayer, byTarget.targetPlayer)
        // Drugie przejęcie i przejęcie przez aktywnego są bez efektu.
        assertEquals(taken, taken.takeoverBy(drawn.currentPlayer))
        assertEquals(drawn, drawn.takeoverBy(drawn.currentPlayer))
    }

    @Test fun polygraphOnlyForTruthAndDeterministic() {
        val base = RoyalPartyRules.create(trio)!!
        val truth = base.draw(RoyalTaskType.TRUTH, 1).runPolygraph(42L)
        assertNotNull(truth.verdict)
        assertEquals(truth.verdict, base.draw(RoyalTaskType.TRUTH, 1).runPolygraph(42L).verdict)
        assertNull(base.draw(RoyalTaskType.DARE, 1).runPolygraph(42L).verdict)
    }

    @Test fun diceSeriesKeepsSamePlayerForThreeTasks() {
        var session = RoyalPartyRules.create(trio, maxRounds = 3)!!.diceSeries(6)
        assertEquals(3, session.seriesLeft)
        repeat(3) { turn ->
            assertEquals(0, session.currentPlayer)
            session = session.draw(RoyalTaskType.TRUTH, turn).complete()
        }
        assertEquals(1, session.currentPlayer)
        assertEquals(0, session.seriesLeft)
        assertEquals(session, session.diceSeries(5))
    }

    @Test fun gameEndsAfterRoundsWithRankingAndDrawDetection() {
        var session = RoyalPartyRules.create(trio, maxRounds = 1)!!
        assertTrue(session.winners().isEmpty())
        session = session.draw(RoyalTaskType.TRUTH, 0).complete() // Ala +5
        session = session.draw(RoyalTaskType.TRUTH, 1).skip()     // Bartek 0
        session = session.draw(RoyalTaskType.TRUTH, 2).complete() // Celina +5
        assertTrue(session.finished)
        assertEquals(listOf(0, 2, 1), session.ranking())
        assertEquals(listOf(0, 2), session.winners())
        assertTrue(session.isDraw)
        assertEquals(session, session.draw(RoyalTaskType.TRUTH, 3))
    }

    @Test fun renameOnlyBeforeStartAndValidated() {
        val base = RoyalPartyRules.create(trio)!!
        assertEquals("Daria", base.rename(1, " Daria ").names[1])
        assertEquals(base, base.rename(1, "Ala"))
        assertEquals(base, base.rename(1, ""))
        val started = base.draw(RoyalTaskType.TRUTH, 0).complete()
        assertEquals(started, started.rename(1, "Daria"))
        val reset = started.reset()
        assertEquals(trio, reset.names)
        assertEquals(listOf(0, 0, 0), reset.scores)
        assertEquals(0, reset.turnsCompleted)
    }
}
