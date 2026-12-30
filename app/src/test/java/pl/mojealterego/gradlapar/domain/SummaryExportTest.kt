package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class SummaryExportTest {
    private val today = LocalDate.of(2026, 12, 24).toEpochDay()

    @Test fun polishExportContainsProfileHistoryGratitude() {
        val text = SummaryExport.formatAll(
            listOf("Ona", "On"),
            CoupleProfile(LocalDate.of(2024, 12, 24).toEpochDay(), 2, Mood.MIXED, "nasz cel"),
            listOf(EveningLogEntry(today, 5, 6, 3, true, "spacer")),
            listOf(GratitudeEntry(today, 0, "za herbatę")),
            today, english = false
        )
        assertTrue(text.contains("Nasze wieczory — Ona i On"))
        assertTrue(text.contains("Razem od 730 dni"))
        assertTrue(text.contains("2026-12-24"))
        assertTrue(text.contains("❤️ 5:6"))
        assertTrue(text.contains("za herbatę"))
        assertTrue(text.contains("eksport lokalny"))
    }

    @Test fun englishExport() {
        val text = SummaryExport.formatAll(
            listOf("Anna", "Tom"), CoupleProfile(),
            listOf(EveningLogEntry(today, 1, 2)), emptyList(), today, english = true
        )
        assertTrue(text.contains("Our evenings — Anna & Tom"))
        assertTrue(text.contains("Evenings logged: 1"))
        assertTrue(text.contains("local export"))
    }

    @Test fun emptyHistoryStillFormats() {
        val text = SummaryExport.formatAll(emptyList(), CoupleProfile(), emptyList(), emptyList(), today)
        assertTrue(text.contains("Gracz 1"))
        assertTrue(text.contains("Wieczorów w historii: 0"))
    }

    @Test fun entriesSortedDescendingAndCapped() {
        val history = (0 until 150).map { EveningLogEntry(today - it, 1, 1) }
        val text = SummaryExport.formatAll(listOf("A", "B"), CoupleProfile(), history, emptyList(), today)
        assertEquals(SummaryExport.MAX_ENTRIES, text.lines().count { it.startsWith("• ") })
        assertTrue(text.indexOf("2026-12-24") < text.indexOf("2026-12-23"))
    }

    @Test fun gratitudeOnlyForMatchingDay() {
        val text = SummaryExport.formatAll(
            listOf("A", "B"), CoupleProfile(),
            listOf(EveningLogEntry(today, 1, 1)),
            listOf(GratitudeEntry(today - 1, 0, "wczorajszy wpis")),
            today
        )
        assertFalse(text.contains("wczorajszy wpis"))
    }

    @Test fun noAnniversaryLinesWithoutDate() {
        val text = SummaryExport.formatAll(listOf("A", "B"), CoupleProfile(), emptyList(), emptyList(), today)
        assertFalse(text.contains("Razem od"))
        assertFalse(text.contains("rocznica za"))
    }
}
