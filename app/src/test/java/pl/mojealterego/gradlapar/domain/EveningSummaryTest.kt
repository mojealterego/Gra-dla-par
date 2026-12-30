package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EveningSummaryTest {

    @Test fun basicSummaryHasHeaderAndNames() {
        val text = EveningSummary.format(listOf("Anna", "Piotr"), 20_000L)
        assertTrue(text.contains("dzień 20000"))
        assertTrue(text.contains("Anna i Piotr"))
        assertTrue(text.contains("bez wysyłania"))
    }

    @Test fun missingNamesFallBack() {
        val text = EveningSummary.format(emptyList(), 1L)
        assertTrue(text.contains("Gracz 1 i Gracz 2"))
        val blank = EveningSummary.format(listOf("  ", "Ewa"), 1L)
        assertTrue(blank.contains("Gracz 1 i Ewa"))
    }

    @Test fun heartsShownAndClamped() {
        val text = EveningSummary.format(listOf("A", "B"), 1L, hearts = listOf(5, -2))
        assertTrue(text.contains("Serca: A 5 • B 0"))
        assertFalse(EveningSummary.format(listOf("A", "B"), 1L, hearts = listOf(5))
            .contains("Serca"))
    }

    @Test fun gratitudeOnlyFromThatDaySortedByPlayer() {
        val entries = listOf(
            GratitudeEntry(10L, 1, "drugi"),
            GratitudeEntry(10L, 0, "pierwszy"),
            GratitudeEntry(9L, 0, "wczorajszy")
        )
        val text = EveningSummary.format(listOf("A", "B"), 10L, gratitude = entries)
        assertTrue(text.indexOf("pierwszy") < text.indexOf("drugi"))
        assertFalse(text.contains("wczorajszy"))
    }

    @Test fun couponAndQuickStepsOptional() {
        val full = EveningSummary.format(listOf("A", "B"), 1L,
            couponTitle = " Piknik ", quickStepsDone = 9)
        assertTrue(full.contains("Kupon randkowy: Piknik"))
        assertTrue(full.contains("kroki wykonane 3/3"))
        val bare = EveningSummary.format(listOf("A", "B"), 1L, couponTitle = " ")
        assertFalse(bare.contains("Kupon"))
        assertFalse(bare.contains("15 minut"))
    }

    @Test fun longNamesTrimmed() {
        val long = "x".repeat(40)
        val text = EveningSummary.format(listOf(long, "B"), 1L)
        assertFalse(text.contains(long))
        assertTrue(text.contains("x".repeat(EveningSummary.MAX_NAME_LENGTH)))
    }

    @Test fun lineCountMatchesSections() {
        val text = EveningSummary.format(listOf("A", "B"), 1L)
        assertEquals(3, text.lines().size)
    }
}
