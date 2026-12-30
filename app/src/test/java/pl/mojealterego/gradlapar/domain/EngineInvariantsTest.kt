package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class EngineInvariantsTest {

    @Test fun freshAndStartedStatesAreValid() {
        assertTrue(EngineInvariants.isValid(GameState()))
        GameType.values().forEach { game ->
            assertTrue(game.name, EngineInvariants.isValid(GameEngine.start(GameState(), game)))
        }
    }

    @Test fun journeyRollsKeepInvariantsForAllDiceAndPositions() {
        for (position in listOf(0, 1, 14, 27, 28)) {
            for (dice in 1..6) {
                val state = GameEngine.start(GameState(), GameType.JOURNEY)
                    .copy(journeyPositions = listOf(position, 0))
                val rolled = GameEngine.rollJourney(state, dice, Random(42))
                assertTrue("poz=$position kostka=$dice: " +
                    EngineInvariants.validate(rolled), EngineInvariants.isValid(rolled))
                assertTrue(rolled.journeyPositions[0] in position..29)
            }
        }
    }

    @Test fun journeyFinishAt29IsValidAndFinished() {
        val state = GameEngine.start(GameState(), GameType.JOURNEY)
            .copy(journeyPositions = listOf(28, 3))
        val rolled = GameEngine.rollJourney(state, 6, Random(1))
        assertEquals(29, rolled.journeyPositions[0])
        assertTrue(rolled.finished)
        assertTrue(EngineInvariants.isValid(rolled))
    }

    @Test fun invalidRangesAreReported() {
        val bad = GameState(
            currentPlayer = 5,
            journeyPositions = listOf(-1, 30),
            lastDiceRoll = 7,
            wheelHeat = 101,
            protocolPhase = 9
        )
        val problems = EngineInvariants.validate(bad)
        assertTrue(problems.size >= 5)
        assertFalse(EngineInvariants.isValid(bad))
    }

    @Test fun negativeHeartsAndUnknownPrizeReported() {
        val bad = GameState(
            players = listOf(Player("A", "❤️", hearts = -1), Player("B", "🌙")),
            finalPrize = "nagroda spoza listy"
        )
        val problems = EngineInvariants.validate(bad)
        assertTrue(problems.any { it.contains("serca") })
        assertTrue(problems.any { it.contains("nagroda") })
    }

    @Test fun ludoPawnBoundsChecked() {
        val ok = GameState(ludoPawns = listOf(listOf(Pawn(-1), Pawn(43)), listOf(Pawn(0), Pawn(40))))
        assertTrue(EngineInvariants.isValid(ok))
        val bad = ok.copy(ludoPawns = listOf(listOf(Pawn(44), Pawn()), listOf(Pawn(), Pawn())))
        assertFalse(EngineInvariants.isValid(bad))
    }

    @Test fun contentSummaryCountsAreComplete() {
        val summary = EngineInvariants.contentSummary()
        assertEquals(216, summary.catalogCards)
        assertEquals(100, summary.onlineGames)
        assertTrue(summary.libraryGames >= 35)
        assertEquals(28, summary.journeyTiles)
        assertEquals(4, summary.finalPrizes)
        assertTrue(summary.allUnique)
    }

    @Test fun repeatedStartsResetProgress() {
        val dirty = GameState(
            journeyPositions = listOf(20, 25),
            wheelHeat = 80,
            finished = true,
            winnerPlayer = 1
        )
        val started = GameEngine.start(dirty, GameType.WHEEL)
        assertEquals(listOf(0, 0), started.journeyPositions)
        assertEquals(0, started.wheelHeat)
        assertFalse(started.finished)
        assertTrue(EngineInvariants.isValid(started))
    }

    @Test fun rollOnFinishedOrWrongGameIsNoOp() {
        val finished = GameEngine.start(GameState(), GameType.JOURNEY).copy(finished = true)
        assertEquals(finished, GameEngine.rollJourney(finished, 3, Random(7)))
        val wheel = GameEngine.start(GameState(), GameType.WHEEL)
        assertEquals(wheel, GameEngine.rollJourney(wheel, 3, Random(7)))
    }
}
