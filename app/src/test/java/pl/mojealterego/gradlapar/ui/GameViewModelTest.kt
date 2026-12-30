package pl.mojealterego.gradlapar.ui

import org.junit.Assert.*
import org.junit.Test
import pl.mojealterego.gradlapar.data.GameRepository
import pl.mojealterego.gradlapar.domain.*

// Punkt 59 AAA (a8): testy jednostkowe GameViewModel — bramka szybkich
// rzutów (ActionDebouncer 300 ms) i mutacje stanu przez fałszywe
// repozytorium w pamięci. Bez Androida: ViewModel zależy tylko od
// interfejsu GameRepository, więc test działa jako zwykły unit test.
class GameViewModelTest {

    private class FakeRepository : GameRepository {
        var customCards: List<GameCard> = emptyList()
        var names: Pair<String, String> = "Ala" to "Bartek"
        var savedGame: GameState? = null
        var savedGameWrites = 0
        var history: List<GameHistoryEntry> = emptyList()
        var reducedMotion = false
        var language = AppLanguage.PL
        var panelSessions = PanelSessions()
        var panelWrites = 0

        override fun loadCustomCards(): List<GameCard> = customCards
        override fun saveCustomCards(cards: List<GameCard>) { customCards = cards }
        override fun loadPlayerNames(): Pair<String, String> = names
        override fun savePlayerNames(first: String, second: String) { names = first to second }
        override fun loadSavedGame(): GameState? = savedGame
        override fun saveGameState(state: GameState) { savedGame = state; savedGameWrites++ }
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
        override fun loadPanelSessions(): PanelSessions = panelSessions
        override fun savePanelSessions(sessions: PanelSessions) {
            panelSessions = sessions; panelWrites++
        }
    }

    @Test fun initialStateComesFromRepository() {
        val repository = FakeRepository().apply {
            language = AppLanguage.EN
            reducedMotion = true
            panelSessions = PanelSessions(chemia = ChemiaSession(heat = 40))
        }
        val viewModel = GameViewModel(repository)
        assertEquals(listOf("Ala", "Bartek"), viewModel.state.value.players.map { it.name })
        assertEquals(AppLanguage.EN, viewModel.language.value)
        assertTrue(viewModel.reducedMotion.value)
        assertEquals(40, viewModel.panelSessions.value.chemia!!.heat)
    }

    @Test fun mutationsPersistState() {
        val repository = FakeRepository()
        val viewModel = GameViewModel(repository)
        viewModel.chooseGame(GameType.WHEEL)
        assertEquals(GameType.WHEEL, viewModel.state.value.selectedGame)
        assertEquals(GameType.WHEEL, repository.savedGame!!.selectedGame)
        viewModel.chooseMood(Mood.ROMANTIC)
        assertEquals(Mood.ROMANTIC, repository.savedGame!!.mood)
        viewModel.setSoundEnabled(false)
        assertFalse(repository.savedGame!!.soundEnabled)
        assertTrue(repository.savedGameWrites >= 3)
    }

    @Test fun saveNamesTrimsLimitsAndDefaults() {
        val repository = FakeRepository()
        val viewModel = GameViewModel(repository)
        viewModel.saveNames("  Celina  ", "   ")
        assertEquals("Celina", viewModel.state.value.players[0].name)
        assertEquals("Gracz 2", viewModel.state.value.players[1].name)
        assertEquals("Celina" to "Gracz 2", repository.names)
        viewModel.saveNames("12345678901234567890", "Bartek")
        assertEquals(16, viewModel.state.value.players[0].name.length)
    }

    @Test fun rollGateBlocksImmediateDuplicateRoll() {
        val viewModel = GameViewModel(FakeRepository())
        viewModel.chooseGame(GameType.JOURNEY)
        viewModel.start()
        viewModel.roll()
        assertEquals(1, viewModel.state.value.diceRollCount)
        // Natychmiastowy drugi rzut: bramka 300 ms odrzuca duplikat,
        // także po pominięciu karty (pominięcie nie resetuje bramki).
        viewModel.skipCard()
        viewModel.roll()
        assertEquals(1, viewModel.state.value.diceRollCount)
        // Nowa gra resetuje bramkę i licznik rzutów.
        viewModel.start()
        assertEquals(0, viewModel.state.value.diceRollCount)
        viewModel.roll()
        assertEquals(1, viewModel.state.value.diceRollCount)
    }

    @Test fun completeAndSkipWithoutCardAreNoOps() {
        val viewModel = GameViewModel(FakeRepository())
        val before = viewModel.state.value
        viewModel.completeCard()
        viewModel.skipCard()
        assertEquals(before.players.map { it.hearts }, viewModel.state.value.players.map { it.hearts })
        assertNull(viewModel.state.value.activeCard)
        // Nagroda finałowa przed końcem gry też jest no-opem.
        viewModel.chooseFinalPrize(GameEngine.finalPrizes.first())
        assertNull(viewModel.state.value.finalPrize)
    }

    @Test fun panelSessionSavesMergeWithoutClobbering() {
        val repository = FakeRepository()
        val viewModel = GameViewModel(repository)
        viewModel.saveChemiaSession(ChemiaSession(heat = 24, chain = 2))
        viewModel.saveBoundarySession(BoundaryMapSession().answer(0, 0, ComfortLevel.YES))
        viewModel.saveGratitudeSession(GratitudeSession().add(20_000L, 1, "Dziękuję"))
        viewModel.saveQuickEveningSession(QuickEveningSession().complete(0))
        val saved = repository.panelSessions
        assertEquals(24, saved.chemia!!.heat)
        assertEquals(ComfortLevel.YES, saved.boundary!!.answers[0][0])
        assertEquals(1, saved.gratitude!!.totalEntries)
        assertEquals(setOf(0), saved.quickEvening!!.done)
        assertEquals(saved, viewModel.panelSessions.value)
        // Zapis identycznej sesji nie pisze ponownie do repozytorium.
        val writes = repository.panelWrites
        viewModel.saveChemiaSession(ChemiaSession(heat = 24, chain = 2))
        assertEquals(writes, repository.panelWrites)
    }

    @Test fun languageAndReducedMotionPersist() {
        val repository = FakeRepository()
        val viewModel = GameViewModel(repository)
        viewModel.setLanguage(AppLanguage.EN)
        viewModel.setReducedMotion(true)
        assertEquals(AppLanguage.EN, repository.language)
        assertTrue(repository.reducedMotion)
        assertEquals(AppLanguage.EN, viewModel.language.value)
        assertTrue(viewModel.reducedMotion.value)
    }

    @Test fun addCardValidatesAndPersists() {
        val repository = FakeRepository()
        val viewModel = GameViewModel(repository)
        viewModel.addCard("  ", "treść", CardCategory.QUESTION)
        assertTrue(viewModel.state.value.customCards.isEmpty())
        viewModel.addCard("Nasza karta", "Zróbcie coś miłego.", CardCategory.AFFECTION)
        assertEquals(1, viewModel.state.value.customCards.size)
        assertEquals(1, repository.customCards.size)
        assertEquals("Nasza karta", repository.customCards.first().title)
    }

    @Test fun backupImportRejectsCorruptAndRestoresValid() {
        val repository = FakeRepository()
        val viewModel = GameViewModel(repository)
        viewModel.addCard("Karta", "Treść karty.", CardCategory.TOGETHER)
        val exported = viewModel.exportBackup()
        assertFalse(viewModel.importBackup("to nie jest kopia zapasowa"))
        assertEquals(1, viewModel.state.value.customCards.size)

        val freshRepository = FakeRepository()
        val fresh = GameViewModel(freshRepository)
        assertTrue(fresh.importBackup(exported))
        assertEquals(1, fresh.state.value.customCards.size)
        assertEquals("Karta", fresh.state.value.customCards.first().title)
        assertEquals(1, freshRepository.customCards.size)
    }
}
