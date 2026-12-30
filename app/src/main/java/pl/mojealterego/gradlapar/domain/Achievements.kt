package pl.mojealterego.gradlapar.domain

/**
 * Osiągnięcia pary wyliczane wyłącznie z lokalnej historii sesji.
 * Czysta domena: bez Androida, bez zapisu, bez zmiany schematu v9 —
 * odblokowanie jest zawsze odtwarzalne z List<GameHistoryEntry>.
 */
data class Achievement(
    val id: String,
    val icon: String,
    val title: String,
    val description: String,
    val unlocked: Boolean,
    val progressCurrent: Int,
    val progressTarget: Int
) {
    val progressFraction: Float
        get() = if (progressTarget <= 0) 1f
        else (progressCurrent.coerceIn(0, progressTarget).toFloat() / progressTarget)
}

/**
 * Punkt 110: liczniki gier klasycznych i Biblioteki (punkty 100-103).
 * Historia sesji (schema v9) nie rozróżnia klasyków, więc ich postęp
 * pochodzi z tych liczników sesji panelu; bez zmiany schematu zapisu.
 * Ujemne wartości są przycinane do zera, nieznane id ignorowane.
 *
 * Punkt 113: statystyki są naprawdę podpięte w UI (GameScreen hoistuje
 * sesje paneli i przekazuje je do Achievements.evaluate), karty gier
 * z PDF-ów (punkt 112) zasilają osiągnięcia Biblioteki, a rozegrane
 * gry PDF mają własne osiągnięcia dopisane na końcu listy. „Zagrane"
 * liczy się dopiero po realnej aktywności (ukończona/pominięta runda),
 * nie po samym otwarciu panelu. Suma statystyk jest zapisywana poza
 * schematem v9 (osobny klucz SharedPreferences, ClassicStatsCodec),
 * więc postęp przetrwa restart aplikacji.
 */
data class ClassicPlayStats(
    val truthOrDareRounds: Int = 0,
    val bottleSpins: Int = 0,
    val charadesGuessed: Int = 0,
    val quizMatches: Int = 0,
    val twoTruthsCorrect: Int = 0,
    val wordDuetWords: Int = 0,
    val libraryCardsDone: Int = 0,
    val classicGamesPlayed: Set<String> = emptySet(),
    val libraryDecksPlayed: Set<String> = emptySet(),
    // Punkt 113: gry z PDF-ów (punkt 112).
    val pdfCardsDone: Int = 0,
    val pdfGamesPlayed: Set<String> = emptySet(),
    // Punkt 114: statystyki online zasilaja osiagniecia jak offline.
    val onlineCardsDone: Int = 0,
    val onlineGamesPlayed: Set<String> = emptySet()
) {
    /** Suma dwóch snapshotów: liczniki dodawane, zbiory łączone. */
    fun merge(other: ClassicPlayStats): ClassicPlayStats = ClassicPlayStats(
        truthOrDareRounds = truthOrDareRounds.coerceAtLeast(0) + other.truthOrDareRounds.coerceAtLeast(0),
        bottleSpins = bottleSpins.coerceAtLeast(0) + other.bottleSpins.coerceAtLeast(0),
        charadesGuessed = charadesGuessed.coerceAtLeast(0) + other.charadesGuessed.coerceAtLeast(0),
        quizMatches = quizMatches.coerceAtLeast(0) + other.quizMatches.coerceAtLeast(0),
        twoTruthsCorrect = twoTruthsCorrect.coerceAtLeast(0) + other.twoTruthsCorrect.coerceAtLeast(0),
        wordDuetWords = wordDuetWords.coerceAtLeast(0) + other.wordDuetWords.coerceAtLeast(0),
        libraryCardsDone = libraryCardsDone.coerceAtLeast(0) + other.libraryCardsDone.coerceAtLeast(0),
        classicGamesPlayed = classicGamesPlayed + other.classicGamesPlayed,
        libraryDecksPlayed = libraryDecksPlayed + other.libraryDecksPlayed,
        pdfCardsDone = pdfCardsDone.coerceAtLeast(0) + other.pdfCardsDone.coerceAtLeast(0),
        pdfGamesPlayed = pdfGamesPlayed + other.pdfGamesPlayed,
        onlineCardsDone = onlineCardsDone.coerceAtLeast(0) + other.onlineCardsDone.coerceAtLeast(0),
        onlineGamesPlayed = onlineGamesPlayed + other.onlineGamesPlayed
    )

    companion object {
        /** Id klasyków zgodne z rejestrem online (punkt 103). */
        val CLASSIC_GAME_IDS: Set<String> = setOf(
            "truth_or_dare", "bottle", "charades", "couple_quiz",
            "would_you_rather", "two_truths", "word_duet"
        )

        /**
         * Liczniki z bieżących sesji panelu klasyków; null = gra niegrana.
         * Punkt 113: gra/talia trafia do zbioru „zagranych" dopiero po
         * realnej aktywności w sesji, a sesje gier PDF dokładają karty
         * i rozegrane gry.
         */
        fun fromSessions(
            truthOrDare: TruthOrDareSession? = null,
            bottle: BottleSession? = null,
            charades: CharadesSession? = null,
            coupleQuiz: ChoiceMatchSession? = null,
            wouldYouRather: ChoiceMatchSession? = null,
            twoTruths: TwoTruthsSession? = null,
            wordDuet: WordDuetSession? = null,
            libraryDeck: LibraryDeckSession? = null,
            pdfSessions: List<PdfGameSession> = emptyList()
        ): ClassicPlayStats {
            val played = mutableSetOf<String>()
            if (truthOrDare != null && truthOrDare.done + truthOrDare.skipped > 0) played += "truth_or_dare"
            if (bottle != null && bottle.spins > 0) played += "bottle"
            if (charades != null && charades.guessed + charades.passed > 0) played += "charades"
            if (coupleQuiz != null && coupleQuiz.rounds > 0) played += "couple_quiz"
            if (wouldYouRather != null && wouldYouRather.rounds > 0) played += "would_you_rather"
            if (twoTruths != null && (twoTruths.roundsPlayed > 0 || twoTruths.guess != null)) played += "two_truths"
            if (wordDuet != null && wordDuet.usedWords.isNotEmpty()) played += "word_duet"
            return ClassicPlayStats(
                truthOrDareRounds = truthOrDare?.done ?: 0,
                bottleSpins = bottle?.spins ?: 0,
                charadesGuessed = charades?.guessed ?: 0,
                quizMatches = (coupleQuiz?.matches ?: 0) + (wouldYouRather?.matches ?: 0),
                twoTruthsCorrect = twoTruths?.correct ?: 0,
                wordDuetWords = wordDuet?.usedWords?.size ?: 0,
                libraryCardsDone = libraryDeck?.done ?: 0,
                classicGamesPlayed = played,
                libraryDecksPlayed = libraryDeck
                    ?.takeIf { it.done + it.skipped > 0 }
                    ?.let { setOf(it.gameId) } ?: emptySet(),
                pdfCardsDone = pdfSessions.sumOf { it.done },
                pdfGamesPlayed = pdfSessions
                    .filter { it.done + it.skipped > 0 }
                    .map { it.gameId }.toSet()
            )
        }
    }
}

/**
 * Punkt 113: zapis sumy statystyk klasyków/Biblioteki/PDF poza
 * schematem v9 (osobny klucz SharedPreferences, jak monetyzacja).
 * Format v1: liczby i zbiory id rozdzielone znakiem „;". Uszkodzony
 * albo nieznanej wersji zapis dekoduje się do pustych statystyk,
 * nigdy nie wyrzuca wyjątku i nie rusza zapisu gry.
 */
object ClassicStatsCodec {
    private const val VERSION = "2"
    private const val MAX_COUNTER = 1_000_000

    fun encode(stats: ClassicPlayStats): String = listOf(
        VERSION,
        stats.truthOrDareRounds.coerceIn(0, MAX_COUNTER).toString(),
        stats.bottleSpins.coerceIn(0, MAX_COUNTER).toString(),
        stats.charadesGuessed.coerceIn(0, MAX_COUNTER).toString(),
        stats.quizMatches.coerceIn(0, MAX_COUNTER).toString(),
        stats.twoTruthsCorrect.coerceIn(0, MAX_COUNTER).toString(),
        stats.wordDuetWords.coerceIn(0, MAX_COUNTER).toString(),
        stats.libraryCardsDone.coerceIn(0, MAX_COUNTER).toString(),
        stats.pdfCardsDone.coerceIn(0, MAX_COUNTER).toString(),
        stats.classicGamesPlayed.sorted().joinToString(","),
        stats.libraryDecksPlayed.sorted().joinToString(","),
        stats.pdfGamesPlayed.sorted().joinToString(","),
        stats.onlineCardsDone.coerceIn(0, MAX_COUNTER).toString(),
        stats.onlineGamesPlayed.sorted().joinToString(",")
    ).joinToString(";")

    fun decode(raw: String?): ClassicPlayStats {
        if (raw.isNullOrBlank() || raw.length > 20_000) return ClassicPlayStats()
        val parts = raw.split(";")
        // Punkt 114: format v2 doklada statystyki online; v1 nadal czytelny.
        val v2 = parts.size == 14 && parts[0] == VERSION
        val v1 = parts.size == 12 && parts[0] == "1"
        if (!v2 && !v1) return ClassicPlayStats()
        fun counter(index: Int): Int? =
            parts[index].toIntOrNull()?.takeIf { it in 0..MAX_COUNTER }
        fun ids(index: Int): Set<String> =
            parts[index].split(",").filter { it.isNotBlank() }.toSet()
        val numbers = (1..8).map { counter(it) }
        if (numbers.any { it == null }) return ClassicPlayStats()
        return ClassicPlayStats(
            truthOrDareRounds = numbers[0]!!,
            bottleSpins = numbers[1]!!,
            charadesGuessed = numbers[2]!!,
            quizMatches = numbers[3]!!,
            twoTruthsCorrect = numbers[4]!!,
            wordDuetWords = numbers[5]!!,
            libraryCardsDone = numbers[6]!!,
            pdfCardsDone = numbers[7]!!,
            classicGamesPlayed = ids(9),
            libraryDecksPlayed = ids(10),
            pdfGamesPlayed = ids(11),
            onlineCardsDone = if (v2) (counter(12) ?: return ClassicPlayStats()) else 0,
            onlineGamesPlayed = if (v2) ids(13) else emptySet()
        )
    }
}

object Achievements {

    /** Bez liczników klasyków ich osiągnięcia pokazują postęp 0. */
    fun evaluate(history: List<GameHistoryEntry>): List<Achievement> =
        evaluate(history, ClassicPlayStats())

    fun evaluate(
        history: List<GameHistoryEntry>,
        classics: ClassicPlayStats
    ): List<Achievement> {
        val sessions = history.size
        val totalHearts = history.sumOf { it.playerOneHearts + it.playerTwoHearts }
        val modesPlayed = history.map { it.selectedGame }.distinct().size
        val bothWon = history.any { it.winnerPlayer == 0 } && history.any { it.winnerPlayer == 1 }
        val prizeChosen = history.any { !it.finalPrize.isNullOrBlank() }
        val streak = longestWinStreak(history)
        val classicsPlayed =
            classics.classicGamesPlayed.intersect(ClassicPlayStats.CLASSIC_GAME_IDS).size
        val libraryDecksPlayed =
            classics.libraryDecksPlayed.intersect(LibraryDecks.decks.keys).size
        // Punkt 113: karty gier z PDF-ów zasilają Bibliotekę.
        val libraryCardsTotal =
            classics.libraryCardsDone.coerceAtLeast(0) + classics.pdfCardsDone.coerceAtLeast(0)
        val pdfGamesPlayed = classics.pdfGamesPlayed.intersect(PdfGames112.ids).size
        return listOf(
            achievement("first_session", "🌙", "Pierwszy wieczór",
                "Ukończcie pierwszą wspólną sesję.", sessions, 1),
            achievement("sessions_5", "✨", "Stały rytuał",
                "Ukończcie 5 sesji.", sessions, 5),
            achievement("sessions_10", "💫", "Wieczorni bywalcy",
                "Ukończcie 10 sesji.", sessions, 10),
            achievement("sessions_25", "🏅", "Mistrzowie wieczorów",
                "Ukończcie 25 sesji.", sessions, 25),
            achievement("all_modes", "🗺️", "Cały zestaw gier",
                "Zagrajcie we wszystkie 5 trybów.", modesPlayed, GameType.values().size),
            achievement("hearts_50", "❤️", "Pięćdziesiąt serc",
                "Zdobądźcie łącznie 50 serc.", totalHearts, 50),
            achievement("hearts_100", "💖", "Sto serc",
                "Zdobądźcie łącznie 100 serc.", totalHearts, 100),
            achievement("hearts_250", "💎", "Serca jak diamenty",
                "Zdobądźcie łącznie 250 serc.", totalHearts, 250),
            achievement("both_winners", "🤝", "Oboje na podium",
                "Każde z was wygrywa co najmniej jedną sesję.",
                (if (history.any { it.winnerPlayer == 0 }) 1 else 0) +
                    (if (history.any { it.winnerPlayer == 1 }) 1 else 0), 2),
            achievement("streak_3", "🔥", "Gorąca seria",
                "Ten sam gracz wygrywa 3 sesje z rzędu.", streak, 3),
            achievement("streak_5", "⚡", "Nie do zatrzymania",
                "Ten sam gracz wygrywa 5 sesji z rzędu.", streak, 5),
            achievement("final_prize", "🎁", "Nagroda główna",
                "Wybierzcie nagrodę główną po finale sesji.",
                if (prizeChosen) 1 else 0, 1),
            // Punkt 110: klasyki i Biblioteka (punkty 100-103); stare id bez zmian.
            achievement("classics_first", "🎲", "Pierwszy klasyk",
                "Zagrajcie w dowolną grę klasyczną.",
                classicsPlayed, 1),
            achievement("classics_all", "🏆", "Wszystkie klasyki",
                "Zagrajcie we wszystkie 7 gier klasycznych.",
                classicsPlayed, ClassicPlayStats.CLASSIC_GAME_IDS.size),
            achievement("truth_or_dare_10", "🎭", "Prawda i odwaga",
                "Ukończcie 10 rund Prawdy czy Wyzwania.",
                classics.truthOrDareRounds.coerceAtLeast(0), 10),
            achievement("bottle_10", "🍾", "Butelka w ruch",
                "Wykonajcie 10 obrotów Butelki.",
                classics.bottleSpins.coerceAtLeast(0), 10),
            achievement("charades_10", "🎬", "Mistrzowie kalamburów",
                "Odgadnijcie 10 haseł w Kalamburach.",
                classics.charadesGuessed.coerceAtLeast(0), 10),
            achievement("quiz_match_10", "💞", "Zgodne serca",
                "Zdobądźcie 10 zgodności w Quizie dla Par i Co Wolisz?.",
                classics.quizMatches.coerceAtLeast(0), 10),
            achievement("two_truths_5", "🔍", "Wykrywacze kłamstw",
                "Wskażcie kłamstwo 5 razy w Dwóch Prawdach.",
                classics.twoTruthsCorrect.coerceAtLeast(0), 5),
            achievement("word_duet_20", "🔤", "Słowne iskry",
                "Ułóżcie łańcuch z 20 słów w Słownych Iskrach.",
                classics.wordDuetWords.coerceAtLeast(0), 20),
            achievement("library_first", "📚", "Pierwsza karta Biblioteki",
                "Ukończcie pierwszą kartę talii Biblioteki albo gry z PDF-ów.",
                libraryCardsTotal, 1),
            achievement("library_decks_all", "🗂️", "Cała Biblioteka",
                "Zagrajcie we wszystkie talie Biblioteki.",
                libraryDecksPlayed, LibraryDecks.decks.size),
            achievement("library_cards_50", "📖", "Czytelnicy wieczoru",
                "Ukończcie łącznie 50 kart Biblioteki i gier z PDF-ów.",
                libraryCardsTotal, 50),
            // Punkt 113: gry z PDF-ów (punkt 112); dopisane na końcu,
            // istniejące id i kolejność bez zmian.
            achievement("pdf_first", "📄", "Pierwsza gra z PDF-ów",
                "Zagrajcie w dowolną grę z PDF-ów.",
                pdfGamesPlayed, 1),
            achievement("pdf_games_10", "🎴", "Dziesięć gier z PDF-ów",
                "Zagrajcie w 10 różnych gier z PDF-ów.",
                pdfGamesPlayed, 10),
            achievement("pdf_games_all", "👑", "Wszystkie gry z PDF-ów",
                "Zagrajcie we wszystkie gry z PDF-ów.",
                pdfGamesPlayed, PdfGames112.games.size),
            achievement("pdf_cards_50", "🃏", "Pięćdziesiąt kart z PDF-ów",
                "Ukończcie łącznie 50 kart gier z PDF-ów.",
                classics.pdfCardsDone.coerceAtLeast(0), 50),
            // Punkt 114: online zasila osiagniecia; dopisane na koncu.
            achievement("online_first", "🌐", "Pierwsza gra online",
                "Zagrajcie w dowolną grę online.",
                classics.onlineGamesPlayed.size, 1),
            achievement("online_cards_50", "🛰️", "Pięćdziesiąt kart online",
                "Ukończcie łącznie 50 kart w grach online.",
                classics.onlineCardsDone.coerceAtLeast(0), 50)
        )
    }

    fun unlockedCount(history: List<GameHistoryEntry>): Int =
        evaluate(history).count { it.unlocked }

    fun unlockedCount(history: List<GameHistoryEntry>, classics: ClassicPlayStats): Int =
        evaluate(history, classics).count { it.unlocked }

    /** Najdłuższa seria wygranych tego samego gracza, chronologicznie. */
    fun longestWinStreak(history: List<GameHistoryEntry>): Int {
        if (history.isEmpty()) return 0
        val chronological = history.sortedBy { it.completedAtEpochMillis }
        var best = 1
        var current = 1
        for (i in 1 until chronological.size) {
            current = if (chronological[i].winnerPlayer == chronological[i - 1].winnerPlayer) current + 1 else 1
            if (current > best) best = current
        }
        return best
    }

    private fun achievement(
        id: String, icon: String, title: String, description: String,
        current: Int, target: Int
    ) = Achievement(
        id = id, icon = icon, title = title, description = description,
        unlocked = current >= target,
        progressCurrent = current.coerceIn(0, target),
        progressTarget = target
    )
}
