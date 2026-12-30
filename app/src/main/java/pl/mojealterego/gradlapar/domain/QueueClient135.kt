package pl.mojealterego.gradlapar.domain

/**
 * Punkt 135: klient kolejki losowej (QUEUE_JOIN/QUEUE_LEAVE/MATCH_FOUND),
 * blokad (BLOCK) i pokoi zaproszeń (ROOM_JOIN z kodem, grupa 3–8).
 * Czysta domena, testowalna na JVM; sieć robi OnlineSocketClient (data/).
 *
 * Kontrakt serwera (server/src/index.js, punkt 133):
 *  - QUEUE_JOIN pola: gameId, audience (COUPLE|GROUP_SWINGERS), gender
 *    (FEMALE|MALE|NON_BINARY|UNSPECIFIED), genderPreference
 *    (ANY|OPPOSITE_GENDER|SAME_GENDER), consentRandom, consentGroup
 *    ("1"/"true"), desiredPlayers (para: 2, grupa: 3–8). Każde inne pole
 *    (w tym ageVerified) = błąd VALIDATION — klient NIE deklaruje wieku;
 *    18+ ustala wyłącznie serwer ze statusu konta (fail-closed).
 *  - Odpowiedź QUEUE_JOIN: status=waiting, game, audience, queueSize.
 *  - MATCH_FOUND: status=matched, room, game, audience, player, partner,
 *    players, maxPlayers; session=<room>. Klient potwierdza ROOM_JOIN.
 *  - QUEUE_LEAVE: status=left. BLOCK (pole blocked): status=blocked.
 *  - Punkt 138: UNBLOCK (pole unblocked): status=unblocked,
 *    wasBlocked=1/0, blockedIds=JSON lista własnych blokad po zmianie.
 *    BLOCK_LIST (bez pól): status=ok, count, blockedIds. Serwer zdejmuje
 *    wyłącznie blokadę uwierzytelnionego konta — cudza jest niedostępna.
 *  - ROOM_JOIN: session=<kod>, pola game, maxPlayers (2–8), mode.
 */

enum class QueueError135 {
    BAD_GAME_ID, DESIRED_PLAYERS_OUT_OF_RANGE, GAME_PLAYER_RANGE,
    CONSENT_RANDOM_MISSING, CONSENT_GROUP_MISSING, BAD_ROOM_CODE,
    BAD_PLAYER_ID, MISSING_SERVER, MISSING_TOKEN
}

/** Żądanie wejścia do kolejki losowej — dokładnie pola kontraktu serwera. */
data class QueueRequest135(
    val gameId: String,
    val audience: OnlineAudience = OnlineAudience.COUPLE,
    val gender: PlayerGender = PlayerGender.UNSPECIFIED,
    val genderPreference: GenderPreference = GenderPreference.ANY,
    val consentRandom: Boolean = false,
    val consentGroup: Boolean = false,
    val desiredPlayers: Int = 2
) {
    fun validationErrors(): List<QueueError135> = buildList {
        // Ta sama reguła co serwer: ^[A-Za-z0-9_-]{1,64}$, "unknown" odrzucane.
        if (!GAME_ID_REGEX.matches(gameId) || gameId == "unknown") {
            add(QueueError135.BAD_GAME_ID)
        }
        val rangeOk = when (audience) {
            OnlineAudience.COUPLE -> desiredPlayers == 2
            OnlineAudience.GROUP_SWINGERS -> desiredPlayers in 3..8
        }
        if (!rangeOk) add(QueueError135.DESIRED_PLAYERS_OUT_OF_RANGE)
        // Gra z rejestru może unosić mniej graczy (np. ludo maks. 4).
        val game = OnlineGameRegistry.byId(gameId)
        if (game != null && rangeOk) {
            val gameOk = when (audience) {
                OnlineAudience.COUPLE -> game.coupleSupported
                OnlineAudience.GROUP_SWINGERS ->
                    game.groupSupported && desiredPlayers <= game.maxPlayers
            }
            if (!gameOk) add(QueueError135.GAME_PLAYER_RANGE)
        }
        if (!consentRandom) add(QueueError135.CONSENT_RANDOM_MISSING)
        if (audience == OnlineAudience.GROUP_SWINGERS && !consentGroup) {
            add(QueueError135.CONSENT_GROUP_MISSING)
        }
    }

    val isValid: Boolean get() = validationErrors().isEmpty()

    /**
     * Pola QUEUE_JOIN. Świadomie BEZ ageVerified i bez żadnych pól spoza
     * białej listy serwera — dodatkowe pole to VALIDATION po stronie serwera.
     */
    fun toFields(): Map<String, String> = linkedMapOf(
        "gameId" to gameId,
        "audience" to audience.name,
        "gender" to gender.name,
        "genderPreference" to genderPreference.name,
        "consentRandom" to if (consentRandom) "1" else "0",
        "consentGroup" to if (consentGroup) "1" else "0",
        "desiredPlayers" to desiredPlayers.toString()
    )

    companion object {
        val GAME_ID_REGEX = Regex("^[A-Za-z0-9_-]{1,64}$")
    }
}

/** Stan kolejki po stronie klienta (z odpowiedzi serwera). */
sealed interface QueueState135 {
    data object Idle : QueueState135
    data class Waiting(val gameId: String, val audience: String, val queueSize: Int?) : QueueState135
    data class Matched(val match: MatchFound135) : QueueState135
    data object Left : QueueState135
    data class Blocked(
        val playerId: String,
        val blockedIds: List<String> = emptyList()
    ) : QueueState135
    /** Punkt 138: odblokowanie własnej blokady (wasBlocked=false = jej nie było). */
    data class Unblocked(
        val playerId: String,
        val wasBlocked: Boolean,
        val blockedIds: List<String> = emptyList()
    ) : QueueState135
    /** Punkt 138: lista wyłącznie własnych blokad z BLOCK_LIST. */
    data class BlockList(val blockedIds: List<String>) : QueueState135
    data class Failed(val code: String) : QueueState135
}

/** Dopasowanie z MATCH_FOUND: pokój staje się bieżącym pokojem klienta. */
data class MatchFound135(
    val room: String,
    val gameId: String,
    val audience: String,
    val playerId: String?,
    val partnerId: String?,
    val players: Int?,
    val maxPlayers: Int?
) {
    companion object {
        fun fromMessage(message: OnlineMessage): MatchFound135? {
            if (message.type != OnlineMessageType.MATCH_FOUND) return null
            val room = message.fields["room"]?.takeIf { it.isNotBlank() }
                ?: message.sessionId?.takeIf { it.isNotBlank() }
                ?: return null
            return MatchFound135(
                room = room,
                gameId = message.fields["game"] ?: message.fields["gameId"] ?: "",
                audience = message.fields["audience"] ?: "",
                playerId = message.fields["player"],
                partnerId = message.fields["partner"],
                players = message.fields["players"]?.toIntOrNull(),
                maxPlayers = message.fields["maxPlayers"]?.toIntOrNull()
            )
        }
    }
}

object QueueClient135 {
    /** Pola ROOM_JOIN dla znanego gracza / grupy (kod = sessionId wiadomości). */
    fun roomJoinFields(gameId: String, maxPlayers: Int): Map<String, String> =
        linkedMapOf("game" to gameId, "maxPlayers" to maxPlayers.toString())

    /** Walidacja dołączenia do pokoju zaproszenia (para 2, grupa 3–8). */
    fun validateRoomJoin(
        roomCode: String,
        gameId: String,
        audience: OnlineAudience,
        desiredPlayers: Int
    ): List<QueueError135> = buildList {
        if (!InviteRoom135.isValidCode(roomCode)) add(QueueError135.BAD_ROOM_CODE)
        if (!QueueRequest135.GAME_ID_REGEX.matches(gameId) || gameId == "unknown") {
            add(QueueError135.BAD_GAME_ID)
        }
        val rangeOk = when (audience) {
            OnlineAudience.COUPLE -> desiredPlayers == 2
            OnlineAudience.GROUP_SWINGERS -> desiredPlayers in 3..8
        }
        if (!rangeOk) add(QueueError135.DESIRED_PLAYERS_OUT_OF_RANGE)
        val game = OnlineGameRegistry.byId(gameId)
        if (game != null && rangeOk && desiredPlayers > game.maxPlayers) {
            add(QueueError135.GAME_PLAYER_RANGE)
        }
    }

    /** BLOCK: serwer przyjmuje pole blocked (albo reported), id 1–64 bez =/NL. */
    fun validateBlockTarget(targetId: String, selfId: String?): List<QueueError135> =
        if (targetId.isBlank() || targetId.length > 64 ||
            targetId.any { it == '\n' || it == '\r' || it == '=' } ||
            (selfId != null && targetId == selfId)
        ) listOf(QueueError135.BAD_PLAYER_ID) else emptyList()

    fun blockFields(targetId: String): Map<String, String> =
        mapOf("blocked" to targetId.trim())

    /** Punkt 138: UNBLOCK — ta sama walidacja id co BLOCK. */
    fun unblockFields(targetId: String): Map<String, String> =
        mapOf("unblocked" to targetId.trim())

    /**
     * Punkt 138: parsuje f.blockedIds (JSON tablica stringów z serwera).
     * Czysta domena bez zależności JSON; błędny format = pusta lista
     * (UI odświeży przez BLOCK_LIST), id ograniczone jak w protokole.
     */
    fun parseBlockedIds(json: String?): List<String> {
        val text = json?.trim() ?: return emptyList()
        if (!text.startsWith("[") || !text.endsWith("]")) return emptyList()
        val out = mutableListOf<String>()
        var i = 1
        while (i < text.length - 1) {
            while (i < text.length - 1 &&
                (text[i].isWhitespace() || text[i] == ',')) i++
            if (i >= text.length - 1) break
            if (text[i] != '"') return emptyList()
            i++
            val sb = StringBuilder()
            var closed = false
            while (i < text.length) {
                val c = text[i]
                if (c == '"') { closed = true; i++; break }
                if (c == '\\' && i + 1 < text.length) {
                    when (val e = text[i + 1]) {
                        '"', '\\', '/' -> { sb.append(e); i += 2 }
                        'n' -> { sb.append('\n'); i += 2 }
                        'r' -> { sb.append('\r'); i += 2 }
                        't' -> { sb.append('\t'); i += 2 }
                        'u' -> {
                            val hex = text.substring(i + 2, minOf(i + 6, text.length))
                            val code = hex.toIntOrNull(16) ?: return emptyList()
                            sb.append(code.toChar()); i += 6
                        }
                        else -> return emptyList()
                    }
                } else { sb.append(c); i++ }
            }
            if (!closed) return emptyList()
            val id = sb.toString()
            if (id.isNotBlank() && id.length <= 64 &&
                id.none { it == '\n' || it == '\r' || it == '=' }) out += id
            if (out.size > 1000) break
        }
        return out
    }

    /** Kolejka nie wymaga kodu pokoju — tylko adresu serwera i tokenu konta. */
    fun validateQueueConnection(config: OnlineClientConfig): QueueError135? = when {
        !config.enabled || config.validEndpoints().isEmpty() -> QueueError135.MISSING_SERVER
        config.sessionToken.isBlank() -> QueueError135.MISSING_TOKEN
        else -> null
    }

    /**
     * Mapuje wiadomość serwera na stan kolejki; null = wiadomość spoza
     * kolejki (np. GAME_STATE, RTC) — panel obsługuje ją jak dotąd.
     */
    fun stateFromMessage(message: OnlineMessage): QueueState135? = when (message.type) {
        OnlineMessageType.QUEUE_JOIN ->
            if (message.fields["status"] == "waiting") QueueState135.Waiting(
                gameId = message.fields["game"] ?: "",
                audience = message.fields["audience"] ?: "",
                queueSize = message.fields["queueSize"]?.toIntOrNull()
            ) else QueueState135.Failed(message.fields["status"] ?: "QUEUE_JOIN")
        OnlineMessageType.MATCH_FOUND ->
            MatchFound135.fromMessage(message)?.let { QueueState135.Matched(it) }
                ?: QueueState135.Failed("MATCH_FOUND")
        OnlineMessageType.QUEUE_LEAVE -> QueueState135.Left
        OnlineMessageType.BLOCK ->
            QueueState135.Blocked(
                message.fields["blocked"] ?: "",
                parseBlockedIds(message.fields["blockedIds"]))
        OnlineMessageType.UNBLOCK ->
            QueueState135.Unblocked(
                message.fields["unblocked"] ?: "",
                message.fields["wasBlocked"] == "1",
                parseBlockedIds(message.fields["blockedIds"]))
        OnlineMessageType.BLOCK_LIST ->
            QueueState135.BlockList(parseBlockedIds(message.fields["blockedIds"]))
        OnlineMessageType.ERROR -> {
            val code = message.fields["code"] ?: "ERROR"
            // Błędy spoza kolejki (np. RTC_NO_CONSENT) nie kasują jej stanu.
            if (code in QUEUE_ERROR_CODES) QueueState135.Failed(code) else null
        }
        else -> null
    }

    val QUEUE_ERROR_CODES = setOf(
        "AGE_NOT_VERIFIED", "CONSENT_REQUIRED", "QUEUE_FULL", "CONFLICT",
        "VALIDATION", "BLOCKED", "UNAUTHENTICATED", "SERVER_BUSY",
        "GAME_MISMATCH", "ALREADY_AUTHENTICATED"
    )
}

/**
 * Kody pokoi zaproszeń: generowanie z entropii (SecureRandom w data/UI,
 * tu czysta funkcja z bajtów) i walidacja wpisanego kodu. Kod jest
 * identyfikatorem pokoju na serwerze (session), więc bez znaków =/NL
 * i o ograniczonej długości; alfabet bez znaków mylących (0/O, 1/I/L).
 */
object InviteRoom135 {
    const val PREFIX = "room-"
    const val CODE_LENGTH = 8
    const val ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"
    private val CODE_REGEX = Regex("^[A-Za-z0-9_-]{4,64}$")

    /** Deterministycznie z bajtów entropii (testowalne); min. 8 bajtów. */
    fun generate(entropy: ByteArray): String {
        require(entropy.size >= CODE_LENGTH) { "entropy" }
        return PREFIX + buildString {
            for (i in 0 until CODE_LENGTH) {
                append(ALPHABET[(entropy[i].toInt() and 0xFF) % ALPHABET.length])
            }
        }
    }

    /** Kod wpisany ręcznie: przycinamy spacje; serwer i tak waliduje pokój. */
    fun normalize(code: String): String = code.trim()

    fun isValidCode(code: String): Boolean = CODE_REGEX.matches(normalize(code))
}
