package pl.mojealterego.gradlapar.domain

/**
 * Punkt 106: autorytatywny stan gry online. Serwer jest źródłem prawdy:
 * trzyma wersję, turę i wyniki, waliduje ruchy i rozsyła GAME_STATE.
 * Klient tylko odtwarza snapshot; podpisany snapshot (f.snapshot) służy
 * do odtworzenia stanu na zapasowym węźle po failover Oracle<->Render.
 */
data class AuthoritativeState(
    val version: Long = 0,
    val turnPlayerId: String? = null,
    val scores: Map<String, Int> = emptyMap(),
    val data: Map<String, String> = emptyMap(),
    /** Podpisany przez serwer snapshot do failoveru; klient go nie tworzy. */
    val snapshotToken: String? = null,
    val node: String? = null
) {
    companion object {
        /** Parsuje pola GAME_STATE / ROOM_JOIN z serwera; null = brak stanu. */
        fun fromFields(fields: Map<String, String>): AuthoritativeState? {
            val version = fields["version"]?.toLongOrNull() ?: return null
            // Serwer wysyła scores/data jako JSON (punkt 106); parser bez
            // zależności JSON: pary "klucz":wartość.
            val scores = Regex("\"([^\"]+)\":(-?\\d+)").findAll(fields["scores"] ?: "")
                .associate { it.groupValues[1] to it.groupValues[2].toInt() }
            val data = Regex("\"([^\"]+)\":\"((?:[^\"\\\\]|\\\\.)*)\"")
                .findAll(fields["data"] ?: "")
                .associate { it.groupValues[1] to it.groupValues[2]
                    .replace("\\\"", "\"").replace("\\\\", "\\") }
            return AuthoritativeState(
                version = version,
                turnPlayerId = fields["turn"]?.takeIf { it.isNotBlank() },
                scores = scores,
                data = data,
                snapshotToken = fields["snapshot"]?.takeIf { it.isNotBlank() },
                node = fields["node"]
            )
        }
    }
}

/** Ruch wysyłany do walidacji serwerowej; expectedVersion chroni przed wyścigiem. */
data class OnlineMove(
    val move: String,
    val expectedVersion: Long,
    val scoreDelta: Int = 0,
    val setFields: Map<String, String> = emptyMap(),
    val endTurn: Boolean = true
) {
    fun toFields(game: String): Map<String, String> = buildMap {
        put("game", game)
        put("move", move)
        put("expectedVersion", expectedVersion.toString())
        if (scoreDelta != 0) put("scoreDelta", scoreDelta.toString())
        if (endTurn) put("endTurn", "1")
        setFields.forEach { (k, v) -> put("data.$k", v) }
    }
}

/**
 * Punkt 107: zgoda na kamerę po stronie klienta. Domyślnie wyłączona,
 * włączenie wymaga jawnej zgody, odwołanie działa natychmiast i gasi
 * sygnalizację. Brak nagrywania z założenia: klient nie zapisuje wideo.
 */
data class CameraConsentState(
    val granted: Boolean = false,
    val peerGranted: Boolean = false,
    val indicatorVisible: Boolean = false
) {
    val canSignal: Boolean get() = granted && peerGranted

    fun grant(): CameraConsentState = copy(granted = true, indicatorVisible = true)
    fun revoke(): CameraConsentState = copy(granted = false, indicatorVisible = false)
    fun peerChanged(peer: Boolean): CameraConsentState = copy(peerGranted = peer)
}

/** Konfiguracja ICE z backendu (RTC_CONFIG): STUN/TURN z env serwera. */
data class IceConfig(
    val stunUrls: List<String>,
    val turnUrl: String?,
    val turnUsername: String?,
    val turnCredential: String?,
    /** Punkt 122: pełna lista serwerów ICE do silnika mediów. */
    val servers: List<IceServerSpec> = emptyList()
) {
    companion object {
        /**
         * Punkt 122: serwer wysyła f.iceServers jako JSON RTCIceServer[]
         * (server/src/rtc.js) — wcześniej klient czytał tylko pola
         * stun/turn, których serwer nie wysyła, więc ICE z backendu
         * nigdy nie trafiało do klienta. Teraz parsujemy JSON
         * (RtcIce.parseIceServersJson), a pola stun/turn zostają jako
         * zgodność wsteczna.
         */
        fun fromFields(fields: Map<String, String>): IceConfig {
            val parsed = RtcIce.parseIceServersJson(fields["iceServers"])
            if (parsed.isNotEmpty()) {
                val turn = parsed.firstOrNull { it.isTurn }
                return IceConfig(
                    stunUrls = parsed.filter { !it.isTurn }.flatMap { it.urls },
                    turnUrl = turn?.urls?.firstOrNull(),
                    turnUsername = turn?.username,
                    turnCredential = turn?.credential,
                    servers = parsed
                )
            }
            val stun = fields["stun"]?.split(",")?.map { it.trim() }
                ?.filter { RtcIce.isValidUrl(it) } ?: emptyList()
            val turnUrl = fields["turn"]?.takeIf { RtcIce.isValidUrl(it) }
            val turnUser = fields["turnUser"]?.takeIf { it.isNotBlank() }
            val turnCred = fields["turnCred"]?.takeIf { it.isNotBlank() }
            val servers = buildList {
                if (stun.isNotEmpty()) add(IceServerSpec(stun))
                if (turnUrl != null && turnUser != null && turnCred != null) {
                    add(IceServerSpec(listOf(turnUrl), turnUser, turnCred))
                }
            }
            return IceConfig(stun, turnUrl, turnUser, turnCred, servers)
        }
    }
}
