package pl.mojealterego.gradlapar.domain

/**
 * Podsumowanie zakończonych sesji z lokalnej historii gry.
 * Czysta funkcja domenowa: bez Androida, bez zapisu, bez zmiany schematu v9.
 */
data class GameStatistics(
    val totalSessions: Int,
    val playerOneWins: Int,
    val playerTwoWins: Int,
    val playerOneHearts: Int,
    val playerTwoHearts: Int,
    val totalHearts: Int,
    val mostPlayedGame: GameType?,
    val mostPlayedGameSessions: Int,
    val sessionsPerGame: Map<GameType, Int>,
    val latestSession: GameHistoryEntry?
) {
    companion object {
        val EMPTY = GameStatistics(
            totalSessions = 0,
            playerOneWins = 0,
            playerTwoWins = 0,
            playerOneHearts = 0,
            playerTwoHearts = 0,
            totalHearts = 0,
            mostPlayedGame = null,
            mostPlayedGameSessions = 0,
            sessionsPerGame = emptyMap(),
            latestSession = null
        )

        fun summarize(history: List<GameHistoryEntry>): GameStatistics {
            if (history.isEmpty()) return EMPTY
            val sessionsPerGame = history.groupingBy { it.selectedGame }.eachCount()
            // Deterministyczny remis: przy równej liczbie sesji wygrywa tryb
            // wcześniejszy w kolejności enum GameType.
            val mostPlayed = GameType.values()
                .filter { sessionsPerGame.containsKey(it) }
                .maxByOrNull { sessionsPerGame.getValue(it) }
            val playerOneHearts = history.sumOf { it.playerOneHearts }
            val playerTwoHearts = history.sumOf { it.playerTwoHearts }
            return GameStatistics(
                totalSessions = history.size,
                playerOneWins = history.count { it.winnerPlayer == 0 },
                playerTwoWins = history.count { it.winnerPlayer == 1 },
                playerOneHearts = playerOneHearts,
                playerTwoHearts = playerTwoHearts,
                totalHearts = playerOneHearts + playerTwoHearts,
                mostPlayedGame = mostPlayed,
                mostPlayedGameSessions = mostPlayed?.let { sessionsPerGame.getValue(it) } ?: 0,
                sessionsPerGame = sessionsPerGame,
                latestSession = history.maxByOrNull { it.completedAtEpochMillis }
            )
        }
    }
}
