package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class JourneyTilesTest {
    @Test fun journeyTileCategoriesCoverTilesTwoToTwentyNine() {
        // Plansza ma 30 pól: START (1), 28 pól kategorii (2..29) i META (30).
        assertEquals(28, GameEngine.journeyTileCategories.size)
    }

    @Test fun everyCategoryAppearsOnJourneyBoard() {
        CardCategory.values().forEach { category ->
            assertTrue(
                "Category $category missing on Journey board",
                GameEngine.journeyTileCategories.contains(category)
            )
        }
    }

    @Test fun landingOnEveryTileDrawsCardOfTileCategory() {
        for (tile in 1..28) {
            val state = GameState(journeyPositions = listOf(tile - 1, 0))
            val rolled = GameEngine.rollJourney(state, dice = 1, random = Random(42))
            assertEquals(tile, rolled.journeyPositions[0])
            assertNotNull("No card drawn on tile ${tile + 1}", rolled.activeCard)
            assertEquals(
                "Tile ${tile + 1} category mismatch",
                GameEngine.journeyTileCategories[tile - 1],
                rolled.activeCard!!.category
            )
        }
    }

    @Test fun reachingMetaFinishesWithoutCard() {
        val state = GameState(journeyPositions = listOf(28, 0))
        val rolled = GameEngine.rollJourney(state, dice = 1, random = Random(42))
        assertEquals(29, rolled.journeyPositions[0])
        assertTrue(rolled.finished)
        assertEquals(0, rolled.winnerPlayer)
        assertNull(rolled.activeCard)
    }
}
