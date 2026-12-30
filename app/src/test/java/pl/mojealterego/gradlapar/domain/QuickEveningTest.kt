package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuickEveningTest {

    @Test fun planHasThreeStepsTotallingFifteenMinutes() {
        val plan = QuickEvening.plan(20_000L, Mood.ROMANTIC)
        assertEquals(3, plan.steps.size)
        assertEquals(QuickEvening.TOTAL_MINUTES, plan.totalMinutes)
        assertEquals(listOf(3, 7, 5), plan.steps.map { it.minutes })
        assertTrue(plan.steps.all { it.title.isNotBlank() && it.text.isNotBlank() })
    }

    @Test fun planIsDeterministicPerDayAndMood() {
        assertEquals(QuickEvening.plan(20_001L, Mood.PLAYFUL),
            QuickEvening.plan(20_001L, Mood.PLAYFUL))
    }

    @Test fun gratitudeStepUsesDailyPrompt() {
        val plan = QuickEvening.plan(20_002L, Mood.MIXED)
        assertTrue(plan.steps[0].text.startsWith(GratitudeJournal.promptFor(20_002L)))
    }

    @Test fun cardStepRespectsMood() {
        val catalog = listOf(
            GameCard("a", "Romantyczna", "tekst", CardCategory.QUESTION, Mood.ROMANTIC),
            GameCard("b", "Gorąca", "tekst", CardCategory.QUESTION, Mood.SPICY),
            GameCard("c", "Mieszana", "tekst", CardCategory.QUESTION, Mood.MIXED)
        )
        repeat(20) { day ->
            val title = QuickEvening.plan(day.toLong(), Mood.ROMANTIC, catalog).steps[1].title
            assertFalse(title.contains("Gorąca"))
        }
    }

    @Test fun emptyCatalogStillGivesPlan() {
        val plan = QuickEvening.plan(20_003L, Mood.SPICY, emptyList())
        assertEquals(3, plan.steps.size)
        assertTrue(plan.steps[1].text.contains("pomińcie"))
    }

    @Test fun sessionProgressAndFinish() {
        var session = QuickEveningSession()
        assertEquals(0, session.currentIndex)
        session = session.complete(0).skip(1)
        assertEquals(2, session.currentIndex)
        assertFalse(session.finished)
        session = session.complete(2)
        assertTrue(session.finished)
        assertNull(session.currentIndex)
        assertEquals(3, session.resolved)
    }

    @Test fun sessionIgnoresInvalidAndRepeated() {
        val session = QuickEveningSession().complete(0)
        assertEquals(session, session.complete(0))
        assertEquals(session, session.skip(0))
        assertEquals(session, session.complete(5))
        assertEquals(session, session.skip(-1))
    }

    @Test fun resetClearsSession() {
        val session = QuickEveningSession().complete(0).skip(1).reset()
        assertEquals(QuickEveningSession(), session)
    }
}
