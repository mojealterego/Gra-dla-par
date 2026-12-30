package pl.mojealterego.gradlapar.ui

import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Punkt 108: testy instrumented ekranu startowego i planszy głównej.
 * GameScreen renderowany wprost (publiczny composable) z GameViewModel
 * opartym o FakeGameRepository — bez zmiany kodu aplikacji.
 * Reduced-motion włączone w fake'u: splash statyczny, bez auto-zamknięcia.
 * Wymaga urządzenia/emulatora (connectedDebugAndroidTest).
 */
class GameScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun setGameScreen() {
        val viewModel = GameViewModel(FakeGameRepository())
        composeRule.setContent { GameScreen(viewModel) }
    }

    @Test
    fun splashRendersWithSemanticsAndTouchTarget() {
        setGameScreen()

        // Tytuł maison i podtytuł widoczne.
        composeRule.onNodeWithText("Gra dla Par").assertIsDisplayed()
        composeRule.onNodeWithText("Podróż we Dwoje • Gra dla par").assertIsDisplayed()

        // Punkt 129: monogram ma własny opis; wejście tylko przyciskiem
        // (klikane tło usunięte — nakładające się cele TalkBack).
        val described = composeRule.onAllNodesWithContentDescription(
            "Monogram Gra dla Par. Dotknij, aby odwrócić kartę."
        ).fetchSemanticsNodes()
        assertTrue("brak contentDescription splash", described.isNotEmpty())

        // Przycisk wejścia: cel dotykowy co najmniej 48 dp.
        composeRule.onNodeWithText("Wejdź")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
    }

    @Test
    fun enterButtonOpensMainBoard() {
        setGameScreen()

        composeRule.onNodeWithText("Wejdź").performClick()

        // Nagłówek planszy głównej i panel planów (plan domyślny Free).
        composeRule.onNodeWithText("Gra dla Par").assertIsDisplayed()
        composeRule.onNodeWithText("◆ GRA DLA PAR ◆").assertIsDisplayed()
        composeRule.onNodeWithText("Plany • Free", substring = true).assertExists()

        // Sekcja wyboru gry osiągalna przewijaniem listy paneli.
        composeRule.onNode(hasScrollAction())
            .performScrollToNode(hasText("Wybierz grę"))
        composeRule.onNodeWithText("Wybierz grę").assertIsDisplayed()
    }
}
