package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Punkty 100-103: klasyki i talie Biblioteki jako pełne gry.
class ClassicGamesTest {
    private val names = listOf("Ala", "Bartek", "Celina", "Dawid")

    @Test fun truthOrDareFlowHeartsSkipAndWinner() {
        var s = TruthOrDareSession(names)
        assertNull(s.currentCard)
        s = s.choose(TruthDareChoice.TRUTH)
        assertTrue(s.currentCard!!.pl.isNotBlank() && s.currentCard!!.en.isNotBlank())
        s = s.complete()
        assertEquals(2, s.hearts[0]); assertEquals(1, s.done); assertEquals("Bartek", s.activePlayer)
        s = s.choose(TruthDareChoice.DARE).skip()
        assertEquals(1, s.skipped); assertEquals(0, s.hearts[1])
        assertEquals("Ala", s.winner)
        assertTrue(TruthOrDareGame.truths.size >= 12 && TruthOrDareGame.dares.size >= 12)
    }

    @Test fun bottleNeverPointsAtSpinner() {
        var s = BottleSession(names)
        for (seed in 0L..50L) {
            val spun = s.spin(seed)
            assertNotEquals(spun.spinner % names.size, spun.target)
        }
        s = s.spin(7).complete()
        assertEquals(1, s.hearts.sum()); assertNull(s.target)
    }

    @Test fun charadesTimerGuessAndPass() {
        var s = CharadesSession(names).startRound(60)
        assertTrue(s.running)
        s = s.tick(); assertEquals(59, s.secondsLeft)
        s = s.guessedIt()
        assertEquals(2, s.hearts[0]); assertEquals(1, s.guessed)
        s = s.pass(); assertEquals(1, s.passed)
        var t = CharadesSession(names).startRound(15)
        repeat(15) { t = t.tick() }
        assertEquals(0, t.secondsLeft); assertTrue(!t.running)
        assertTrue(CharadesGame.prompts.size >= 24)
    }

    @Test fun coupleQuizAndRatherMatchPercent() {
        var q = ChoiceMatchSession(CoupleQuizGame.questions)
        q = q.answer(0, true).answer(1, true)
        assertEquals(true, q.matched)
        q = q.next().answer(0, true).answer(1, false).next()
        assertEquals(50, q.matchPercent); assertEquals(2, q.rounds)
        var r = ChoiceMatchSession(WouldYouRatherGame.questions)
        r = r.skip(); assertEquals(0, r.rounds)
        assertTrue(CoupleQuizGame.questions.size >= 12)
        assertTrue(WouldYouRatherGame.questions.size >= 12)
    }

    @Test fun twoTruthsGuessScoring() {
        var s = TwoTruthsSession(names)
        val lie = s.current.lieIndex
        s = s.guess(lie)
        assertEquals(1, s.correct); assertEquals(2, s.hearts.sum())
        s = s.next(); assertEquals(1, s.roundsPlayed)
        val wrong = (s.current.lieIndex + 1) % 3
        s = s.guess(wrong); assertEquals(1, s.correct)
    }

    @Test fun wordDuetChainRules() {
        var s = WordDuetSession(names)
        s = s.play("miłość"); assertEquals(2, s.hearts[0])
        val before = s
        s = s.play("dom") // ma zaczynać się na ć
        assertEquals(before.turn, s.turn); assertEquals(1, s.rejected)
        s = s.play("ćma"); assertEquals(1, s.hearts[1])
        s = s.play("ćma"); assertEquals(2, s.rejected) // powtórka / zła litera
        s = s.pass(); assertEquals("Dawid", s.activePlayer)
    }

    @Test fun libraryDecksCoverPreviouslyDescribedOnlyGames() {
        val expected = setOf("wspomnienia", "hygge", "listy", "duet-slow", "mgla",
            "pytanie-dnia", "wdziecznosc", "apteczka", "ruletka", "czekolada",
            "masaz", "role", "siedem")
        assertEquals(expected, LibraryDecks.playableIds)
        LibraryDecks.decks.values.forEach { deck ->
            assertTrue(deck.size >= 6)
            deck.forEach { assertTrue(it.pl.isNotBlank() && it.en.isNotBlank()) }
        }
        var s = LibraryDeckSession("masaz", names)
        s = s.complete(); assertEquals(1, s.hearts[0])
        s = s.skip(); assertEquals(1, s.skipped)
    }

    @Test fun everyLibraryEntryIsPlayableOrHasOwnGame() {
        // Każda pozycja Biblioteki: talia, klasyk albo istniejąca gra panelowa.
        val ownGame = setOf("randka-52", "kupony", "rozmawiaj-flirtuj", "prawda-wyzwanie",
            "nigdy", "kolo", "podroz", "chinczyk", "kosci", "butelka", "scrabble",
            "chemia", "most", "protokol", "granice", "zmysly", "aksamitna", "poker",
            "oczko", "wojna", "makao", "remik", "royal-ekipa", "filtr-granic",
            "dziennik-wdziecznosci", "wieczor-15", "kalambury", "quiz-par",
            "co-wolisz", "dwie-prawdy")
        GameLibrary.games.forEach { g ->
            assertTrue("brak gry dla ${g.id}", g.id in LibraryDecks.playableIds || g.id in ownGame ||
                (g.id.startsWith("pdf-") && PdfGames112.byId(g.id.removePrefix("pdf-")) != null))
        }
        assertEquals(113, GameLibrary.games.size)
    }

    @Test fun onlineRegistryHas100GamesIncludingClassics() {
        val ids = OnlineGameRegistry.games.map { it.id }
        assertEquals(100, ids.size); assertEquals(ids.size, ids.toSet().size)
        listOf("truth_or_dare", "bottle", "charades", "couple_quiz",
            "would_you_rather", "two_truths", "word_duet", "library_decks")
            .forEach { assertTrue(it in ids) }
    }

    // Punkt 110: głębokość talii, unikalność, kompletność PL/EN, balans.
    private fun assertDeck(cards: List<BiCard>, expected: Int, name: String) {
        assertEquals("$name: liczba kart", expected, cards.size)
        assertEquals("$name: duplikaty PL", cards.size, cards.map { it.pl }.toSet().size)
        assertEquals("$name: duplikaty EN", cards.size, cards.map { it.en }.toSet().size)
        cards.forEach { c ->
            assertTrue("$name: pusta karta", c.pl.isNotBlank() && c.en.isNotBlank())
            assertNotEquals("$name: PL == EN", c.pl, c.en)
        }
    }

    @Test fun point123EveryDeckHasAtLeast36Cards() {
        assertDeck(TruthOrDareGame.truths, 36, "prawdy")
        assertDeck(TruthOrDareGame.dares, 36, "wyzwania")
        assertDeck(BottleGame.tasks, 36, "butelka")
        assertDeck(CharadesGame.prompts, 48, "kalambury")
        LibraryDecks.decks.forEach { (id, deck) -> assertDeck(deck, 36, "biblioteka/$id") }
        assertEquals(13, LibraryDecks.decks.size)
        // Balans talii parzystych: żadna strona wyboru nie jest uboższa.
        assertEquals(TruthOrDareGame.truths.size, TruthOrDareGame.dares.size)
        assertEquals(CoupleQuizGame.questions.size, WouldYouRatherGame.questions.size)
    }

    @Test fun point123ChoiceDecksCompleteAndUnique() {
        listOf("quiz" to CoupleQuizGame.questions, "co-wolisz" to WouldYouRatherGame.questions)
            .forEach { (name, questions) ->
                assertEquals("$name: liczba pytań", 36, questions.size)
                val pairs = questions.map { it.a.pl to it.b.pl }
                assertEquals("$name: duplikaty par", pairs.size, pairs.toSet().size)
                questions.forEach { q ->
                    listOf(q.question, q.a, q.b).forEach { c ->
                        assertTrue("$name: pusta karta", c.pl.isNotBlank() && c.en.isNotBlank())
                        assertNotEquals("$name: PL == EN", c.pl, c.en)
                    }
                    assertNotEquals("$name: A == B", q.a.pl, q.b.pl)
                    assertNotEquals("$name: A == B EN", q.a.en, q.b.en)
                }
            }
    }

    @Test fun point123TwoTruthsBalancedLiePositions() {
        assertEquals(36, TwoTruthsGame.rounds.size)
        val statements = TwoTruthsGame.rounds.flatMap { it.statements }
        assertDeck(statements, 108, "dwie-prawdy")
        // Pozycja kłamstwa zbilansowana: po 12 rund na indeks 0/1/2 (punkt 123).
        (0..2).forEach { idx ->
            assertEquals("lieIndex=$idx", 12, TwoTruthsGame.rounds.count { it.lieIndex == idx })
        }
    }

    @Test fun point110TouchCardsRequireConsent() {
        val touch = (TruthOrDareGame.dares + LibraryDecks.decks.getValue("masaz"))
            .filter { it.pl.lowercase().contains("masaż") }
        assertTrue(touch.isNotEmpty())
        touch.forEach { c ->
            val pl = c.pl.lowercase()
            assertTrue("brak zgody: ${c.pl}",
                pl.contains("zgadz") || pl.contains("zgod") || pl.contains("stop") ||
                    pl.contains("wybierz") ||
                    pl.contains("muzykę") || pl.contains("przerwa") || pl.contains("napięcie") ||
                    pl.contains("pyta") || pl.contains("zamiana") || pl.contains("zaplanuj") ||
                    pl.contains("chcecie"))
        }
    }

    @Test fun brandCorrection() {
        assertEquals("Gra dla Par", MaisonBrand.APP_TRADE_NAME)
        assertEquals("THE DATING GAME", MaisonBrand.DATING_GAME_NAME)
        assertEquals("CÉLESTE", MaisonBrand.BOT_NAME)
    }
}
