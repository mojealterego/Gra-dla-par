package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

class AchievementsTest {
    private fun entry(
        id: String,
        game: GameType = GameType.JOURNEY,
        winner: Int = 0,
        heartsOne: Int = 0,
        heartsTwo: Int = 0,
        prize: String? = null,
        completedAt: Long = 0L
    ) = GameHistoryEntry(
        sessionId = id,
        selectedGame = game,
        playerOneName = "Ona",
        playerTwoName = "On",
        playerOneHearts = heartsOne,
        playerTwoHearts = heartsTwo,
        winnerPlayer = winner,
        finalPrize = prize,
        completedAtEpochMillis = completedAt
    )

    private fun byId(history: List<GameHistoryEntry>, id: String) =
        Achievements.evaluate(history).first { it.id == id }

    @Test fun emptyHistoryUnlocksNothing() {
        val all = Achievements.evaluate(emptyList())
        assertEquals(29, all.size) // +2 online (114)
        assertTrue(all.none { it.unlocked })
        assertTrue(all.all { it.progressCurrent == 0 })
        assertEquals(0, Achievements.unlockedCount(emptyList()))
        assertEquals(0, Achievements.longestWinStreak(emptyList()))
    }

    @Test fun achievementIdsAreUniqueAndProgressIsCapped() {
        val history = (1..30).map { entry("s$it", heartsOne = 20, completedAt = it.toLong()) }
        val all = Achievements.evaluate(history)
        assertEquals(all.size, all.map { it.id }.distinct().size)
        assertTrue(all.all { it.progressCurrent in 0..it.progressTarget })
        assertTrue(all.all { it.progressFraction in 0f..1f })
        assertTrue(byId(history, "sessions_25").unlocked)
        assertEquals(25, byId(history, "sessions_25").progressCurrent)
        assertEquals(1f, byId(history, "sessions_25").progressFraction, 0.001f)
    }

    @Test fun sessionThresholdsUnlockExactlyAtTarget() {
        val four = (1..4).map { entry("s$it", completedAt = it.toLong()) }
        assertTrue(byId(four, "first_session").unlocked)
        assertFalse(byId(four, "sessions_5").unlocked)
        assertEquals(4, byId(four, "sessions_5").progressCurrent)
        val five = four + entry("s5", completedAt = 5L)
        assertTrue(byId(five, "sessions_5").unlocked)
        assertFalse(byId(five, "sessions_10").unlocked)
        val ten = (1..10).map { entry("t$it", completedAt = it.toLong()) }
        assertTrue(byId(ten, "sessions_10").unlocked)
        assertFalse(byId(ten, "sessions_25").unlocked)
    }

    @Test fun allModesRequiresEveryGameType() {
        val fourModes = GameType.values().take(4).mapIndexed { i, game ->
            entry("m$i", game = game, completedAt = i.toLong())
        }
        assertFalse(byId(fourModes, "all_modes").unlocked)
        assertEquals(4, byId(fourModes, "all_modes").progressCurrent)
        val allModes = GameType.values().mapIndexed { i, game ->
            entry("a$i", game = game, completedAt = i.toLong())
        }
        assertTrue(byId(allModes, "all_modes").unlocked)
        // Powtórki tego samego trybu nie zwiększają postępu.
        val repeated = (1..5).map { entry("r$it", game = GameType.WHEEL, completedAt = it.toLong()) }
        assertEquals(1, byId(repeated, "all_modes").progressCurrent)
    }

    @Test fun heartsThresholdsUseBothPlayersSum() {
        val just49 = listOf(entry("h1", heartsOne = 30, heartsTwo = 19))
        assertFalse(byId(just49, "hearts_50").unlocked)
        assertEquals(49, byId(just49, "hearts_50").progressCurrent)
        val exactly50 = listOf(entry("h2", heartsOne = 30, heartsTwo = 20))
        assertTrue(byId(exactly50, "hearts_50").unlocked)
        assertFalse(byId(exactly50, "hearts_100").unlocked)
        val many = listOf(
            entry("h3", heartsOne = 100, heartsTwo = 100),
            entry("h4", heartsOne = 25, heartsTwo = 25)
        )
        assertTrue(byId(many, "hearts_100").unlocked)
        assertTrue(byId(many, "hearts_250").unlocked)
    }

    @Test fun bothWinnersNeedsWinOnEachSide() {
        val onlyOne = listOf(entry("w1", winner = 0), entry("w2", winner = 0))
        assertFalse(byId(onlyOne, "both_winners").unlocked)
        assertEquals(1, byId(onlyOne, "both_winners").progressCurrent)
        val both = onlyOne + entry("w3", winner = 1)
        assertTrue(byId(both, "both_winners").unlocked)
        assertEquals(2, byId(both, "both_winners").progressCurrent)
    }

    @Test fun winStreakIsChronologicalAndBreaksOnOpponentWin() {
        // Kolejność na liście jest odwrotna do chronologii — liczy się czas.
        val shuffled = listOf(
            entry("c3", winner = 0, completedAt = 300L),
            entry("c1", winner = 0, completedAt = 100L),
            entry("c2", winner = 0, completedAt = 200L),
            entry("c4", winner = 1, completedAt = 400L),
            entry("c5", winner = 1, completedAt = 500L)
        )
        assertEquals(3, Achievements.longestWinStreak(shuffled))
        assertTrue(byId(shuffled, "streak_3").unlocked)
        assertFalse(byId(shuffled, "streak_5").unlocked)
        val five = (1..5).map { entry("f$it", winner = 1, completedAt = it.toLong()) }
        assertEquals(5, Achievements.longestWinStreak(five))
        assertTrue(byId(five, "streak_5").unlocked)
        val single = listOf(entry("only", winner = 0))
        assertEquals(1, Achievements.longestWinStreak(single))
    }

    @Test fun finalPrizeAchievementNeedsChosenPrize() {
        val noPrize = listOf(entry("p1", prize = null), entry("p2", prize = "  "))
        assertFalse(byId(noPrize, "final_prize").unlocked)
        val withPrize = noPrize + entry("p3", prize = "Śniadanie do łóżka")
        assertTrue(byId(withPrize, "final_prize").unlocked)
    }

    // Punkt 110: osiągnięcia klasyków i Biblioteki.
    private fun byId(classics: ClassicPlayStats, id: String) =
        Achievements.evaluate(emptyList(), classics).first { it.id == id }

    @Test fun oldAchievementIdsAndOrderUnchanged() {
        val ids = Achievements.evaluate(emptyList()).map { it.id }
        assertEquals(
            listOf("first_session", "sessions_5", "sessions_10", "sessions_25",
                "all_modes", "hearts_50", "hearts_100", "hearts_250", "both_winners",
                "streak_3", "streak_5", "final_prize"),
            ids.take(12))
        assertEquals(ids.size, ids.distinct().size)
    }

    @Test fun classicsAchievementsLockedWithoutStats() {
        val all = Achievements.evaluate(emptyList())
        val classicIds = all.map { it.id }.drop(12)
        // Punkt 110: 11 osiągnięć klasyków/Biblioteki, punkt 113: +4 PDF.
        assertEquals(17, classicIds.size) // +2 online (114)
        assertTrue(all.drop(12).none { it.unlocked })
        assertTrue(all.drop(12).all { it.progressCurrent == 0 })
    }

    @Test fun classicsThresholdsUnlockExactlyAtTarget() {
        val almost = ClassicPlayStats(
            truthOrDareRounds = 9, bottleSpins = 10, charadesGuessed = 10,
            quizMatches = 9, twoTruthsCorrect = 5, wordDuetWords = 20,
            libraryCardsDone = 49,
            classicGamesPlayed = ClassicPlayStats.CLASSIC_GAME_IDS - "word_duet",
            libraryDecksPlayed = LibraryDecks.decks.keys - "siedem"
        )
        assertTrue(byId(almost, "classics_first").unlocked)
        assertFalse(byId(almost, "classics_all").unlocked)
        assertEquals(6, byId(almost, "classics_all").progressCurrent)
        assertFalse(byId(almost, "truth_or_dare_10").unlocked)
        assertTrue(byId(almost, "bottle_10").unlocked)
        assertTrue(byId(almost, "charades_10").unlocked)
        assertFalse(byId(almost, "quiz_match_10").unlocked)
        assertTrue(byId(almost, "two_truths_5").unlocked)
        assertTrue(byId(almost, "word_duet_20").unlocked)
        assertTrue(byId(almost, "library_first").unlocked)
        assertFalse(byId(almost, "library_decks_all").unlocked)
        assertEquals(12, byId(almost, "library_decks_all").progressCurrent)
        assertEquals(13, byId(almost, "library_decks_all").progressTarget)
        assertFalse(byId(almost, "library_cards_50").unlocked)

        val full = almost.copy(
            truthOrDareRounds = 10, quizMatches = 10, libraryCardsDone = 50,
            classicGamesPlayed = ClassicPlayStats.CLASSIC_GAME_IDS,
            libraryDecksPlayed = LibraryDecks.decks.keys
        )
        val all = Achievements.evaluate(emptyList(), full)
        assertTrue(all.drop(12).take(11).all { it.unlocked })
        assertEquals(11, Achievements.unlockedCount(emptyList(), full))
    }

    @Test fun classicsStatsIgnoreUnknownIdsAndNegatives() {
        val stats = ClassicPlayStats(
            truthOrDareRounds = -3, libraryCardsDone = -1,
            classicGamesPlayed = setOf("truth_or_dare", "nie-ma-takiej"),
            libraryDecksPlayed = setOf("masaz", "nie-ma-takiej")
        )
        assertEquals(1, byId(stats, "classics_all").progressCurrent)
        assertEquals(1, byId(stats, "library_decks_all").progressCurrent)
        assertEquals(0, byId(stats, "truth_or_dare_10").progressCurrent)
        assertEquals(0, byId(stats, "library_first").progressCurrent)
        assertFalse(byId(stats, "library_first").unlocked)
    }

    @Test fun classicStatsFromSessionsCountsPanelPlay() {
        val names = listOf("Ala", "Bartek")
        var truth = TruthOrDareSession(names).choose(TruthDareChoice.TRUTH).complete()
        truth = truth.choose(TruthDareChoice.DARE).skip() // pominięcie nie liczy się do rund
        val bottle = BottleSession(names).spin(3).complete().spin(4)
        val charades = CharadesSession(names).startRound().guessedIt()
        var quiz = ChoiceMatchSession(CoupleQuizGame.questions)
            .answer(0, true).answer(1, true).next()
        quiz = quiz.answer(0, true).answer(1, false).next()
        val rather = ChoiceMatchSession(WouldYouRatherGame.questions)
            .answer(0, false).answer(1, false).next()
        val twoTruths = TwoTruthsSession(names)
            .let { it.guess(it.current.lieIndex) }
        val word = WordDuetSession(names).play("miłość").play("ćma")
        val deck = LibraryDeckSession("hygge", names).complete().complete().skip()

        val stats = ClassicPlayStats.fromSessions(
            truthOrDare = truth, bottle = bottle, charades = charades,
            coupleQuiz = quiz, wouldYouRather = rather, twoTruths = twoTruths,
            wordDuet = word, libraryDeck = deck
        )
        assertEquals(1, stats.truthOrDareRounds)
        assertEquals(2, stats.bottleSpins)
        assertEquals(1, stats.charadesGuessed)
        assertEquals(2, stats.quizMatches)
        assertEquals(1, stats.twoTruthsCorrect)
        assertEquals(2, stats.wordDuetWords)
        assertEquals(2, stats.libraryCardsDone)
        assertEquals(ClassicPlayStats.CLASSIC_GAME_IDS, stats.classicGamesPlayed)
        assertEquals(setOf("hygge"), stats.libraryDecksPlayed)
        assertTrue(byId(stats, "classics_all").unlocked)
        assertTrue(byId(stats, "library_first").unlocked)
    }

    // Punkt 113: statystyki naprawdę zasilają osiągnięcia (UI przekazuje
    // sesje paneli), gry PDF zasilają Bibliotekę i własne osiągnięcia.
    @Test fun achievementIdsOrderPreservedWithPdfAppended() {
        val ids = Achievements.evaluate(emptyList()).map { it.id }
        assertEquals(29, ids.size)
        assertEquals(
            listOf("classics_first", "classics_all", "truth_or_dare_10", "bottle_10",
                "charades_10", "quiz_match_10", "two_truths_5", "word_duet_20",
                "library_first", "library_decks_all", "library_cards_50"),
            ids.subList(12, 23))
        assertEquals(
            listOf("pdf_first", "pdf_games_10", "pdf_games_all", "pdf_cards_50",
                "online_first", "online_cards_50"),
            ids.drop(23))
    }

    @Test fun freshPanelSessionsDoNotCountAsPlayed() {
        val names = listOf("Ala", "Bartek")
        val stats = ClassicPlayStats.fromSessions(
            truthOrDare = TruthOrDareSession(names),
            bottle = BottleSession(names),
            charades = CharadesSession(names),
            coupleQuiz = ChoiceMatchSession(CoupleQuizGame.questions),
            wouldYouRather = ChoiceMatchSession(WouldYouRatherGame.questions),
            twoTruths = TwoTruthsSession(names),
            wordDuet = WordDuetSession(names),
            libraryDeck = LibraryDeckSession("hygge", names),
            pdfSessions = listOf(PdfGameSession(PdfGames112.games.first().id, names))
        )
        assertTrue(stats.classicGamesPlayed.isEmpty())
        assertTrue(stats.libraryDecksPlayed.isEmpty())
        assertTrue(stats.pdfGamesPlayed.isEmpty())
        assertEquals(0, byId(stats, "classics_first").progressCurrent)
        assertEquals(0, byId(stats, "pdf_first").progressCurrent)
    }

    @Test fun pdfPlayFeedsLibraryAndPdfAchievements() {
        val names = listOf("Ala", "Bartek")
        val first = PdfGames112.games[0].id
        val second = PdfGames112.games[1].id
        var session = PdfGameSession(first, names).complete().complete().skip()
        var stats = ClassicPlayStats.fromSessions(pdfSessions = listOf(session))
        assertEquals(2, stats.pdfCardsDone)
        assertEquals(setOf(first), stats.pdfGamesPlayed)
        assertTrue(byId(stats, "library_first").unlocked)
        assertEquals(2, byId(stats, "library_cards_50").progressCurrent)
        assertTrue(byId(stats, "pdf_first").unlocked)
        assertEquals(1, byId(stats, "pdf_games_10").progressCurrent)
        assertEquals(70, byId(stats, "pdf_games_all").progressTarget)
        assertEquals(2, byId(stats, "pdf_cards_50").progressCurrent)

        // Przełączenie gry: poprzednia sesja składana do bazy (merge),
        // postęp rośnie zamiast się cofać.
        val base = stats
        session = PdfGameSession(second, names).complete()
        stats = base.merge(ClassicPlayStats.fromSessions(pdfSessions = listOf(session)))
        assertEquals(3, stats.pdfCardsDone)
        assertEquals(setOf(first, second), stats.pdfGamesPlayed)
        assertEquals(2, byId(stats, "pdf_games_10").progressCurrent)
        assertEquals(3, byId(stats, "library_cards_50").progressCurrent)
    }

    @Test fun classicStatsCodecRoundTripAndCorruptFallback() {
        val stats = ClassicPlayStats(
            truthOrDareRounds = 3, bottleSpins = 4, charadesGuessed = 5,
            quizMatches = 6, twoTruthsCorrect = 2, wordDuetWords = 9,
            libraryCardsDone = 11,
            classicGamesPlayed = setOf("bottle", "truth_or_dare"),
            libraryDecksPlayed = setOf("hygge", "masaz"),
            pdfCardsDone = 13,
            pdfGamesPlayed = setOf("kampania-sekretow", "saper-skarbow")
        )
        assertEquals(stats, ClassicStatsCodec.decode(ClassicStatsCodec.encode(stats)))
        assertEquals(ClassicPlayStats(), ClassicStatsCodec.decode(null))
        assertEquals(ClassicPlayStats(), ClassicStatsCodec.decode(""))
        assertEquals(ClassicPlayStats(), ClassicStatsCodec.decode("2;1;2;3"))
        assertEquals(ClassicPlayStats(), ClassicStatsCodec.decode("1;-1;0;0;0;0;0;0;0;;;"))
        assertEquals(ClassicPlayStats(), ClassicStatsCodec.decode("śmieci"))
    }

    @Test fun mergeSumsCountersAndUnionsSets() {
        val a = ClassicPlayStats(bottleSpins = 2, pdfCardsDone = 3,
            pdfGamesPlayed = setOf("kampania-sekretow"))
        val b = ClassicPlayStats(bottleSpins = 5, pdfCardsDone = 4,
            pdfGamesPlayed = setOf("saper-skarbow"))
        val merged = a.merge(b)
        assertEquals(7, merged.bottleSpins)
        assertEquals(7, merged.pdfCardsDone)
        assertEquals(setOf("kampania-sekretow", "saper-skarbow"), merged.pdfGamesPlayed)
    }

    @Test fun unlockedCountMatchesEvaluate() {
        val history = listOf(
            entry("u1", winner = 0, heartsOne = 60, prize = "Randka", completedAt = 1L),
            entry("u2", winner = 1, heartsTwo = 60, completedAt = 2L)
        )
        val expected = Achievements.evaluate(history).count { it.unlocked }
        assertEquals(expected, Achievements.unlockedCount(history))
        assertTrue(expected >= 4) // first_session, hearts_50, hearts_100, both_winners, final_prize
    }
}
