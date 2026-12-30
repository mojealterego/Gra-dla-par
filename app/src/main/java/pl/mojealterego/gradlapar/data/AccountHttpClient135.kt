package pl.mojealterego.gradlapar.data

import pl.mojealterego.gradlapar.domain.AccountClient135
import pl.mojealterego.gradlapar.domain.AccountProfile135
import pl.mojealterego.gradlapar.domain.AccountExport153
import pl.mojealterego.gradlapar.domain.AccountPassword154
import pl.mojealterego.gradlapar.domain.AccountEmail157
import pl.mojealterego.gradlapar.domain.AccountPrivacy153
import pl.mojealterego.gradlapar.domain.AccountSession156
import pl.mojealterego.gradlapar.domain.AccountSessions156
import pl.mojealterego.gradlapar.domain.Purchase
import java.net.HttpURLConnection
import java.net.URL

/**
 * Punkt 135: klient HTTP konta i billingu (wzorzec DatingBotLlmClient):
 * HttpURLConnection, timeouty, failover primary (Oracle) -> fallback
 * (Render). Wywołania blokujące — używać z wątku tła (Dispatchers.IO).
 *
 * Zasady bezpieczeństwa:
 *  - hasło/token tylko po HTTPS (wyjątek: localhost/127.0.0.1/10.0.2.2
 *    do lokalnych testów/emulatora, jak adresy dev w OnlineClientConfig);
 *  - failover TYLKO przy błędzie sieci albo 502/503/504 — odpowiedź
 *    merytoryczna (401/409/400...) z głównego węzła jest ostateczna,
 *    inaczej rejestracja mogłaby utworzyć konto na obu węzłach;
 *  - token/hasło nigdy do logów ani do komunikatów błędów.
 */
class AccountHttpClient135(
    private val baseUrl: String,
    private val fallbackUrl: String = "",
    private val connectTimeoutMs: Int = 5_000,
    private val readTimeoutMs: Int = 15_000
) {
    /** Wynik HTTP; null z metod = brak osiągalnego serwera (sieć/TLS). */
    data class HttpResult(val status: Int, val body: String, val baseUsed: String) {
        val isSuccess: Boolean get() = status in 200..299
        val errorCode: String? get() = AccountClient135.parseErrorCode(body)
    }

    sealed interface AuthOutcome {
        data class Ok(val token: String, val profile: AccountProfile135) : AuthOutcome
        data class HttpError(val status: Int, val code: String?) : AuthOutcome
        data object Unreachable : AuthOutcome
    }

    sealed interface ProfileOutcome {
        data class Ok(val profile: AccountProfile135) : ProfileOutcome
        data class HttpError(val status: Int, val code: String?) : ProfileOutcome
        data object Unreachable : ProfileOutcome
    }

    /** Punkt 153: eksport RODO. Ok tylko po sparsowaniu i kontroli kluczy. */
    sealed interface ExportOutcome {
        data class Ok(val export: AccountExport153) : ExportOutcome
        data class HttpError(val status: Int, val code: String?) : ExportOutcome
        data object Unreachable : ExportOutcome
    }

    /** Punkt 153: usunięcie konta. Ok tylko przy jawnym deleted:true. */
    sealed interface DeleteOutcome {
        data object Ok : DeleteOutcome
        data class HttpError(val status: Int, val code: String?) : DeleteOutcome
        data object Unreachable : DeleteOutcome
    }

    /** Punkt 154: zmiana hasła; Ok niesie świeży token tego urządzenia. */
    sealed interface PasswordOutcome {
        data class Ok(val changed: AccountPassword154.Changed154) : PasswordOutcome
        data class HttpError(val status: Int, val code: String?) : PasswordOutcome
        data object Unreachable : PasswordOutcome
    }

    /** Punkt 156: lista aktywnych sesji konta (bez hashy tokenów). */
    sealed interface SessionsOutcome {
        data class Ok(val sessions: List<AccountSession156>) : SessionsOutcome
        data class HttpError(val status: Int, val code: String?) : SessionsOutcome
        data object Unreachable : SessionsOutcome
    }

    /** Punkt 156: unieważnienie sesji; Ok tylko przy revoked:true. */
    sealed interface RevokeOutcome {
        data class Ok(val sessionsRevoked: Int) : RevokeOutcome
        data class HttpError(val status: Int, val code: String?) : RevokeOutcome
        data object Unreachable : RevokeOutcome
    }

    /** Punkt 157: zmiana e-maila; Ok niesie świeży token tego urządzenia. */
    sealed interface EmailOutcome {
        data class Ok(val changed: AccountEmail157.Changed157) : EmailOutcome
        data class HttpError(val status: Int, val code: String?) : EmailOutcome
        data object Unreachable : EmailOutcome
    }

    sealed interface BillingOutcome {
        data class Ok(val result: AccountClient135.BillingOutcome135) : BillingOutcome
        data class HttpError(val status: Int, val code: String?) : BillingOutcome
        data object Unreachable : BillingOutcome
    }

    fun register(email: String, password: String): AuthOutcome =
        authCall("/auth/register", email, password)

    fun login(email: String, password: String): AuthOutcome =
        authCall("/auth/login", email, password)

    private fun authCall(path: String, email: String, password: String): AuthOutcome {
        val body = AccountClient135.credentialsJson(email, password)
        val result = request("POST", path, body, bearerToken = null)
            ?: return AuthOutcome.Unreachable
        if (!result.isSuccess) return AuthOutcome.HttpError(result.status, result.errorCode)
        val parsed = AccountClient135.parseAuthResponse(result.body)
            ?: return AuthOutcome.HttpError(result.status, "BAD_RESPONSE")
        return AuthOutcome.Ok(parsed.first, parsed.second)
    }

    fun me(bearerToken: String): ProfileOutcome {
        val result = request("GET", "/auth/me", null, bearerToken)
            ?: return ProfileOutcome.Unreachable
        if (!result.isSuccess) return ProfileOutcome.HttpError(result.status, result.errorCode)
        val profile = AccountClient135.parseMeResponse(result.body)
            ?: return ProfileOutcome.HttpError(result.status, "BAD_RESPONSE")
        return ProfileOutcome.Ok(profile)
    }

    /** true = serwer potwierdził wylogowanie; false = lokalnie i tak czyścimy. */
    fun logout(bearerToken: String): Boolean =
        request("POST", "/auth/logout", "{}", bearerToken)?.isSuccess == true

    fun exportAccount(bearerToken: String): ExportOutcome {
        val result = request(
            "GET", "/auth/export", null, bearerToken,
            AccountPrivacy153.MAX_EXPORT_CHARS
        ) ?: return ExportOutcome.Unreachable
        if (!result.isSuccess) {
            return ExportOutcome.HttpError(result.status, result.errorCode)
        }
        val parsed = AccountPrivacy153.parseExport(result.body)
            ?: return ExportOutcome.HttpError(result.status, "BAD_RESPONSE")
        return ExportOutcome.Ok(parsed)
    }

    fun deleteAccount(bearerToken: String): DeleteOutcome {
        val result = request("DELETE", "/auth/me", null, bearerToken)
            ?: return DeleteOutcome.Unreachable
        if (!result.isSuccess) {
            return DeleteOutcome.HttpError(result.status, result.errorCode)
        }
        return if (AccountPrivacy153.parseDeleted(result.body)) DeleteOutcome.Ok
        else DeleteOutcome.HttpError(result.status, "BAD_RESPONSE")
    }

    fun changePassword(
        bearerToken: String, currentPassword: String, newPassword: String
    ): PasswordOutcome {
        val result = request(
            "POST", "/auth/password",
            AccountPassword154.changePasswordJson(currentPassword, newPassword),
            bearerToken
        ) ?: return PasswordOutcome.Unreachable
        if (!result.isSuccess) {
            return PasswordOutcome.HttpError(result.status, result.errorCode)
        }
        val parsed = AccountPassword154.parseChanged(result.body)
            ?: return PasswordOutcome.HttpError(result.status, "BAD_RESPONSE")
        return PasswordOutcome.Ok(parsed)
    }

    fun listSessions(bearerToken: String): SessionsOutcome {
        val result = request("GET", "/auth/sessions", null, bearerToken)
            ?: return SessionsOutcome.Unreachable
        if (!result.isSuccess) {
            return SessionsOutcome.HttpError(result.status, result.errorCode)
        }
        val parsed = AccountSessions156.parseSessions(result.body)
            ?: return SessionsOutcome.HttpError(result.status, "BAD_RESPONSE")
        return SessionsOutcome.Ok(parsed)
    }

    fun revokeSession(bearerToken: String, sessionId: String): RevokeOutcome {
        val encoded = java.net.URLEncoder.encode(sessionId, "UTF-8")
            .replace("+", "%20")
        return revokeCall("DELETE", "/auth/sessions/$encoded", bearerToken)
    }

    fun revokeOtherSessions(bearerToken: String): RevokeOutcome =
        revokeCall("POST", "/auth/sessions/revoke-others", bearerToken)

    private fun revokeCall(
        method: String, path: String, bearerToken: String
    ): RevokeOutcome {
        val result = request(
            method, path, if (method == "POST") "{}" else null, bearerToken
        ) ?: return RevokeOutcome.Unreachable
        if (!result.isSuccess) {
            return RevokeOutcome.HttpError(result.status, result.errorCode)
        }
        val count = AccountSessions156.parseRevoked(result.body)
            ?: return RevokeOutcome.HttpError(result.status, "BAD_RESPONSE")
        return RevokeOutcome.Ok(count)
    }

    fun changeEmail(
        bearerToken: String, newEmail: String, currentPassword: String
    ): EmailOutcome {
        val result = request(
            "POST", "/auth/email",
            AccountEmail157.changeEmailJson(newEmail, currentPassword),
            bearerToken
        ) ?: return EmailOutcome.Unreachable
        if (!result.isSuccess) {
            return EmailOutcome.HttpError(result.status, result.errorCode)
        }
        val parsed = AccountEmail157.parseChanged(result.body, newEmail)
            ?: return EmailOutcome.HttpError(result.status, "BAD_RESPONSE")
        return EmailOutcome.Ok(parsed)
    }

    fun billingVerify(
        bearerToken: String, productId: String, purchaseToken: String
    ): BillingOutcome = billingCall(
        "/billing/verify",
        AccountClient135.billingVerifyJson(productId, purchaseToken),
        bearerToken
    )

    fun billingRestore(
        bearerToken: String, purchases: List<Purchase>
    ): BillingOutcome = billingCall(
        "/billing/restore",
        AccountClient135.billingRestoreJson(purchases),
        bearerToken
    )

    private fun billingCall(path: String, body: String, bearerToken: String): BillingOutcome {
        val result = request("POST", path, body, bearerToken)
            ?: return BillingOutcome.Unreachable
        if (!result.isSuccess) return BillingOutcome.HttpError(result.status, result.errorCode)
        val parsed = AccountClient135.parseBillingResponse(result.body)
            ?: return BillingOutcome.HttpError(result.status, "BAD_RESPONSE")
        return BillingOutcome.Ok(parsed)
    }

    private fun request(
        method: String, path: String, jsonBody: String?, bearerToken: String?,
        maxBodyChars: Int = 65_536
    ): HttpResult? {
        for (candidate in listOf(baseUrl, fallbackUrl)) {
            if (candidate.isBlank()) continue
            val result = requestTo(
                candidate, method, path, jsonBody, bearerToken, maxBodyChars
            )
            if (result == null) continue // sieć/TLS: próbuj zapasowy
            if (result.status in setOf(502, 503, 504)) continue // węzeł padł
            return result
        }
        return null
    }

    private fun requestTo(
        base: String, method: String, path: String,
        jsonBody: String?, bearerToken: String?,
        maxBodyChars: Int = 65_536
    ): HttpResult? {
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(base.trim().trimEnd('/') + path)
            val localDev = url.host in setOf("localhost", "127.0.0.1", "10.0.2.2")
            if (url.protocol != "https" && !localDev) return null
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = connectTimeoutMs
                readTimeout = readTimeoutMs
                setRequestProperty("Accept", "application/json")
                if (!bearerToken.isNullOrBlank()) {
                    setRequestProperty("Authorization", "Bearer $bearerToken")
                }
                if (jsonBody != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                }
            }
            if (jsonBody != null) {
                connection.outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
            }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream
            else connection.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            HttpResult(status, body.take(maxBodyChars), base.trim().trimEnd('/'))
        } catch (e: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }
}
