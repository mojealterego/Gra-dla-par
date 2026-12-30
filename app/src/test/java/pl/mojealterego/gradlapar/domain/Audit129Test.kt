package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

/**
 * Punkt 129 (audyt z naprawami): jakość talii, kompletność PL/EN treści
 * domenowych i balans. Testy pilnują napraw, żeby duble nie wróciły.
 * Schema v9, id kart, nagrody i plany bez zmian.
 */
class Audit129Test {

    // --- Talie: brak dubletów tekstów ---

    @Test fun catalogCardTextsAreUniqueInPolishAndEnglish() {
        val plTexts = CardCatalog.cards.map { it.text }
        assertEquals("duble tekstów katalogu PL", plTexts.size, plTexts.toSet().size)
        val enTexts = CatalogTranslations.english.values.map { it.text }
        assertEquals("duble tekstów katalogu EN", enTexts.size, enTexts.toSet().size)
        val enTitles = CatalogTranslations.english.values.map { it.title }
        assertEquals(enTitles.size, enTitles.toSet().size)
    }

    @Test fun catalogSurpriseEffectsKeepRewardsAfterTextFix() {
        // Naprawa dubletów s11/s21/s12/s22/s23/s24 nie zmienia efektów.
        val byId = CardCatalog.cards.associateBy { it.id }
        assertEquals(CardEffect.EXTRA_ROLL, byId.getValue("s11").effect)
        assertEquals(CardEffect.EXTRA_ROLL, byId.getValue("s21").effect)
        assertEquals(CardEffect.PULL_PARTNER, byId.getValue("s12").effect)
        assertEquals(CardEffect.PULL_PARTNER, byId.getValue("s22").effect)
        assertEquals(CardEffect.SWAP_POSITIONS, byId.getValue("s23").effect)
        assertEquals(CardEffect.MOVE_BACK_WITH_HEARTS, byId.getValue("s24").effect)
        assertEquals(1, byId.getValue("s24").effectValue)
    }

    @Test fun dateIdeasDoNotDuplicateCoupons() {
        val couponTexts = DateCoupons.coupons.map { it.text }.toSet()
        val overlap = TendernessDice.dateIdeas.filter { it in couponTexts }
        assertTrue("pomysły randek dublują kupony: $overlap", overlap.isEmpty())
        assertEquals(12, TendernessDice.dateIdeas.size)
        assertEquals(12, TendernessDice.dateIdeas.toSet().size)
    }

    @Test fun allBiCardDecksHaveUniqueTextsAcrossDecks() {
        val classic = TruthOrDareGame.truths + TruthOrDareGame.dares +
            BottleGame.tasks + CharadesGame.prompts +
            LibraryDecks.decks.values.flatten()
        val pdf = PdfGames112.games.flatMap { it.cards }
        // „Co wolisz?" to celowy stem pytania wyboru, nie karta.
        val choiceStems = setOf("Co wolisz?", "Would you rather?")
        val allPl = (classic + pdf).map { it.pl }.filter { it !in choiceStems }
        assertEquals("duble PL między taliami BiCard",
            allPl.size, allPl.toSet().size)
        val allEn = (classic + pdf).map { it.en }.filter { it !in choiceStems }
        assertEquals("duble EN między taliami BiCard",
            allEn.size, allEn.toSet().size)
    }

    @Test fun panelDecksHaveNoExactDuplicatesAcrossDecks() {
        val decks = listOf(
            TherapyBridge.decks.values.flatten(), NeverGame.cards,
            RoyalTruth.truthCards, RoyalTruth.dareCards, ChemiaGame.cards,
            TalkFlirtDare.talkCards, TalkFlirtDare.flirtCards,
            TalkFlirtDare.dareCards, FiveSenses.decks.values.flatten(),
            VelvetLattice.cards, DateCoupons.coupons.map { it.text },
            TendernessDice.dateIdeas
        )
        val all = decks.flatten()
        assertEquals(all.size, all.toSet().size)
    }

    @Test fun cardTextLengthsStayReadable() {
        val pdfLens = PdfGames112.games.flatMap { it.cards }.map { it.pl.length }
        assertTrue("karta PDF za krótka", pdfLens.all { it >= 40 })
        assertTrue("karta PDF za długa", pdfLens.all { it <= 260 })
        val catalogLens = CardCatalog.cards.map { it.text.length }
        assertTrue(catalogLens.all { it in 20..140 })
    }

    // --- Balans (stan audytu 129, progi zamiast sztywnych liczb) ---

    @Test fun catalogBalanceAcrossCategoriesAndMoods() {
        CardCategory.values().forEach { category ->
            assertEquals(36, CardCatalog.cards.count { it.category == category })
        }
        listOf(Mood.ROMANTIC, Mood.PLAYFUL, Mood.SPICY).forEach { mood ->
            assertEquals(48, CardCatalog.cards.count { it.mood == mood })
        }
        assertEquals(72, CardCatalog.cards.count { it.mood == Mood.MIXED })
        // Efekty planszowe tylko na niespodziankach, każdy co najmniej 4×.
        val effects = CardCatalog.cards.filter { it.effect != CardEffect.NONE }
        assertTrue(effects.all { it.category == CardCategory.SURPRISE })
        CardEffect.values().filter { it != CardEffect.NONE }.forEach { effect ->
            assertTrue("$effect", effects.count { it.effect == effect } >= 4)
        }
    }

    @Test fun libraryAndPdfIntensityBalance() {
        assertEquals(113, GameLibrary.games.size)
        Intensity.values().forEach { intensity ->
            assertTrue("$intensity",
                GameLibrary.games.count { it.intensity == intensity } >= 15)
        }
        assertEquals(70, PdfGames112.games.size)
        (1..3).forEach { level ->
            assertTrue("intensywność $level",
                PdfGames112.games.count { it.intensity == level } >= 10)
        }
        assertEquals(100, OnlineGameRegistry.games.size)
    }

    // --- PL/EN treści domenowych (naprawy 129) ---

    @Test fun playingCardFiguresFollowLanguage() {
        val jack = PlayingCard(Suit.SPADES, 11)
        val queen = PlayingCard(Suit.HEARTS, 12)
        assertEquals("W♠", jack.label)
        assertEquals("J♠", jack.label(english = true))
        assertEquals("D♥", queen.label)
        assertEquals("Q♥", queen.label(english = true))
        assertEquals("walet pik", DomainTranslations124.playingCardName(jack, false))
        assertEquals("jack of spades", DomainTranslations124.playingCardName(jack, true))
        assertEquals("queen of hearts", DomainTranslations124.playingCardName(queen, true))
        assertEquals("as karo",
            DomainTranslations124.playingCardName(PlayingCard(Suit.DIAMONDS, 14), false))
    }

    @Test fun pokerCategoriesTranslated() {
        PokerCategory.values().forEach { category ->
            val en = DomainTranslations124.pokerCategoryLabel(category, true)
            assertTrue(en.isNotBlank())
            assertNotEquals(category.label, en)
        }
        assertEquals("Full house",
            DomainTranslations124.pokerCategoryLabel(PokerCategory.FULL_HOUSE, true))
        assertEquals("Ful",
            DomainTranslations124.pokerCategoryLabel(PokerCategory.FULL_HOUSE, false))
    }

    @Test fun cardGameActionsTranslated() {
        assertEquals("Ala plays J♠ — MAKAO!",
            DomainTranslations124.cardGameActionText("Ala gra W♠ — MAKAO!", true))
        assertEquals("Bartek draws 3 cards",
            DomainTranslations124.cardGameActionText("Bartek dobiera 3 kart", true))
        assertEquals("Ala melds Q♥ K♥ A♥",
            DomainTranslations124.cardGameActionText("Ala melduje D♥ K♥ A♥", true))
        assertEquals("Ala kończy rundę!",
            DomainTranslations124.cardGameActionText("Ala kończy rundę!", false))
    }

    @Test fun statusTranslatesSpecialSquareAndCardTitle() {
        val card = CardCatalog.cards.first { it.id == "q1" }
        val enTitle = CatalogTranslations.english.getValue("q1").title
        assertEquals("Square 5. $enTitle",
            DomainTranslations124.statusText("Pole 5. ${card.title}", true))
        assertEquals("Special square. $enTitle",
            DomainTranslations124.statusText("Pole specjalne. ${card.title}", true))
        // Tytuł własnej karty użytkownika zostaje bez zmian.
        assertEquals("Square 5. Moja karta",
            DomainTranslations124.statusText("Pole 5. Moja karta", true))
    }

    @Test fun typographyTokensCoverUiSizes() {
        val scale = listOf(
            PrestigeDesign.TYPE_BODY_LARGE_SP, PrestigeDesign.TYPE_BODY_SP,
            PrestigeDesign.TYPE_BODY_MEDIUM_SP, PrestigeDesign.TYPE_BODY_SMALL_SP,
            PrestigeDesign.TYPE_CAPTION_SP, PrestigeDesign.TYPE_OVERLINE_SP
        )
        assertEquals(scale.sortedDescending(), scale)
        assertTrue(PrestigeDesign.TYPE_OVERLINE_SP >= 11f)
        assertTrue(PrestigeDesign.MIN_TOUCH_DP >= 48f)
    }
}
