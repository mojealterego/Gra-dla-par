package pl.mojealterego.gradlapar.ui

import pl.mojealterego.gradlapar.data.GameRepository
import pl.mojealterego.gradlapar.domain.GameCard
import pl.mojealterego.gradlapar.domain.GameHistoryEntry
import pl.mojealterego.gradlapar.domain.GameHistoryPolicy
import pl.mojealterego.gradlapar.domain.GameState

/**
 * Punkt 108: repozytorium w pamięci do testów instrumented UI.
 * Domyślnie reduced-motion włączone, żeby splash był statyczny
 * (bez auto-zamknięcia) i testy nie zależały od czasu animacji.
 */
class FakeGameRepository : GameRepository {
    var customCards: List<GameCard> = emptyList()
    var names: Pair<String, String> = "Ala" to "Bartek"
    var savedGame: GameState? = null
    var history: List<GameHistoryEntry> = emptyList()
    var reducedMotion: Boolean = true
    var language: AppLanguage = AppLanguage.PL

    override fun loadCustomCards(): List<GameCard> = customCards
    override fun saveCustomCards(cards: List<GameCard>) { customCards = cards }
    override fun loadPlayerNames(): Pair<String, String> = names
    override fun savePlayerNames(first: String, second: String) { names = first to second }
    override fun loadSavedGame(): GameState? = savedGame
    override fun saveGameState(state: GameState) { savedGame = state }
    override fun clearSavedGame() { savedGame = null }
    override fun loadGameHistory(): List<GameHistoryEntry> = history
    override fun saveHistoryEntry(entry: GameHistoryEntry) {
        history = GameHistoryPolicy.upsert(history, entry)
    }
    override fun saveGameHistory(entries: List<GameHistoryEntry>) { history = entries }
    override fun loadReducedMotion(): Boolean = reducedMotion
    override fun saveReducedMotion(enabled: Boolean) { reducedMotion = enabled }
    override fun loadLanguage(): AppLanguage = language
    override fun saveLanguage(language: AppLanguage) { this.language = language }
}
