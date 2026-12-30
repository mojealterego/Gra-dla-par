package pl.mojealterego.gradlapar.domain

/**
 * Punkt 80: konfiguracja klienta online. Domyślnie pusta = online wyłączone,
 * gra działa offline dokładnie jak dotąd. Adres wpisuje użytkownik (własny
 * serwer lokalny albo przyszły hosting); token sesji nie jest zapisywany
 * na stałe. Czysta domena, testowalna na JVM.
 *
 * Punkt 87: dwa bezpłatne węzły, jeden system — główny (Oracle Always
 * Free, 24/7) i zapasowy (Render Free, zasypia po 15 min). Klient próbuje
 * główny, przy błędzie/timeout przełącza na zapasowy i odtwarza pokój po
 * tym samym kodzie. Stan gry w pamięci węzła się nie synchronizuje:
 * failover w trakcie gry = nowy pokój na zapasowym.
 */
data class OnlineClientConfig(
    val serverUrl: String = "",
    val sessionToken: String = "",
    val roomCode: String = "",
    val fallbackServerUrl: String = "",
    // Punkt 135: gra i pojemność pokoju zaproszenia (ROOM_JOIN przy
    // połączeniu); wcześniej sztywne "online"/8 w OnlineSocketClient.
    val gameId: String = "online",
    val maxPlayers: Int = 8
) {
    /** Adresy w kolejności prób: główny, potem zapasowy; bez pustych i dubli. */
    val serverUrls: List<String>
        get() = listOf(serverUrl, fallbackServerUrl)
            .map { it.trim().trimEnd('/') }
            .filter { it.isNotBlank() }
            .distinct()

    val enabled: Boolean get() = serverUrls.isNotEmpty()

    private fun endpointOf(url: String): ServerEndpoint {
        val local = url.contains("://localhost") || url.contains("://127.0.0.1") ||
            url.contains("://10.0.2.2") || url.contains("://192.168.") ||
            url.contains("://10.") || url.contains("://172.")
        return ServerEndpoint(
            if (local) ServerEnvironment.DEV else ServerEnvironment.PROD,
            url
        )
    }

    fun endpoint(): ServerEndpoint = endpointOf(serverUrls.firstOrNull() ?: "")

    /** Wszystkie endpointy w kolejności prób (punkt 87). */
    fun endpoints(): List<ServerEndpoint> = serverUrls.map { endpointOf(it) }

    /** Endpointy poprawne formalnie — zły adres główny nie blokuje zapasowego. */
    fun validEndpoints(): List<ServerEndpoint> =
        endpoints().filter { it.validate() == null }

    /** null = można łączyć; inaczej kod błędu dla UI (jak ServerEndpoint). */
    fun validate(): String? {
        if (!enabled) return "online_disabled"
        if (validEndpoints().isEmpty()) return endpoint().validate()
        if (sessionToken.isBlank()) return "missing_token"
        if (roomCode.isBlank() || roomCode.length > OnlineProtocol.MAX_ID_CHARS) {
            return "bad_room_code"
        }
        if (maxPlayers !in 2..8) return "bad_max_players"
        return null
    }

    /** Walidacja samych adresów (przycisk „sprawdź serwer" bez tokenu). */
    fun validateServerOnly(): String? {
        if (!enabled) return "online_disabled"
        if (validEndpoints().isEmpty()) return endpoint().validate()
        return null
    }
}
