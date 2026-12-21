package pl.mojealterego.gradlapar.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import pl.mojealterego.gradlapar.data.GameRepository
import pl.mojealterego.gradlapar.domain.*
import kotlin.random.Random

class GameViewModel(private val repository: GameRepository) : ViewModel() {
    private companion object { const val ROLL_ACTION_DEBOUNCE_NANOS = 300_000_000L }
    private val names = repository.loadPlayerNames()
    private val restored = repository.loadSavedGame()
    private val _state = MutableStateFlow(
        restored?.copy(customCards = repository.loadCustomCards())
            ?: GameState(
                players = listOf(
                    Player(names.first.ifBlank { "Ona" }, "❤️"),
                    Player(names.second.ifBlank { "On" }, "🌙")
                ),
                customCards = repository.loadCustomCards()
            )
    )
    val state: StateFlow<GameState> = _state.asStateFlow()
    private val _history = MutableStateFlow(repository.loadGameHistory())
    val history: StateFlow<List<GameHistoryEntry>> = _history.asStateFlow()
    private val mutationLock = Any()
    private val rollActionGate = ActionDebouncer(ROLL_ACTION_DEBOUNCE_NANOS)

    private fun persistState(updated: GameState) {
        _state.value = updated
        repository.saveGameState(updated)
        val winner = updated.winnerPlayer
        if (updated.finished && winner != null && winner in 0..1) {
            val first = updated.players[0]
            val second = updated.players[1]
            repository.saveHistoryEntry(
                GameHistoryEntry(
                    sessionId = updated.sessionId,
                    selectedGame = updated.selectedGame,
                    playerOneName = first.name,
                    playerTwoName = second.name,
                    playerOneHearts = first.hearts,
                    playerTwoHearts = second.hearts,
                    winnerPlayer = winner,
                    finalPrize = updated.finalPrize,
                    completedAtEpochMillis = System.currentTimeMillis()
                )
            )
            _history.value = repository.loadGameHistory()
        }
    }

    private fun mutate(transform: (GameState) -> GameState) {
        synchronized(mutationLock) {
            persistState(transform(_state.value))
        }
    }

    fun chooseGame(game: GameType) { rollActionGate.reset(); mutate { GameEngine.selectGame(it, game) } }
    fun chooseMood(mood: Mood) = mutate { GameEngine.selectMood(it, mood) }
    fun choosePawnCount(count: Int) = mutate { GameEngine.configurePawnCount(it, count) }
    fun start() { rollActionGate.reset(); mutate { GameEngine.start(it) } }

    fun roll() {
        synchronized(mutationLock) {
            val current = _state.value
            if (!rollActionGate.tryAcquire(System.nanoTime())) return
            val updated = when (current.selectedGame) {
                GameType.JOURNEY -> GameEngine.rollJourney(current, Random.nextInt(1, 7))
                GameType.LUDO_SPICY, GameType.LUDO_CLASSIC -> GameEngine.rollLudo(current, Random.nextInt(1, 7))
                GameType.WHEEL -> GameEngine.spinWheel(current)
                GameType.PROTOCOL -> GameEngine.nextProtocolStep(current)
            }
            persistState(updated)
        }
    }

    fun movePawn(index: Int) = mutate { GameEngine.moveLudoPawn(it, index) }
    fun finishTurn() = mutate { GameEngine.finishTurn(it) }
    fun completeCard() = mutate { GameEngine.completeActiveCard(it, true) }
    fun skipCard() = mutate { GameEngine.completeActiveCard(it, false) }
    fun dismissCard() = mutate { GameEngine.dismissCard(it) }
    fun toggleSilence() = mutate { GameEngine.toggleRadioSilence(it) }
    fun setSoundEnabled(enabled: Boolean) = mutate { GameEngine.setSoundEnabled(it, enabled) }
    fun swapArchitect() = mutate { GameEngine.switchArchitect(it) }
    fun triggerProtocolBypass() = mutate { GameEngine.triggerProtocolBypass(it) }
    fun skipProtocolStep() = synchronized(mutationLock) {
        if (!rollActionGate.tryAcquire(System.nanoTime())) return@synchronized
        val updated = GameEngine.skipProtocolStep(_state.value)
        persistState(updated)
    }
    fun finishProtocolSession() = mutate { GameEngine.finishProtocolSession(it) }
    fun reinitiateProtocolLoop() = mutate { GameEngine.reinitiateProtocolLoop(it) }
    fun chooseFinalPrize(prize: String) = mutate { GameEngine.chooseFinalPrize(it, prize) }

    fun addCard(title: String, text: String, category: CardCategory) {
        synchronized(mutationLock) {
            val updated = GameEngine.addCustomCard(_state.value, title, text, category)
            repository.saveCustomCards(updated.customCards)
            persistState(updated)
        }
    }

    fun saveNames(first: String, second: String) {
        val a = first.trim().take(16).ifBlank { "Gracz 1" }
        val b = second.trim().take(16).ifBlank { "Gracz 2" }
        synchronized(mutationLock) {
            repository.savePlayerNames(a, b)
            val updated = _state.value.copy(players = _state.value.players.mapIndexed { index, player ->
                player.copy(name = if (index == 0) a else b)
            })
            persistState(updated)
        }
    }
}
