package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Punkt 148: audyt krótkich talii. Klasyki nie są krótkie: prawdy/
 * wyzwania/butelka/quiz/„Co wolisz?"/dwie prawdy po 36, kalambury 48,
 * talie Biblioteki 13×36, talie PDF 70×48, katalog 216; 5 krótkich par
 * near-dubletów z ClassicGames naprawił punkt 139 (DeckUniqueness136).
 * Najkrótsze były RoyalTruth 12+12 i Aksamitna Sieć 12 — rozbudowane
 * do 24+24 i 24, czyli poziomu Chemii i Nigdy (po 24). Kostka
 * czułości 6 ścian to mechanika kostki, nie talia. Liczby gier (113)
 * i rejestru online (100) bez zmian.
 */
class DeckAudit148Test {

    @Test fun classicAndPdfDecksAreNotShort() {
        assertEquals(36, TruthOrDareGame.truths.size)
        assertEquals(36, TruthOrDareGame.dares.size)
        assertEquals(36, BottleGame.tasks.size)
        assertEquals(48, CharadesGame.prompts.size)
        assertEquals(36, CoupleQuizGame.questions.size)
        assertEquals(36, WouldYouRatherGame.questions.size)
        assertEquals(36, TwoTruthsGame.rounds.size)
        assertEquals(13, LibraryDecks.decks.size)
        assertTrue(LibraryDecks.decks.values.all { it.size == 36 })
        assertEquals(70, PdfGames112.games.size)
        assertTrue(PdfGames112.games.all { it.cards.size == 48 })
        assertEquals(216, CardCatalog.cards.size)
        assertEquals(113, GameLibrary.games.size)
        assertEquals(100, OnlineGameRegistry.games.size)
    }

    @Test fun shortestDecksExpandedTo24WithEnglish() {
        assertEquals(24, RoyalTruth.truthCards.size)
        assertEquals(24, RoyalTruth.dareCards.size)
        assertEquals(24, CardTranslations.royalTruthEn.size)
        assertEquals(24, CardTranslations.royalDareEn.size)
        assertEquals(24, VelvetLattice.cards.size)
        assertEquals(24, DomainTranslations124.velvetCardsEn.size)
        // Poziom porównywalny z pozostałymi taliami panelowymi.
        assertEquals(24, ChemiaGame.cards.size)
        assertEquals(24, NeverGame.cards.size)
    }

    @Test fun expandedDecksUniqueInPolishAndEnglish() {
        listOf(
            RoyalTruth.truthCards, RoyalTruth.dareCards,
            CardTranslations.royalTruthEn, CardTranslations.royalDareEn,
            VelvetLattice.cards, DomainTranslations124.velvetCardsEn
        ).forEach { deck ->
            assertEquals(deck.size, deck.toSet().size)
            assertTrue(deck.all { it.isNotBlank() })
        }
        // Nowe karty RoyalTruth zachowują {target} w PL i EN.
        assertTrue(RoyalTruth.truthCards.all { it.contains("{target}") })
        assertTrue(RoyalTruth.dareCards.all { it.contains("{target}") })
        assertTrue(CardTranslations.royalTruthEn.all { it.contains("{target}") })
        assertTrue(CardTranslations.royalDareEn.all { it.contains("{target}") })
    }
}
