package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

class EveningPlanTest {
    private fun entry(id: String, game: GameType, completedAt: Long) = GameHistoryEntry(
        sessionId = id,
        selectedGame = game,
        playerOneName = "Ona",
        playerTwoName = "On",
        playerOneHearts = 0,
        playerTwoHearts = 0,
        winnerPlayer = 0,
        finalPrize = null,
        completedAtEpochMillis = completedAt
    )

    @Test fun sameInputsGiveSamePlan() {
        val history = listOf(entry("a", GameType.WHEEL, 100L))
        val first = EveningPlanGenerator.generate(20_000L, Mood.ROMANTIC, history)
        val second = EveningPlanGenerator.generate(20_000L, Mood.ROMANTIC, history)
        assertEquals(first, second)
        assertEquals(20_000L, first.epochDay)
        assertEquals(Mood.ROMANTIC, first.mood)
    }

    @Test fun differentDaysGiveDifferentPlans() {
        val plans = (20_000L..20_013L).map { EveningPlanGenerator.generate(it, Mood.MIXED, emptyList()) }
        assertTrue(plans.distinct().size > 1)
    }

    @Test fun emptyHistoryStillProducesThreeDistinctSteps() {
        val plan = EveningPlanGenerator.generate(20_000L, Mood.MIXED, emptyList())
        assertEquals(3, plan.steps.size)
        assertEquals(listOf("Rozgrzewka", "Główna gra", "Finał wieczoru"), plan.steps.map { it.title })
        assertEquals(3, plan.steps.map { it.game }.distinct().size)
        val cardIds = plan.steps.mapNotNull { it.card?.id }
        assertEquals(cardIds.size, cardIds.distinct().size)
    }

    @Test fun everyMoodRespectsCardMoodRule() {
        for (mood in Mood.values()) {
            val plan = EveningPlanGenerator.generate(20_001L, mood, emptyList())
            assertEquals(3, plan.steps.size)
            for (step in plan.steps) {
                val card = step.card ?: continue
                assertTrue(
                    "$mood / ${card.id}",
                    mood == Mood.MIXED || card.mood == Mood.MIXED || card.mood == mood
                )
            }
        }
    }

    @Test fun avoidsRecentlyPlayedModesWhenPossible() {
        val history = listOf(
            entry("a", GameType.JOURNEY, 300L),
            entry("b", GameType.WHEEL, 200L),
            entry("c", GameType.JOURNEY, 100L)
        )
        val plan = EveningPlanGenerator.generate(20_002L, Mood.MIXED, history)
        assertTrue(plan.steps.none { it.game == GameType.JOURNEY || it.game == GameType.WHEEL })
    }

    @Test fun fallsBackToAllModesWhenTooManyRecent() {
        val history = listOf(
            entry("a", GameType.JOURNEY, 300L),
            entry("b", GameType.WHEEL, 200L),
            entry("c", GameType.PROTOCOL, 100L)
        )
        val plan = EveningPlanGenerator.generate(20_003L, Mood.MIXED, history)
        assertEquals(3, plan.steps.map { it.game }.distinct().size)
    }

    @Test fun emptyCatalogGivesStepsWithoutCards() {
        val plan = EveningPlanGenerator.generate(20_004L, Mood.PLAYFUL, emptyList(), catalog = emptyList())
        assertEquals(3, plan.steps.size)
        assertTrue(plan.steps.all { it.card == null })
    }

    @Test fun tinyCatalogNeverRepeatsCard() {
        val only = listOf(CardCatalog.cards.first())
        val plan = EveningPlanGenerator.generate(20_005L, Mood.MIXED, emptyList(), catalog = only)
        val cardIds = plan.steps.mapNotNull { it.card?.id }
        assertEquals(cardIds.size, cardIds.distinct().size)
        assertTrue(cardIds.size <= 1)
    }
}
