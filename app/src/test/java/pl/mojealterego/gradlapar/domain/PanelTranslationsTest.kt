package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

// Punkt 58 AAA: EN treści paneli 45-53 kompletne i z fallbackiem PL.
class PanelTranslationsTest {

    @Test fun boundaryAreasTranslatedForEveryArea() {
        assertEquals(BoundaryMap.areas.size, PanelTranslations.boundaryAreasEn.size)
        BoundaryMap.areas.indices.forEach { index ->
            val en = PanelTranslations.boundaryArea(index, english = true)
            assertTrue(en.isNotBlank())
            assertEquals(BoundaryMap.areas[index], PanelTranslations.boundaryArea(index, english = false))
        }
        assertEquals("", PanelTranslations.boundaryArea(999, english = true))
        assertEquals("Maybe — let's talk", PanelTranslations.comfortLabel(ComfortLevel.MAYBE, true))
        assertEquals(ComfortLevel.MAYBE.label, PanelTranslations.comfortLabel(ComfortLevel.MAYBE, false))
    }

    @Test fun senseCardsTranslatedForEveryDeckAndIndex() {
        Sense.values().forEach { sense ->
            val pl = FiveSenses.decks.getValue(sense)
            val en = PanelTranslations.senseCardsEn.getValue(sense)
            assertEquals(pl.size, en.size)
            assertTrue(en.all { it.isNotBlank() })
            assertEquals(pl.size, en.toSet().size)
            // Indeks poza zakresem zawija się tak samo jak w domenie PL.
            assertEquals(en[0], PanelTranslations.senseCard(sense, pl.size, english = true))
            assertEquals(FiveSenses.card(sense, 2), PanelTranslations.senseCard(sense, 2, english = false))
        }
        assertEquals("Touch", PanelTranslations.senseLabel(Sense.TOUCH, true))
    }

    @Test fun couponsTranslatedForAll52() {
        assertEquals(52, DateCoupons.coupons.size)
        assertEquals(52, PanelTranslations.couponTextsEn.size)
        assertTrue(PanelTranslations.couponTextsEn.all { it.isNotBlank() })
        assertEquals(52, PanelTranslations.couponTextsEn.toSet().size)
        DateCoupons.coupons.forEach { coupon ->
            assertTrue(PanelTranslations.couponText(coupon, english = true).isNotBlank())
            assertEquals(coupon.text, PanelTranslations.couponText(coupon, english = false))
            assertEquals(coupon.title, PanelTranslations.couponTitle(coupon, english = false))
        }
        val first = DateCoupons.coupons.first()
        assertEquals("Walk 1", PanelTranslations.couponTitle(first, english = true))
    }

    @Test fun gratitudePromptsTranslatedAndDeterministic() {
        assertEquals(GratitudeJournal.prompts.size, PanelTranslations.gratitudePromptsEn.size)
        assertTrue(PanelTranslations.gratitudePromptsEn.all { it.isNotBlank() })
        assertEquals(
            PanelTranslations.gratitudePrompt(20_000L, english = true),
            PanelTranslations.gratitudePrompt(20_000L + 14L, english = true)
        )
        assertEquals(
            GratitudeJournal.promptFor(20_000L),
            PanelTranslations.gratitudePrompt(20_000L, english = false)
        )
    }

    @Test fun quickEveningEnglishPlanKeepsShapeAndChoice() {
        val pl = QuickEvening.plan(20_000L, Mood.MIXED)
        val en = QuickEvening.plan(20_000L, Mood.MIXED, english = true)
        assertEquals(15, en.totalMinutes)
        assertEquals(pl.steps.map { it.minutes }, en.steps.map { it.minutes })
        assertTrue(en.steps[0].title.contains("Gratitude"))
        assertTrue(en.steps[1].title.contains("Evening card"))
        assertTrue(en.steps[2].title.contains("Senses"))
        assertTrue(en.steps.all { it.text.isNotBlank() })
    }

    @Test fun eveningSummaryEnglishFormat() {
        val text = EveningSummary.format(
            listOf("Ala", "Bartek"), 20_000L,
            hearts = listOf(3, 5), quickStepsDone = 2, english = true
        )
        assertTrue(text.contains("An evening for two"))
        assertTrue(text.contains("Ala and Bartek"))
        assertTrue(text.contains("Hearts: Ala 3"))
        assertTrue(text.contains("steps done 2/3"))
        assertTrue(text.contains("never sent"))
        // Domyślnie nadal polski format z punktu 53.
        assertTrue(EveningSummary.format(listOf("Ala", "Bartek"), 20_000L).contains("Wieczór we dwoje"))
    }

    @Test fun englishContentHasNoPolishDiacritics() {
        val all = PanelTranslations.boundaryAreasEn +
            PanelTranslations.senseCardsEn.values.flatten() +
            PanelTranslations.couponTextsEn +
            PanelTranslations.gratitudePromptsEn
        val diacritics = "ąćęłńóśźżĄĆĘŁŃÓŚŹŻ".toSet()
        assertTrue(all.none { text -> text.any { it in diacritics } })
    }
}
