package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

class RoyalTruthTest {
    @Test fun decksHaveTwentyFourUniqueCardsWithTargetPlaceholder() {
        listOf(RoyalTruth.truthCards, RoyalTruth.dareCards).forEach { cards ->
            // Punkt 148: 12 -> 24 kart na talię.
            assertEquals(24, cards.size)
            assertEquals(24, cards.distinct().size)
            assertTrue(cards.all { it.contains("{target}") })
        }
    }

    @Test fun taskTextSubstitutesTargetName() {
        val s = RoyalSession(currentPlayer = 0).draw(RoyalTaskType.TRUTH, 0)
        val text = s.taskText(listOf("Ona", "On"))!!
        assertTrue(text.contains("On"))
        assertFalse(text.contains("{target}"))
    }

    @Test fun noTaskMeansNoTextAndFinishIsNoOp() {
        val s = RoyalSession()
        assertNull(s.taskText(listOf("Ona", "On")))
        assertEquals(s, s.complete())
        assertEquals(s, s.fail())
    }

    @Test fun completeScoresFiveAndSwapsPlayer() {
        val s = RoyalSession().draw(RoyalTaskType.DARE, 1).complete()
        assertEquals(listOf(5, 0), s.scores)
        assertEquals(1, s.currentPlayer)
        assertEquals(1, s.rounds)
        assertFalse(s.hasTask)
    }

    @Test fun failScoresMinusFive() {
        val s = RoyalSession().draw(RoyalTaskType.TRUTH, 2).fail()
        assertEquals(listOf(-5, 0), s.scores)
    }

    @Test fun takeoverDoublesPointsAndMovesTask() {
        val s = RoyalSession().draw(RoyalTaskType.DARE, 0).takeover()
        assertEquals(1, s.currentPlayer)
        assertTrue(s.takenOver)
        val done = s.complete()
        assertEquals(listOf(0, 10), done.scores)
    }

    @Test fun takeoverTwiceOrWithoutTaskIsNoOp() {
        val s = RoyalSession()
        assertEquals(s, s.takeover())
        val taken = RoyalSession().draw(RoyalTaskType.DARE, 0).takeover()
        assertEquals(taken, taken.takeover())
    }

    @Test fun diceSixStartsSeriesKeepingPlayer() {
        var s = RoyalSession().diceSeries(6)
        assertEquals(3, s.seriesLeft)
        s = s.draw(RoyalTaskType.TRUTH, 0).complete()
        assertEquals(0, s.currentPlayer)
        assertEquals(2, s.seriesLeft)
        s = s.draw(RoyalTaskType.TRUTH, 1).complete()
        s = s.draw(RoyalTaskType.TRUTH, 2).complete()
        assertEquals(1, s.currentPlayer)
        assertEquals(0, s.seriesLeft)
    }

    @Test fun diceOtherThanSixChangesNothing() {
        val s = RoyalSession()
        assertEquals(s, s.diceSeries(5))
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidRollThrows() {
        RoyalSession().diceSeries(7)
    }

    @Test fun polygraphIsDeterministicAndOnlyForTruth() {
        assertEquals(RoyalTruth.polygraph(42L), RoyalTruth.polygraph(42L))
        val truth = RoyalSession().draw(RoyalTaskType.TRUTH, 0).runPolygraph(42L)
        assertEquals(RoyalTruth.polygraph(42L), truth.verdict)
        val dare = RoyalSession().draw(RoyalTaskType.DARE, 0).runPolygraph(42L)
        assertNull(dare.verdict)
    }
}
