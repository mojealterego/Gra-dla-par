package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Punkt 124 (audyt): kompletność EN treści domenowych pokazywanych w UI. */
class DomainTranslations124Test {

    private fun hasPolishDiacritics(text: String): Boolean =
        text.any { it in "ąćęłńóśźżĄĆĘŁŃÓŚŹŻ" }

    @Test
    fun libraryAndOnlineTitlesComplete() {
        assertEquals(113, GameLibrary.games.size)
        assertEquals(GameLibrary.games.size, DomainTranslations124.libraryEn.size)
        GameLibrary.games.forEach { game ->
            val title = DomainTranslations124.libraryTitle(game, english = true)
            val desc = DomainTranslations124.libraryDescription(game, english = true)
            assertTrue(game.id, title.isNotBlank() && desc.isNotBlank())
            assertFalse(game.id + " title PL: " + title, hasPolishDiacritics(title))
            assertFalse(game.id + " desc PL: " + desc, hasPolishDiacritics(desc))
            assertEquals(game.title, DomainTranslations124.libraryTitle(game, english = false))
        }
        assertEquals(100, OnlineGameRegistry.games.size)
        assertEquals(OnlineGameRegistry.games.size, DomainTranslations124.onlineTitleEn.size)
        OnlineGameRegistry.games.forEach { game ->
            val title = DomainTranslations124.onlineTitle(game, english = true)
            assertTrue(game.id, title.isNotBlank())
            assertFalse(game.id + " online PL: " + title, hasPolishDiacritics(title))
        }
        Intensity.values().forEach {
            assertFalse(hasPolishDiacritics(DomainTranslations124.intensityLabel(it, true)))
        }
        GameLibrary.games.map { it.mechanic }.distinct().forEach { mechanic ->
            assertFalse(
                mechanic,
                hasPolishDiacritics(DomainTranslations124.mechanicLabel(mechanic, true))
            )
        }
    }

    @Test
    fun achievementsComplete() {
        val achievements = Achievements.evaluate(emptyList())
        assertEquals(achievements.size, DomainTranslations124.achievementEn.size)
        achievements.forEach { achievement ->
            val title = DomainTranslations124.achievementTitle(achievement, english = true)
            val desc = DomainTranslations124.achievementDescription(achievement, english = true)
            assertTrue(achievement.id, title.isNotBlank() && desc.isNotBlank())
            assertFalse(achievement.id, hasPolishDiacritics(title + desc))
        }
    }

    @Test
    fun panelDecksComplete() {
        TherapyDeck.values().forEach { deck ->
            assertEquals(
                TherapyBridge.cards(deck).size,
                DomainTranslations124.therapyCardsEn.getValue(deck).size
            )
            DomainTranslations124.therapyCardsEn.getValue(deck).forEach {
                assertTrue(it.isNotBlank() && !hasPolishDiacritics(it))
            }
            assertFalse(hasPolishDiacritics(
                DomainTranslations124.therapyDeckTitle(deck, english = true)))
        }
        assertEquals(NeverGame.cards.size, DomainTranslations124.neverCardsEn.size)
        TalkDeck.values().forEach { deck ->
            assertEquals(
                TalkFlirtDare.cards(deck).size,
                DomainTranslations124.talkCardsEn.getValue(deck).size
            )
        }
        assertEquals(VelvetLattice.cards.size, DomainTranslations124.velvetCardsEn.size)
        assertEquals(TendernessDice.actions.size, DomainTranslations124.diceActionsEn.size)
        assertEquals(TendernessDice.focuses.size, DomainTranslations124.diceFocusesEn.size)
        assertEquals(TendernessDice.dateIdeas.size, DomainTranslations124.diceDateIdeasEn.size)
        val combo = TendernessDice.roll(7)
        assertFalse(hasPolishDiacritics(DomainTranslations124.diceComboText(combo, true)))
        assertEquals(combo.text, DomainTranslations124.diceComboText(combo, false))
        assertFalse(hasPolishDiacritics(DomainTranslations124.diceDateIdea(3, true)))
    }

    @Test
    fun prizesProtocolAndLabels() {
        assertEquals(GameEngine.finalPrizes.size, DomainTranslations124.finalPrizesEn.size)
        GameEngine.finalPrizes.forEach { prize ->
            assertFalse(hasPolishDiacritics(DomainTranslations124.finalPrize(prize, true)))
            assertEquals(prize, DomainTranslations124.finalPrize(prize, false))
        }
        assertEquals(15, DomainTranslations124.protocolStepEn.size)
        assertEquals("Warm-up", DomainTranslations124.eveningStepTitle("Rozgrzewka", true))
        CardCategory.values().forEach {
            assertFalse(hasPolishDiacritics(DomainTranslations124.categoryLabel(it, true)))
        }
        // Etykiety datingu mają obie wersje (wcześniej tylko EN).
        assertEquals("Kawa", DomainTranslations124.datingGoalLabel(DatingGoal.COFFEE, false))
        assertEquals("Coffee", DomainTranslations124.datingGoalLabel(DatingGoal.COFFEE, true))
        assertEquals("U mnie", DomainTranslations124.intimatePlaceLabel(
            IntimatePlace.AT_MY_PLACE, false))
        assertEquals("Hotel", DomainTranslations124.intimatePlaceLabel(
            IntimatePlace.HOTEL, true))
    }

    @Test
    fun statusTemplates() {
        val cases = mapOf(
            "Wybierz grę i rozpocznij wieczór." to "Choose a game and start the evening.",
            "Zaczyna Ona. Powodzenia!" to "Ona starts. Good luck!",
            "Teraz gra On." to "Now On plays.",
            "Bonusowy rzut! Ona rzuca ponownie." to "Bonus roll! Ona rolls again.",
            "Sesja zakończona. Wygrywa Ona!" to "Session over. Ona wins!",
            "Faza 2: Mapa przyjemności" to "Phase 2: Map of pleasure",
            "Wybrano: Koło Namiętności" to "Selected: Wheel of Passion",
            "Koło Namiętności: GORĄCE! • Ona" to "Wheel of Passion: HOT! • Ona",
            "Pole 7. Wspomnienie" to "Square 7. A Memory" // punkt 129: tytuł karty też EN
        )
        cases.forEach { (pl, en) ->
            assertEquals(pl, en, DomainTranslations124.statusText(pl, english = true))
            assertEquals(pl, DomainTranslations124.statusText(pl, english = false))
        }
        // Nieznany status wraca bez zmian, nigdy pusty.
        assertEquals("Coś nowego", DomainTranslations124.statusText("Coś nowego", true))
    }
}
