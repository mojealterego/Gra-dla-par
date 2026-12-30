package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

/** Punkt 114: autorskie lepsze opracowania wszystkich gier z PDF-ow. */
class PdfAuthored114Test {

    @Test fun everyPdfGameHasAuthoredEditionWith48Cards() {
        assertEquals(70, PdfGames112.games.size)
        PdfGames112.games.forEach { g ->
            assertTrue("${g.id}: standard 114", PdfAuthored114.meetsStandard(g))
            assertEquals("${g.id}: talia", 48, g.cards.size)
        }
        val allPl = PdfGames112.games.flatMap { it.cards.map { c -> c.pl } }
        val allEn = PdfGames112.games.flatMap { it.cards.map { c -> c.en } }
        assertEquals(70 * 48, allPl.size)
        assertEquals("duplikaty PL", allPl.size, allPl.toSet().size)
        assertEquals("duplikaty EN", allEn.size, allEn.toSet().size)
    }

    @Test fun all134PositionsCoveredOrExplicitException() {
        assertEquals(134, PdfPositions114.total)
        assertEquals(100, PdfPositions114.positions.count { it.source == "Sto Gier" })
        assertEquals(34, PdfPositions114.positions.count { it.source == "Rynek" })
        PdfPositions114.positions.forEach { p ->
            when (p.kind) {
                PositionKind.AUTHORED_PDF ->
                    assertTrue(p.counterpart, PdfGames112.byId(p.counterpart) != null)
                PositionKind.EXCEPTION ->
                    assertFalse(p.counterpart, p.exceptionReason.isNullOrBlank())
                PositionKind.AUTHORED_EXISTING ->
                    assertTrue(p.counterpart, p.counterpart.isNotBlank())
            }
        }
        assertEquals(4, PdfPositions114.count(PositionKind.EXCEPTION))
    }

    @Test fun existingDecksMeet24CardStandard() {
        assertTrue(ChemiaGame.cards.size >= 24)
        assertEquals(ChemiaGame.cards.size, CardTranslations.chemiaEn.size)
        assertTrue(NeverGame.cards.size >= 24)
        assertTrue(TruthOrDareGame.truths.size >= 24)
        assertTrue(TruthOrDareGame.dares.size >= 24)
        LibraryDecks.decks.values.forEach { assertTrue(it.size >= 24) }
    }

    @Test fun intensityNeedsBothConsentAndStopAlwaysWorks() {
        val s = AuthoredSession(PdfGameSession("kampania-sekretow", listOf("A", "B")))
        assertEquals(1, s.setIntensity(3, bothConsent = false).intensity)
        assertEquals(3, s.setIntensity(3, bothConsent = true).intensity)
        assertEquals(1, s.setIntensity(3, true).setIntensity(1, false).intensity)
        val stopped = s.stop()
        assertEquals(0, stopped.complete().base.done)
        assertEquals(0, stopped.skip().base.skipped)
        assertTrue(stopped.resume(bothConsent = false).stopped)
        assertFalse(stopped.resume(bothConsent = true).stopped)
    }

    @Test fun variantsAndFinalePresent() {
        PdfAuthored114.editions.values.forEach { e ->
            assertTrue(EditionVariant.COUPLE in e.variants)
            assertTrue(EditionVariant.GROUP in e.variants)
            assertTrue(EditionVariant.EVENING in e.variants)
            assertTrue(e.finaleHearts > 0)
            assertTrue(e.twistPl.isNotBlank() && e.twistEn.isNotBlank())
            assertTrue(e.betterPl.isNotBlank() && e.betterEn.isNotBlank())
        }
    }

    @Test fun onlineStatsFeedAchievementsAndCodecV2() {
        val stats = ClassicPlayStats(onlineCardsDone = 50, onlineGamesPlayed = setOf("pdf-kampania-sekretow"))
        val decoded = ClassicStatsCodec.decode(ClassicStatsCodec.encode(stats))
        assertEquals(stats, decoded)
        // Format v1 nadal czytelny (statystyki online = 0).
        val v1 = ClassicStatsCodec.decode("1;0;0;0;0;0;0;0;0;;;")
        assertEquals(0, v1.onlineCardsDone)
        val ach = Achievements.evaluate(emptyList(), stats)
        assertTrue(ach.first { it.id == "online_first" }.unlocked)
        assertTrue(ach.first { it.id == "online_cards_50" }.unlocked)
    }
}
