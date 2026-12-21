package pl.mojealterego.gradlapar.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import pl.mojealterego.gradlapar.domain.CardCategory
import pl.mojealterego.gradlapar.domain.GameCard
import pl.mojealterego.gradlapar.domain.GameHistoryEntry
import pl.mojealterego.gradlapar.domain.GameHistoryPolicy
import pl.mojealterego.gradlapar.domain.GameType
import pl.mojealterego.gradlapar.domain.GameState
import pl.mojealterego.gradlapar.domain.GameStateCodec
import pl.mojealterego.gradlapar.domain.Mood

interface GameRepository {
    fun loadCustomCards(): List<GameCard>
    fun saveCustomCards(cards: List<GameCard>)
    fun loadPlayerNames(): Pair<String, String>
    fun savePlayerNames(first: String, second: String)
    fun loadSavedGame(): GameState?
    fun saveGameState(state: GameState)
    fun clearSavedGame()
    fun loadGameHistory(): List<GameHistoryEntry>
    fun saveHistoryEntry(entry: GameHistoryEntry)
}

class LocalGameRepository(context: Context) : GameRepository {
    private val preferences = context.applicationContext.getSharedPreferences("gra_dla_par_v1", Context.MODE_PRIVATE)

    override fun loadCustomCards(): List<GameCard> {
        val raw = preferences.getString("custom_cards", "[]") ?: "[]"
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val item = array.optJSONObject(index) ?: return@mapNotNull null
                val category = runCatching { CardCategory.valueOf(item.optString("category")) }.getOrNull() ?: return@mapNotNull null
                val mood = runCatching { Mood.valueOf(item.optString("mood")) }.getOrDefault(Mood.MIXED)
                val id = item.optString("id").take(160)
                val title = item.optString("title").trim().take(45)
                val text = item.optString("text").trim().take(260)
                if (id.isBlank() || title.isBlank() || text.isBlank()) return@mapNotNull null
                GameCard(id, title, text, category, mood, item.optInt("seconds").coerceIn(0, 86400), true)
            }
        }.getOrDefault(emptyList())
    }

    override fun saveCustomCards(cards: List<GameCard>) {
        val array = JSONArray()
        cards.take(1000).forEach { card ->
            array.put(JSONObject().put("id", card.id).put("title", card.title).put("text", card.text)
                .put("category", card.category.name).put("mood", card.mood.name).put("seconds", card.seconds))
        }
        preferences.edit().putString("custom_cards", array.toString()).apply()
    }

    override fun loadPlayerNames(): Pair<String, String> =
        preferences.getString("player_one", "Ona").orEmpty().take(16) to
            preferences.getString("player_two", "On").orEmpty().take(16)

    override fun savePlayerNames(first: String, second: String) {
        preferences.edit().putString("player_one", first.take(16)).putString("player_two", second.take(16)).apply()
    }

    override fun loadSavedGame(): GameState? {
        val raw = preferences.getString("saved_game", null) ?: return null
        val decoded = GameStateCodec.decode(raw)
        if (decoded == null) {
            preferences.edit().remove("saved_game").apply()
        }
        return decoded
    }

    override fun saveGameState(state: GameState) {
        preferences.edit().putString("saved_game", GameStateCodec.encode(state)).apply()
    }

    override fun clearSavedGame() {
        preferences.edit().remove("saved_game").apply()
    }

    override fun loadGameHistory(): List<GameHistoryEntry> {
        val raw = preferences.getString("game_history", "[]") ?: "[]"
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val item = array.optJSONObject(index) ?: return@mapNotNull null
                val sessionId = item.optString("sessionId").take(64)
                val game = runCatching { GameType.valueOf(item.optString("selectedGame")) }.getOrNull()
                    ?: return@mapNotNull null
                val winner = item.optInt("winnerPlayer", -1)
                val completedAt = item.optLong("completedAtEpochMillis", -1L)
                if (sessionId.isBlank() || winner !in 0..1 || completedAt < 0L) return@mapNotNull null
                GameHistoryEntry(
                    sessionId = sessionId,
                    selectedGame = game,
                    playerOneName = item.optString("playerOneName").take(64),
                    playerTwoName = item.optString("playerTwoName").take(64),
                    playerOneHearts = item.optInt("playerOneHearts").coerceAtLeast(0),
                    playerTwoHearts = item.optInt("playerTwoHearts").coerceAtLeast(0),
                    winnerPlayer = winner,
                    finalPrize = item.optString("finalPrize").takeIf { it.isNotBlank() && it != "null" }?.take(500),
                    completedAtEpochMillis = completedAt
                )
            }.sortedByDescending { it.completedAtEpochMillis }.take(GameHistoryPolicy.MAX_ENTRIES)
        }.getOrDefault(emptyList())
    }

    override fun saveHistoryEntry(entry: GameHistoryEntry) {
        val updated = GameHistoryPolicy.upsert(loadGameHistory(), entry)
        val array = JSONArray()
        updated.forEach { item ->
            array.put(
                JSONObject()
                    .put("sessionId", item.sessionId)
                    .put("selectedGame", item.selectedGame.name)
                    .put("playerOneName", item.playerOneName.take(64))
                    .put("playerTwoName", item.playerTwoName.take(64))
                    .put("playerOneHearts", item.playerOneHearts.coerceAtLeast(0))
                    .put("playerTwoHearts", item.playerTwoHearts.coerceAtLeast(0))
                    .put("winnerPlayer", item.winnerPlayer)
                    .put("finalPrize", item.finalPrize ?: JSONObject.NULL)
                    .put("completedAtEpochMillis", item.completedAtEpochMillis)
            )
        }
        preferences.edit().putString("game_history", array.toString()).apply()
    }

}
