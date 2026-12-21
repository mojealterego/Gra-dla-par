package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {
    @Test fun startResetsRoundAndCreatesConfiguredPawns() {
        val state = GameEngine.start(GameState(pawnCount = 4, wheelHeat = 80, coupons = listOf("old")), GameType.LUDO_CLASSIC)
        assertEquals(GameType.LUDO_CLASSIC, state.selectedGame)
        assertEquals(4, state.ludoPawns[0].size)
        assertEquals(0, state.wheelHeat)
        assertTrue(state.coupons.isEmpty())
    }

    @Test fun initialStateHasSafeLudoPawns() {
        assertEquals(2, GameState().ludoPawns[0].size)
        assertEquals(2, GameState().ludoPawns[1].size)
    }

    @Test fun journeyMovesCurrentPlayerAndTurnCanAdvance() {
        val state = GameEngine.start(GameState(), GameType.JOURNEY)
        val moved = GameEngine.rollJourney(state, 6, Random(2))
        assertEquals(6, moved.journeyPositions[0])
        assertEquals(0, moved.journeyPositions[1])
        val next = GameEngine.finishTurn(moved)
        assertEquals(1, next.currentPlayer)
        assertNull(next.activeCard)
    }

    @Test fun journeyCannotMoveBeyondFinish() {
        val state = GameEngine.start(GameState()).copy(journeyPositions = listOf(27, 0))
        val won = GameEngine.rollJourney(state, 6, Random(2))
        assertTrue(won.finished)
        assertEquals(29, won.journeyPositions[0])
    }

    @Test fun ludoRequiresSixToLeaveBase() {
        val state = GameEngine.start(GameState(), GameType.LUDO_CLASSIC)
        assertNull(GameEngine.rollLudo(state, 3).pendingLudoRoll)
        val rolled = GameEngine.rollLudo(state, 6)
        assertEquals(listOf(0, 1), rolled.movablePawns)
        assertEquals(0, GameEngine.moveLudoPawn(rolled, 0).ludoPawns[0][0].progress)
    }

    @Test fun ludoRejectsInvalidPawnSelection() {
        val state = GameEngine.rollLudo(GameEngine.start(GameState(), GameType.LUDO_CLASSIC), 6)
        assertEquals(state, GameEngine.moveLudoPawn(state, 9))
    }

    @Test fun wheelHeatIsCapped() {
        val state = GameEngine.start(GameState(), GameType.WHEEL).copy(wheelHeat = 80)
        val wheel = GameEngine.spinWheel(state, Random(1))
        assertEquals(100, wheel.wheelHeat)
        assertTrue(wheel.finished)
    }

    @Test fun customCardValidatesInput() {
        val state = GameState()
        assertTrue(GameEngine.addCustomCard(state, " ", "body", CardCategory.QUESTION).customCards.isEmpty())
        assertEquals(1, GameEngine.addCustomCard(state, "Nasza karta", "Treść", CardCategory.QUESTION).customCards.size)
    }

    @Test fun protocolCyclesAcrossFourPhases() {
        var state = GameEngine.start(GameState(), GameType.PROTOCOL)
        repeat(3) { state = GameEngine.nextProtocolStep(state) }
        assertEquals(2, state.protocolPhase)
        assertNotNull(state.activeCard)
        repeat(9) { state = GameEngine.nextProtocolStep(state) }
        assertEquals(1, state.protocolPhase)
        assertEquals(2, state.protocolCycle)
    }

    @Test fun savedGameRoundTripsAllGameplayStateAndUnicode() {
        val base = GameEngine.start(
            GameState(
                players = listOf(Player("Żaneta 🚀", "🌹"), Player("Łukasz", "🌙")),
                pawnCount = 4
            ),
            GameType.LUDO_SPICY
        )
        val active = GameCard(
            "active-1", "Wspólny wybór", "Łączy Was 🌟 — wybierzcie razem.",
            CardCategory.TOGETHER, Mood.ROMANTIC, 45, false
        )
        val custom = GameCard(
            "custom-1", "Nasze pytanie", "Co zapamiętasz z tego wieczoru?",
            CardCategory.QUESTION, Mood.MIXED, 30, true
        )
        val state = base.copy(
            currentPlayer = 1,
            journeyPositions = listOf(12, 21),
            ludoPawns = listOf(
                listOf(Pawn(3), Pawn(-1), Pawn(40), Pawn(43)),
                listOf(Pawn(0), Pawn(8), Pawn(-1), Pawn(15))
            ),
            pendingLudoRoll = 6,
            movablePawns = listOf(0, 2),
            wheelHeat = 60,
            wheelRounds = 3,
            protocolPhase = 2,
            protocolCardIndex = 1,
            protocolCycle = 4,
            architectPlayer = 1,
            radioSilence = true,
            soundEnabled = false,
            coupons = listOf("Wieczór tylko dla nas 💞"),
            customCards = listOf(custom),
            usedCardIds = setOf("old-1", "old-2"),
            activeCard = active,
            activeCardTarget = 1,
            baseAttempts = 1,
            extraRollPending = true,
            status = "Przywrócono rozgrywkę — żółć i emoji 🔥"
        )

        val decoded = GameStateCodec.decode(GameStateCodec.encode(state))
        assertEquals(state, decoded)
    }

    @Test fun savedGameRejectsUnknownSchemaAndCorruptedData() {
        assertNull(GameStateCodec.decode("schema_version=999"))
        assertNull(GameStateCodec.decode("this is not a valid save"))
        assertNull(GameStateCodec.decode(""))
    }

    @Test fun savedGameRoundTripsFinishedJourney() {
        val state = GameEngine.start(GameState(), GameType.JOURNEY).copy(
            journeyPositions = listOf(29, 11),
            finished = true,
            status = "Wygrana"
        )
        assertEquals(state, GameStateCodec.decode(GameStateCodec.encode(state)))
    }

    @Test fun ludoWinsWhenAllPawnsEnterTheHomeLane() {
        val state = GameEngine.start(GameState(pawnCount = 2), GameType.LUDO_CLASSIC).copy(
            ludoPawns = listOf(
                listOf(Pawn(42), Pawn(39)),
                listOf(Pawn(-1), Pawn(-1))
            )
        )
        val rolled = GameEngine.rollLudo(state, 1)
        assertEquals(listOf(0, 1), rolled.movablePawns)
        val moved = GameEngine.moveLudoPawn(rolled, 1)
        assertEquals(40, moved.ludoPawns[0][1].progress)
        assertTrue(moved.finished)
        assertEquals(5, moved.players[0].hearts)
    }

    @Test fun ludoSpicyGrantsHomeBonusAtEntry() {
        val state = GameEngine.start(GameState(pawnCount = 2), GameType.LUDO_SPICY).copy(
            ludoPawns = listOf(
                listOf(Pawn(39), Pawn(-1)),
                listOf(Pawn(-1), Pawn(-1))
            )
        )
        val moved = GameEngine.moveLudoPawn(GameEngine.rollLudo(state, 1), 0)
        assertEquals(40, moved.ludoPawns[0][0].progress)
        assertEquals(2, moved.players[0].hearts)
        assertEquals(CardCategory.COUPON, moved.activeCard?.category)
    }

    @Test fun ludoRequiresThreeRollAttemptsToLeaveBase() {
        var state = GameEngine.start(GameState(), GameType.LUDO_CLASSIC)
        state = GameEngine.rollLudo(state, 2)
        assertEquals(1, state.baseAttempts)
        assertEquals(0, state.currentPlayer)
        state = GameEngine.rollLudo(state, 3)
        assertEquals(2, state.baseAttempts)
        assertEquals(0, state.currentPlayer)
        state = GameEngine.rollLudo(state, 4)
        assertEquals(0, state.baseAttempts)
        assertEquals(1, state.currentPlayer)
    }

    @Test fun ludoDoesNotAllowOwnPawnsToShareSquare() {
        val state = GameEngine.start(GameState(), GameType.LUDO_CLASSIC).copy(
            ludoPawns = listOf(listOf(Pawn(0), Pawn(-1)), listOf(Pawn(-1), Pawn(-1)))
        )
        val rolled = GameEngine.rollLudo(state, 6)
        assertEquals(listOf(0), rolled.movablePawns)
    }

    @Test fun ludoSixGrantsAnExtraRollToSamePlayer() {
        val state = GameEngine.start(GameState(), GameType.LUDO_CLASSIC)
        val rolled = GameEngine.rollLudo(state, 6)
        val moved = GameEngine.moveLudoPawn(rolled, 0)
        assertEquals(0, moved.currentPlayer)
        assertFalse(moved.extraRollPending)
        assertNull(moved.activeCard)
    }

    @Test fun ludoBoardCoordinatesMatchSourceLayout() {
        assertEquals(40, LudoBoardLayout.track.size)
        assertEquals(40, LudoBoardLayout.track.distinct().size)
        assertEquals(4, LudoBoardLayout.homes[0].size)
        assertEquals(4, LudoBoardLayout.bases[1].size)
        assertEquals(LudoBoardLayout.track[0], LudoBoardLayout.position(0, 0, 0))
        assertEquals(LudoBoardLayout.track[20], LudoBoardLayout.position(1, 0, 0))
    }

}
