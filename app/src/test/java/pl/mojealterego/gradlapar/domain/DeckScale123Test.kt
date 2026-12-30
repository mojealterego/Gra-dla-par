package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

/** Punkt 123: talie do skali komercyjnej — PDF 48/gra, klasyki +12,
 *  katalog 216. Unikalnosc PL/EN i liczby per gra/talia/kategoria. */
class DeckScale123Test {

    @Test fun pdfDecksHave48UniqueCardsEach() {
        assertEquals(70, PdfGames112.games.size)
        PdfGames112.games.forEach { g ->
            assertTrue("${g.id}: talia ${g.cards.size}", g.cards.size >= 48)
            assertEquals("${g.id}: duplikaty PL", g.cards.size, g.cards.map { it.pl }.toSet().size)
            assertEquals("${g.id}: duplikaty EN", g.cards.size, g.cards.map { it.en }.toSet().size)
            g.cards.forEach { c -> assertTrue(c.pl.isNotBlank() && c.en.isNotBlank() && c.pl != c.en) }
        }
        val allPl = PdfGames112.games.flatMap { it.cards.map { c -> c.pl } }
        val allEn = PdfGames112.games.flatMap { it.cards.map { c -> c.en } }
        assertEquals(70 * 48, allPl.size)
        assertEquals("duplikaty PL miedzy grami PDF", allPl.size, allPl.toSet().size)
        assertEquals("duplikaty EN miedzy grami PDF", allEn.size, allEn.toSet().size)
        assertEquals(48, PdfAuthored114.MIN_DECK)
        PdfGames112.games.forEach { assertTrue(it.id, PdfAuthored114.meetsStandard(it)) }
    }

    private fun assertDeck(cards: List<BiCard>, expected: Int, name: String) {
        assertEquals("$name: liczba kart", expected, cards.size)
        assertEquals("$name: duplikaty PL", cards.size, cards.map { it.pl }.toSet().size)
        assertEquals("$name: duplikaty EN", cards.size, cards.map { it.en }.toSet().size)
        cards.forEach { c -> assertTrue("$name: pusta karta", c.pl.isNotBlank() && c.en.isNotBlank()) }
    }

    @Test fun classicDecksDeepenedBy12() {
        assertDeck(TruthOrDareGame.truths, 36, "prawdy")
        assertDeck(TruthOrDareGame.dares, 36, "wyzwania")
        assertDeck(BottleGame.tasks, 36, "butelka")
        assertDeck(CharadesGame.prompts, 48, "kalambury")
        assertEquals(13, LibraryDecks.decks.size)
        LibraryDecks.decks.forEach { (id, deck) -> assertDeck(deck, 36, "biblioteka/$id") }
        assertEquals(36, CoupleQuizGame.questions.size)
        assertEquals(36, WouldYouRatherGame.questions.size)
        listOf(CoupleQuizGame.questions, WouldYouRatherGame.questions).forEach { qs ->
            val pairs = qs.map { it.a.pl to it.b.pl }
            assertEquals("duplikaty par wyboru", pairs.size, pairs.toSet().size)
            qs.forEach { q ->
                assertTrue(q.a.pl.isNotBlank() && q.a.en.isNotBlank())
                assertTrue(q.b.pl.isNotBlank() && q.b.en.isNotBlank())
                assertNotEquals(q.a.pl, q.b.pl)
            }
        }
        assertEquals(36, TwoTruthsGame.rounds.size)
        assertDeck(TwoTruthsGame.rounds.flatMap { it.statements }, 108, "dwie-prawdy")
        (0..2).forEach { idx ->
            assertEquals("lieIndex=$idx", 12, TwoTruthsGame.rounds.count { it.lieIndex == idx })
        }
    }

    @Test fun catalogHas216Cards36PerCategory() {
        assertEquals(216, CardCatalog.cards.size)
        assertEquals(216, CardCatalog.cards.map { it.id }.toSet().size)
        assertEquals(216, CardCatalog.cards.map { it.title }.toSet().size)
        CardCategory.values().forEach { category ->
            assertEquals("$category", 36, CardCatalog.cards.count { it.category == category })
        }
        listOf(Mood.ROMANTIC, Mood.PLAYFUL, Mood.SPICY).forEach { mood ->
            assertEquals("$mood", 48, CardCatalog.cards.count { it.mood == mood })
        }
        assertEquals(216, CatalogTranslations.english.size)
        assertEquals(CardCatalog.cards.map { it.id }, CatalogTranslations.english.keys.toList())
        assertTrue(CatalogTranslations.missingIds().isEmpty())
        assertEquals(100, CatalogTranslations.coveragePercent)
        val enTitles = CatalogTranslations.english.values.map { it.title }
        assertEquals(enTitles.size, enTitles.toSet().size)
    }
}
