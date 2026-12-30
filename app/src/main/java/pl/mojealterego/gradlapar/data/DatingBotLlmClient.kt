package pl.mojealterego.gradlapar.data

import pl.mojealterego.gradlapar.domain.DatingLlmTransport
import java.net.HttpURLConnection
import java.net.URL

// Punkt 91/97 AAA: klient HTTP routera LLM (punkt 89) dla CÉLESTE.
// POST {baseUrl}/llm, nagłówek Authorization: Bearer <token sesji>.
// Punkt 97: failover jak online (punkt 87) — najpierw adres główny
// (Oracle), przy błędzie zapasowy (Render); oba puste = offline.
// Klucz modelu zostaje na backendzie; tu tylko token użytkownika.
// Każdy błąd (brak sieci, brak endpointu, timeout, HTTP != 2xx, w tym
// 429 PLAN_LIMIT dla Free) zwraca null — CelesteConcierge przechodzi
// wtedy na bota regułowego offline. Token nigdy do logów ani body.

class DatingBotLlmClient(
    private val baseUrl: String,
    private val fallbackUrl: String = "",
    private val connectTimeoutMs: Int = 5_000,
    private val readTimeoutMs: Int = 20_000
) : DatingLlmTransport {

    override fun post(path: String, jsonBody: String, bearerToken: String?): String? {
        if (bearerToken.isNullOrBlank()) return null
        for (candidate in listOf(baseUrl, fallbackUrl)) {
            if (candidate.isBlank()) continue
            val result = postTo(candidate, path, jsonBody, bearerToken)
            if (result != null) return result
        }
        return null
    }

    private fun postTo(
        base: String, path: String, jsonBody: String, bearerToken: String
    ): String? {
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(base.trimEnd('/') + path)
            if (url.protocol != "https" && url.host !in setOf("localhost", "127.0.0.1")) {
                return null // token tylko po TLS (poza lokalnym testem)
            }
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = connectTimeoutMs
                readTimeout = readTimeoutMs
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Authorization", "Bearer $bearerToken")
            }
            connection.outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
            if (connection.responseCode !in 200..299) return null
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                .takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }
}
