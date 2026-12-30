package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

class CardCatalogTest {
    @Test fun catalogHasAtLeastOneHundredFortyFourCardsWithUniqueIdsAndTitles() {
        assertTrue(CardCatalog.cards.size >= 216)
        assertEquals(CardCatalog.cards.size, CardCatalog.cards.map { it.id }.toSet().size)
        assertEquals(CardCatalog.cards.size, CardCatalog.cards.map { it.title }.toSet().size)
    }

    @Test fun everyCategoryHasAtLeastTwentyFourCards() {
        CardCategory.values().forEach { category ->
            assertTrue(
                "Category $category has too few cards",
                CardCatalog.cards.count { it.category == category } >= 24
            )
        }
    }

    @Test fun everyMoodHasAtLeastTwentyFourCards() {
        Mood.values().forEach { mood ->
            assertTrue(
                "Mood $mood has too few cards",
                CardCatalog.cards.count { it.mood == mood } >= 24
            )
        }
    }

    @Test fun everyCategoryIsPlayableInEveryMood() {
        CardCategory.values().forEach { category ->
            Mood.values().forEach { mood ->
                val playable = CardCatalog.cards.any {
                    it.category == category && (mood == Mood.MIXED || it.mood == Mood.MIXED || it.mood == mood)
                }
                assertTrue("No playable card for $category in mood $mood", playable)
            }
        }
    }

    @Test fun allCardsHaveNonBlankContentAndSafeDurations() {
        CardCatalog.cards.forEach { card ->
            assertTrue(card.id.isNotBlank())
            assertTrue(card.title.isNotBlank())
            assertTrue(card.text.isNotBlank())
            assertTrue(card.title.length <= 45)
            assertTrue(card.text.length <= 260)
            assertTrue(card.seconds in 0..300)
            assertFalse(card.isCustom)
        }
    }

    @Test fun cardEffectsHaveConsistentValues() {
        CardCatalog.cards.forEach { card ->
            when (card.effect) {
                CardEffect.NONE,
                CardEffect.EXTRA_ROLL,
                CardEffect.PULL_PARTNER,
                CardEffect.SWAP_POSITIONS -> assertEquals(0, card.effectValue)
                CardEffect.MOVE_FORWARD,
                CardEffect.BONUS_HEARTS,
                CardEffect.MOVE_BACK_WITH_HEARTS -> assertTrue(card.effectValue in 1..3)
            }
        }
        CardEffect.values().filter { it != CardEffect.NONE }.forEach { effect ->
            assertTrue(
                "Effect $effect is not represented in the catalog",
                CardCatalog.cards.any { it.effect == effect }
            )
        }
    }

    @Test fun originalCardIdsArePreservedForSavedGames() {
        val originalIds = listOf(
            "q1", "q2", "q3", "q4", "q5",
            "a1", "a2", "a3", "a4",
            "c1", "c2", "c3", "c4",
            "t1", "t2", "t3",
            "s1", "s2", "s3", "s4", "s5", "s6", "s7", "s8",
            "k1", "k2", "k3",
            "sp1", "sp2", "sp3"
        )
        val ids = CardCatalog.cards.map { it.id }.toSet()
        originalIds.forEach { assertTrue("Missing original card $it", it in ids) }
    }
}
