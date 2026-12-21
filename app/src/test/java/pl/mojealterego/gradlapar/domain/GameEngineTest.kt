package pl.mojealterego.gradlapar.domain
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random
class GameEngineTest {
 @Test fun startResetsRoundAndCreatesConfiguredPawns(){val s=GameEngine.start(GameState(pawnCount=4,wheelHeat=80,coupons=listOf("old")),GameType.LUDO_CLASSIC);assertEquals(GameType.LUDO_CLASSIC,s.selectedGame);assertEquals(4,s.ludoPawns[0].size);assertEquals(0,s.wheelHeat);assertTrue(s.coupons.isEmpty())}
 @Test fun initialStateHasSafeLudoPawns(){assertEquals(2,GameState().ludoPawns[0].size);assertEquals(2,GameState().ludoPawns[1].size)}
 @Test fun journeyMovesCurrentPlayerAndTurnCanAdvance(){val s=GameEngine.start(GameState(),GameType.JOURNEY);val m=GameEngine.rollJourney(s,6,Random(2));assertEquals(6,m.journeyPositions[0]);assertEquals(0,m.journeyPositions[1]);val n=GameEngine.finishTurn(m);assertEquals(1,n.currentPlayer);assertNull(n.activeCard)}
 @Test fun journeyCannotMoveBeyondFinish(){val s=GameEngine.start(GameState(),GameType.JOURNEY).copy(journeyPositions=listOf(27,0));val w=GameEngine.rollJourney(s,6,Random(2));assertTrue(w.finished);assertEquals(29,w.journeyPositions[0])}
 @Test fun ludoRequiresSixToLeaveBase(){val s=GameEngine.start(GameState(),GameType.LUDO_CLASSIC);assertNull(GameEngine.rollLudo(s,3).pendingLudoRoll);val c=GameEngine.rollLudo(s,6);assertEquals(listOf(0,1),c.movablePawns);assertEquals(0,GameEngine.moveLudoPawn(c,0).ludoPawns[0][0].progress)}
 @Test fun ludoRejectsInvalidPawnSelection(){val s=GameEngine.rollLudo(GameEngine.start(GameState(),GameType.LUDO_CLASSIC),6);assertEquals(s,GameEngine.moveLudoPawn(s,9))}
 @Test fun wheelHeatIsCapped(){val s=GameEngine.start(GameState(),GameType.WHEEL).copy(wheelHeat=80);val w=GameEngine.spinWheel(s,Random(1));assertEquals(100,w.wheelHeat);assertTrue(w.finished)}
 @Test fun customCardValidatesInput(){val s=GameState();assertTrue(GameEngine.addCustomCard(s," ","body",CardCategory.QUESTION).customCards.isEmpty());assertEquals(1,GameEngine.addCustomCard(s,"Nasza karta","Treść",CardCategory.QUESTION).customCards.size)}
 @Test fun protocolCyclesAcrossFourPhases(){var s=GameEngine.start(GameState(),GameType.PROTOCOL);repeat(3){s=GameEngine.nextProtocolStep(s)};assertEquals(2,s.protocolPhase);assertNotNull(s.activeCard);repeat(9){s=GameEngine.nextProtocolStep(s)};assertEquals(1,s.protocolPhase);assertEquals(2,s.protocolCycle)}
}