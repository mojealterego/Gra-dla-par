package pl.mojealterego.gradlapar.domain

import kotlin.random.Random

object GameEngine {
    private val journeyCategories = listOf(
        CardCategory.QUESTION, CardCategory.AFFECTION, CardCategory.CHALLENGE, CardCategory.TOGETHER,
        CardCategory.SURPRISE, CardCategory.QUESTION, CardCategory.COUPON, CardCategory.AFFECTION,
        CardCategory.CHALLENGE, CardCategory.TOGETHER, CardCategory.QUESTION, CardCategory.AFFECTION,
        CardCategory.SURPRISE, CardCategory.CHALLENGE, CardCategory.COUPON, CardCategory.QUESTION,
        CardCategory.TOGETHER, CardCategory.AFFECTION, CardCategory.CHALLENGE, CardCategory.QUESTION,
        CardCategory.SURPRISE, CardCategory.AFFECTION, CardCategory.TOGETHER, CardCategory.CHALLENGE,
        CardCategory.QUESTION, CardCategory.COUPON, CardCategory.AFFECTION, CardCategory.SURPRISE
    )

    fun start(state: GameState, game: GameType = state.selectedGame): GameState {
        val count = state.pawnCount.coerceIn(2, 4)
        return state.copy(
            selectedGame = game, currentPlayer = 0, journeyPositions = listOf(0, 0),
            ludoPawns = listOf(List(count) { Pawn() }, List(count) { Pawn() }),
            pendingLudoRoll = null, movablePawns = emptyList(), wheelHeat = 0, wheelRounds = 0,
            protocolPhase = 1, protocolCardIndex = 0, protocolCycle = 1,
            coupons = emptyList(), usedCardIds = emptySet(), activeCard = null, finished = false,
            status = "Zaczyna " + state.players[0].name + ". Powodzenia!"
        )
    }

    fun rollJourney(state: GameState, dice: Int): GameState {
        require(dice in 1..6)
        if (state.finished || state.selectedGame != GameType.JOURNEY) return state
        val player = state.currentPlayer
        val next = (state.journeyPositions[player] + dice).coerceAtMost(29)
        val positions = state.journeyPositions.toMutableList().also { it[player] = next }
        if (next == 29) return state.copy(journeyPositions = positions, finished = true, status = state.players[player].name + " dociera do finału!")
        val category = journeyCategories[(next - 1).coerceAtLeast(0) % journeyCategories.size]
        return drawForCategory(state.copy(journeyPositions = positions), category, "Pole " + (next + 1))
    }

    fun rollLudo(state: GameState, dice: Int): GameState {
        require(dice in 1..6)
        if (state.finished || (state.selectedGame != GameType.LUDO_SPICY && state.selectedGame != GameType.LUDO_CLASSIC)) return state
        val pawns = state.ludoPawns[state.currentPlayer]
        val movable = pawns.indices.filter { index ->
            val progress = pawns[index].progress
            if (progress == -1) dice == 6 else progress + dice <= 43
        }
        if (movable.isEmpty()) {
            val nextPlayer = if (dice == 6) state.currentPlayer else 1 - state.currentPlayer
            return state.copy(currentPlayer = nextPlayer, status = "Brak możliwego ruchu. " + state.players[nextPlayer].name + " — Twoja kolej.")
        }
        return state.copy(pendingLudoRoll = dice, movablePawns = movable, status = "Wybierz pionek do ruchu: " + movable.size + " możliwe.")
    }

    fun moveLudoPawn(state: GameState, pawnIndex: Int): GameState {
        val dice = state.pendingLudoRoll ?: return state
        if (pawnIndex !in state.movablePawns) return state
        val player = state.currentPlayer
        val own = state.ludoPawns[player].toMutableList()
        val old = own[pawnIndex].progress
        val progress = if (old == -1) 0 else old + dice
        own[pawnIndex] = Pawn(progress)
        val all = state.ludoPawns.toMutableList().also { it[player] = own }
        val captured = mutableListOf<String>()
        if (state.selectedGame == GameType.LUDO_SPICY && progress in 0..39) {
            val track = (progress + if (player == 0) 0 else 20) % 40
            val other = 1 - player
            val otherPawns = all[other].toMutableList()
            otherPawns.indices.forEach { index ->
                val op = otherPawns[index].progress
                val otherTrack = if (op in 0..39) (op + if (other == 0) 0 else 20) % 40 else -1
                if (otherTrack == track && track != 0 && track != 20) {
                    otherPawns[index] = Pawn()
                    captured.add(state.players[other].name)
                }
            }
            all[other] = otherPawns
        }
        val winner = own.all { it.progress >= 40 }
        val coupons = if (progress >= 40 && old < 40 && state.selectedGame == GameType.LUDO_SPICY) state.coupons + "Złoty kupon — pionek dotarł do domku" else state.coupons
        val nextPlayer = if (winner) player else if (dice == 6) player else 1 - player
        return state.copy(
            ludoPawns = all, pendingLudoRoll = null, movablePawns = emptyList(), currentPlayer = nextPlayer,
            coupons = coupons, finished = winner,
            status = when {
                winner -> state.players[player].name + " wygrywa Chińczyka!"
                captured.isNotEmpty() -> "Zbicie pionka! " + state.players[1 - player].name + " wraca do bazy."
                else -> "Ruch wykonany. Teraz: " + state.players[nextPlayer].name
            }
        )
    }

    fun spinWheel(state: GameState, random: Random = Random.Default): GameState {
        if (state.finished || state.selectedGame != GameType.WHEEL) return state
        val categories = listOf(CardCategory.QUESTION, CardCategory.AFFECTION, CardCategory.CHALLENGE, CardCategory.COUPON, CardCategory.TOGETHER, CardCategory.SURPRISE)
        val category = categories[random.nextInt(categories.size)]
        val heat = (state.wheelHeat + 20).coerceAtMost(100)
        val next = state.copy(wheelHeat = heat, wheelRounds = state.wheelRounds + 1, finished = heat == 100)
        return drawForCategory(next, category, "Koło wskazało: " + category.label)
    }

    fun nextProtocolStep(state: GameState): GameState {
        if (state.selectedGame != GameType.PROTOCOL || state.finished) return state
        val nextIndex = state.protocolCardIndex + 1
        val maxCards = if (state.protocolPhase == 4) 3 else 3
        return if (nextIndex < maxCards) state.copy(protocolCardIndex = nextIndex, status = "Kolejny krok protokołu.")
        else if (state.protocolPhase < 4) state.copy(protocolPhase = state.protocolPhase + 1, protocolCardIndex = 0, status = "Rozpoczyna się faza " + (state.protocolPhase + 1) + ".")
        else state.copy(protocolPhase = 1, protocolCardIndex = 0, protocolCycle = state.protocolCycle + 1, status = "Nowy cykl protokołu.")
    }

    fun toggleRadioSilence(state: GameState) = state.copy(radioSilence = !state.radioSilence)
    fun switchArchitect(state: GameState) = state.copy(architectPlayer = 1 - state.architectPlayer)

    fun addCustomCard(state: GameState, title: String, text: String, category: CardCategory): GameState {
        val cleanTitle = title.trim().take(45)
        val cleanText = text.trim().take(260)
        if (cleanTitle.isBlank() || cleanText.isBlank()) return state.copy(status = "Uzupełnij tytuł i treść karty.")
        val card = GameCard("custom-" + System.currentTimeMillis().toString(), cleanTitle, cleanText, category, state.mood, isCustom = true)
        return state.copy(customCards = state.customCards + card, status = "Dodano własną kartę.")
    }

    fun addCoupon(state: GameState, coupon: String) = state.copy(coupons = state.coupons + coupon.take(160))

    fun selectGame(state: GameState, game: GameType) = state.copy(selectedGame = game, status = "Wybrano: " + game.title)
    fun selectMood(state: GameState, mood: Mood) = state.copy(mood = mood)

    private fun drawForCategory(state: GameState, category: CardCategory, prefix: String): GameState {
        val all = CardCatalog.cards + state.customCards
        val filtered = all.filter { it.category == category && (state.mood == Mood.MIXED || it.mood == Mood.MIXED || it.mood == state.mood) }
        val pool = if (filtered.isNotEmpty()) filtered else all.filter { it.category == category }
        if (pool.isEmpty()) return state.copy(status = prefix + ". Brak kart w tej kategorii.")
        val available = pool.filterNot { state.usedCardIds.contains(it.id) }.ifEmpty { pool }
        val selected = available.random()
        val coupons = if (selected.category == CardCategory.COUPON) state.coupons + selected.text else state.coupons
        return state.copy(activeCard = selected, usedCardIds = if (available === pool) emptySet() else state.usedCardIds + selected.id, coupons = coupons, status = prefix + ". " + selected.title)
    }
}
