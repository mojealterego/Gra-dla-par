package pl.mojealterego.gradlapar.domain

/**
 * Kontrakt protokołu online klient <-> serwer (punkt 33).
 * Czysta domena: typy wiadomości, wersjonowanie, kody błędów, idempotencja
 * oraz serializacja tekstowa `klucz=wartość` (bez zależności JSON w domenie,
 * spójnie z BackupCodec). Pełna specyfikacja: docs/API_CONTRACT.md.
 * Serwer (server/) implementuje te same nazwy typów i pól.
 */
object OnlineProtocol {
    const val VERSION = 1
    const val MAX_PAYLOAD_CHARS = 8_000
    const val MAX_ID_CHARS = 64
}

enum class OnlineMessageType {
    HELLO, AUTH, AGE_VERIFIED, QUEUE_JOIN, QUEUE_LEAVE, MATCH_FOUND,
    ROOM_CREATE, ROOM_JOIN, ROOM_LEAVE, GAME_EVENT, GAME_STATE,
    CAMERA_CONSENT, GADGET_COMMAND, GADGET_STOP,
    RTC_OFFER, RTC_ANSWER, RTC_ICE, RTC_CONFIG,
    CHAT_TEXT, CHAT_VOICE_START, CHAT_VOICE_END,
    DATING_PROFILE, DATING_MATCH, DATING_ACCEPT,
    BLOCK, UNBLOCK, BLOCK_LIST, REPORT, ERROR, PING, PONG
}

enum class OnlineErrorCode {
    BAD_REQUEST, UNSUPPORTED_VERSION, UNAUTHENTICATED, AGE_NOT_VERIFIED,
    FORBIDDEN, NOT_FOUND, CONFLICT, RATE_LIMITED, PAYLOAD_TOO_LARGE,
    CONSENT_REQUIRED, BLOCKED, SERVER_ERROR
}

data class OnlineMessage(
    val type: OnlineMessageType,
    val version: Int = OnlineProtocol.VERSION,
    /** Klucz idempotencji: ponowienie z tym samym kluczem nie dubluje efektu. */
    val idempotencyKey: String,
    val sessionId: String? = null,
    val senderId: String? = null,
    val fields: Map<String, String> = emptyMap()
) {
    fun validationErrors(): List<OnlineErrorCode> = buildList {
        if (version != OnlineProtocol.VERSION) add(OnlineErrorCode.UNSUPPORTED_VERSION)
        if (idempotencyKey.isBlank() || idempotencyKey.length > OnlineProtocol.MAX_ID_CHARS) {
            add(OnlineErrorCode.BAD_REQUEST)
        }
        if (sessionId != null && (sessionId.isBlank() || sessionId.length > OnlineProtocol.MAX_ID_CHARS)) {
            add(OnlineErrorCode.BAD_REQUEST)
        }
        if (fields.values.sumOf { it.length } > OnlineProtocol.MAX_PAYLOAD_CHARS) {
            add(OnlineErrorCode.PAYLOAD_TOO_LARGE)
        }
        if (fields.keys.any { it.isBlank() || it.contains('=') || it.contains('\n') }) {
            add(OnlineErrorCode.BAD_REQUEST)
        }
    }

    val isValid: Boolean get() = validationErrors().isEmpty()

    /** Format przewodowy: linie `klucz=wartość`, wartości escapowane (%25/%0A/%3D). */
    fun encode(): String = buildString {
        append("type=").append(type.name).append('\n')
        append("v=").append(version).append('\n')
        append("idem=").append(escape(idempotencyKey)).append('\n')
        sessionId?.let { append("session=").append(escape(it)).append('\n') }
        senderId?.let { append("sender=").append(escape(it)).append('\n') }
        fields.toSortedMap().forEach { (k, v) -> append("f.").append(k).append('=').append(escape(v)).append('\n') }
    }

    companion object {
        fun decode(text: String): OnlineMessage? {
            if (text.length > OnlineProtocol.MAX_PAYLOAD_CHARS * 2) return null
            val lines = text.split('\n').filter { it.isNotEmpty() }
            val map = mutableMapOf<String, String>()
            val fields = mutableMapOf<String, String>()
            for (line in lines) {
                val idx = line.indexOf('=')
                if (idx <= 0) return null
                val key = line.substring(0, idx)
                val value = unescape(line.substring(idx + 1)) ?: return null
                if (key.startsWith("f.")) fields[key.removePrefix("f.")] = value else map[key] = value
            }
            val type = OnlineMessageType.entries.firstOrNull { it.name == map["type"] } ?: return null
            val version = map["v"]?.toIntOrNull() ?: return null
            val idem = map["idem"]?.takeIf { it.isNotBlank() } ?: return null
            return OnlineMessage(type, version, idem, map["session"], map["sender"], fields)
        }

        private fun escape(value: String): String =
            value.replace("%", "%25").replace("\n", "%0A").replace("=", "%3D")

        private fun unescape(value: String): String? {
            var i = 0
            val out = StringBuilder()
            while (i < value.length) {
                if (value[i] == '%') {
                    if (i + 2 >= value.length) return null
                    when (value.substring(i + 1, i + 3)) {
                        "25" -> out.append('%')
                        "0A" -> out.append('\n')
                        "3D" -> out.append('=')
                        else -> return null
                    }
                    i += 3
                } else {
                    out.append(value[i]); i++
                }
            }
            return out.toString()
        }
    }
}

/** Rejestr przetworzonych kluczy idempotencji (klient i serwer: ta sama zasada). */
class IdempotencyRegistry(private val capacity: Int = 512) {
    private val seen = LinkedHashSet<String>()

    /** true = nowe (przetwarzaj), false = duplikat (zwróć poprzedni wynik). */
    fun claim(key: String): Boolean {
        if (!seen.add(key)) return false
        while (seen.size > capacity) seen.remove(seen.first())
        return true
    }

    fun size(): Int = seen.size
}
