package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Punkt 62: tokeny Prestige — kontrast WCAG AA i kompletność systemu. */
class PrestigeDesignTest {

    @Test fun everyTextPairMeetsWcagAa() {
        PrestigeDesign.TEXT_PAIRS.forEach { (foreground, background) ->
            assertTrue(
                "kontrast ${PrestigeDesign.contrastRatio(foreground, background)}",
                PrestigeDesign.meetsAa(foreground, background)
            )
        }
    }

    @Test fun contrastRatioIsSymmetricAndBounded() {
        val ratio = PrestigeDesign.contrastRatio(PrestigeDesign.IVORY, PrestigeDesign.BACKGROUND)
        assertEquals(ratio, PrestigeDesign.contrastRatio(PrestigeDesign.BACKGROUND, PrestigeDesign.IVORY), 0.0001)
        assertTrue(ratio in 1.0..21.0)
        assertEquals(1.0, PrestigeDesign.contrastRatio(PrestigeDesign.GOLD, PrestigeDesign.GOLD), 0.0001)
    }

    @Test fun goldButtonTextIsReadable() {
        assertTrue(PrestigeDesign.contrastRatio(PrestigeDesign.ON_GOLD, PrestigeDesign.GOLD) >= 7.0)
        assertTrue(PrestigeDesign.meetsAa(PrestigeDesign.BUTTON_SECONDARY_TEXT, PrestigeDesign.SURFACE))
        assertTrue(PrestigeDesign.meetsAa(PrestigeDesign.BUTTON_GHOST_TEXT, PrestigeDesign.SURFACE))
        assertTrue(
            PrestigeDesign.meetsAa(
                PrestigeDesign.BUTTON_PRIMARY_DISABLED_TEXT,
                PrestigeDesign.BUTTON_PRIMARY_DISABLED_BG
            )
        )
    }

    @Test fun colorTokensAreCompleteOpaqueAndUnique() {
        assertEquals(35, PrestigeDesign.COLOR_TOKENS.size)
        assertEquals(
            PrestigeDesign.COLOR_TOKENS.size,
            PrestigeDesign.COLOR_TOKENS.values.toSet().size
        )
        PrestigeDesign.COLOR_TOKENS.values.forEach { argb ->
            assertEquals(0xFFL, (argb shr 24) and 0xFF)
        }
        assertEquals(8, PrestigeDesign.WHEEL.size)
        assertEquals(8, PrestigeDesign.WHEEL.toSet().size)
    }

    @Test fun typographyScaleDescendsWithReadableMinimum() {
        val scale = listOf(
            PrestigeDesign.TYPE_DISPLAY_SP, PrestigeDesign.TYPE_HEADLINE_SP,
            PrestigeDesign.TYPE_TITLE_SP, PrestigeDesign.TYPE_BODY_LARGE_SP,
            PrestigeDesign.TYPE_BODY_SP, PrestigeDesign.TYPE_BODY_MEDIUM_SP,
            PrestigeDesign.TYPE_BODY_SMALL_SP, PrestigeDesign.TYPE_CAPTION_SP,
            PrestigeDesign.TYPE_OVERLINE_SP
        )
        assertEquals(scale.sortedDescending(), scale)
        assertTrue(scale.last() >= 11f)
        assertTrue(PrestigeDesign.TRACKING_OVERLINE_SP > PrestigeDesign.TRACKING_HEADLINE_SP)
        assertTrue(PrestigeDesign.LINE_HEIGHT_BODY >= 1.4f)
    }

    @Test fun spacingFollowsEightPointGridAndTouchTarget() {
        PrestigeDesign.SPACING_SCALE_DP.forEach { step ->
            assertEquals(0f, step % 4f, 0.001f)
        }
        assertEquals(PrestigeDesign.SPACING_SCALE_DP.sorted(), PrestigeDesign.SPACING_SCALE_DP)
        assertTrue(PrestigeDesign.MIN_TOUCH_DP >= 48f)
        assertTrue(PrestigeDesign.PANEL_PADDING_DP >= PrestigeDesign.SPACE_UNIT_DP * 2)
    }

    @Test fun radiiAndElevationAreOrdered() {
        assertTrue(PrestigeDesign.RADIUS_PANEL_DP > PrestigeDesign.RADIUS_CARD_DP)
        assertTrue(PrestigeDesign.RADIUS_CARD_DP > PrestigeDesign.RADIUS_CONTROL_DP)
        assertTrue(PrestigeDesign.RADIUS_CONTROL_DP > PrestigeDesign.RADIUS_TILE_DP)
        assertTrue(PrestigeDesign.ELEVATION_RAISED_DP > PrestigeDesign.ELEVATION_PANEL_DP)
        assertEquals(1f, PrestigeDesign.HAIRLINE_DP, 0.001f)
    }

    @Test fun buttonChipFieldAndProgressStatesAreDistinct() {
        val states = setOf(
            PrestigeDesign.BUTTON_PRIMARY_BG,
            PrestigeDesign.BUTTON_PRIMARY_DISABLED_BG,
            PrestigeDesign.CHIP_SELECTED_BG,
            PrestigeDesign.CHIP_UNSELECTED_BG,
            PrestigeDesign.PROGRESS_FILL,
            PrestigeDesign.PROGRESS_TRACK
        )
        // BUTTON_PRIMARY_BG i PROGRESS_FILL celowo dzielą GOLD.
        assertEquals(PrestigeDesign.BUTTON_PRIMARY_BG, PrestigeDesign.PROGRESS_FILL)
        assertEquals(5, states.size)
        assertTrue(PrestigeDesign.FIELD_BORDER_FOCUSED != PrestigeDesign.FIELD_BORDER)
        assertTrue(PrestigeDesign.meetsAa(PrestigeDesign.FIELD_LABEL, PrestigeDesign.SURFACE))
    }
}
