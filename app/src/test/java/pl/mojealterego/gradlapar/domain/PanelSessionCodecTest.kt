package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

class PanelSessionCodecTest {
    private fun sample(): PanelSessions {
        val party = RoyalPartyRules.create(listOf("Ala", "Bartek", "Celina"), maxRounds = 2)!!
            .draw(RoyalTaskType.TRUTH, 3)
        return PanelSessions(
            royalParty = party,
            chemia = ChemiaSession(heat = 48, chain = 3, currentPlayer = 1, cardIndex = 5, rounds = 4),
            royal = RoyalSession(currentPlayer = 1, scores = listOf(10, -5), taskType = RoyalTaskType.DARE, taskIndex = 2, rounds = 3)
        )
    }

    @Test fun roundTripPreservesAllThreeSessions() {
        val original = sample()
        assertEquals(original, PanelSessionCodec.decode(PanelSessionCodec.encode(original)))
    }

    @Test fun roundTripPreservesPolishNamesAndFinishedParty() {
        var party = RoyalPartyRules.create(listOf("Żaneta", "Łukasz", "Ólaf"), maxRounds = 1)!!
        repeat(3) { turn -> party = party.draw(RoyalTaskType.DARE, turn).complete() }
        val decoded = PanelSessionCodec.decode(PanelSessionCodec.encode(PanelSessions(royalParty = party)))!!
        assertEquals(party, decoded.royalParty)
        assertTrue(decoded.royalParty!!.finished)
    }

    @Test fun emptySessionsRoundTripAndBlankInputIsNull() {
        val decoded = PanelSessionCodec.decode(PanelSessionCodec.encode(PanelSessions()))!!
        assertTrue(decoded.isEmpty)
        assertNull(PanelSessionCodec.decode(null))
        assertNull(PanelSessionCodec.decode(""))
        assertNull(PanelSessionCodec.decode("   "))
        assertTrue(PanelSessionCodec.decodeOrEmpty(null).isEmpty)
    }

    @Test fun corruptedInputReturnsNullAndSafeFallback() {
        assertNull(PanelSessionCodec.decode("to nie jest zapis paneli"))
        assertNull(PanelSessionCodec.decode("panel_version=1\nchemia.present=1\nchemia.heat=duzo"))
        assertTrue(PanelSessionCodec.decodeOrEmpty("śmieci").isEmpty)
    }

    @Test fun unknownVersionIsRejected() {
        val encoded = PanelSessionCodec.encode(sample()).replace("panel_version=1", "panel_version=99")
        assertNull(PanelSessionCodec.decode(encoded))
    }

    @Test fun outOfRangeValuesAreRejected() {
        val encoded = PanelSessionCodec.encode(sample())
        assertNull(PanelSessionCodec.decode(encoded.replace("chemia.heat=48", "chemia.heat=101")))
        assertNull(PanelSessionCodec.decode(encoded.replace("chemia.chain=3", "chemia.chain=9")))
        assertNull(PanelSessionCodec.decode(encoded.replace("party.count=3", "party.count=9")))
        assertNull(PanelSessionCodec.decode(encoded.replace("royal.current=1", "royal.current=7")))
    }

    @Test fun oversizedInputIsRejected() {
        val huge = "panel_version=1\n" + "x".repeat(PanelSessionCodec.MAX_CHARS)
        assertNull(PanelSessionCodec.decode(huge))
        assertTrue(PanelSessionCodec.encode(sample()).length < PanelSessionCodec.MAX_CHARS)
    }

    @Test fun partialSessionsRoundTripIndependently() {
        val onlyChemia = PanelSessions(chemia = ChemiaSession(heat = 100, chain = 4, rounds = 9))
        val decoded = PanelSessionCodec.decode(PanelSessionCodec.encode(onlyChemia))!!
        assertEquals(onlyChemia, decoded)
        assertNull(decoded.royalParty)
        assertNull(decoded.royal)
    }

    // Punkt 57: sesje paneli 45-47/50/52.
    private fun sampleNewPanels(): PanelSessions {
        var boundary = BoundaryMapSession()
            .answer(0, 0, ComfortLevel.YES).answer(0, 1, ComfortLevel.STOP)
            .answer(1, 0, ComfortLevel.MAYBE).switchPlayer()
        var senses = FiveSensesSession().completeCurrent().skipCurrent()
        var coupons = DateCouponsSession().draw(7L).redeem().draw(11L)
        var gratitude = GratitudeSession()
            .add(20_000L, 0, "Dziękuję za herbatę i rozmowę 💛")
            .add(20_000L, 1, "Za wspólny spacer")
            .add(19_999L, 0, "Za wczorajszy wieczór")
        var quick = QuickEveningSession().complete(0).skip(1)
        return PanelSessions(
            boundary = boundary, fiveSenses = senses, dateCoupons = coupons,
            gratitude = gratitude, quickEvening = quick
        )
    }

    @Test fun roundTripPreservesNewPanelSessions() {
        val original = sampleNewPanels()
        assertEquals(original, PanelSessionCodec.decode(PanelSessionCodec.encode(original)))
    }

    @Test fun roundTripPreservesAllEightSessionsTogether() {
        val original = sample().copy(
            boundary = sampleNewPanels().boundary,
            fiveSenses = sampleNewPanels().fiveSenses,
            dateCoupons = sampleNewPanels().dateCoupons,
            gratitude = sampleNewPanels().gratitude,
            quickEvening = sampleNewPanels().quickEvening
        )
        assertEquals(original, PanelSessionCodec.decode(PanelSessionCodec.encode(original)))
    }

    @Test fun oldPoint43RecordWithoutNewSectionsStillDecodes() {
        // Zapis sprzed punktu 57: tylko sekcje Ekipy/CHEMII/Royal.
        val encoded = PanelSessionCodec.encode(sample())
        assertFalse(encoded.contains("boundary.present"))
        val decoded = PanelSessionCodec.decode(encoded)!!
        assertEquals(sample(), decoded)
        assertNull(decoded.boundary)
        assertNull(decoded.gratitude)
    }

    @Test fun corruptedNewSectionsAreRejected() {
        val encoded = PanelSessionCodec.encode(sampleNewPanels())
        assertNull(PanelSessionCodec.decode(encoded.replace("boundary.current=1", "boundary.current=5")))
        assertNull(PanelSessionCodec.decode(encoded.replace("senses.done=SIGHT", "senses.done=SIGHT,SMELL")
            .replace("senses.skipped=HEARING", "senses.skipped=SMELL")))
        assertNull(PanelSessionCodec.decode(encoded.replace("coupons.redeemed=1", "coupons.redeemed=2")))
        assertNull(PanelSessionCodec.decode(encoded.replace("quick.done=0", "quick.done=0,1")))
    }

    @Test fun unknownCouponAndDuplicateGratitudeAreRejected() {
        val encoded = PanelSessionCodec.encode(sampleNewPanels())
        val usedLine = encoded.lines().first { it.startsWith("coupons.used=") }
        assertNull(PanelSessionCodec.decode(encoded.replace(usedLine, "coupons.used=coupon-999")))
        // Duplikat (dzień, gracz): drugi wpis tego samego dnia i gracza.
        val dup = PanelSessions(gratitude = GratitudeSession(listOf(
            GratitudeEntry(20_000L, 0, "pierwszy"),
            GratitudeEntry(20_000L, 0, "drugi")
        )))
        assertNull(PanelSessionCodec.decode(PanelSessionCodec.encode(dup)))
    }

    @Test fun fullGratitudeJournalFitsLimit() {
        var session = GratitudeSession()
        for (day in 0 until 183) {
            session = session.add(19_000L + day, 0, "x".repeat(GratitudeJournal.MAX_TEXT_LENGTH))
            session = session.add(19_000L + day, 1, "y".repeat(GratitudeJournal.MAX_TEXT_LENGTH))
        }
        assertEquals(GratitudeJournal.MAX_ENTRIES, session.totalEntries)
        val encoded = PanelSessionCodec.encode(PanelSessions(gratitude = session))
        assertTrue(encoded.length < PanelSessionCodec.MAX_CHARS)
        assertEquals(session, PanelSessionCodec.decode(encoded)!!.gratitude)
    }
}
