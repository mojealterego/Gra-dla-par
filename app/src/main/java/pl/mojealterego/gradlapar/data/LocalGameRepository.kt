package pl.mojealterego.gradlapar.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import pl.mojealterego.gradlapar.domain.CardCategory
import pl.mojealterego.gradlapar.domain.GameCard
import pl.mojealterego.gradlapar.domain.Mood

interface GameRepository {
    fun loadCustomCards(): List<GameCard>
    fun saveCustomCards(cards: List<GameCard>)
    fun loadPlayerNames(): Pair<String, String>
    fun savePlayerNames(first: String, second: String)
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
                GameCard(item.optString("id"), item.optString("title"), item.optString("text"), category, mood, item.optInt("seconds"), true)
            }
        }.getOrDefault(emptyList())
    }

    override fun saveCustomCards(cards: List<GameCard>) {
        val array = JSONArray()
        cards.forEach { card ->
            array.put(JSONObject().put("id", card.id).put("title", card.title).put("text", card.text)
                .put("category", card.category.name).put("mood", card.mood.name).put("seconds", card.seconds))
        }
        preferences.edit().putString("custom_cards", array.toString()).apply()
    }

    override fun loadPlayerNames(): Pair<String, String> =
        preferences.getString("player_one", "Ona").orEmpty() to preferences.getString("player_two", "On").orEmpty()

    override fun savePlayerNames(first: String, second: String) {
        preferences.edit().putString("player_one", first.take(16)).putString("player_two", second.take(16)).apply()
    }
}
