package pl.mojealterego.gradlapar.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import pl.mojealterego.gradlapar.domain.Entitlements
import pl.mojealterego.gradlapar.domain.Feature
import pl.mojealterego.gradlapar.domain.GateResult
import pl.mojealterego.gradlapar.domain.Plan

/**
 * Punkt 108: harnessy na publicznych komponentach Prestige
 * (PlansScreen, LockedFeatureCard). Punkt 147 usunął atrapę reklam
 * (baner/kartę zgody placeholdera) — prawdziwy AdMob testuje się
 * na urządzeniu z kontem właściciela.
 * Sprawdzamy semantykę/contentDescription, nagłówki TalkBacka,
 * cele dotykowe >= 48 dp i callbacki przycisków.
 * Wymaga urządzenia/emulatora (connectedDebugAndroidTest).
 */
class PrestigeComponentsUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun setHarness(content: @Composable () -> Unit) {
        composeRule.setContent { MaterialTheme { content() } }
    }

    /** Wszystkie klikalne węzły harnessu mają wysokość co najmniej 48 dp. */
    private fun assertAllClickablesAtLeast48dp() {
        val nodes = composeRule.onAllNodes(hasClickAction()).fetchSemanticsNodes()
        assertTrue("brak klikalnych węzłów", nodes.isNotEmpty())
        val minPx = with(composeRule.density) { 48.dp.toPx() }
        nodes.forEach { node ->
            val height = node.boundsInRoot.height
            assertTrue(
                "cel dotykowy ${height}px < 48dp (${minPx}px): ${node.config}",
                height >= minPx - 0.5f
            )
        }
    }

    // --- PlansScreen ---

    @Test
    fun plansScreenRendersHeadingCardsAndTouchTargets() {
        setHarness {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                PlansScreen(
                    language = AppLanguage.PL,
                    entitlements = Entitlements(plan = Plan.FREE),
                    onChoosePlan = {},
                    onRestorePurchases = {},
                    onBack = {},
                    mockBilling = true
                )
            }
        }

        // Nagłówek ekranu jako heading dla TalkBacka (tekst uppercase).
        composeRule.onNode(isHeading() and hasText("PLANY")).assertIsDisplayed()
        composeRule.onNodeWithText("Twój plan").assertExists()

        // Karta planu Free opisana jako całość przez contentDescription.
        composeRule.onNodeWithContentDescription(
            "Free. 0 zł — na zawsze", substring = true
        ).assertExists()

        // Przyciski na dole ekranu osiągalne i >= 48 dp.
        composeRule.onNodeWithText("Przywróć zakupy")
            .performScrollTo()
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithText("Wróć do gry")
            .performScrollTo()
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)

        assertAllClickablesAtLeast48dp()
    }

    @Test
    fun plansScreenChooseAndBackCallbacks() {
        var chosen: Plan? = null
        var backed = false
        setHarness {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                PlansScreen(
                    language = AppLanguage.PL,
                    entitlements = Entitlements(plan = Plan.FREE),
                    onChoosePlan = { chosen = it },
                    onRestorePurchases = {},
                    onBack = { backed = true }
                )
            }
        }

        composeRule.onNodeWithText("Wybieram Basic")
            .performScrollTo()
            .performClick()
        assertEquals(Plan.BASIC, chosen)

        composeRule.onNodeWithText("Wróć do gry")
            .performScrollTo()
            .performClick()
        assertTrue(backed)
    }

    // --- LockedFeatureCard ---

    @Test
    fun lockedFeatureCardSemanticsAndCallbacks() {
        var sawPlans = false
        var backed = false
        val locked = GateResult.Locked(
            feature = Feature.ONLINE_CAMERA,
            requiredPlan = Plan.PRO,
            currentPlan = Plan.FREE,
            rewardedUnlockAvailable = false
        )
        setHarness {
            LockedFeatureCard(
                language = AppLanguage.PL,
                locked = locked,
                onSeePlans = { sawPlans = true },
                onRewardedUnlock = null,
                onBack = { backed = true }
            )
        }

        val message = PlanStrings.lockedMessage(Feature.ONLINE_CAMERA, Plan.PRO, AppLanguage.PL)
        composeRule.onNodeWithContentDescription(message).assertExists()
        composeRule.onNode(
            isHeading() and hasText(PlanStrings.featureName(Feature.ONLINE_CAMERA, AppLanguage.PL))
        ).assertIsDisplayed()

        composeRule.onNodeWithText("Plany")
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        assertTrue(sawPlans)

        composeRule.onNodeWithText("Wróć do gry")
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        assertTrue(backed)

        assertAllClickablesAtLeast48dp()
    }

}
