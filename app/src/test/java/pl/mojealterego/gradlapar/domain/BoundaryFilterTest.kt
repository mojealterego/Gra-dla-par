package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BoundaryFilterTest {
    private fun fullSession(level: ComfortLevel): BoundaryMapSession {
        var s = BoundaryMapSession()
        for (p in 0..1) for (a in BoundaryMap.areas.indices) s = s.answer(p, a, level)
        return s
    }

    private fun sessionWith(area: Int, a: ComfortLevel, b: ComfortLevel): BoundaryMapSession {
        var s = fullSession(ComfortLevel.YES)
        s = s.answer(0, area, a).answer(1, area, b)
        return s
    }

    @Test fun areaTagsCoverAllAreas() {
        assertEquals(BoundaryMap.areas.size, BoundaryFilter.areaTags.size)
        assertTrue(BoundaryFilter.areaTags.all { it.isNotEmpty() })
    }

    @Test fun incompleteMapFiltersNothing() {
        val s = BoundaryMapSession().answer(0, 1, ComfortLevel.STOP)
        assertFalse(s.bothAnswered)
        assertEquals(CardCatalog.cards.size, BoundaryFilter.apply(CardCatalog.cards, s).size)
        assertTrue(BoundaryFilter.apply(CardCatalog.cards, s).none { it.discussFirst })
    }

    @Test fun allYesKeepsEverything() {
        val s = fullSession(ComfortLevel.YES)
        val filtered = BoundaryFilter.apply(CardCatalog.cards, s)
        assertEquals(CardCatalog.cards.size, filtered.size)
        assertTrue(filtered.none { it.discussFirst })
    }

    @Test fun stopAreaBlocksTaggedCards() {
        // Obszar 1 = pocałunki; karty AFFECTION mają tag kiss.
        val s = sessionWith(1, ComfortLevel.STOP, ComfortLevel.YES)
        val affection = CardCatalog.cards.first { it.category == CardCategory.AFFECTION }
        assertTrue(BoundaryFilter.isBlocked(affection, s))
        val filtered = BoundaryFilter.apply(CardCatalog.cards, s)
        assertTrue(filtered.none { it.card.category == CardCategory.AFFECTION })
        assertTrue(filtered.size < CardCatalog.cards.size)
    }

    @Test fun oneStopWinsOverYes() {
        val s = sessionWith(2, ComfortLevel.YES, ComfortLevel.STOP)
        assertEquals(ComfortLevel.STOP, s.commonLevel(2))
        assertTrue("massage" in BoundaryFilter.stopTags(s))
    }

    @Test fun maybeMarksDiscussFirstButKeeps() {
        val s = sessionWith(9, ComfortLevel.MAYBE, ComfortLevel.YES)
        val question = CardCatalog.cards.first { it.category == CardCategory.QUESTION }
        assertFalse(BoundaryFilter.isBlocked(question, s))
        assertTrue(BoundaryFilter.needsTalk(question, s))
        val summary = BoundaryFilter.summarize(CardCatalog.cards, s)
        assertEquals(CardCatalog.cards.size, summary.kept)
        assertEquals(0, summary.removed)
        assertTrue(summary.discussFirst > 0)
    }

    @Test fun summaryCountsAddUp() {
        val s = sessionWith(5, ComfortLevel.STOP, ComfortLevel.STOP)
        val summary = BoundaryFilter.summarize(CardCatalog.cards, s)
        assertEquals(CardCatalog.cards.size, summary.kept + summary.removed)
        assertTrue(summary.removed > 0)
        // Karty SPICY mają tag bath/spicy — wszystkie usunięte.
        assertTrue(
            BoundaryFilter.apply(CardCatalog.cards, s)
                .none { it.card.mood == Mood.SPICY }
        )
    }

    @Test fun recommendedMoodRules() {
        assertEquals(Mood.MIXED, BoundaryFilter.recommendedMood(BoundaryMapSession()))
        assertEquals(Mood.PLAYFUL, BoundaryFilter.recommendedMood(fullSession(ComfortLevel.YES)))
        assertEquals(
            Mood.ROMANTIC,
            BoundaryFilter.recommendedMood(sessionWith(1, ComfortLevel.STOP, ComfortLevel.YES))
        )
        assertEquals(
            Mood.MIXED,
            BoundaryFilter.recommendedMood(sessionWith(2, ComfortLevel.MAYBE, ComfortLevel.YES))
        )
    }

    @Test fun tagsForCategoriesAndMoods() {
        val spicy = GameCard("x1", "T", "Tekst", CardCategory.QUESTION, Mood.SPICY)
        assertTrue("spicy" in BoundaryFilter.tagsFor(spicy))
        assertTrue("words" in BoundaryFilter.tagsFor(spicy))
        val coupon = GameCard("x2", "T", "Tekst", CardCategory.COUPON, Mood.MIXED)
        assertEquals(setOf("gift", "surprise", "date"), BoundaryFilter.tagsFor(coupon))
    }
}
