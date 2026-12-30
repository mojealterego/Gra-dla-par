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
    private val _reducedMotion = MutableStateFlow(repository.loadReducedMotion())
    val reducedMotion: StateFlow<Boolean> = _reducedMotion.asStateFlow()
    private val _language = MutableStateFlow(repository.loadLanguage())
    val language: StateFlow<AppLanguage> = _language.asStateFlow()
    private val _panelSessions = MutableStateFlow(repository.loadPanelSessions())
    val panelSessions: StateFlow<PanelSessions> = _panelSessions.asStateFlow()
    // Punkt 70: onboarding pierwszego uruchomienia (poza schematem v9).
    private val _onboarding = MutableStateFlow(repository.loadOnboarding())
    val onboarding: StateFlow<OnboardingState> = _onboarding.asStateFlow()
    // Punkt 72/73: profil pary i historia wieczorów (poza schematem v9).
    private val _coupleProfile = MutableStateFlow(repository.loadCoupleProfile())
    val coupleProfile: StateFlow<CoupleProfile> = _coupleProfile.asStateFlow()
    private val _eveningHistory = MutableStateFlow(repository.loadEveningHistory())
    val eveningHistory: StateFlow<List<EveningLogEntry>> = _eveningHistory.asStateFlow()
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
    fun setLanguage(language: AppLanguage) {
        _language.value = language
        repository.saveLanguage(language)
    }
    // Persystencja paneli: każda gra zapisuje tylko swoją sesję, reszta zostaje.
    fun saveRoyalPartySession(session: RoyalPartySession?) = updatePanelSessions { it.copy(royalParty = session) }
    fun saveChemiaSession(session: ChemiaSession) = updatePanelSessions { it.copy(chemia = session) }
    fun saveRoyalSession(session: RoyalSession) = updatePanelSessions { it.copy(royal = session) }
    // Punkt 57: sesje paneli 45-47/50/52, ten sam klucz panel_sessions_v1.
    fun saveBoundarySession(session: BoundaryMapSession) = updatePanelSessions { it.copy(boundary = session) }
    fun saveFiveSensesSession(session: FiveSensesSession) = updatePanelSessions { it.copy(fiveSenses = session) }
    fun saveDateCouponsSession(session: DateCouponsSession) = updatePanelSessions { it.copy(dateCoupons = session) }
    fun saveGratitudeSession(session: GratitudeSession) = updatePanelSessions { it.copy(gratitude = session) }
    fun saveQuickEveningSession(session: QuickEveningSession) = updatePanelSessions { it.copy(quickEvening = session) }

    private fun updatePanelSessions(transform: (PanelSessions) -> PanelSessions) {
        synchronized(mutationLock) {
            val updated = transform(_panelSessions.value)
            if (updated != _panelSessions.value) {
                _panelSessions.value = updated
                repository.savePanelSessions(updated)
            }
        }
    }

    private fun updateOnboarding(transform: (OnboardingState) -> OnboardingState) {
        synchronized(mutationLock) {
            val updated = transform(_onboarding.value)
            if (updated != _onboarding.value) {
                _onboarding.value = updated
                repository.saveOnboarding(updated)
            }
        }
    }
    fun acknowledgeOnboardingConsent(acknowledged: Boolean) =
        updateOnboarding { OnboardingFlow.acknowledgeConsent(it, acknowledged) }
    // Punkt 129: osobna deklaracja 18+ (nie mylić ze zgodą na zasady).
    fun confirmOnboardingAge18(confirmed: Boolean) =
        updateOnboarding { OnboardingFlow.confirmAge18(it, confirmed) }
    fun chooseOnboardingMood(mood: Mood) {
        updateOnboarding { OnboardingFlow.chooseMood(it, mood) }
        chooseMood(mood)
    }
    fun advanceOnboarding() = updateOnboarding { OnboardingFlow.advance(it) }
    fun backOnboarding() = updateOnboarding { OnboardingFlow.back(it) }
    fun skipOnboarding() = updateOnboarding { OnboardingFlow.skip(it) }
    fun restartOnboarding() = updateOnboarding { OnboardingFlow.restart() }

    fun saveCoupleProfile(profile: CoupleProfile) {
        synchronized(mutationLock) {
            _coupleProfile.value = profile.sanitized()
            repository.saveCoupleProfile(_coupleProfile.value)
        }
    }
    fun logEvening(entry: EveningLogEntry) {
        synchronized(mutationLock) {
            _eveningHistory.value = EveningHistory.upsert(_eveningHistory.value, entry)
            repository.saveEveningHistory(_eveningHistory.value)
        }
    }
    fun removeEvening(epochDay: Long) {
        synchronized(mutationLock) {
            _eveningHistory.value = EveningHistory.remove(_eveningHistory.value, epochDay)
            repository.saveEveningHistory(_eveningHistory.value)
        }
    }

    fun setReducedMotion(enabled: Boolean) {
        _reducedMotion.value = enabled
        repository.saveReducedMotion(enabled)
    }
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

    fun exportBackup(): String =
        BackupCodec.encode(_state.value.customCards, _history.value)

    /** Import zastępuje własne karty i historię; uszkodzona kopia niczego nie zmienia. */
    fun importBackup(raw: String): Boolean {
        val decoded = BackupCodec.decode(raw) ?: return false
        synchronized(mutationLock) {
            repository.saveCustomCards(decoded.customCards)
            repository.saveGameHistory(decoded.history)
            _history.value = repository.loadGameHistory()
            persistState(_state.value.copy(customCards = decoded.customCards))
        }
        return true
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

