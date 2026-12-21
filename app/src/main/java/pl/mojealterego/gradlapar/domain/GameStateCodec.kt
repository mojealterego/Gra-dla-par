package pl.mojealterego.gradlapar.domain

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.util.Base64
import java.util.UUID
import java.util.Properties

/**
 * Wersjonowany, czysto lokalny format trwałego zapisu rozgrywki.
 * Format Properties + Base64 jest niezależny od Android Context i można go testować na JVM.
 */
object GameStateCodec {
    private const val VERSION = "9"
    private const val MAX_ITEMS = 1000
    private val encoder = Base64.getUrlEncoder().withoutPadding()
    private val decoder = Base64.getUrlDecoder()

    fun encode(state: GameState): String {
        val properties = Properties()
        properties.setProperty("schema_version", VERSION)
        putText(properties, "session_id", state.sessionId.take(64))
        properties.setProperty("selected_game", state.selectedGame.name)
        properties.setProperty("mood", state.mood.name)
        properties.setProperty("current_player", state.currentPlayer.coerceIn(0, 1).toString())
        properties.setProperty("pawn_count", state.pawnCount.coerceIn(2, 4).toString())
        properties.setProperty("last_dice_roll", state.lastDiceRoll.coerceIn(1, 6).toString())
        properties.setProperty("dice_roll_count", state.diceRollCount.coerceIn(0, 1_000_000_000).toString())
        properties.setProperty("wheel_heat", state.wheelHeat.coerceIn(0, 100).toString())
        properties.setProperty("wheel_rounds", state.wheelRounds.coerceAtLeast(0).toString())
        properties.setProperty("last_wheel_slice", state.lastWheelSlice.coerceIn(-1, 7).toString())
        properties.setProperty("wheel_spin_count", state.wheelSpinCount.coerceIn(0, 1_000_000_000).toString())
        properties.setProperty("protocol_phase", state.protocolPhase.coerceIn(1, 4).toString())
        properties.setProperty("protocol_card_index", state.protocolCardIndex.coerceIn(0, 5).toString())
        properties.setProperty("protocol_bypass_available", state.protocolBypassAvailable.toString())
        properties.setProperty("protocol_cycle", state.protocolCycle.coerceAtLeast(1).toString())
        properties.setProperty("architect_player", state.architectPlayer.coerceIn(0, 1).toString())
        properties.setProperty("radio_silence", state.radioSilence.toString())
        properties.setProperty("sound_enabled", state.soundEnabled.toString())
        properties.setProperty("base_attempts", state.baseAttempts.coerceIn(0, 2).toString())
        properties.setProperty("extra_roll_pending", state.extraRollPending.toString())
        properties.setProperty("active_card_target", state.activeCardTarget?.coerceIn(0, 1)?.toString() ?: "")
        properties.setProperty("active_card_bonus_hearts", state.activeCardBonusHearts.coerceIn(0, 5).toString())
        properties.setProperty("active_wheel_heat_bonus", state.activeWheelHeatBonus.coerceIn(0, 15).toString())
        properties.setProperty("active_card_is_wheel", state.activeCardIsWheel.toString())
        properties.setProperty("winner_player", state.winnerPlayer?.coerceIn(0, 1)?.toString() ?: "")
        putText(properties, "final_prize", state.finalPrize?.take(500) ?: "")
        properties.setProperty("finished", state.finished.toString())
        properties.setProperty("status", encodeText(state.status.take(500)))

        for (index in 0..1) {
            val player = state.players.getOrElse(index) { Player("Gracz " + (index + 1), "•") }
            val prefix = "player." + index + "."
            putText(properties, prefix + "name", player.name.take(64))
            putText(properties, prefix + "avatar", player.avatar.take(16))
            properties.setProperty(prefix + "position", player.position.coerceIn(0, 29).toString())
            properties.setProperty(prefix + "hearts", player.hearts.coerceAtLeast(0).toString())
            properties.setProperty("journey." + index, state.journeyPositions.getOrElse(index) { 0 }.coerceIn(0, 29).toString())

            val pawns = state.ludoPawns.getOrElse(index) { emptyList() }
            for (pawnIndex in 0 until state.pawnCount.coerceIn(2, 4)) {
                val pawn = pawns.getOrElse(pawnIndex) { Pawn() }
                properties.setProperty("ludo." + index + "." + pawnIndex, pawn.progress.coerceIn(-1, 43).toString())
            }
        }

        properties.setProperty("pending_ludo_roll", state.pendingLudoRoll?.coerceIn(1, 6)?.toString() ?: "")
        val movable = state.movablePawns.distinct().filter { it in 0..3 }.take(4)
        properties.setProperty("movable_count", movable.size.toString())
        movable.forEachIndexed { index, pawn -> properties.setProperty("movable." + index, pawn.toString()) }

        properties.setProperty("coupon_count", state.coupons.size.coerceAtMost(MAX_ITEMS).toString())
        state.coupons.take(MAX_ITEMS).forEachIndexed { index, value ->
            putText(properties, "coupon." + index, value.take(500))
        }

        properties.setProperty("custom_card_count", state.customCards.size.coerceAtMost(MAX_ITEMS).toString())
        state.customCards.take(MAX_ITEMS).forEachIndexed { index, card ->
            writeCard(properties, "custom_card." + index, card)
        }

        val usedIds = state.usedCardIds.toList().sorted().take(MAX_ITEMS)
        properties.setProperty("used_card_count", usedIds.size.toString())
        usedIds.forEachIndexed { index, id -> putText(properties, "used_card." + index, id.take(160)) }

        properties.setProperty("active_card_present", (state.activeCard != null).toString())
        state.activeCard?.let { writeCard(properties, "active_card", it) }

        val output = ByteArrayOutputStream()
        properties.store(output, null)
        return output.toString(StandardCharsets.UTF_8.name())
    }

    /**
     * Zwraca null dla nieznanego schematu, uszkodzonych danych lub wartości spoza zakresu.
     * Wywołujący powinien wtedy bezpiecznie rozpocząć nową grę, nie przerywając startu aplikacji.
     */
    fun decode(encoded: String): GameState? = runCatching {
        require(encoded.length <= 2_000_000)
        val properties = Properties()
        properties.load(ByteArrayInputStream(encoded.toByteArray(StandardCharsets.UTF_8)))
        val schemaVersion = properties.getProperty("schema_version") ?: error("Brak wersji zapisu")
        require(schemaVersion == "1" || schemaVersion == "2" || schemaVersion == "3" || schemaVersion == "4" || schemaVersion == "5" || schemaVersion == "6" || schemaVersion == "7" || schemaVersion == "8" || schemaVersion == VERSION)

        val game = enumValue<GameType>(requiredText(properties, "selected_game"))
        val mood = enumValue<Mood>(requiredText(properties, "mood"))
        val currentPlayer = readInt(properties, "current_player", 0, 1)
        val pawnCount = readInt(properties, "pawn_count", 2, 4)
        val players = (0..1).map { index ->
            val prefix = "player." + index + "."
            Player(
                name = readText(properties, prefix + "name").take(64),
                avatar = readText(properties, prefix + "avatar").take(16),
                position = readInt(properties, prefix + "position", 0, 29),
                hearts = readInt(properties, prefix + "hearts", 0, 100000)
            )
        }
        val journeyPositions = (0..1).map { readInt(properties, "journey." + it, 0, 29) }
        val ludoPawns = (0..1).map { player ->
            (0 until pawnCount).map { pawn ->
                Pawn(readInt(properties, "ludo." + player + "." + pawn, -1, 43))
            }
        }

        val pendingText = properties.getProperty("pending_ludo_roll", "").trim()
        val pendingRoll = if (pendingText.isEmpty()) null else pendingText.toInt().also { require(it in 1..6) }
        val movableCount = readInt(properties, "movable_count", 0, 4)
        val movablePawns = (0 until movableCount).map { readInt(properties, "movable." + it, 0, 3) }

        val couponCount = readInt(properties, "coupon_count", 0, MAX_ITEMS)
        val coupons = (0 until couponCount).map { readText(properties, "coupon." + it).take(500) }
        val customCount = readInt(properties, "custom_card_count", 0, MAX_ITEMS)
        val customCards = (0 until customCount).map { readCard(properties, "custom_card." + it) }
        val usedCount = readInt(properties, "used_card_count", 0, MAX_ITEMS)
        val usedCardIds = (0 until usedCount).map { readText(properties, "used_card." + it).take(160) }.toSet()
        val activeCard = if (properties.getProperty("active_card_present") == "true") {
            readCard(properties, "active_card")
        } else null

        GameState(
            sessionId = properties.getProperty("session_id")?.let { String(decoder.decode(it), StandardCharsets.UTF_8).take(64) }?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString(),
            selectedGame = game,
            mood = mood,
            players = players,
            currentPlayer = currentPlayer,
            journeyPositions = journeyPositions,
            lastDiceRoll = readOptionalInt(properties, "last_dice_roll", 1, 6, 1),
            diceRollCount = readOptionalInt(properties, "dice_roll_count", 0, 1_000_000_000, 0),
            ludoPawns = ludoPawns,
            pawnCount = pawnCount,
            pendingLudoRoll = pendingRoll,
            movablePawns = movablePawns,
            baseAttempts = readOptionalInt(properties, "base_attempts", 0, 2, 0),
            extraRollPending = properties.getProperty("extra_roll_pending")?.toBooleanStrictOrNull() ?: false,
            wheelHeat = readInt(properties, "wheel_heat", 0, 100),
            wheelRounds = readInt(properties, "wheel_rounds", 0, 1_000_000),
            lastWheelSlice = readOptionalInt(properties, "last_wheel_slice", -1, 7, -1),
            wheelSpinCount = readOptionalInt(properties, "wheel_spin_count", 0, 1_000_000_000, 0),
            protocolPhase = readInt(properties, "protocol_phase", 1, 4),
            protocolCardIndex = readInt(properties, "protocol_card_index", 0, 5),
            protocolBypassAvailable = properties.getProperty("protocol_bypass_available")?.toBooleanStrictOrNull() ?: false,
            protocolCycle = readInt(properties, "protocol_cycle", 1, 1_000_000),
            architectPlayer = readInt(properties, "architect_player", 0, 1),
            radioSilence = properties.getProperty("radio_silence")?.toBooleanStrictOrNull() ?: false,
            soundEnabled = properties.getProperty("sound_enabled")?.toBooleanStrictOrNull() ?: true,
            coupons = coupons,
            customCards = customCards,
            usedCardIds = usedCardIds,
            activeCard = activeCard,
            activeCardTarget = properties.getProperty("active_card_target")?.takeIf { it.isNotBlank() }?.toInt()?.also { require(it in 0..1) },
            activeCardBonusHearts = readOptionalInt(properties, "active_card_bonus_hearts", 0, 5, 1),
            activeWheelHeatBonus = readOptionalInt(properties, "active_wheel_heat_bonus", 0, 15, 0),
            activeCardIsWheel = properties.getProperty("active_card_is_wheel")?.toBooleanStrictOrNull() ?: false,
            status = readText(properties, "status").take(500),
            winnerPlayer = properties.getProperty("winner_player")?.takeIf { it.isNotBlank() }?.toInt()?.also { require(it in 0..1) },
            finalPrize = properties.getProperty("final_prize")?.takeIf { it.isNotEmpty() }?.let { String(decoder.decode(it), StandardCharsets.UTF_8).take(500) },
            finished = properties.getProperty("finished")?.toBooleanStrictOrNull() ?: false
        )
    }.getOrNull()

    private fun writeCard(properties: Properties, prefix: String, card: GameCard) {
        putText(properties, prefix + ".id", card.id.take(160))
        putText(properties, prefix + ".title", card.title.take(120))
        putText(properties, prefix + ".text", card.text.take(2000))
        properties.setProperty(prefix + ".category", card.category.name)
        properties.setProperty(prefix + ".mood", card.mood.name)
        properties.setProperty(prefix + ".seconds", card.seconds.coerceIn(0, 86400).toString())
        properties.setProperty(prefix + ".custom", card.isCustom.toString())
        properties.setProperty(prefix + ".effect", card.effect.name)
        properties.setProperty(prefix + ".effect_value", card.effectValue.coerceIn(0, 29).toString())
    }

    private fun readCard(properties: Properties, prefix: String): GameCard = GameCard(
        id = readText(properties, prefix + ".id").take(160),
        title = readText(properties, prefix + ".title").take(120),
        text = readText(properties, prefix + ".text").take(2000),
        category = enumValue(requiredText(properties, prefix + ".category")),
        mood = enumValue(requiredText(properties, prefix + ".mood")),
        seconds = readInt(properties, prefix + ".seconds", 0, 86400),
        isCustom = properties.getProperty(prefix + ".custom")?.toBooleanStrictOrNull() ?: false,
        effect = properties.getProperty(prefix + ".effect")?.let { enumValue<CardEffect>(it) } ?: CardEffect.NONE,
        effectValue = readOptionalInt(properties, prefix + ".effect_value", 0, 29, 0)
    )

    private fun putText(properties: Properties, key: String, value: String) {
        properties.setProperty(key, encodeText(value))
    }

    private fun encodeText(value: String): String =
        encoder.encodeToString(value.toByteArray(StandardCharsets.UTF_8))

    private fun readText(properties: Properties, key: String): String {
        val value = properties.getProperty(key) ?: error("Brak pola: " + key)
        return String(decoder.decode(value), StandardCharsets.UTF_8)
    }

    private fun requiredText(properties: Properties, key: String): String =
        properties.getProperty(key) ?: error("Brak pola: " + key)

    private fun readOptionalInt(properties: Properties, key: String, min: Int, max: Int, default: Int): Int {
        val raw = properties.getProperty(key) ?: return default
        val value = raw.toIntOrNull() ?: error("Niepoprawna liczba: " + key)
        require(value in min..max)
        return value
    }

    private fun readInt(properties: Properties, key: String, min: Int, max: Int): Int {
        val value = properties.getProperty(key)?.toIntOrNull() ?: error("Niepoprawna liczba: " + key)
        require(value in min..max)
        return value
    }

    private inline fun <reified T : Enum<T>> enumValue(value: String): T = enumValueOf(value)
}
