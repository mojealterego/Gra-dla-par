package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

class EveningHistoryTest {
    private val today = 20_000L

    @Test fun upsertAddsAndSortsDescending() {
        var entries = EveningHistory.upsert(emptyList(), EveningLogEntry(today - 2, 3, 4))
        entries = EveningHistory.upsert(entries, EveningLogEntry(today, 5, 5, 3, true))
        assertEquals(listOf(today, today - 2), entries.map { it.epochDay })
    }

    @Test fun upsertSameDayReplacesNotDuplicates() {
        var entries = EveningHistory.upsert(emptyList(), EveningLogEntry(today, 1, 1))
        entries = EveningHistory.upsert(entries, EveningLogEntry(today, 9, 8, note = "  poprawka "))
        assertEquals(1, entries.size)
        assertEquals(17, entries[0].totalHearts)
        assertEquals("poprawka", entries[0].note)
    }

    @Test fun removeDeletesOnlyThatDay() {
        val entries = listOf(EveningLogEntry(today), EveningLogEntry(today - 1))
        assertEquals(listOf(today - 1), EveningHistory.remove(entries, today).map { it.epochDay })
    }

    @Test fun streakCountsTodayOrYesterday() {
        val entries = listOf(today, today - 1, today - 2, today - 4)
            .map { EveningLogEntry(it) }
        assertEquals(3, EveningHistory.streak(entries, today))
        assertEquals(2, EveningHistory.streak(entries.drop(1), today))
        assertEquals(0, EveningHistory.streak(entries, today + 5))
        assertEquals(0, EveningHistory.streak(emptyList(), today))
    }

    @Test fun windowsAndTotals() {
        val entries = listOf(
            EveningLogEntry(today, 5, 5, 3, true),
            EveningLogEntry(today - 6, 2, 3, 3, false),
            EveningLogEntry(today - 29, 1, 1, 1, true),
            EveningLogEntry(today - 40, 10, 10, 0, false)
        )
        assertEquals(2, EveningHistory.countInLastDays(entries, today, 7))
        assertEquals(3, EveningHistory.countInLastDays(entries, today, 30))
        assertEquals(37, EveningHistory.totalHearts(entries))
        assertEquals(2, EveningHistory.couponsRedeemed(entries))
        assertEquals(2, EveningHistory.quickEveningsCompleted(entries))
    }

    @Test fun codecRoundTrip() {
        val entries = listOf(
            EveningLogEntry(today, 5, 6, 3, true, "kino i spacer 💛"),
            EveningLogEntry(today - 3, 0, 0, 0, false, "")
        )
        assertEquals(entries, EveningHistoryCodec.decode(EveningHistoryCodec.encode(entries)))
        assertEquals(emptyList<EveningLogEntry>(),
            EveningHistoryCodec.decode(EveningHistoryCodec.encode(emptyList())))
    }

    @Test fun codecRejectsCorrupt() {
        assertNull(EveningHistoryCodec.decode(null))
        assertNull(EveningHistoryCodec.decode("v2"))
        assertNull(EveningHistoryCodec.decode("v1\n1|2|3"))
        assertNull(EveningHistoryCodec.decode("v1\n$today|-1|0|0|0|"))
        assertNull(EveningHistoryCodec.decode("v1\n$today|0|0|9|0|"))
        assertNull(EveningHistoryCodec.decode("v1\n$today|0|0|0|0|\n$today|0|0|0|0|"))
        assertEquals(emptyList<EveningLogEntry>(), EveningHistoryCodec.decodeOrEmpty("x"))
    }

    @Test fun entryValidation() {
        assertThrows(IllegalArgumentException::class.java) { EveningLogEntry(today, -1, 0) }
        assertThrows(IllegalArgumentException::class.java) { EveningLogEntry(today, 0, 0, 4) }
    }
}
