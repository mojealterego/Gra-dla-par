package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GratitudeJournalTest {
    @Test fun promptsCoverAndRotate() {
        assertEquals(14, GratitudeJournal.prompts.size)
        assertTrue(GratitudeJournal.prompts.all { it.isNotBlank() })
        assertEquals(GratitudeJournal.prompts[0], GratitudeJournal.promptFor(14))
        assertEquals(GratitudeJournal.promptFor(3), GratitudeJournal.promptFor(17))
        assertEquals(GratitudeJournal.prompts[13], GratitudeJournal.promptFor(-1))
    }

    @Test fun addTrimsAndLimits() {
        val s = GratitudeSession().add(100, 0, "  dziękuję za kawę  ")
        assertEquals("dziękuję za kawę", s.entryFor(100, 0)?.text)
        val long = GratitudeSession().add(100, 1, "x".repeat(300))
        assertEquals(GratitudeJournal.MAX_TEXT_LENGTH, long.entryFor(100, 1)?.text?.length)
    }

    @Test fun addIgnoresInvalid() {
        val s = GratitudeSession()
        assertEquals(s, s.add(100, 0, "   "))
        assertEquals(s, s.add(100, 2, "tekst"))
        assertEquals(s, s.add(100, -1, "tekst"))
    }

    @Test fun sameDaySamePlayerReplaces() {
        val s = GratitudeSession().add(100, 0, "pierwszy").add(100, 0, "poprawiony")
        assertEquals(1, s.totalEntries)
        assertEquals("poprawiony", s.entryFor(100, 0)?.text)
        val both = s.add(100, 1, "druga osoba")
        assertEquals(2, both.totalEntries)
        assertTrue(both.bothWrote(100))
        assertFalse(both.bothWrote(101))
    }

    @Test fun removeAndLookup() {
        val s = GratitudeSession().add(100, 0, "a").add(101, 1, "b")
        assertNull(s.entryFor(100, 1))
        val removed = s.remove(100, 0)
        assertEquals(1, removed.totalEntries)
        assertNull(removed.entryFor(100, 0))
        assertEquals(removed, removed.remove(999, 0))
    }

    @Test fun streakCountsConsecutiveDays() {
        var s = GratitudeSession()
        for (day in 96L..100L) s = s.add(day, 0, "wpis $day")
        assertEquals(5, s.streak(100))
        assertEquals(5, s.streak(101)) // dziś jeszcze bez wpisu — seria trwa
        assertEquals(0, s.streak(102))
        assertEquals(0, GratitudeSession().streak(100))
    }

    @Test fun streakBreaksOnGapAndLongest() {
        var s = GratitudeSession()
        for (day in listOf(90L, 91L, 92L, 95L, 96L)) s = s.add(day, 1, "wpis")
        assertEquals(2, s.streak(96))
        assertEquals(3, s.longestStreak())
        assertEquals(0, GratitudeSession().longestStreak())
    }

    @Test fun statisticsAndRecent() {
        var s = GratitudeSession()
        s = s.add(100, 0, "a").add(100, 1, "b").add(101, 0, "c")
        assertEquals(3, s.totalEntries)
        assertEquals(2, s.entriesBy(0))
        assertEquals(1, s.entriesBy(1))
        assertEquals(2, s.daysWithEntries)
        assertEquals(1, s.bothDays)
        assertEquals(listOf(101L, 100L, 100L), s.recent().map { it.epochDay })
        assertEquals(2, s.recent(2).size)
        assertTrue(s.recent(0).isEmpty())
    }

    @Test fun entriesCappedAtYear() {
        var s = GratitudeSession()
        for (day in 0L until 400L) s = s.add(day, 0, "wpis $day")
        assertEquals(GratitudeJournal.MAX_ENTRIES, s.totalEntries)
        assertNull(s.entryFor(0, 0)) // najstarsze wypadają
        assertTrue(s.entryFor(399, 0) != null)
        assertEquals(GratitudeSession(), s.reset())
    }
}
