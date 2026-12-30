package pl.mojealterego.gradlapar.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import pl.mojealterego.gradlapar.domain.CardCategory
import pl.mojealterego.gradlapar.domain.GameCard
import pl.mojealterego.gradlapar.domain.GameHistoryEntry
import pl.mojealterego.gradlapar.domain.GameHistoryCodec
import pl.mojealterego.gradlapar.domain.GameHistoryPolicy
import pl.mojealterego.gradlapar.domain.GameType
import pl.mojealterego.gradlapar.domain.GameState
import pl.mojealterego.gradlapar.domain.GameStateCodec
import pl.mojealterego.gradlapar.domain.Mood
import pl.mojealterego.gradlapar.domain.PanelSessionCodec
import pl.mojealterego.gradlapar.domain.PanelSessions
import pl.mojealterego.gradlapar.domain.OnboardingCodec
import pl.mojealterego.gradlapar.domain.OnboardingState
import pl.mojealterego.gradlapar.domain.CoupleProfile
import pl.mojealterego.gradlapar.domain.CoupleProfileCodec
import pl.mojealterego.gradlapar.domain.EveningHistoryCodec
import pl.mojealterego.gradlapar.domain.EveningLogEntry
import pl.mojealterego.gradlapar.ui.AppLanguage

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
    // Preferencja UI poza schematem zapisu gry v9; domyślnie wyłączona.
    fun loadReducedMotion(): Boolean = false
    fun saveReducedMotion(enabled: Boolean) {}
    // Import kopii zapasowej: zastępuje historię w całości (walidacja w BackupCodec).
    fun saveGameHistory(entries: List<GameHistoryEntry>) {}
    // Język UI poza schematem zapisu gry v9; domyślnie polski.
    fun loadLanguage(): AppLanguage = AppLanguage.PL
    fun saveLanguage(language: AppLanguage) {}
    // Sesje gier panelowych poza schematem zapisu gry v9 (osobny klucz).
    fun loadPanelSessions(): PanelSessions = PanelSessions()
    fun savePanelSessions(sessions: PanelSessions) {}
    // Punkt 70: onboarding poza schematem v9 (osobny klucz onboarding_v1).
    fun loadOnboarding(): OnboardingState = OnboardingState()
    fun saveOnboarding(state: OnboardingState) {}
    // Punkt 72/73: profil pary i historia wieczorów poza v9.
    fun loadCoupleProfile(): CoupleProfile = CoupleProfile()
    fun saveCoupleProfile(profile: CoupleProfile) {}
    fun loadEveningHistory(): List<EveningLogEntry> = emptyList()
    fun saveEveningHistory(entries: List<EveningLogEntry>) {}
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

    override fun loadGameHistory(): List<GameHistoryEntry> =
        GameHistoryCodec.decode(preferences.getString("game_history", null))

    override fun saveHistoryEntry(entry: GameHistoryEntry) {
        val updated = GameHistoryPolicy.upsert(loadGameHistory(), entry)
        preferences.edit().putString("game_history", GameHistoryCodec.encode(updated)).apply()
    }

    override fun saveGameHistory(entries: List<GameHistoryEntry>) {
        preferences.edit().putString("game_history", GameHistoryCodec.encode(entries)).apply()
    }

    override fun loadLanguage(): AppLanguage =
        runCatching { AppLanguage.valueOf(preferences.getString("app_language", "PL") ?: "PL") }
            .getOrDefault(AppLanguage.PL)

    override fun saveLanguage(language: AppLanguage) {
        preferences.edit().putString("app_language", language.name).apply()
    }

    override fun loadReducedMotion(): Boolean =
        preferences.getBoolean("reduced_motion", false)

    override fun saveReducedMotion(enabled: Boolean) {
        preferences.edit().putBoolean("reduced_motion", enabled).apply()
    }

    override fun loadPanelSessions(): PanelSessions {
        val raw = preferences.getString("panel_sessions_v1", null) ?: return PanelSessions()
        val decoded = PanelSessionCodec.decode(raw)
        if (decoded == null) {
            // Uszkodzony zapis paneli nie blokuje gry: kasujemy i zaczynamy czysto.
            preferences.edit().remove("panel_sessions_v1").apply()
            return PanelSessions()
        }
        return decoded
    }

    override fun savePanelSessions(sessions: PanelSessions) {
        preferences.edit().putString("panel_sessions_v1", PanelSessionCodec.encode(sessions)).apply()
    }

    override fun loadOnboarding(): OnboardingState {
        val raw = preferences.getString("onboarding_v1", null) ?: return OnboardingState()
        val decoded = OnboardingCodec.decode(raw)
        if (decoded == null) {
            preferences.edit().remove("onboarding_v1").apply()
            return OnboardingState()
        }
        return decoded
    }

    override fun saveOnboarding(state: OnboardingState) {
        preferences.edit().putString("onboarding_v1", OnboardingCodec.encode(state)).apply()
    }

    override fun loadCoupleProfile(): CoupleProfile {
        val raw = preferences.getString("couple_profile_v1", null) ?: return CoupleProfile()
        val decoded = CoupleProfileCodec.decode(raw)
        if (decoded == null) {
            preferences.edit().remove("couple_profile_v1").apply()
            return CoupleProfile()
        }
        return decoded
    }
    override fun saveCoupleProfile(profile: CoupleProfile) {
        preferences.edit().putString("couple_profile_v1", CoupleProfileCodec.encode(profile)).apply()
    }
    override fun loadEveningHistory(): List<EveningLogEntry> {
        val raw = preferences.getString("evening_history_v1", null) ?: return emptyList()
        val decoded = EveningHistoryCodec.decode(raw)
        if (decoded == null) {
            preferences.edit().remove("evening_history_v1").apply()
            return emptyList()
        }
        return decoded
    }
    override fun saveEveningHistory(entries: List<EveningLogEntry>) {
        preferences.edit().putString("evening_history_v1", EveningHistoryCodec.encode(entries)).apply()
    }
}
