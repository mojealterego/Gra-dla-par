package pl.mojealterego.gradlapar.domain

/**
 * Adapter klienta do serwera gry (punkt 38). Czysta logika konfiguracji i
 * walidacji połączenia — bez sieci i bez Androida, testowalna na JVM.
 * Kontrakt: docs/API_CONTRACT.md, integracja: docs/SERVER_INTEGRATION.md.
 */
enum class ServerEnvironment { DEV, STAGING, PROD }

data class ServerEndpoint(val environment: ServerEnvironment, val baseUrl: String) {
    /** Punkt 80: lokalny = localhost, emulator (10.0.2.2) i adresy LAN. */
    val isLocalhost: Boolean
        get() = baseUrl.contains("://localhost") || baseUrl.contains("://127.0.0.1") ||
            baseUrl.contains("://10.0.2.2") || baseUrl.contains("://192.168.") ||
            baseUrl.contains("://10.") || baseUrl.contains("://172.")

    /** HTTPS/WSS obowiązkowe poza localhost; prod nigdy nie może być lokalny. */
    fun validate(): String? = when {
        baseUrl.isBlank() -> "empty_url"
        baseUrl.endsWith("/") -> "trailing_slash"
        environment == ServerEnvironment.PROD && isLocalhost -> "prod_localhost"
        !isLocalhost && !baseUrl.startsWith("https://") -> "insecure_transport"
        isLocalhost && !baseUrl.startsWith("http://") && !baseUrl.startsWith("https://") ->
            "bad_scheme"
        else -> null
    }

    fun healthUrl(): String = "$baseUrl/health"

    fun webSocketUrl(): String = when {
        baseUrl.startsWith("https://") -> "wss://" + baseUrl.removePrefix("https://") + "/ws"
        else -> "ws://" + baseUrl.removePrefix("http://") + "/ws"
    }
}

object ServerAdapter {
    const val SUPPORTED_PROTOCOL_VERSION = 1

    /** Parsuje odpowiedź /health w formacie klucz=wartość (jak OnlineProtocol). */
    fun parseHealth(body: String): Map<String, String> =
        body.lineSequence()
            .map { it.trim() }
            .filter { it.contains('=') }
            .associate { it.substringBefore('=') to it.substringAfter('=') }

    /** Zwraca null, gdy serwer jest zgodny; inaczej kod błędu dla UI. */
    fun checkCompatibility(health: Map<String, String>): String? {
        if (health["status"] != "ok") return "server_not_ok"
        val version = health["protocol"]?.toIntOrNull() ?: return "protocol_missing"
        if (version != SUPPORTED_PROTOCOL_VERSION) return "protocol_mismatch"
        return null
    }

    /** Deterministyczny backoff reconnectu: 1,2,4,8,16,30,30… sekund. */
    fun reconnectDelaySeconds(attempt: Int): Int {
        if (attempt <= 0) return 1
        var delay = 1
        repeat(attempt) { delay = minOf(delay * 2, 30) }
        return delay
    }
}
