package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Punkt 93 AAA: testy tokenów premium (punkt 92) i feedbacku.
class PrestigePremiumTest {

    @Test fun premiumTextPairsMeetWcagAa() {
        PrestigePremium.TEXT_PAIRS.forEach { (fg, bg) ->
            assertTrue(
                "kontrast ${fg.toString(16)}/${bg.toString(16)}",
                PrestigeDesign.meetsAa(fg, bg)
            )
        }
    }

    @Test fun goldGradientUsesOnlyTokens() {
        val known = PrestigeDesign.COLOR_TOKENS.values.toSet() +
            PrestigePremium.COLOR_TOKENS.values.toSet()
        assertTrue(PrestigePremium.GOLD_GRADIENT.all { it in known })
        assertTrue(PrestigePremium.MAISON_GLOW.all { it in known })
        assertEquals(PrestigePremium.COLOR_TOKENS.size,
            PrestigePremium.COLOR_TOKENS.values.toSet().size)
    }

    @Test fun reducedMotionZeroesEveryDuration() {
        listOf(
            PrestigePremium.MOTION_PANEL_ENTER_MS, PrestigePremium.MOTION_CARD_FLIP_MS,
            PrestigePremium.MOTION_BUTTON_PRESS_MS, PrestigePremium.MOTION_PROGRESS_MS,
            PrestigePremium.MOTION_SHIMMER_MS, PrestigePremium.MOTION_SPLASH_FADE_MS
        ).forEach { assertEquals(0, PrestigePremium.durationMs(it, true)) }
        assertEquals(PrestigePremium.MOTION_CARD_FLIP_MS,
            PrestigePremium.durationMs(PrestigePremium.MOTION_CARD_FLIP_MS, false))
        assertEquals(1f, PrestigePremium.pressScale(true), 0f)
        assertTrue(PrestigePremium.pressScale(false) < 1f)
    }

    @Test fun splashIsSkippableWithoutForcedWait() {
        assertTrue(PrestigePremium.SPLASH_SKIPPABLE)
        assertEquals(0, PrestigePremium.SPLASH_FORCED_WAIT_MS)
        assertNull(PrestigePremium.splashAutoDismissMs(true)) // reduced: bez auto
        assertEquals(PrestigePremium.SPLASH_AUTO_DISMISS_MS,
            PrestigePremium.splashAutoDismissMs(false))
    }

    @Test fun noDarkPatternsAndTouchTargetsKept() {
        assertFalse(PrestigePremium.USES_STREAK_PRESSURE)
        assertFalse(PrestigePremium.USES_COUNTDOWN_PRESSURE)
        assertFalse(PrestigePremium.HIDES_EXIT_OR_NO)
        assertTrue(PrestigePremium.MIN_TOUCH_DP >= 48f)
    }

    @Test fun maisonTypographyAbovePrestigeScale() {
        assertTrue(PrestigePremium.TYPE_MAISON_DISPLAY_SP > PrestigeDesign.TYPE_DISPLAY_SP)
        assertTrue(PrestigePremium.TRACKING_MAISON_SP > PrestigeDesign.TRACKING_OVERLINE_SP)
    }

    @Test fun premiumFeedbackRespectsSwitchAndReducedMotion() {
        assertTrue(FeedbackPolicy.spec(FeedbackEvent.SPLASH_ENTER, false, false).isSilent)
        assertTrue(FeedbackPolicy.spec(FeedbackEvent.CARD_FLIP, false, false).isSilent)
        val reveal = FeedbackPolicy.spec(FeedbackEvent.MATCH_REVEAL, true, false)
        assertEquals(HapticKind.STRONG, reveal.haptic)
        val gentle = FeedbackPolicy.spec(FeedbackEvent.MATCH_REVEAL, true, true)
        assertEquals(HapticKind.LIGHT, gentle.haptic)
        assertTrue(gentle.toneDurationMs <= 120)
        assertEquals(HapticKind.LIGHT,
            FeedbackPolicy.spec(FeedbackEvent.CARD_FLIP, true, false).haptic)
    }
}
