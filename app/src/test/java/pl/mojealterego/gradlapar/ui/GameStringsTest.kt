package pl.mojealterego.gradlapar.ui

import org.junit.Assert.*
import org.junit.Test

class GameStringsTest {
    @Test fun bothLanguagesCoverEveryKey() {
        val all = StringKey.values().toSet()
        assertEquals(all, GameStringsCatalog.polish.keys())
        assertEquals(all, GameStringsCatalog.english.keys())
    }

    @Test fun noBlankTranslations() {
        GameStringsCatalog.polish.allValues().forEach { assertTrue(it.isNotBlank()) }
        GameStringsCatalog.english.allValues().forEach { assertTrue(it.isNotBlank()) }
    }

    @Test fun englishActuallyDiffersFromPolish() {
        val differing = StringKey.values().count {
            GameStringsCatalog.polish[it] != GameStringsCatalog.english[it]
        }
        // Punkt 97: marka Gra dla Par identyczna PL/EN.
        assertTrue("Too few translated strings: $differing", differing >= StringKey.values().size - 4)
    }

    @Test fun catalogReturnsRequestedLanguage() {
        assertEquals(AppLanguage.PL, GameStringsCatalog.of(AppLanguage.PL).language)
        assertEquals(AppLanguage.EN, GameStringsCatalog.of(AppLanguage.EN).language)
        assertEquals("How to play", GameStringsCatalog.of(AppLanguage.EN)[StringKey.HOW_TO_PLAY])
        assertEquals("Jak grać", GameStringsCatalog.of(AppLanguage.PL)[StringKey.HOW_TO_PLAY])
    }

    @Test fun cardsPolishNoteExistsInBothLanguages() {
        // Punkt 58: katalog ma wersję EN (punkt 48), notatka to odzwierciedla.
        assertTrue(GameStringsCatalog.polish[StringKey.CARDS_POLISH_NOTE].contains("216"))
        assertTrue(GameStringsCatalog.english[StringKey.CARDS_POLISH_NOTE].contains("216"))
        assertTrue(GameStringsCatalog.english[StringKey.CARDS_POLISH_NOTE].contains("English"))
    }

    @Test fun panelHeadersAndRulesExistInBothLanguages() {
        // Punkt 58 (a6/a7): nagłówki paneli 45-53 i zasady nowych gier.
        val keys = listOf(
            StringKey.BOUNDARY_MAP, StringKey.BOUNDARY_FILTER, StringKey.FIVE_SENSES,
            StringKey.DATE_COUPONS, StringKey.GRATITUDE, StringKey.QUICK_EVENING,
            StringKey.EVENING_SUMMARY, StringKey.CARD_GAMES_RULE, StringKey.THERAPY_RULE,
            StringKey.NEVER_RULE, StringKey.ROYAL_RULE, StringKey.CHEMIA_RULE,
            StringKey.LIBRARY_RULE, StringKey.TALK_FLIRT_DARE_RULE, StringKey.DICE_RULE,
            StringKey.VELVET_RULE, StringKey.BOUNDARY_RULE, StringKey.SENSES_RULE,
            StringKey.COUPONS_RULE, StringKey.GRATITUDE_RULE, StringKey.QUICK_EVENING_RULE,
            StringKey.SUMMARY_RULE, StringKey.ONLINE_RULE, StringKey.GADGET_RULE,
            StringKey.DATING_RULE, StringKey.SAFE_CHAT_RULE
        )
        keys.forEach { key ->
            assertTrue(GameStringsCatalog.polish[key].isNotBlank())
            assertTrue(GameStringsCatalog.english[key].isNotBlank())
            assertNotEquals(GameStringsCatalog.polish[key], GameStringsCatalog.english[key])
        }
        assertTrue(GameStringsCatalog.english[StringKey.BOUNDARY_MAP].contains("Boundary"))
        assertTrue(GameStringsCatalog.english[StringKey.ONLINE_RULE].contains("100")) // punkt 124: rejestr 100 gier
        assertTrue(GameStringsCatalog.polish[StringKey.LIBRARY_RULE].contains("113")) // punkt 124: biblioteka 113 gier
    }

    // Punkt 69: napisy paneli (PanelText) kompletne w obu językach.
    @Test fun panelTextsCoverEveryKeyInBothLanguages() {
        val all = PanelText.values().toSet()
        assertEquals(all, GameStringsCatalog.polish.panelKeys())
        assertEquals(all, GameStringsCatalog.english.panelKeys())
        assertTrue("PanelText too small: ${all.size}", all.size >= 400)
    }

    @Test fun panelTextsNotBlankAndMostlyTranslated() {
        GameStringsCatalog.polish.allPanelValues().forEach { assertTrue(it.isNotBlank()) }
        GameStringsCatalog.english.allPanelValues().forEach { assertTrue(it.isNotBlank()) }
        val differing = PanelText.values().count {
            GameStringsCatalog.polish[it] != GameStringsCatalog.english[it]
        }
        // Punkt 97: nazwy marki/CÉLESTE identyczne PL/EN (7 tekstów).
        assertTrue("Too few translated panel texts: $differing", differing >= PanelText.values().size - 8)
    }

    @Test fun enumTitlesFollowLanguage() {
        val polish = GameStringsCatalog.of(AppLanguage.PL)
        val english = GameStringsCatalog.of(AppLanguage.EN)
        assertEquals("Podróż we Dwoje", polish.gameTitle(pl.mojealterego.gradlapar.domain.GameType.JOURNEY))
        assertEquals("Journey for Two", english.gameTitle(pl.mojealterego.gradlapar.domain.GameType.JOURNEY))
        assertEquals("Mixed", english.moodTitle(pl.mojealterego.gradlapar.domain.Mood.MIXED))
        assertEquals("Question", english.categoryLabel(pl.mojealterego.gradlapar.domain.CardCategory.QUESTION))
    }
}
