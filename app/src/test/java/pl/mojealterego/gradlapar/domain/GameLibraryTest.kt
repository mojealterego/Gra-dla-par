package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameLibraryTest {
    @Test fun catalogHas113UniqueGames() {
        assertEquals(113, GameLibrary.games.size)
        assertEquals(113, GameLibrary.games.map { it.id }.toSet().size)
        assertEquals(113, GameLibrary.games.map { it.title }.toSet().size)
    }
    @Test fun everyIntensityPresentAndContentComplete() {
        Intensity.values().forEach { level ->
            assertTrue(GameLibrary.games.any { it.intensity == level })
        }
        GameLibrary.games.forEach {
            assertTrue(it.description.isNotBlank()); assertTrue(it.mechanic.isNotBlank())
            assertTrue(it.minutes in 5..60)
        }
    }
    @Test fun filterRespectsIntensityAndMinutes() {
        val soft = GameLibrary.filter(Intensity.SOFT, 120)
        assertTrue(soft.all { it.intensity == Intensity.SOFT })
        val quick = GameLibrary.filter(Intensity.DISCOVERY, 5)
        assertTrue(quick.isNotEmpty()); assertTrue(quick.all { it.minutes <= 5 })
        assertTrue(GameLibrary.filter(Intensity.SOFT, 4).isEmpty())
    }
    @Test fun pickIsDeterministicAndHandlesNegativeSeed() {
        val a = GameLibrary.pick(7, Intensity.SPICY, 30)
        assertEquals(a, GameLibrary.pick(7, Intensity.SPICY, 30))
        assertTrue(GameLibrary.pick(-3, Intensity.SPICY, 30) != null)
    }
    @Test fun pickReturnsNullForEmptyPoolAndExclusions() {
        assertNull(GameLibrary.pick(1, Intensity.SOFT, 4))
        val all = GameLibrary.filter(Intensity.SOFT, 120).map { it.id }.toSet()
        assertNull(GameLibrary.pick(1, Intensity.SOFT, 120, all))
    }
    @Test fun sessionDrawsWithoutRepeatsThenRestarts() {
        var s = LibrarySession(Intensity.SOFT, 5)
        val pool = s.available.size
        val drawn = mutableSetOf<String>()
        repeat(pool) { s = s.draw(it.toLong()); drawn.add(s.currentId!!) }
        assertEquals(pool, drawn.size); assertEquals(pool, s.draws)
        s = s.draw(0); assertEquals(1, s.seenIds.size)
    }
    @Test fun sessionSettingsClampAndClearCurrent() {
        val s = LibrarySession().draw(1).withMinutes(999)
        assertEquals(120, s.maxMinutes); assertNull(s.currentId)
        assertEquals(5, LibrarySession().withMinutes(1).maxMinutes)
        assertEquals(Intensity.DISCOVERY, LibrarySession().withIntensity(Intensity.DISCOVERY).maxIntensity)
    }
    @Test fun favoritesToggleAndResetKeepsSettings() {
        var s = LibrarySession(Intensity.SPICY, 20).toggleFavorite("kosci")
        assertEquals(listOf("kosci"), s.favorites.map { it.id })
        s = s.toggleFavorite("kosci"); assertTrue(s.favorites.isEmpty())
        val r = s.draw(2).reset()
        assertEquals(Intensity.SPICY, r.maxIntensity); assertEquals(0, r.draws); assertNull(r.current)
    }

    @Test fun gamesFromLaterPointsPresent() {
        val ids = GameLibrary.games.map { it.id }.toSet()
        assertTrue(ids.containsAll(setOf("royal-ekipa", "filtr-granic",
            "dziennik-wdziecznosci", "wieczor-15", "granice", "zmysly", "kupony")))
        // Krótki wieczór soft mieści się w filtrze 15 minut.
        assertTrue(GameLibrary.filter(Intensity.SOFT, 15).any { it.id == "wieczor-15" })
    }
}
