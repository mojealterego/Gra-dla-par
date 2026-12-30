package pl.mojealterego.gradlapar.domain

import java.io.StringReader
import java.io.StringWriter
import java.nio.charset.StandardCharsets
import java.util.Base64
import java.util.Properties

/**
 * Versioned, deterministic local format for a bounded game history.
 * Text fields are Base64-encoded UTF-8 so Polish characters, emoji and separators
 * cannot corrupt the Properties structure.
 */
object GameHistoryCodec {
    private const val VERSION = "1"
    private const val PREFIX = "entry."

    fun encode(entries: List<GameHistoryEntry>): String {
        val normalized = entries.fold(emptyList<GameHistoryEntry>()) { current, entry ->
            GameHistoryPolicy.upsert(current, entry)
        }.take(GameHistoryPolicy.MAX_ENTRIES)
        val properties = Properties()
        properties.setProperty("schema_version", VERSION)
        properties.setProperty("count", normalized.size.toString())
        normalized.forEachIndexed { index, entry ->
            val prefix = PREFIX + index + "."
            putText(properties, prefix + "session_id", entry.sessionId)
            properties.setProperty(prefix + "game", entry.selectedGame.name)
            putText(properties, prefix + "player_one_name", entry.playerOneName.take(64))
            putText(properties, prefix + "player_two_name", entry.playerTwoName.take(64))
            properties.setProperty(prefix + "player_one_hearts", entry.playerOneHearts.toString())
            properties.setProperty(prefix + "player_two_hearts", entry.playerTwoHearts.toString())
            properties.setProperty(prefix + "winner", entry.winnerPlayer.toString())
            properties.setProperty(prefix + "has_final_prize", (entry.finalPrize != null).toString())
            putText(properties, prefix + "final_prize", entry.finalPrize?.take(500).orEmpty())
            properties.setProperty(prefix + "completed_at", entry.completedAtEpochMillis.toString())
        }
        return StringWriter().also { properties.store(it, null) }.toString()
    }

    fun decode(raw: String?): List<GameHistoryEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val properties = Properties().apply { load(StringReader(raw)) }
            require(properties.getProperty("schema_version") == VERSION)
            val count = properties.getProperty("count")?.toIntOrNull() ?: error("Missing history count")
            require(count in 0..GameHistoryPolicy.MAX_ENTRIES)
            (0 until count).fold(emptyList<GameHistoryEntry>()) { entries, index ->
                val prefix = PREFIX + index + "."
                val game = properties.getProperty(prefix + "game")?.let(GameType::valueOf)
                    ?: error("Missing history game")
                val winner = properties.getProperty(prefix + "winner")?.toIntOrNull()
                    ?: error("Missing history winner")
                val completedAt = properties.getProperty(prefix + "completed_at")?.toLongOrNull()
                    ?: error("Missing history timestamp")
                val hasPrize = properties.getProperty(prefix + "has_final_prize")?.toBooleanStrictOrNull()
                    ?: error("Missing history prize flag")
                val prize = readText(properties, prefix + "final_prize").takeIf { hasPrize }
                val entry = GameHistoryEntry(
                    sessionId = readText(properties, prefix + "session_id").take(64),
                    selectedGame = game,
                    playerOneName = readText(properties, prefix + "player_one_name").take(64),
                    playerTwoName = readText(properties, prefix + "player_two_name").take(64),
                    playerOneHearts = readInt(properties, prefix + "player_one_hearts", 0, Int.MAX_VALUE),
                    playerTwoHearts = readInt(properties, prefix + "player_two_hearts", 0, Int.MAX_VALUE),
                    winnerPlayer = winner,
                    finalPrize = prize?.take(500),
                    completedAtEpochMillis = completedAt
                )
                GameHistoryPolicy.upsert(entries, entry)
            }
        }.getOrDefault(emptyList())
    }

    private fun putText(properties: Properties, key: String, value: String) {
        properties.setProperty(key, Base64.getEncoder().encodeToString(value.toByteArray(StandardCharsets.UTF_8)))
    }

    private fun readText(properties: Properties, key: String): String {
        val encoded = properties.getProperty(key) ?: error("Missing history field: " + key)
        return String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8)
    }

    private fun readInt(properties: Properties, key: String, min: Int, max: Int): Int {
        val value = properties.getProperty(key)?.toIntOrNull() ?: error("Invalid history number: " + key)
        require(value in min..max)
        return value
    }
}