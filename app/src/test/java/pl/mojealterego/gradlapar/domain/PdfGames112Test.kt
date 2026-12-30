package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Punkt 112: każda pozycja z PDF-ów Andrzeja ma grywalny odpowiednik.
class PdfGames112Test {
    private val names = listOf("Ala", "Bartek", "Celina", "Dawid")

    @Test fun coverageTableIsComplete() {
        assertEquals(134, PdfCoverage.total)
        assertEquals(100, PdfCoverage.entries.count { it.source == "Sto Gier" })
        assertEquals(34, PdfCoverage.entries.count { it.source == "Rynek" })
        assertEquals(21, PdfCoverage.countBefore("PELNA"))
        assertEquals(20, PdfCoverage.countBefore("CZESCIOWA"))
        assertEquals(93, PdfCoverage.countBefore("BRAK"))
        // Każda pozycja: nowa gra z PdfGames112 albo istniejąca gra aplikacji.
        PdfCoverage.entries.forEach { e ->
            val ok = PdfGames112.byId(e.gameId) != null ||
                (e.gameId.startsWith("existing:") && e.gameId.removePrefix("existing:").isNotBlank())
            assertTrue("brak odpowiednika: ${e.position}", ok)
        }
    }

    @Test fun everyNewGameIsPlayableWithCardsPlEn() {
        assertEquals(70, PdfGames112.games.size)
        assertEquals(70, PdfGames112.ids.size)
        PdfGames112.games.forEach { g ->
            assertTrue(g.titlePl.isNotBlank() && g.titleEn.isNotBlank())
            assertTrue("${g.id}: za mało kart", g.cards.size >= 12)
            g.cards.forEach { c -> assertTrue(c.pl.isNotBlank() && c.en.isNotBlank() && c.pl != c.en) }
            var s = PdfGameSession(g.id, names)
            s = s.complete(); assertEquals(2, s.hearts[0]); assertEquals(1, s.done)
            s = s.skip(); assertEquals(1, s.skipped); assertEquals(0, s.hearts[1])
            assertEquals("Ala", s.winner)
            // Wpis do Biblioteki i rejestru online.
            assertTrue(GameLibrary.games.any { it.id == "pdf-" + g.id })
            assertTrue(OnlineGameRegistry.byId("pdf_" + g.id.replace("-", "_")) != null)
        }
        assertEquals(113, GameLibrary.games.size)
        assertEquals(100, OnlineGameRegistry.games.size)
    }

    // Punkt 113: talie pogłębione 6 -> co najmniej 12 kart, unikalnych
    // w obrębie gry i między grami (koniec generycznych szablonów),
    // bez alkoholu; pominięcie/stop bez kary zostaje w mechanice sesji.
    @Test fun decksDeepenedToTwelveUniqueCards() {
        val allPl = PdfGames112.games.flatMap { g -> g.cards.map { it.pl } }
        val allEn = PdfGames112.games.flatMap { g -> g.cards.map { it.en } }
        assertTrue("łącznie kart: ${allPl.size}", allPl.size >= 70 * 12)
        assertEquals("duplikaty PL między grami", allPl.size, allPl.distinct().size)
        assertEquals("duplikaty EN między grami", allEn.size, allEn.distinct().size)
        val alcohol = Regex(
            "(?i)\\b(wino|wina|winem|piwo|piwa|alkohol|wódka|wódki|szampan|szampana|" +
                "wine|beer|vodka|champagne|alcohol)\\b")
        PdfGames112.games.forEach { g ->
            assertTrue("${g.id}: ${g.cards.size} kart", g.cards.size >= 12)
            assertEquals("${g.id}: duplikaty w talii",
                g.cards.size, g.cards.map { it.pl }.distinct().size)
            g.cards.forEach { c ->
                assertTrue("${g.id}: alkohol w karcie: ${c.pl}", !alcohol.containsMatchIn(c.pl))
                assertTrue("${g.id}: alcohol in card: ${c.en}", !alcohol.containsMatchIn(c.en))
            }
        }
    }

    @Test fun legacyCampaignAndDoubleBlind() {
        assertEquals(8, LegacyCampaign.ROUNDS)
        val m = LegacyCampaign.missionIndex(42, 0, 1, 6)
        assertTrue(m in 0..5)
        assertEquals(2, LegacyCampaign.actionIndexes(42, 0, 1, 6).size)
        assertEquals("Negocjowany", LegacyCampaign.levelName(2, true))
        var d = DoubleBlindSession(listOf(BiCard("a", "a"), BiCard("b", "b")))
        d = d.answer(0, 0, "yes").answer(1, 0, "yes").answer(0, 1, "yes").answer(1, 1, "no")
        assertEquals(listOf(0), d.matches)
    }

    @Test fun combinatoricsSweeperTowerChess() {
        assertEquals(4 * 8 * 6 * 4, ScenarioCombinatorics.total)
        assertEquals(4, ScenarioCombinatorics.pick(123).size)
        var s = SweeperSession()
        s = s.reveal(3); assertEquals(1, s.tasksDrawn) // mina = zadanie, nie koniec
        s = s.reveal(0); assertEquals(1, s.tasksDrawn)
        assertTrue(s.neighbours(4) >= 1)
        assertTrue(TowerDexterity.placed(0, 10))
        assertTrue(!TowerDexterity.placed(20, 40))
        assertTrue(ChessLite.canMove('r', 0, 8))
        assertTrue(ChessLite.canMove('n', 0, 17))
        assertTrue(!ChessLite.canMove('b', 0, 8))
    }

    @Test fun economyDeductionSyncFarm() {
        var e = ChallengeEconomy(20).buy("x", 5)
        assertEquals(15, e.budget); assertEquals(listOf("x"), e.owned)
        e = e.buy("y", 99); assertEquals(15, e.budget)
        var l = LetterDeduction(7).guess(3)
        assertEquals("wyżej", l.hint); l = l.guess(7); assertTrue(l.solved)
        val seq = SyncMini.sequence(5, 4)
        assertTrue(SyncMini.matched(5, 4, seq, seq))
        assertTrue(!SyncMini.matched(5, 4, seq, seq.reversed()))
        var f = FarmSession().act(0).act(0).act(0)
        assertEquals(1, f.harvested); assertEquals(0, f.plots[0])
        assertEquals(1, f.nextSeason().season)
    }
}
