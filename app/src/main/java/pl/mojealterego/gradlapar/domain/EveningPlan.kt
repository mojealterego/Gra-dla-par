package pl.mojealterego.gradlapar.domain

import kotlin.random.Random

/** Jeden krok planu wieczoru: tryb gry + karta przewodnia. */
data class EveningStep(
    val title: String,
    val game: GameType,
    val card: GameCard?
)

/** Deterministyczny plan wieczoru na dany dzień. */
data class EveningPlan(
    val epochDay: Long,
    val mood: Mood,
    val steps: List<EveningStep>
)

/**
 * Generator „planu wieczoru / wyzwania dnia".
 *
 * - Deterministyczny: ten sam dzień + nastrój + historia daje ten sam plan
 *   (seed wyłącznie z dnia i nastroju, bez zegara i bez losowości globalnej).
 * - Unika trybów z ostatnich trzech sesji, jeśli zostają co najmniej trzy inne tryby.
 * - Trzy kroki mają różne tryby i różne karty; karty respektują wybrany klimat
 *   (karty MIXED pasują do każdego nastroju, jak w silniku gry).
 * - Pusty katalog daje kroki bez kart zamiast błędu.
 */
object EveningPlanGenerator {
    const val STEP_COUNT = 3
    private val stepTitles = listOf("Rozgrzewka", "Główna gra", "Finał wieczoru")
    private const val RECENT_SESSIONS_TO_AVOID = 3

    fun generate(
        epochDay: Long,
        mood: Mood,
        history: List<GameHistoryEntry>,
        catalog: List<GameCard> = CardCatalog.cards
    ): EveningPlan {
        val random = Random(epochDay * 1_000_003L + mood.ordinal * 97L + 17L)
        val recentGames = history
            .sortedByDescending { it.completedAtEpochMillis }
            .take(RECENT_SESSIONS_TO_AVOID)
            .map { it.selectedGame }
            .toSet()
        val preferred = GameType.values().filter { it !in recentGames }
        val gamePool = if (preferred.size >= STEP_COUNT) preferred else GameType.values().toList()
        val games = gamePool.shuffled(random).take(STEP_COUNT)

        val moodCards = catalog.filter { mood == Mood.MIXED || it.mood == Mood.MIXED || it.mood == mood }
        val shuffledCards = moodCards.shuffled(random)
        val chosen = mutableListOf<GameCard>()
        // Pierwszy przebieg: różne kategorie; drugi: uzupełnij czymkolwiek innym.
        for (card in shuffledCards) {
            if (chosen.size >= STEP_COUNT) break
            if (chosen.none { it.category == card.category }) chosen += card
        }
        for (card in shuffledCards) {
            if (chosen.size >= STEP_COUNT) break
            if (chosen.none { it.id == card.id }) chosen += card
        }

        val steps = games.mapIndexed { index, game ->
            EveningStep(
                title = stepTitles[index],
                game = game,
                card = chosen.getOrNull(index)
            )
        }
        return EveningPlan(epochDay = epochDay, mood = mood, steps = steps)
    }
}
