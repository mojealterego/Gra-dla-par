package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicInteger
import kotlin.random.Random

class GameEngineTest {
    @Test fun startResetsRoundAndCreatesConfiguredPawns() {
        val state = GameEngine.start(
            GameState(
                players = listOf(Player("A", "A", position = 12, hearts = 8), Player("B", "B", position = 7, hearts = 5)),
                pawnCount = 4,
                wheelHeat = 80,
                coupons = listOf("old")
            ),
            GameType.LUDO_CLASSIC
        )
        assertEquals(GameType.LUDO_CLASSIC, state.selectedGame)
        assertEquals(4, state.ludoPawns[0].size)
        assertEquals(0, state.wheelHeat)
        assertTrue(state.coupons.isEmpty())
        assertEquals(listOf(0, 0), state.players.map { it.hearts })
        assertEquals(listOf(0, 0), state.players.map { it.position })
        assertNull(state.winnerPlayer)
        assertNull(state.finalPrize)
    }

    @Test fun initialStateHasSafeLudoPawns() {
        assertEquals(2, GameState().ludoPawns[0].size)
        assertEquals(2, GameState().ludoPawns[1].size)
    }

    @Test fun journeyMovesCurrentPlayerAndTurnCanAdvance() {
        val state = GameEngine.start(GameState(), GameType.JOURNEY)
        val moved = GameEngine.rollJourney(state, 6, Random(2))
        assertEquals(6, moved.lastDiceRoll)
        assertEquals(1, moved.diceRollCount)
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
        assertEquals(0, won.winnerPlayer)
    }

    @Test fun ludoDiceCounterUpdatesAcrossExtraRolls() {
        var state = GameEngine.start(GameState(), GameType.LUDO_CLASSIC)
        state = GameEngine.rollLudo(state, 6)
        assertEquals(6, state.lastDiceRoll)
        assertEquals(1, state.diceRollCount)
        state = GameEngine.moveLudoPawn(state, 0)
        assertEquals(0, state.currentPlayer)
        state = GameEngine.rollLudo(state, 6)
        assertEquals(6, state.lastDiceRoll)
        assertEquals(2, state.diceRollCount)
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

    @Test fun historyUpsertIsIdempotentAndPreservesOriginalCompletionTime() {
        val original = GameHistoryEntry(
            sessionId = "session-one",
            selectedGame = GameType.JOURNEY,
            playerOneName = "A",
            playerTwoName = "B",
            playerOneHearts = 4,
            playerTwoHearts = 2,
            winnerPlayer = 0,
            finalPrize = null,
            completedAtEpochMillis = 100L
        )
        val updated = original.copy(finalPrize = "Wybrana nagroda", playerOneHearts = 5, completedAtEpochMillis = 999L)
        val once = GameHistoryPolicy.upsert(emptyList(), original)
        val twice = GameHistoryPolicy.upsert(once, updated)
        assertEquals(1, twice.size)
        assertEquals(100L, twice.single().completedAtEpochMillis)
        assertEquals("Wybrana nagroda", twice.single().finalPrize)
        assertEquals(5, twice.single().playerOneHearts)
    }

    @Test fun historyIsSortedNewestFirstAndLimitedToOneHundredEntries() {
        val items = (0..119).map { index ->
            GameHistoryEntry(
                sessionId = "history-$index",
                selectedGame = GameType.values()[index % GameType.values().size],
                playerOneName = "A",
                playerTwoName = "B",
                playerOneHearts = index,
                playerTwoHearts = 0,
                winnerPlayer = 0,
                finalPrize = null,
                completedAtEpochMillis = index.toLong()
            )
        }
        val bounded = items.fold(emptyList<GameHistoryEntry>()) { acc, item ->
            GameHistoryPolicy.upsert(acc, item)
        }
        assertEquals(100, bounded.size)
        assertEquals(119L, bounded.first().completedAtEpochMillis)
        assertEquals(20L, bounded.last().completedAtEpochMillis)
    }

    @Test fun historyPolicyRejectsInvalidIdentityAndWinnerIndex() {
        val base = GameHistoryEntry(
            sessionId = "valid",
            selectedGame = GameType.WHEEL,
            playerOneName = "A",
            playerTwoName = "B",
            playerOneHearts = 0,
            playerTwoHearts = 0,
            winnerPlayer = 0,
            finalPrize = null,
            completedAtEpochMillis = 1L
        )
        assertTrue(runCatching { GameHistoryPolicy.upsert(emptyList(), base.copy(sessionId = " ")) }.isFailure)
        assertTrue(runCatching { GameHistoryPolicy.upsert(emptyList(), base.copy(winnerPlayer = 3)) }.isFailure)
    }

    @Test fun wheelStoresSelectedSliceAndIncrementsCounterForRepeatedSlice() {
        var state = GameEngine.start(GameState(), GameType.WHEEL)
        state = GameEngine.spinWheel(state, Random(45), selectedSlice = 6)
        assertEquals(6, state.lastWheelSlice)
        assertEquals(1, state.wheelSpinCount)
        assertEquals(0, state.wheelRounds)
        state = GameEngine.completeActiveCard(state, true)
        state = GameEngine.spinWheel(state, Random(46), selectedSlice = 6)
        assertEquals(6, state.lastWheelSlice)
        assertEquals(2, state.wheelSpinCount)
        assertEquals(1, state.wheelRounds)
    }

    @Test fun wheelAnimationStateRoundTripsAndResetsForNewGame() {
        val state = GameEngine.start(GameState(), GameType.WHEEL).copy(
            lastWheelSlice = 7,
            wheelSpinCount = 15
        )
        val restored = GameStateCodec.decode(GameStateCodec.encode(state))
        assertEquals(7, restored?.lastWheelSlice)
        assertEquals(15, restored?.wheelSpinCount)
        val restarted = GameEngine.start(restored!!, GameType.WHEEL)
        assertEquals(-1, restarted.lastWheelSlice)
        assertEquals(0, restarted.wheelSpinCount)
    }

    @Test fun wheelHeatIsAppliedOnlyAfterCompletingTheCard() {
        val state = GameEngine.start(GameState(), GameType.WHEEL).copy(wheelHeat = 90)
        val spinning = GameEngine.spinWheel(state, Random(1), selectedSlice = 6)
        assertEquals(90, spinning.wheelHeat)
        assertEquals(2, spinning.activeCardBonusHearts)
        assertTrue(spinning.activeCardIsWheel)
        val completed = GameEngine.completeActiveCard(spinning, true)
        assertEquals(100, completed.wheelHeat)
        assertTrue(completed.finished)
        assertEquals(2, completed.players[0].hearts)
        assertEquals(1, completed.wheelRounds)
        assertEquals(0, completed.winnerPlayer)
    }

    @Test fun wheelSkipDoesNotGiveHeartsOrHeatAndAdvancesTurn() {
        val state = GameEngine.start(GameState(), GameType.WHEEL).copy(wheelHeat = 40)
        val spinning = GameEngine.spinWheel(state, Random(1), selectedSlice = 0)
        val skipped = GameEngine.completeActiveCard(spinning, false)
        assertEquals(40, skipped.wheelHeat)
        assertEquals(0, skipped.players[0].hearts)
        assertEquals(0, skipped.players[1].hearts)
        assertEquals(1, skipped.currentPlayer)
        assertEquals(1, skipped.wheelRounds)
        assertNull(skipped.activeCard)
    }

    @Test fun sharedWheelCardAwardsBothPlayers() {
        val state = GameEngine.start(GameState(), GameType.WHEEL)
        val spinning = GameEngine.spinWheel(state, Random(2), selectedSlice = 4)
        val completed = GameEngine.completeActiveCard(spinning, true)
        assertEquals(1, completed.players[0].hearts)
        assertEquals(1, completed.players[1].hearts)
        assertEquals(10, completed.wheelHeat)
    }

    @Test fun customCardValidatesInput() {
        val state = GameState()
        assertTrue(GameEngine.addCustomCard(state, " ", "body", CardCategory.QUESTION).customCards.isEmpty())
        assertEquals(1, GameEngine.addCustomCard(state, "Nasza karta", "Treść", CardCategory.QUESTION).customCards.size)
    }

    @Test fun protocolRunsManualBypassAndReinitializesPhaseTwo() {
        var state = GameEngine.start(GameState(), GameType.PROTOCOL)
        repeat(9) { state = GameEngine.nextProtocolStep(state) }
        assertEquals(3, state.protocolPhase)
        assertEquals("Wspólny wybór", state.activeCard?.title)

        state = GameEngine.nextProtocolStep(state)
        assertTrue(state.protocolBypassAvailable)
        assertNull(state.activeCard)
        assertEquals(9, state.players[0].hearts)
        assertEquals(9, state.players[1].hearts)

        state = GameEngine.triggerProtocolBypass(state)
        assertEquals(4, state.protocolPhase)
        assertNotNull(state.activeCard)
        assertFalse(state.protocolBypassAvailable)

        repeat(2) { state = GameEngine.nextProtocolStep(state) }
        assertEquals(4, state.protocolPhase)
        assertEquals("Nowy początek", state.activeCard?.title)

        state = GameEngine.nextProtocolStep(state)
        assertEquals(2, state.protocolPhase)
        assertEquals(2, state.protocolCycle)
        assertEquals(1, state.protocolCardIndex)
        assertTrue(state.activeCard?.title?.startsWith("Re-inicjacja:") == true)
        assertEquals(12, state.players[0].hearts)
        assertEquals(12, state.players[1].hearts)
    }

    @Test fun protocolStepDurationsMatchSourceAndBypassIs180Seconds() {
        var state = GameEngine.start(GameState(), GameType.PROTOCOL)
        state = GameEngine.nextProtocolStep(state)
        assertEquals(180, state.activeCard?.seconds)
        state = GameEngine.nextProtocolStep(state)
        assertEquals(60, state.activeCard?.seconds)
        state = GameEngine.nextProtocolStep(state)
        assertEquals(180, state.activeCard?.seconds)

        state = GameEngine.nextProtocolStep(state)
        assertEquals(240, state.activeCard?.seconds)
        state = GameEngine.nextProtocolStep(state)
        assertEquals(90, state.activeCard?.seconds)
        state = GameEngine.nextProtocolStep(state)
        assertEquals(180, state.activeCard?.seconds)

        state = GameEngine.nextProtocolStep(state)
        assertEquals(180, state.activeCard?.seconds)
        state = GameEngine.nextProtocolStep(state)
        assertEquals(180, state.activeCard?.seconds)
        state = GameEngine.nextProtocolStep(state)
        assertEquals(180, state.activeCard?.seconds)
        assertFalse(state.protocolBypassAvailable)

        state = GameEngine.nextProtocolStep(state)
        assertTrue(state.protocolBypassAvailable)
        assertNull(state.activeCard)
        state = GameEngine.triggerProtocolBypass(state)
        assertEquals(25, state.activeCard?.seconds)
        state = GameEngine.nextProtocolStep(state)
        assertEquals(75, state.activeCard?.seconds)
        state = GameEngine.nextProtocolStep(state)
        assertEquals(80, state.activeCard?.seconds)
        state = GameEngine.nextProtocolStep(state)
        assertEquals(2, state.protocolCycle)
        assertEquals(180, state.activeCard?.seconds)
    }

    @Test fun protocolSkipAdvancesWithoutGivingCompletionHearts() {
        val state = GameEngine.start(GameState(), GameType.PROTOCOL).copy(
            activeCard = GameCard("protocol-skip", "Pytanie", "Treść", CardCategory.CHALLENGE),
            protocolPhase = 1,
            protocolCardIndex = 1
        )
        val skipped = GameEngine.skipProtocolStep(state)
        assertEquals(0, skipped.players[0].hearts)
        assertEquals(0, skipped.players[1].hearts)
        assertEquals("Wymiana czułych słów", skipped.activeCard?.title)
    }

    @Test fun protocolSessionCanFinishAndChoosesHeartWinnerWithStableTieBreak() {
        val state = GameEngine.start(GameState(), GameType.PROTOCOL).copy(
            players = listOf(Player("A", "A", hearts = 4), Player("B", "B", hearts = 7)),
            activeCard = GameCard("last", "Ostatnia karta", "Treść", CardCategory.CHALLENGE)
        )
        val finished = GameEngine.finishProtocolSession(state)
        assertTrue(finished.finished)
        assertEquals(1, finished.winnerPlayer)
        assertNull(finished.activeCard)

        val tie = GameEngine.finishProtocolSession(
            state.copy(players = listOf(Player("A", "A", hearts = 7), Player("B", "B", hearts = 7)))
        )
        assertEquals(0, tie.winnerPlayer)
        val nonProtocol = state.copy(selectedGame = GameType.JOURNEY)
        assertEquals(nonProtocol, GameEngine.finishProtocolSession(nonProtocol))
    }

    @Test fun protocolBypassCanStartDuringPhaseThreeBeforeItEnds() {
        var state = GameEngine.start(GameState(), GameType.PROTOCOL)
        repeat(7) { state = GameEngine.nextProtocolStep(state) }
        assertEquals(3, state.protocolPhase)
        assertEquals("Fala bliskości", state.activeCard?.title)

        val bypass = GameEngine.triggerProtocolBypass(state)
        assertEquals(4, bypass.protocolPhase)
        assertEquals("Pauza regeneracyjna", bypass.activeCard?.title)
        assertFalse(bypass.protocolBypassAvailable)
    }

    @Test fun protocolReinitRotatesCardsAndCannotAwardTwice() {
        val state = GameState(
            selectedGame = GameType.PROTOCOL,
            protocolPhase = 4,
            protocolCycle = 2,
            players = listOf(Player("A", "A", hearts = 10), Player("B", "B", hearts = 8))
        )
        val reinitialized = GameEngine.reinitiateProtocolLoop(state)
        assertEquals(3, reinitialized.protocolCycle)
        assertEquals(2, reinitialized.protocolPhase)
        assertEquals(2, reinitialized.protocolCardIndex)
        assertEquals("Re-inicjacja: nowy gest", reinitialized.activeCard?.title)
        assertEquals(13, reinitialized.players[0].hearts)
        assertEquals(11, reinitialized.players[1].hearts)
        assertEquals(reinitialized, GameEngine.reinitiateProtocolLoop(reinitialized))
    }

    @Test fun savedGameRoundTripsAllGameplayStateAndUnicode() {
        val base = GameEngine.start(
            GameState(
                sessionId = "session-roundtrip-42",
                players = listOf(Player("Żaneta 🚀", "🌹"), Player("Łukasz", "🌙")),
                pawnCount = 4
            ),
            GameType.LUDO_SPICY
        )
        val active = GameCard(
            "active-1", "Wspólny wybór", "Łączy Was 🌟 — wybierzcie razem.",
            CardCategory.TOGETHER, Mood.ROMANTIC, 45, false, CardEffect.SWAP_POSITIONS, 1
        )
        val custom = GameCard(
            "custom-1", "Nasze pytanie", "Co zapamiętasz z tego wieczoru?",
            CardCategory.QUESTION, Mood.MIXED, 30, true, CardEffect.MOVE_FORWARD, 3
        )
        val state = base.copy(
            currentPlayer = 1,
            journeyPositions = listOf(12, 21),
            lastDiceRoll = 5,
            diceRollCount = 17,
            ludoPawns = listOf(
                listOf(Pawn(3), Pawn(-1), Pawn(40), Pawn(43)),
                listOf(Pawn(0), Pawn(8), Pawn(-1), Pawn(15))
            ),
            pendingLudoRoll = 6,
            movablePawns = listOf(0, 2),
            wheelHeat = 60,
            wheelRounds = 3,
            lastWheelSlice = 6,
            wheelSpinCount = 8,
            protocolPhase = 2,
            protocolCardIndex = 1,
            protocolCycle = 4,
            protocolBypassAvailable = true,
            architectPlayer = 1,
            radioSilence = true,
            soundEnabled = false,
            coupons = listOf("Wieczór tylko dla nas 💞"),
            customCards = listOf(custom),
            usedCardIds = setOf("old-1", "old-2"),
            activeCard = active,
            activeCardTarget = 1,
            activeCardBonusHearts = 2,
            activeWheelHeatBonus = 15,
            activeCardIsWheel = true,
            baseAttempts = 1,
            extraRollPending = true,
            status = "Przywrócono rozgrywkę — żółć i emoji 🔥"
        )

        val decoded = GameStateCodec.decode(GameStateCodec.encode(state))
        assertEquals(state, decoded)
    }

    @Test fun winnerCanSelectOnlySourceGrandPrizeAndNewGameClearsIt() {
        val before = GameEngine.start(GameState(), GameType.JOURNEY).copy(
            journeyPositions = listOf(28, 0)
        )
        val won = GameEngine.rollJourney(before, 1, Random(4))
        assertTrue(won.finished)
        assertEquals(0, won.winnerPlayer)
        assertNull(won.finalPrize)

        val rejected = GameEngine.chooseFinalPrize(won, "Nagroda spoza listy")
        assertEquals(won, rejected)

        val selected = GameEngine.chooseFinalPrize(won, GameEngine.finalPrizes[2])
        assertEquals(GameEngine.finalPrizes[2], selected.finalPrize)
        assertEquals(selected, GameStateCodec.decode(GameStateCodec.encode(selected)))

        val restarted = GameEngine.start(selected, GameType.JOURNEY)
        assertNull(restarted.winnerPlayer)
        assertNull(restarted.finalPrize)
        assertFalse(restarted.finished)
    }

    @Test fun journeyRollCannotReplaceAnOpenCard() {
        val state = GameEngine.start(GameState(), GameType.JOURNEY).copy(
            activeCard = GameCard("one-card", "Karta", "Dokończ ją.", CardCategory.QUESTION),
            journeyPositions = listOf(4, 1)
        )
        assertEquals(state, GameEngine.rollJourney(state, 6, Random(17)))
    }

    @Test fun ludoRollCannotOverwriteAnExistingPendingMove() {
        val state = GameEngine.start(GameState(), GameType.LUDO_CLASSIC)
        val pending = GameEngine.rollLudo(state, 6)
        assertEquals(pending, GameEngine.rollLudo(pending, 2))
        assertEquals(6, pending.pendingLudoRoll)
        assertEquals(listOf(0, 1), pending.movablePawns)
    }

    @Test fun journeySurpriseMoveForwardCanWinImmediately() {
        val state = GameEngine.start(GameState(), GameType.JOURNEY).copy(
            journeyPositions = listOf(27, 4),
            activeCard = GameCard(
                "twist-forward", "Dwa kroki bliżej", "Ruch do przodu.",
                CardCategory.SURPRISE, effect = CardEffect.MOVE_FORWARD, effectValue = 2
            ),
            activeCardTarget = 0
        )
        val resolved = GameEngine.completeActiveCard(state, true)
        assertEquals(29, resolved.journeyPositions[0])
        assertTrue(resolved.finished)
        assertEquals(0, resolved.winnerPlayer)
        assertNull(resolved.activeCard)
    }

    @Test fun journeySurpriseExtraRollKeepsCurrentPlayer() {
        val state = GameEngine.start(GameState(), GameType.JOURNEY).copy(
            currentPlayer = 1,
            activeCard = GameCard(
                "twist-extra", "Dodatkowa szansa", "Rzuć jeszcze raz.",
                CardCategory.SURPRISE, effect = CardEffect.EXTRA_ROLL
            ),
            activeCardTarget = 1
        )
        val resolved = GameEngine.completeActiveCard(state, true)
        assertEquals(1, resolved.currentPlayer)
        assertFalse(resolved.extraRollPending)
        assertNull(resolved.activeCard)
        assertTrue(resolved.status.contains("Bonusowy rzut"))
    }

    @Test fun journeySurpriseCanPullPartnerToSamePosition() {
        val state = GameEngine.start(GameState(), GameType.JOURNEY).copy(
            journeyPositions = listOf(14, 3),
            activeCard = GameCard(
                "twist-pull", "Razem na szlaku", "Partner dołącza.",
                CardCategory.SURPRISE, effect = CardEffect.PULL_PARTNER
            ),
            activeCardTarget = 0
        )
        val resolved = GameEngine.completeActiveCard(state, true)
        assertEquals(listOf(14, 14), resolved.journeyPositions)
        assertEquals(1, resolved.currentPlayer)
    }

    @Test fun journeySurpriseCanSwapPlayerPositions() {
        val state = GameEngine.start(GameState(), GameType.JOURNEY).copy(
            journeyPositions = listOf(5, 23),
            activeCard = GameCard(
                "twist-swap", "Zamiana miejsc", "Wymieńcie pozycje.",
                CardCategory.SURPRISE, effect = CardEffect.SWAP_POSITIONS
            ),
            activeCardTarget = 0
        )
        val resolved = GameEngine.completeActiveCard(state, true)
        assertEquals(listOf(23, 5), resolved.journeyPositions)
    }

    @Test fun journeySurpriseMoveBackAddsTwoHeartsAndNeverGoesBelowZero() {
        val state = GameEngine.start(GameState(), GameType.JOURNEY).copy(
            journeyPositions = listOf(1, 0),
            activeCard = GameCard(
                "twist-back", "Krok w tył", "Cofnij się.",
                CardCategory.SURPRISE, effect = CardEffect.MOVE_BACK_WITH_HEARTS, effectValue = 4
            ),
            activeCardTarget = 0
        )
        val resolved = GameEngine.completeActiveCard(state, true)
        assertEquals(0, resolved.journeyPositions[0])
        assertEquals(3, resolved.players[0].hearts)
    }

    @Test fun journeySurpriseBonusHeartsAreAddedToCardReward() {
        val state = GameEngine.start(GameState(), GameType.JOURNEY).copy(
            activeCard = GameCard(
                "twist-hearts", "Dwa serca", "Bonus.",
                CardCategory.SURPRISE, effect = CardEffect.BONUS_HEARTS, effectValue = 2
            ),
            activeCardTarget = 0
        )
        val resolved = GameEngine.completeActiveCard(state, true)
        assertEquals(3, resolved.players[0].hearts)
    }

    @Test fun skippingJourneySurpriseDoesNotApplyItsEffect() {
        val state = GameEngine.start(GameState(), GameType.JOURNEY).copy(
            journeyPositions = listOf(5, 7),
            activeCard = GameCard(
                "twist-skip", "Dodatkowa szansa", "Rzuć jeszcze raz.",
                CardCategory.SURPRISE, effect = CardEffect.EXTRA_ROLL
            ),
            activeCardTarget = 0
        )
        val skipped = GameEngine.completeActiveCard(state, false)
        assertEquals(listOf(5, 7), skipped.journeyPositions)
        assertEquals(0, skipped.players[0].hearts)
        assertEquals(1, skipped.currentPlayer)
    }

    @Test fun diceResultAndCounterUpdateForRepeatedIdenticalRollsAndReset() {
        var state = GameEngine.start(GameState(), GameType.JOURNEY)
        state = GameEngine.rollJourney(state, 3, Random(31))
        assertEquals(3, state.lastDiceRoll)
        assertEquals(1, state.diceRollCount)
        state = GameEngine.finishTurn(state)
        state = GameEngine.rollJourney(state, 3, Random(32))
        assertEquals(3, state.lastDiceRoll)
        assertEquals(2, state.diceRollCount)
        state = GameEngine.start(state, GameType.JOURNEY)
        assertEquals(1, state.lastDiceRoll)
        assertEquals(0, state.diceRollCount)
    }

    @Test fun actionDebouncerAllowsFirstActionAndExactIntervalBoundary() {
        val gate = ActionDebouncer(300L)
        assertTrue(gate.tryAcquire(1_000L))
        assertTrue(gate.tryAcquire(1_300L))
    }

    @Test fun actionDebouncerRejectsFastAndBackwardsTimestamps() {
        val gate = ActionDebouncer(300L)
        assertTrue(gate.tryAcquire(2_000L))
        assertFalse(gate.tryAcquire(2_299L))
        assertFalse(gate.tryAcquire(1_900L))
        assertTrue(gate.tryAcquire(2_300L))
        gate.reset()
        assertTrue(gate.tryAcquire(10L))
    }

    @Test fun actionDebouncerAllowsOnlyOneConcurrentActionAtTheSameInstant() {
        val gate = ActionDebouncer(300L)
        val ready = CountDownLatch(32)
        val start = CountDownLatch(1)
        val accepted = AtomicInteger(0)
        val threads = (0 until 32).map {
            Thread {
                ready.countDown()
                start.await()
                if (gate.tryAcquire(5_000L)) accepted.incrementAndGet()
            }.apply { start() }
        }
        ready.await()
        start.countDown()
        threads.forEach { it.join() }
        assertEquals(1, accepted.get())
    }

    @Test fun soundSettingIsPersistedAndCanBeSetIdempotently() {
        val state = GameState(soundEnabled = true)
        val disabled = GameEngine.setSoundEnabled(state, false)
        assertFalse(disabled.soundEnabled)
        assertEquals(disabled, GameEngine.setSoundEnabled(disabled, false))
        assertEquals(false, GameStateCodec.decode(GameStateCodec.encode(disabled))?.soundEnabled)
        val enabled = GameEngine.setSoundEnabled(disabled, true)
        assertTrue(enabled.soundEnabled)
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
        assertEquals(3, moved.players[0].hearts)
        assertEquals(0, moved.winnerPlayer)
    }

    @Test fun ludoCaptureReturnsOpponentPawnToBaseAndAwardsHeart() {
        val state = GameEngine.start(GameState(), GameType.LUDO_CLASSIC).copy(
            ludoPawns = listOf(
                listOf(Pawn(9), Pawn(-1)),
                listOf(Pawn(30), Pawn(-1))
            )
        )
        val moved = GameEngine.moveLudoPawn(GameEngine.rollLudo(state, 1), 0)
        assertEquals(10, moved.ludoPawns[0][0].progress)
        assertEquals(Pawn(), moved.ludoPawns[1][0])
        assertEquals(1, moved.players[0].hearts)
        assertEquals(1, moved.currentPlayer)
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

    @Test fun savedGameMigratesV1ToV9WithSafeDefaults() {
        val current = GameStateCodec.encode(GameState())
        val legacy = current
            .replace("schema_version=9", "schema_version=1")
            .lineSequence()
            .filterNot { line ->
                line.startsWith("base_attempts=") ||
                    line.startsWith("extra_roll_pending=") ||
                    line.startsWith("active_card_target=") ||
                    line.startsWith("active_card_bonus_hearts=") ||
                    line.startsWith("active_wheel_heat_bonus=") ||
                    line.startsWith("active_card_is_wheel=") ||
                    line.startsWith("protocol_bypass_available=") ||
                    line.startsWith("winner_player=") ||
                    line.startsWith("final_prize=") ||
                    line.startsWith("last_dice_roll=") ||
                    line.startsWith("dice_roll_count=") ||
                    line.startsWith("last_wheel_slice=") ||
                    line.startsWith("wheel_spin_count=") ||
                    line.startsWith("session_id=") ||
                    line.startsWith("active_card.effect=") ||
                    line.startsWith("active_card.effect_value=")
            }
            .joinToString("\n")

        val restored = GameStateCodec.decode(legacy)
        assertNotNull(restored)
        assertEquals(0, restored?.baseAttempts)
        assertFalse(restored?.extraRollPending ?: true)
        assertNull(restored?.activeCardTarget)
        assertEquals(1, restored?.activeCardBonusHearts)
        assertEquals(0, restored?.activeWheelHeatBonus)
        assertFalse(restored?.activeCardIsWheel ?: true)
        assertFalse(restored?.protocolBypassAvailable ?: true)
        assertNull(restored?.winnerPlayer)
        assertNull(restored?.finalPrize)
        assertEquals(1, restored?.lastDiceRoll)
        assertEquals(0, restored?.diceRollCount)
        assertEquals(-1, restored?.lastWheelSlice)
        assertEquals(0, restored?.wheelSpinCount)
        assertTrue(restored?.sessionId?.isNotBlank() == true)
    }

    @Test fun drawingAgainFromOneCategoryDoesNotForgetOtherCategories() {
        val usedQuestions = setOf("q1", "q2", "q3", "q4", "q5", "sp1", "sp3")
        val state = GameEngine.start(GameState(), GameType.JOURNEY).copy(
            usedCardIds = usedQuestions + "k1"
        )
        val drawn = GameEngine.rollJourney(state, 1, Random(5))
        assertTrue(drawn.usedCardIds.contains("k1"))
        assertTrue(drawn.activeCard != null)
    }

    @Test fun customCardCatalogHasHardLimit() {
        val cards = (0 until 1000).map { index ->
            GameCard("custom-$index", "Tytuł", "Treść", CardCategory.QUESTION, isCustom = true)
        }
        val state = GameState(customCards = cards)
        val unchanged = GameEngine.addCustomCard(state, "Jeszcze jedna", "Treść", CardCategory.QUESTION)
        assertEquals(1000, unchanged.customCards.size)
        assertTrue(unchanged.status.contains("limit"))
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
