package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

class CardTranslationsTest {
    @Test fun allDecksHaveCompleteEnglishTranslations() {
        assertEquals(ChemiaGame.cards.size, CardTranslations.chemiaEn.size)
        assertEquals(RoyalTruth.truthCards.size, CardTranslations.royalTruthEn.size)
        assertEquals(RoyalTruth.dareCards.size, CardTranslations.royalDareEn.size)
        assertEquals(24, CardTranslations.chemiaEn.size)
        // Punkt 148: RoyalTruth 24+24 PL/EN.
        assertEquals(24, CardTranslations.royalTruthEn.size)
        assertEquals(24, CardTranslations.royalDareEn.size)
    }

    @Test fun noTranslationIsBlankOrDuplicate() {
        listOf(
            CardTranslations.chemiaEn,
            CardTranslations.royalTruthEn,
            CardTranslations.royalDareEn
        ).forEach { deck ->
            assertTrue(deck.all { it.isNotBlank() })
            assertEquals(deck.size, deck.distinct().size)
        }
    }

    @Test fun englishDiffersFromPolishAndKeepsTargetPlaceholder() {
        ChemiaGame.cards.indices.forEach { index ->
            assertNotEquals(ChemiaGame.cards[index], CardTranslations.chemia(index, english = true))
            assertEquals(ChemiaGame.cards[index], CardTranslations.chemia(index, english = false))
        }
        listOf(RoyalTaskType.TRUTH, RoyalTaskType.DARE).forEach { type ->
            RoyalTruth.cards(type).indices.forEach { index ->
                val english = CardTranslations.royal(type, index, english = true)
                assertNotEquals(RoyalTruth.cards(type)[index], english)
                assertTrue(english.contains("{target}"))
                assertEquals(RoyalTruth.cards(type)[index], CardTranslations.royal(type, index, english = false))
            }
        }
    }

    @Test fun missingTranslationFallsBackToPolish() {
        assertEquals(ChemiaGame.cards[0], CardTranslations.chemia(0, english = true, translations = emptyList()))
        assertEquals(
            RoyalTruth.truthCards[1],
            CardTranslations.royal(RoyalTaskType.TRUTH, 1, english = true, translations = listOf("Only first"))
        )
        assertEquals(
            ChemiaGame.cards[2],
            CardTranslations.chemia(2, english = true, translations = listOf("A", "B", "  "))
        )
    }

    @Test fun cardIdsMapToTextsAndUnknownIdIsNull() {
        assertEquals("chemia-15", CardTranslations.chemiaCardId(15))
        assertEquals("royal-truth-12", CardTranslations.royalCardId(RoyalTaskType.TRUTH, 12))
        assertEquals("royal-truth-0", CardTranslations.royalCardId(RoyalTaskType.TRUTH, 24))
        assertEquals("royal-dare-11", CardTranslations.royalCardId(RoyalTaskType.DARE, 11))
        assertEquals(CardTranslations.chemiaEn[3], CardTranslations.textForId("chemia-3", english = true))
        assertEquals(RoyalTruth.dareCards[2], CardTranslations.textForId("royal-dare-2", english = false))
        assertNull(CardTranslations.textForId("nieznana-1", english = true))
        assertNull(CardTranslations.textForId("chemia-x", english = true))
    }

    @Test fun consentWordingAndHeatLabelsSurviveTranslation() {
        assertTrue(CardTranslations.chemiaEn[2].contains("\"stop\""))
        assertEquals("Warm-up", CardTranslations.chemiaHeatLabel(0, english = true))
        assertEquals("Maximum 🔥", CardTranslations.chemiaHeatLabel(100, english = true))
        assertEquals(ChemiaGame.heatLabel(50), CardTranslations.chemiaHeatLabel(50, english = false))
    }
}
