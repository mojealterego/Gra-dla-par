package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

class GameStatisticsTest {
    private fun entry(
        id: String,
        game: GameType,
        winner: Int,
        heartsOne: Int,
        heartsTwo: Int,
        completedAt: Long
    ) = GameHistoryEntry(
        sessionId = id,
        selectedGame = game,
        playerOneName = "Ona",
        playerTwoName = "On",
        playerOneHearts = heartsOne,
        playerTwoHearts = heartsTwo,
        winnerPlayer = winner,
        finalPrize = null,
        completedAtEpochMillis = completedAt
    )

    @Test fun emptyHistoryGivesEmptyStatistics() {
        val stats = GameStatistics.summarize(emptyList())
        assertEquals(GameStatistics.EMPTY, stats)
        assertEquals(0, stats.totalSessions)
        assertEquals(0, stats.playerOneWins)
        assertEquals(0, stats.playerTwoWins)
        assertEquals(0, stats.totalHearts)
        assertNull(stats.mostPlayedGame)
        assertEquals(0, stats.mostPlayedGameSessions)
        assertTrue(stats.sessionsPerGame.isEmpty())
        assertNull(stats.latestSession)
    }

    @Test fun singleSessionIsCountedForWinnerAndHearts() {
        val only = entry("s1", GameType.JOURNEY, winner = 0, heartsOne = 7, heartsTwo = 3, completedAt = 100L)
        val stats = GameStatistics.summarize(listOf(only))
        assertEquals(1, stats.totalSessions)
        assertEquals(1, stats.playerOneWins)
        assertEquals(0, stats.playerTwoWins)
        assertEquals(7, stats.playerOneHearts)
        assertEquals(3, stats.playerTwoHearts)
        assertEquals(10, stats.totalHearts)
        assertEquals(GameType.JOURNEY, stats.mostPlayedGame)
        assertEquals(1, stats.mostPlayedGameSessions)
        assertEquals(mapOf(GameType.JOURNEY to 1), stats.sessionsPerGame)
        assertEquals(only, stats.latestSession)
    }

    @Test fun winsAndHeartsAggregateAcrossSessions() {
        val history = listOf(
            entry("s1", GameType.WHEEL, winner = 1, heartsOne = 2, heartsTwo = 9, completedAt = 300L),
            entry("s2", GameType.WHEEL, winner = 0, heartsOne = 5, heartsTwo = 5, completedAt = 200L),
            entry("s3", GameType.LUDO_SPICY, winner = 1, heartsOne = 0, heartsTwo = 4, completedAt = 100L)
        )
        val stats = GameStatistics.summarize(history)
        assertEquals(3, stats.totalSessions)
        assertEquals(1, stats.playerOneWins)
        assertEquals(2, stats.playerTwoWins)
        assertEquals(7, stats.playerOneHearts)
        assertEquals(18, stats.playerTwoHearts)
        assertEquals(25, stats.totalHearts)
        assertEquals(GameType.WHEEL, stats.mostPlayedGame)
        assertEquals(2, stats.mostPlayedGameSessions)
        assertEquals(mapOf(GameType.WHEEL to 2, GameType.LUDO_SPICY to 1), stats.sessionsPerGame)
    }

    @Test fun mostPlayedGameTieBreaksByEnumOrder() {
        val history = listOf(
            entry("s1", GameType.PROTOCOL, winner = 0, heartsOne = 1, heartsTwo = 1, completedAt = 10L),
            entry("s2", GameType.JOURNEY, winner = 1, heartsOne = 1, heartsTwo = 1, completedAt = 20L)
        )
        val stats = GameStatistics.summarize(history)
        assertEquals(GameType.JOURNEY, stats.mostPlayedGame)
        assertEquals(1, stats.mostPlayedGameSessions)
    }

    @Test fun latestSessionIsTheNewestByCompletionTimeRegardlessOfOrder() {
        val oldest = entry("s1", GameType.JOURNEY, winner = 0, heartsOne = 1, heartsTwo = 0, completedAt = 50L)
        val newest = entry("s2", GameType.JOURNEY, winner = 1, heartsOne = 0, heartsTwo = 1, completedAt = 999L)
        val middle = entry("s3", GameType.JOURNEY, winner = 0, heartsOne = 1, heartsTwo = 0, completedAt = 500L)
        assertEquals(newest, GameStatistics.summarize(listOf(oldest, newest, middle)).latestSession)
        assertEquals(newest, GameStatistics.summarize(listOf(newest, middle, oldest)).latestSession)
    }

    @Test fun everyGameTypeCanBeMostPlayed() {
        GameType.values().forEach { game ->
            val stats = GameStatistics.summarize(
                listOf(entry("only-$game", game, winner = 0, heartsOne = 0, heartsTwo = 0, completedAt = 1L))
            )
            assertEquals(game, stats.mostPlayedGame)
            assertEquals(1, stats.sessionsPerGame[game])
        }
    }
}
