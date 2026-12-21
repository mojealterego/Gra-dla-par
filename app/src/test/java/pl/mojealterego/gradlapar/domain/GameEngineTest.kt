package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

class GameEngineTest {
    @Test fun startResetsRoundAndCreatesConfiguredPawns() {
        val initial = GameState(pawnCount = 4, wheelHeat = 80, coupons = listOf("old"))
        val started = GameEngine.start(initial, GameType.LUDO_CLASSIC)
        assertEquals(GameType.LUDO_CLASSIC, started.selectedGame)
        assertEquals(4, started.ludoPawns[0].size)
        assertEquals(0, started.wheelHeat)
        assertTrue(started.coupons.isEmpty())
    }

    @Test fun journeyMovesCorrectPlayerAndEndsAtThirty() {
        val state = GameEngine.start(GameState(), GameType.JOURNEY)
        val moved = GameEngine.rollJourney(state, 6)
        assertEquals(6, moved.journeyPositions[0])
        assertEquals(0, moved.journeyPositions[1])
        val nearFinish = moved.copy(journeyPositions = listOf(27, 0))
        val won = GameEngine.rollJourney(nearFinish, 6)
        assertTrue(won.finished)
        assertEquals(29, won.journeyPositions[0])
    }

    @Test fun ludoRequiresSixToLeaveBase() {
        val state = GameEngine.start(GameState(), GameType.LUDO_CLASSIC)
        val noMove = GameEngine.rollLudo(state, 3)
        assertNull(noMove.pendingLudoRoll)
        val canExit = GameEngine.rollLudo(state, 6)
        assertEquals(listOf(0, 1), canExit.movablePawns)
        val moved = GameEngine.moveLudoPawn(canExit, 0)
        assertEquals(0, moved.ludoPawns[0][0].progress)
    }

    @Test fun wheelHeatIsCappedAtOneHundred() {
        val state = GameEngine.start(GameState(), GameType.WHEEL).copy(wheelHeat = 80)
        val spun = GameEngine.spinWheel(state, kotlin.random.Random(1))
        assertEquals(100, spun.wheelHeat)
        assertTrue(spun.finished)
    }

    @Test fun customCardRejectsBlankInputAndAcceptsValidInput() {
        val state = GameState()
        assertTrue(GameEngine.addCustomCard(state, " ", "body", CardCategory.QUESTION).customCards.isEmpty())
        val valid = GameEngine.addCustomCard(state, "Nasza karta", "Treść", CardCategory.QUESTION)
        assertEquals(1, valid.customCards.size)
        assertTrue(valid.customCards.first().isCustom)
    }

    @Test fun protocolCyclesAcrossFourPhases() {
        var state = GameEngine.start(GameState(), GameType.PROTOCOL)
        repeat(3) { state = GameEngine.nextProtocolStep(state) }
        assertEquals(2, state.protocolPhase)
        repeat(9) { state = GameEngine.nextProtocolStep(state) }
        assertEquals(1, state.protocolPhase)
        assertEquals(2, state.protocolCycle)
    }
}
