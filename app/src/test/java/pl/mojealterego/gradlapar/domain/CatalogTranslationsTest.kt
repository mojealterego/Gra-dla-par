package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

class CatalogTranslationsTest {
    @Test fun all216CatalogCardsHaveEnglishTranslations() {
        assertEquals(216, CardCatalog.cards.size)
        assertEquals(216, CatalogTranslations.english.size)
        assertEquals(CardCatalog.cards.map { it.id }, CatalogTranslations.english.keys.toList())
        assertTrue(CatalogTranslations.missingIds().isEmpty())
    }

    @Test fun englishTitlesAreUnique() {
        val titles = CatalogTranslations.english.values.map { it.title }
        assertEquals(titles.size, titles.distinct().size)
    }

    @Test fun noEnglishTitleOrTextIsBlank() {
        CatalogTranslations.english.values.forEach { translated ->
            assertTrue(translated.title.isNotBlank())
            assertTrue(translated.text.isNotBlank())
        }
    }

    @Test fun polishIsReturnedWhenEnglishIsFalse() {
        CardCatalog.cards.forEach { card ->
            assertEquals(card.title, CatalogTranslations.title(card, english = false))
            assertEquals(card.text, CatalogTranslations.text(card, english = false))
        }
    }

    @Test fun unknownCardFallsBackToPolish() {
        val unknown = GameCard(
            id = "unknown-1",
            title = "Polski tytuł",
            text = "Polski tekst.",
            category = CardCategory.QUESTION
        )
        assertEquals("Polski tytuł", CatalogTranslations.title(unknown, english = true))
        assertEquals("Polski tekst.", CatalogTranslations.text(unknown, english = true))
        assertEquals(listOf("unknown-1"), CatalogTranslations.missingIds(listOf(unknown)))
    }

    @Test fun coverageIsComplete() {
        assertEquals(100, CatalogTranslations.coveragePercent)
    }

    @Test fun englishContainsNoPolishDiacritics() {
        val polishDiacritics = "ąćęłńóśźżĄĆĘŁŃÓŚŹŻ".toSet()
        CatalogTranslations.english.values.forEach { translated ->
            assertTrue(translated.title.none { it in polishDiacritics })
            assertTrue(translated.text.none { it in polishDiacritics })
        }
    }
}
