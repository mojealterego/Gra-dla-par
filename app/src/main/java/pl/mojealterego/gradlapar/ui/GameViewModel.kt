package pl.mojealterego.gradlapar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.mojealterego.gradlapar.data.GameRepository
import pl.mojealterego.gradlapar.domain.GameEngine
import pl.mojealterego.gradlapar.domain.GameState
import pl.mojealterego.gradlapar.domain.GameType
import pl.mojealterego.gradlapar.domain.Mood
import kotlin.random.Random

class GameViewModel(private val repository: GameRepository) : ViewModel() {
    private val names = repository.loadPlayerNames()
    private val _state = MutableStateFlow(
        GameState(
            players = listOf(
                pl.mojealterego.gradlapar.domain.Player(names.first.ifBlank { "Ona" }, "❤️"),
                pl.mojealterego.gradlapar.domain.Player(names.second.ifBlank { "On" }, "🌙")
            ),
            customCards = repository.loadCustomCards()
        )
    )
    val state: StateFlow<GameState> = _state.asStateFlow()

    fun chooseGame(game: GameType) = _state.update { GameEngine.selectGame(it, game) }
    fun chooseMood(mood: Mood) = _state.update { GameEngine.selectMood(it, mood) }
    fun start() = _state.update { GameEngine.start(it) }
    fun roll() {
        _state.update { current ->
            when (current.selectedGame) {
                GameType.JOURNEY -> GameEngine.rollJourney(current, Random.nextInt(1, 7))
                GameType.LUDO_SPICY, GameType.LUDO_CLASSIC -> GameEngine.rollLudo(current, Random.nextInt(1, 7))
                GameType.WHEEL -> GameEngine.spinWheel(current)
                GameType.PROTOCOL -> GameEngine.nextProtocolStep(current)
            }
        }
    }
    fun movePawn(index: Int) = _state.update { GameEngine.moveLudoPawn(it, index) }
    fun toggleSilence() = _state.update { GameEngine.toggleRadioSilence(it) }
    fun swapArchitect() = _state.update { GameEngine.switchArchitect(it) }
    fun addCard(title: String, text: String, category: pl.mojealterego.gradlapar.domain.CardCategory) {
        _state.update { GameEngine.addCustomCard(it, title, text, category) }
        repository.saveCustomCards(_state.value.customCards)
    }
    fun saveNames(first: String, second: String) {
        val cleanFirst = first.trim().take(16).ifBlank { "Gracz 1" }
        val cleanSecond = second.trim().take(16).ifBlank { "Gracz 2" }
        repository.savePlayerNames(cleanFirst, cleanSecond)
        _state.update { current ->
            current.copy(players = current.players.mapIndexed { index, player ->
                player.copy(name = if (index == 0) cleanFirst else cleanSecond)
            })
        }
    }
}
