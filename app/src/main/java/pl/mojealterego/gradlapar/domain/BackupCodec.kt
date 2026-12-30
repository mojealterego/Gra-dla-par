package pl.mojealterego.gradlapar.domain

import java.io.StringReader
import java.io.StringWriter
import java.nio.charset.StandardCharsets
import java.util.Base64
import java.util.Properties

data class BackupData(
    val customCards: List<GameCard>,
    val history: List<GameHistoryEntry>
)

/**
 * Wersjonowany eksport/import własnych kart i historii sesji do tekstu,
 * który można skopiować i wkleić na innym urządzeniu. Format spójny
 * z GameHistoryCodec/GameStateCodec: Properties + Base64 UTF-8 dla pól
 * tekstowych, więc polskie znaki i emoji nie psują struktury.
 * Import jest walidowany w całości: uszkodzona albo nieznana kopia
 * zwraca null i niczego nie nadpisuje.
 */
object BackupCodec {
    private const val VERSION = "1"
    const val MAX_CUSTOM_CARDS = 1000
    const val MAX_BACKUP_CHARS = 2_000_000

    fun encode(customCards: List<GameCard>, history: List<GameHistoryEntry>): String {
        val cards = customCards.take(MAX_CUSTOM_CARDS)
        val properties = Properties()
        properties.setProperty("backup_version", VERSION)
        properties.setProperty("card_count", cards.size.toString())
        cards.forEachIndexed { index, card ->
            val prefix = "card.$index."
            putText(properties, prefix + "id", card.id.take(160))
            putText(properties, prefix + "title", card.title.take(45))
            putText(properties, prefix + "text", card.text.take(260))
            properties.setProperty(prefix + "category", card.category.name)
            properties.setProperty(prefix + "mood", card.mood.name)
            properties.setProperty(prefix + "seconds", card.seconds.coerceIn(0, 86400).toString())
            properties.setProperty(prefix + "effect", card.effect.name)
            properties.setProperty(prefix + "effect_value", card.effectValue.coerceIn(0, 29).toString())
        }
        putText(properties, "history", GameHistoryCodec.encode(history))
        return StringWriter().also { properties.store(it, null) }.toString()
    }

    fun decode(raw: String?): BackupData? {
        if (raw.isNullOrBlank() || raw.length > MAX_BACKUP_CHARS) return null
        return runCatching {
            val properties = Properties().apply { load(StringReader(raw)) }
            require(properties.getProperty("backup_version") == VERSION)
            val count = properties.getProperty("card_count")?.toIntOrNull()
                ?: error("Missing card count")
            require(count in 0..MAX_CUSTOM_CARDS)
            val cards = (0 until count).map { index ->
                val prefix = "card.$index."
                val id = readText(properties, prefix + "id")
                val title = readText(properties, prefix + "title")
                val text = readText(properties, prefix + "text")
                require(id.isNotBlank() && id.length <= 160)
                require(title.isNotBlank() && title.length <= 45)
                require(text.isNotBlank() && text.length <= 260)
                val category = properties.getProperty(prefix + "category")
                    ?.let(CardCategory::valueOf) ?: error("Missing card category")
                val mood = properties.getProperty(prefix + "mood")
                    ?.let(Mood::valueOf) ?: error("Missing card mood")
                val effect = properties.getProperty(prefix + "effect")
                    ?.let(CardEffect::valueOf) ?: error("Missing card effect")
                val seconds = properties.getProperty(prefix + "seconds")?.toIntOrNull()
                    ?: error("Missing card seconds")
                require(seconds in 0..86400)
                val effectValue = properties.getProperty(prefix + "effect_value")?.toIntOrNull()
                    ?: error("Missing card effect value")
                require(effectValue in 0..29)
                GameCard(id, title, text, category, mood, seconds, true, effect, effectValue)
            }
            require(cards.map { it.id }.toSet().size == cards.size)
            val historyRaw = readText(properties, "history")
            val history = GameHistoryCodec.decode(historyRaw)
            require(history.size <= GameHistoryPolicy.MAX_ENTRIES)
            BackupData(cards, history)
        }.getOrNull()
    }

    private fun putText(properties: Properties, key: String, value: String) {
        properties.setProperty(
            key,
            Base64.getEncoder().encodeToString(value.toByteArray(StandardCharsets.UTF_8))
        )
    }

    private fun readText(properties: Properties, key: String): String {
        val raw = properties.getProperty(key) ?: error("Missing $key")
        return String(Base64.getDecoder().decode(raw), StandardCharsets.UTF_8)
    }
}
