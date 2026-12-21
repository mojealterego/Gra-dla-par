package pl.mojealterego.gradlapar.domain

import java.util.UUID

enum class GameType(val title: String, val icon: String) {
    JOURNEY("Podróż we Dwoje", "🗺️"),
    LUDO_SPICY("Chińczyk dla Par", "🎯"),
    LUDO_CLASSIC("Klasyczny Chińczyk", "♟️"),
    WHEEL("Koło Namiętności", "🎡"),
    PROTOCOL("Architektura Intymności", "🧬")
}

enum class Mood(val title: String) {
    MIXED("Mieszany"), ROMANTIC("Romantyczny+"), PLAYFUL("Szalony & Flirt"), SPICY("Gorący & Pikantny")
}

enum class CardEffect { NONE, MOVE_FORWARD, EXTRA_ROLL, BONUS_HEARTS, PULL_PARTNER, MOVE_BACK_WITH_HEARTS, SWAP_POSITIONS }

enum class CardCategory(val label: String, val icon: String) {
    QUESTION("Pytanie", "💬"), AFFECTION("Czułość", "💋"), CHALLENGE("Wyzwanie", "🎲"),
    TOGETHER("Razem", "💞"), COUPON("Kupon", "🎁"), SURPRISE("Niespodzianka", "✨")
}

data class Player(val name: String, val avatar: String, val position: Int = 0, val hearts: Int = 0)
data class GameCard(
    val id: String,
    val title: String,
    val text: String,
    val category: CardCategory,
    val mood: Mood = Mood.MIXED,
    val seconds: Int = 0,
    val isCustom: Boolean = false,
    val effect: CardEffect = CardEffect.NONE,
    val effectValue: Int = 0
)
data class Pawn(val progress: Int = -1)
data class ProtocolStep(val title: String, val text: String, val seconds: Int, val phase: Int)
data class GameState(
    val sessionId: String = UUID.randomUUID().toString(),
    val selectedGame: GameType = GameType.JOURNEY,
    val mood: Mood = Mood.MIXED,
    val players: List<Player> = listOf(Player("Ona", "❤️"), Player("On", "🌙")),
    val currentPlayer: Int = 0,
    val journeyPositions: List<Int> = listOf(0, 0),
    val lastDiceRoll: Int = 1,
    val diceRollCount: Int = 0,
    val ludoPawns: List<List<Pawn>> = listOf(List(2) { Pawn() }, List(2) { Pawn() }),
    val pawnCount: Int = 2,
    val pendingLudoRoll: Int? = null,
    val movablePawns: List<Int> = emptyList(),
    val baseAttempts: Int = 0,
    val extraRollPending: Boolean = false,
    val wheelHeat: Int = 0,
    val wheelRounds: Int = 0,
    val lastWheelSlice: Int = -1,
    val wheelSpinCount: Int = 0,
    val protocolPhase: Int = 1,
    val protocolCardIndex: Int = 0,
    val protocolCycle: Int = 1,
    val protocolBypassAvailable: Boolean = false,
    val architectPlayer: Int = 0,
    val radioSilence: Boolean = false,
    val soundEnabled: Boolean = true,
    val coupons: List<String> = emptyList(),
    val customCards: List<GameCard> = emptyList(),
    val usedCardIds: Set<String> = emptySet(),
    val activeCard: GameCard? = null,
    val activeCardTarget: Int? = null,
    val activeCardBonusHearts: Int = 1,
    val activeWheelHeatBonus: Int = 0,
    val activeCardIsWheel: Boolean = false,
    val status: String = "Wybierz grę i rozpocznij wieczór.",
    val winnerPlayer: Int? = null,
    val finalPrize: String? = null,
    val finished: Boolean = false
)


data class GameHistoryEntry(
    val sessionId: String,
    val selectedGame: GameType,
    val playerOneName: String,
    val playerTwoName: String,
    val playerOneHearts: Int,
    val playerTwoHearts: Int,
    val winnerPlayer: Int,
    val finalPrize: String?,
    val completedAtEpochMillis: Long
)

object GameHistoryPolicy {
    const val MAX_ENTRIES = 100

    fun upsert(existing: List<GameHistoryEntry>, entry: GameHistoryEntry): List<GameHistoryEntry> {
        require(entry.sessionId.isNotBlank() && entry.sessionId.length <= 64)
        require(entry.winnerPlayer in 0..1)
        require(entry.playerOneHearts >= 0 && entry.playerTwoHearts >= 0)
        require(entry.completedAtEpochMillis >= 0L)
        val previous = existing.firstOrNull { it.sessionId == entry.sessionId }
        val stableEntry = if (previous == null) entry else entry.copy(
            completedAtEpochMillis = previous.completedAtEpochMillis
        )
        return (existing.filterNot { it.sessionId == entry.sessionId } + stableEntry)
            .sortedByDescending { it.completedAtEpochMillis }
            .take(MAX_ENTRIES)
    }
}
