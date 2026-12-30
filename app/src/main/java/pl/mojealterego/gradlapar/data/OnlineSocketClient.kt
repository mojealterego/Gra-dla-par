package pl.mojealterego.gradlapar.data

import pl.mojealterego.gradlapar.domain.AuthoritativeState
import pl.mojealterego.gradlapar.domain.OnlineClientConfig
import pl.mojealterego.gradlapar.domain.OnlineMove
import pl.mojealterego.gradlapar.domain.QueueClient135
import pl.mojealterego.gradlapar.domain.QueueRequest135
import pl.mojealterego.gradlapar.domain.OnlineMessage
import pl.mojealterego.gradlapar.domain.OnlineMessageType
import pl.mojealterego.gradlapar.domain.ServerAdapter
import pl.mojealterego.gradlapar.domain.ServerEndpoint
import java.io.BufferedInputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.Socket
import java.net.URI
import java.net.URL
import java.security.SecureRandom
import java.util.Base64
import javax.net.ssl.SSLSocketFactory
import kotlin.concurrent.thread

/**
 * Punkt 80: minimalny klient WebSocket (RFC 6455, ramki tekstowe) bez nowych
 * zależności — projekt celowo nie ma OkHttp. Obsługuje handshake, maskowanie
 * ramek klienta, fragmentację, ping/pong i close. Wywołania blokujące:
 * używać z wątku tła (panel robi to przez coroutine IO).
 */
class OnlineSocketClient(
    private val config: OnlineClientConfig,
    private val onMessage: (OnlineMessage) -> Unit,
    private val onStatus: (String) -> Unit
) {
    @Volatile private var socket: Socket? = null
    @Volatile private var output: OutputStream? = null
    @Volatile private var closed = false
    private var counter = 0

    /**
     * Punkt 106: ostatni autorytatywny stan z serwera (GAME_STATE).
     * Podpisany snapshot z tego stanu idzie w ROOM_JOIN po failoverze,
     * więc zapasowy węzeł odtwarza grę, a nie tylko pusty pokój.
     */
    @Volatile var authoritativeState: AuthoritativeState? = null
        private set

    /**
     * Punkt 135: bieżący pokój. Startuje z kodu zaproszenia z konfiguracji,
     * po MATCH_FOUND przełącza się na pokój dopasowania, po ROOM_JOIN na
     * pokój potwierdzony przez serwer. Ruchy/czat/RTC idą do tego pokoju,
     * nie do pierwotnego kodu z konfiguracji.
     */
    @Volatile var currentRoomCode: String = config.roomCode
        private set

    /**
     * Punkt 87: GET /health po kolei na głównym i zapasowym węźle.
     * Zwraca null = któryś odpowiada i protokół się zgadza; status mówi,
     * który węzeł (node=oracle/render z /health, inaczej host).
     */
    fun checkHealth(): String? {
        config.validateServerOnly()?.let { return it }
        var lastError = "unreachable"
        for (endpoint in config.validEndpoints()) {
            val connection = URL(endpoint.healthUrl()).openConnection() as HttpURLConnection
            connection.connectTimeout = 5_000
            connection.readTimeout = 5_000
            try {
                if (connection.responseCode != 200) {
                    lastError = "http_${connection.responseCode}"
                    continue
                }
                val body = connection.inputStream.bufferedReader().readText()
                val health = ServerAdapter.parseHealth(body)
                val compat = ServerAdapter.checkCompatibility(health)
                if (compat == null) {
                    onStatus("node:" + (health["node"] ?: endpoint.baseUrl))
                    return null
                }
                lastError = compat
            } catch (e: Exception) {
                lastError = "unreachable"
            } finally {
                connection.disconnect()
            }
        }
        return lastError
    }

    /**
     * Punkt 87: łączy z głównym węzłem, przy błędzie/timeout albo zerwaniu
     * połączenia przełącza na zapasowy i odtwarza pokój po tym samym kodzie
     * (AUTH + ROOM_JOIN od nowa). Status pokazuje host aktywnego węzła.
     * Stan gry z pamięci padniętego węzła się nie odtwarza — nowy pokój.
     */
    fun connect(joinRoomInitially: Boolean = true) {
        // Punkt 135: tryb kolejki łączy BEZ ROOM_JOIN — serwer odrzuca
        // QUEUE_JOIN błędem CONFLICT, gdy gniazdo już siedzi w pokoju.
        val error = if (joinRoomInitially) config.validate()
        else QueueClient135.validateQueueConnection(config)?.name?.lowercase()
        error?.let { onStatus(it); return }
        closed = false
        thread(name = "online-ws", isDaemon = true) {
            var lastError: String? = null
            for (endpoint in config.validEndpoints()) {
                if (closed) return@thread
                try {
                    attempt(endpoint, joinRoomInitially)
                    if (closed) return@thread
                    // readLoop skończył się bez błędu = serwer zamknął
                    // połączenie; próbujemy zapasowy, jeśli jeszcze jest.
                    lastError = "disconnected"
                    onStatus("failover:" + endpoint.baseUrl)
                } catch (e: Exception) {
                    if (closed) return@thread
                    lastError = "error:${e.javaClass.simpleName}"
                    onStatus("failover:" + endpoint.baseUrl)
                } finally {
                    closeSocket()
                }
            }
            if (!closed) onStatus(lastError ?: "unreachable")
        }
    }

    /** Jedna próba na jednym węźle: handshake, AUTH, ROOM_JOIN, odczyt. */
    private fun attempt(endpoint: ServerEndpoint, joinRoomInitially: Boolean = true) {
        val uri = URI(endpoint.webSocketUrl())
        val secure = uri.scheme == "wss"
        val port = if (uri.port > 0) uri.port else if (secure) 443 else 80
        val sock = if (secure) {
            SSLSocketFactory.getDefault().createSocket()
        } else {
            Socket()
        }
        // Timeout łączenia: padnięty główny węzeł nie blokuje failoveru.
        sock.connect(java.net.InetSocketAddress(uri.host, port), 5_000)
        sock.soTimeout = 5_000
        socket = sock
        val input = BufferedInputStream(sock.getInputStream())
        val out = sock.getOutputStream()
        output = out
        handshake(uri, input, out)
        sock.soTimeout = 0
        onStatus("connected:" + endpoint.baseUrl)
        send(
            OnlineMessage(
                OnlineMessageType.AUTH, idempotencyKey = nextId("auth"),
                fields = mapOf("token" to config.sessionToken)
            )
        )
        if (joinRoomInitially) {
            currentRoomCode = config.roomCode
            send(
                OnlineMessage(
                    OnlineMessageType.ROOM_JOIN, idempotencyKey = nextId("join"),
                    sessionId = currentRoomCode,
                    fields = buildMap {
                        put("game", config.gameId)
                        put("maxPlayers", config.maxPlayers.toString())
                        authoritativeState?.snapshotToken?.let { put("snapshot", it) }
                    }
                )
            )
        }
        readLoop(input, out)
    }

    private fun closeSocket() {
        try { socket?.close() } catch (_: Exception) { }
        socket = null
        output = null
    }

    fun sendGameEvent(fields: Map<String, String>) {
        send(
            OnlineMessage(
                OnlineMessageType.GAME_EVENT, idempotencyKey = nextId("event"),
                sessionId = currentRoomCode, fields = fields
            )
        )
    }

    fun sendChat(text: String) {
        send(
            OnlineMessage(
                OnlineMessageType.CHAT_TEXT, idempotencyKey = nextId("chat"),
                sessionId = currentRoomCode, fields = mapOf("text" to text)
            )
        )
    }

    /** Punkt 106: ruch do walidacji serwerowej (tura + expectedVersion). */
    fun sendMove(move: OnlineMove, game: String = "online") {
        send(OnlineMessage(OnlineMessageType.GAME_EVENT, idempotencyKey = nextId("move"),
            sessionId = currentRoomCode, fields = move.toFields(game)))
    }

    /** Punkt 107: zgoda na kamerę; odwołanie gasi sygnalizację od razu. */
    fun sendCameraConsent(granted: Boolean) {
        send(OnlineMessage(OnlineMessageType.CAMERA_CONSENT, idempotencyKey = nextId("cam"),
            sessionId = currentRoomCode, fields = mapOf("granted" to if (granted) "1" else "0")))
    }

    /** Punkt 107: sygnalizacja WebRTC (offer/answer/ICE) przez backend. */
    fun sendRtc(type: OnlineMessageType, to: String, payloadField: String, payload: String) {
        require(type in setOf(OnlineMessageType.RTC_OFFER, OnlineMessageType.RTC_ANSWER, OnlineMessageType.RTC_ICE))
        send(OnlineMessage(type, idempotencyKey = nextId("rtc"),
            sessionId = currentRoomCode, fields = mapOf("to" to to, payloadField to payload)))
    }

    /** Punkt 122: oferta/odpowiedź SDP do partnera (relay tylko przy zgodzie obu). */
    fun sendRtcSdp(type: OnlineMessageType, to: String, sdp: String) {
        require(type == OnlineMessageType.RTC_OFFER || type == OnlineMessageType.RTC_ANSWER)
        send(OnlineMessage(type, idempotencyKey = nextId("rtc"),
            sessionId = currentRoomCode, fields = mapOf("to" to to, "sdp" to sdp)))
    }

    /**
     * Punkt 122: kandydat ICE z pełnym zestawem pól walidowanych przez
     * serwer (candidate + sdpMid + sdpMLineIndex; server/src/rtc.js).
     * Wcześniejsze sendRtc niosło tylko jedno pole payloadu.
     */
    fun sendRtcIce(to: String, candidate: String, sdpMid: String?, sdpMLineIndex: Int) {
        send(OnlineMessage(OnlineMessageType.RTC_ICE, idempotencyKey = nextId("ice"),
            sessionId = currentRoomCode,
            fields = buildMap {
                put("to", to); put("candidate", candidate)
                if (!sdpMid.isNullOrBlank()) put("sdpMid", sdpMid)
                put("sdpMLineIndex", sdpMLineIndex.toString())
            }))
    }

    fun requestRtcConfig() {
        send(OnlineMessage(OnlineMessageType.RTC_CONFIG, idempotencyKey = nextId("ice"),
            sessionId = currentRoomCode))
    }

    /**
     * Punkt 135: wejście do kolejki losowej. Pola buduje domena
     * (QueueRequest135.toFields) — bez ageVerified, wiek ustala serwer.
     * Zwraca false przy niepoprawnym żądaniu (nic nie wysyła).
     */
    fun sendQueueJoin(request: QueueRequest135): Boolean {
        if (!request.isValid) return false
        send(OnlineMessage(OnlineMessageType.QUEUE_JOIN,
            idempotencyKey = nextId("queue"), fields = request.toFields()))
        return true
    }

    /** Punkt 135: anulowanie oczekiwania w kolejce. */
    fun sendQueueLeave() {
        send(OnlineMessage(OnlineMessageType.QUEUE_LEAVE,
            idempotencyKey = nextId("queue-leave")))
    }

    /**
     * Punkt 135: blokada gracza (pole blocked). Zwraca false przy złym id.
     */
    fun sendBlock(targetId: String, selfId: String? = null): Boolean {
        if (QueueClient135.validateBlockTarget(targetId, selfId).isNotEmpty()) {
            return false
        }
        send(OnlineMessage(OnlineMessageType.BLOCK,
            idempotencyKey = nextId("block"),
            sessionId = currentRoomCode.takeIf { it.isNotBlank() },
            fields = QueueClient135.blockFields(targetId)))
        return true
    }

    /**
     * Punkt 138: odblokowanie wyłącznie własnej blokady (pole unblocked).
     * Serwer wiąże akcję z uwierzytelnionym kontem gniazda. Zwraca false
     * przy złym id (nic nie wysyła).
     */
    fun sendUnblock(targetId: String, selfId: String? = null): Boolean {
        if (QueueClient135.validateBlockTarget(targetId, selfId).isNotEmpty()) {
            return false
        }
        send(OnlineMessage(OnlineMessageType.UNBLOCK,
            idempotencyKey = nextId("unblock"),
            sessionId = currentRoomCode.takeIf { it.isNotBlank() },
            fields = QueueClient135.unblockFields(targetId)))
        return true
    }

    /** Punkt 138: lista wyłącznie własnych blokad (do UI odblokowania). */
    fun sendBlockList() {
        send(OnlineMessage(OnlineMessageType.BLOCK_LIST,
            idempotencyKey = nextId("block-list")))
    }

    /**
     * Punkt 135: dołączenie do pokoju zaproszenia znanego gracza/grupy
     * (potwierdzenie po MATCH_FOUND też tędy). Pokój staje się bieżący
     * od razu, serwer potwierdza ROOM_JOIN ze snapshotem.
     */
    fun sendRoomJoin(roomCode: String, gameId: String, maxPlayers: Int): Boolean {
        if (roomCode.isBlank() || maxPlayers !in 2..8) return false
        currentRoomCode = roomCode
        send(OnlineMessage(OnlineMessageType.ROOM_JOIN,
            idempotencyKey = nextId("join"), sessionId = roomCode,
            // Bez snapshotu: AuthoritativeState nie niesie roomId, a serwer
            // odrzuca snapshot innego pokoju (SNAPSHOT_INVALID) — failover
            // z snapshotem robi początkowy ROOM_JOIN w attempt().
            fields = QueueClient135.roomJoinFields(gameId, maxPlayers)))
        return true
    }

    fun close() {
        closed = true
        closeSocket()
    }

    private fun nextId(prefix: String): String = "$prefix-${++counter}-${System.currentTimeMillis()}"

    @Synchronized
    private fun send(message: OnlineMessage) {
        val out = output ?: return
        writeFrame(out, 0x1, message.encode().toByteArray(Charsets.UTF_8))
    }

    private fun handshake(uri: URI, input: BufferedInputStream, out: OutputStream) {
        val keyBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val key = Base64.getEncoder().encodeToString(keyBytes)
        val path = if (uri.rawPath.isNullOrEmpty()) "/" else uri.rawPath
        val request = buildString {
            append("GET ").append(path).append(" HTTP/1.1\r\n")
            append("Host: ").append(uri.host)
            if (uri.port > 0) append(':').append(uri.port)
            append("\r\nUpgrade: websocket\r\nConnection: Upgrade\r\n")
            append("Sec-WebSocket-Key: ").append(key).append("\r\n")
            append("Sec-WebSocket-Version: 13\r\n\r\n")
        }
        out.write(request.toByteArray(Charsets.UTF_8))
        out.flush()
        // Odpowiedź 101 + nagłówki do pustej linii.
        val header = StringBuilder()
        var matched = 0
        while (matched < 4) {
            val b = input.read()
            if (b < 0) throw IllegalStateException("handshake_eof")
            header.append(b.toChar())
            matched = when {
                matched == 0 && b == '\r'.code -> 1
                matched == 1 && b == '\n'.code -> 2
                matched == 2 && b == '\r'.code -> 3
                matched == 3 && b == '\n'.code -> 4
                else -> 0
            }
            if (header.length > 8192) throw IllegalStateException("handshake_too_big")
        }
        if (!header.contains(" 101")) throw IllegalStateException("handshake_rejected")
    }

    private fun readLoop(input: BufferedInputStream, out: OutputStream) {
        val fragments = StringBuilder()
        while (!closed) {
            val b0 = input.read()
            if (b0 < 0) break
            val fin = b0 and 0x80 != 0
            val opcode = b0 and 0x0F
            val b1 = input.read()
            if (b1 < 0) break
            val masked = b1 and 0x80 != 0
            var length = (b1 and 0x7F).toLong()
            if (length == 126L) length = readBytes(input, 2)
            if (length == 127L) length = readBytes(input, 8)
            if (length > 65_536) throw IllegalStateException("frame_too_big")
            val mask = if (masked) ByteArray(4) { input.read().toByte() } else null
            val payload = ByteArray(length.toInt())
            var read = 0
            while (read < payload.size) {
                val n = input.read(payload, read, payload.size - read)
                if (n < 0) return
                read += n
            }
            if (mask != null) {
                for (i in payload.indices) payload[i] = (payload[i].toInt() xor mask[i % 4].toInt()).toByte()
            }
            when (opcode) {
                0x8 -> return // close
                0x9 -> synchronized(this) { writeFrame(out, 0xA, payload) } // ping -> pong
                0x1, 0x0 -> {
                    fragments.append(String(payload, Charsets.UTF_8))
                    if (fin) {
                        OnlineMessage.decode(fragments.toString())?.let { msg ->
                            // Punkt 135: pokój dopasowania/potwierdzony
                            // staje się bieżącym dla ruchów, czatu i RTC.
                            if (msg.type == OnlineMessageType.MATCH_FOUND) {
                                (msg.fields["room"] ?: msg.sessionId)
                                    ?.takeIf { it.isNotBlank() }
                                    ?.let { currentRoomCode = it }
                            }
                            if (msg.type == OnlineMessageType.ROOM_JOIN) {
                                msg.sessionId?.takeIf { it.isNotBlank() }
                                    ?.let { currentRoomCode = it }
                            }
                            if (msg.type == OnlineMessageType.GAME_STATE ||
                                msg.type == OnlineMessageType.ROOM_JOIN) {
                                AuthoritativeState.fromFields(msg.fields)?.let {
                                    authoritativeState = it
                                }
                            }
                            onMessage(msg)
                        }
                        fragments.clear()
                    }
                }
            }
        }
    }

    private fun readBytes(input: BufferedInputStream, count: Int): Long {
        var value = 0L
        repeat(count) {
            val b = input.read()
            if (b < 0) throw IllegalStateException("frame_eof")
            value = (value shl 8) or b.toLong()
        }
        return value
    }

    /** Ramka klienta zawsze maskowana (wymóg RFC 6455). */
    private fun writeFrame(out: OutputStream, opcode: Int, payload: ByteArray) {
        val mask = ByteArray(4).also { SecureRandom().nextBytes(it) }
        val header = mutableListOf<Byte>()
        header.add((0x80 or opcode).toByte())
        when {
            payload.size < 126 -> header.add((0x80 or payload.size).toByte())
            payload.size <= 0xFFFF -> {
                header.add((0x80 or 126).toByte())
                header.add((payload.size shr 8).toByte())
                header.add(payload.size.toByte())
            }
            else -> {
                header.add((0x80 or 127).toByte())
                for (shift in 56 downTo 0 step 8) header.add((payload.size.toLong() shr shift).toByte())
            }
        }
        out.write(header.toByteArray())
        out.write(mask)
        out.write(ByteArray(payload.size) { i -> (payload[i].toInt() xor mask[i % 4].toInt()).toByte() })
        out.flush()
    }
}
