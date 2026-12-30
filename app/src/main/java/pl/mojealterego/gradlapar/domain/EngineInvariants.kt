package pl.mojealterego.gradlapar.domain

// Punkt 55 AAA (roadmapa, Etap 2): dalsze testy brzegowe i właściwości
// silnika. Niezmienniki stanu w jednym miejscu — używane przez testy
// właściwości (wszystkie wyniki kostki, pozycje graniczne) oraz panel
// „Spójność gry" w UI. Czysta logika, bez zmiany schematu v9/id/nagród.
object EngineInvariants {

    // Lista naruszeń po polsku; pusta = stan spójny.
    fun validate(state: GameState): List<String> {
        val problems = mutableListOf<String>()
        if (state.players.size != 2) problems += "oczekiwano 2 graczy"
        if (state.currentPlayer !in state.players.indices) problems += "aktywny gracz poza zakresem"
        if (state.architectPlayer !in state.players.indices) problems += "architekt poza zakresem"
        if (state.players.any { it.hearts < 0 }) problems += "ujemne serca"
        if (state.journeyPositions.size != 2 || state.journeyPositions.any { it !in 0..29 }) {
            problems += "pozycje Journey poza 0..29"
        }
        if (state.lastDiceRoll !in 1..6) problems += "wynik kostki poza 1..6"
        if (state.diceRollCount < 0) problems += "ujemny licznik rzutów"
        if (state.pawnCount !in 2..4) problems += "liczba pionków poza 2..4"
        if (state.ludoPawns.size != 2 || state.ludoPawns.any { pawns ->
                pawns.any { it.progress !in -1..43 }
            }) problems += "postęp pionków Ludo poza -1..43"
        if (state.pendingLudoRoll != null && state.pendingLudoRoll !in 1..6) {
            problems += "oczekujący rzut Ludo poza 1..6"
        }
        if (state.movablePawns.any { it !in 0 until state.pawnCount }) {
            problems += "ruchome pionki poza zakresem"
        }
        if (state.baseAttempts !in 0..3) problems += "próby wyjścia z bazy poza 0..3"
        if (state.wheelHeat !in 0..100) problems += "termometr koła poza 0..100"
        if (state.wheelRounds < 0 || state.wheelSpinCount < 0) problems += "ujemne liczniki koła"
        if (state.lastWheelSlice !in -1..7) problems += "pole koła poza -1..7"
        if (state.protocolPhase !in 1..4) problems += "faza protokołu poza 1..4"
        if (state.protocolCycle < 1) problems += "cykl protokołu poniżej 1"
        if (state.activeCardBonusHearts < 0) problems += "ujemny bonus karty"
        if (state.activeCardTarget != null && state.activeCardTarget !in state.players.indices) {
            problems += "cel karty poza zakresem"
        }
        if (state.winnerPlayer != null && state.winnerPlayer !in state.players.indices) {
            problems += "zwycięzca poza zakresem"
        }
        if (state.finalPrize != null && state.finalPrize !in GameEngine.finalPrizes) {
            problems += "nagroda finałowa spoza listy"
        }
        if (state.customCards.size > 1000) problems += "więcej niż 1000 własnych kart"
        return problems
    }

    fun isValid(state: GameState): Boolean = validate(state).isEmpty()

    // Kompletność rejestrów treści (liczby pokazywane w panelu spójności).
    data class ContentSummary(
        val catalogCards: Int,
        val catalogUniqueIds: Int,
        val onlineGames: Int,
        val onlineUniqueIds: Int,
        val libraryGames: Int,
        val libraryUniqueIds: Int,
        val journeyTiles: Int,
        val finalPrizes: Int
    ) {
        val allUnique: Boolean get() =
            catalogCards == catalogUniqueIds &&
                onlineGames == onlineUniqueIds &&
                libraryGames == libraryUniqueIds
    }

    fun contentSummary(): ContentSummary = ContentSummary(
        catalogCards = CardCatalog.cards.size,
        catalogUniqueIds = CardCatalog.cards.map { it.id }.toSet().size,
        onlineGames = OnlineGameRegistry.games.size,
        onlineUniqueIds = OnlineGameRegistry.games.map { it.id }.toSet().size,
        libraryGames = GameLibrary.games.size,
        libraryUniqueIds = GameLibrary.games.map { it.id }.toSet().size,
        journeyTiles = GameEngine.journeyTileCategories.size,
        finalPrizes = GameEngine.finalPrizes.size
    )
}
