package pl.mojealterego.gradlapar.domain

/**
 * Punkt 135: konto w aplikacji + billing konta. Czysta domena (walidacja,
 * budowanie JSON, parsowanie odpowiedzi), sieć robi AccountHttpClient135
 * (data/, HttpURLConnection + failover primary/fallback).
 *
 * Kontrakt serwera:
 *  - POST /auth/register {email,password} -> 201 {token, account}
 *    błędy: 400 INVALID_EMAIL / WEAK_PASSWORD, 409 EMAIL_TAKEN
 *    (server/src/accounts.js: e-mail 3–254, hasło 10–128 znaków).
 *  - POST /auth/login {email,password} -> 200 {token, account}
 *    błędy: 401 INVALID_CREDENTIALS, 403 ACCOUNT_SUSPENDED.
 *  - POST /auth/logout (Bearer) -> 200 {ok:true}; sesja kasowana na serwerze.
 *  - GET /auth/me (Bearer) -> 200 {account} | 401 UNAUTHENTICATED.
 *  - account = {id,email,plan,planExpiresAt,role,status,ageVerified,
 *    ageMethod,ageExpiresAt,createdAt} (publicAccount).
 *  - POST /billing/verify {productId,purchaseToken} + Bearer konta
 *    -> 200 {plan,state,expiresAtMillis,graceUntilMillis,account,...}
 *    błędy: 401 UNAUTHENTICATED, 403 ACCOUNT_MISMATCH,
 *    409 purchase_owned_by_other_account, 400 unknown_product/bad_token/
 *    mock_token_in_production, 402 purchase_not_active (server/src/billing.js).
 *  - POST /billing/restore {purchases:[{productId,purchaseToken}]} + Bearer
 *    -> 200 {plan,purchases,skipped,account,...}.
 * Hasło nigdy nie jest zapisywane; token sesji trzyma SecureTokenStore135
 * (Android Keystore AES-GCM), w UI pokazywany tylko zamaskowany.
 */

data class AccountProfile135(
    val id: String,
    val email: String,
    /** Plan z konta (serwer nadaje; klient tylko odczytuje). */
    val plan: Plan,
    val planExpiresAtMillis: Long?,
    val role: String,
    val status: String,
    /** 18+ wyłącznie ze statusu konta na serwerze (fail-closed). */
    val ageVerified: Boolean
)

enum class AccountError135 { INVALID_EMAIL, WEAK_PASSWORD }

object AccountClient135 {
    // Te same reguły co server/src/accounts.js (validateEmail/Password).
    private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$")

    fun normalizeEmail(email: String): String = email.trim().lowercase()

    fun validateCredentials(email: String, password: String): List<AccountError135> =
        buildList {
            val normalized = normalizeEmail(email)
            if (normalized.length !in 3..254 || !EMAIL_REGEX.matches(normalized)) {
                add(AccountError135.INVALID_EMAIL)
            }
            if (password.length !in 10..128) add(AccountError135.WEAK_PASSWORD)
        }

    /** Body register/login. Hasło tylko w tym stringu na czas wysyłki. */
    fun credentialsJson(email: String, password: String): String =
        "{\"email\":${MiniJson135.quote(normalizeEmail(email))}," +
            "\"password\":${MiniJson135.quote(password)}}"

    fun billingVerifyJson(productId: String, purchaseToken: String): String =
        "{\"productId\":${MiniJson135.quote(productId)}," +
            "\"purchaseToken\":${MiniJson135.quote(purchaseToken)}}"

    fun billingRestoreJson(purchases: List<Purchase>): String =
        purchases.joinToString(
            prefix = "{\"purchases\":[", postfix = "]}", separator = ","
        ) { billingVerifyJson(it.productId, it.purchaseToken) }

    /** Token w UI: nigdy w całości (np. „abcd…wxyz (128)”). */
    fun maskToken(token: String): String = when {
        token.isBlank() -> ""
        token.length <= 8 -> "••••••••"
        else -> token.take(4) + "…" + token.takeLast(4) + " (" + token.length + ")"
    }

    fun planFromServer(value: String?): Plan =
        Plan.entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: Plan.FREE

    /** Odpowiedź register/login: token + profil; null przy błędzie/braku pól. */
    fun parseAuthResponse(body: String): Pair<String, AccountProfile135>? {
        val root = MiniJson135.parseObject(body) ?: return null
        val token = root["token"] as? String ?: return null
        if (token.isBlank()) return null
        val profile = parseProfile(root["account"]) ?: return null
        return token to profile
    }

    /** Odpowiedź GET /auth/me: {account}. */
    fun parseMeResponse(body: String): AccountProfile135? {
        val root = MiniJson135.parseObject(body) ?: return null
        return parseProfile(root["account"])
    }

    /**
     * Punkt 150: plan płatny bez terminu albo po terminie nie nadaje
     * uprawnień (fail-closed) — serwer zwraca też planExpiresAt,
     * a klient wcześniej ufał samemu polu plan bez końca.
     */
    fun effectivePlan(plan: Plan, expiresAtMillis: Long?, nowMillis: Long): Plan =
        if (plan == Plan.FREE) Plan.FREE
        else if (expiresAtMillis != null && expiresAtMillis > nowMillis) plan
        else Plan.FREE

    fun parseProfile(
        value: Any?,
        nowMillis: Long = System.currentTimeMillis()
    ): AccountProfile135? {
        val map = value as? Map<*, *> ?: return null
        val id = map["id"] as? String ?: return null
        val email = map["email"] as? String ?: return null
        val expiresAt = (map["planExpiresAt"] as? Number)?.toLong()
        return AccountProfile135(
            id = id,
            email = email,
            plan = effectivePlan(
                planFromServer(map["plan"] as? String), expiresAt, nowMillis
            ),
            planExpiresAtMillis = expiresAt,
            role = map["role"] as? String ?: "user",
            status = map["status"] as? String ?: "active",
            ageVerified = map["ageVerified"] as? Boolean ?: false
        )
    }

    /** Kod błędu z body {error:"..."}; null, gdy brak/nie-JSON. */
    fun parseErrorCode(body: String): String? =
        MiniJson135.parseObject(body)?.get("error") as? String

    data class BillingOutcome135(
        val plan: Plan,
        val state: String?,
        val expiresAtMillis: Long?,
        val account: AccountProfile135?,
        val skipped: Int?
    )

    /** Odpowiedź /billing/verify i /billing/restore (plan nadaje serwer). */
    fun parseBillingResponse(
        body: String,
        nowMillis: Long = System.currentTimeMillis()
    ): BillingOutcome135? {
        val root = MiniJson135.parseObject(body) ?: return null
        val planRaw = root["plan"] as? String ?: return null
        val account = parseProfile(root["account"], nowMillis)
        // Punkt 150: termin z odpowiedzi albo z konta; płatny plan
        // bez ważnego terminu = Free (np. restore po wygaśnięciu).
        val expiresAt = (root["planExpiresAtMillis"] as? Number)?.toLong()
            ?: (root["expiresAtMillis"] as? Number)?.toLong()
            ?: account?.planExpiresAtMillis
        return BillingOutcome135(
            plan = effectivePlan(planFromServer(planRaw), expiresAt, nowMillis),
            state = root["state"] as? String,
            expiresAtMillis = expiresAt,
            account = account,
            skipped = (root["skipped"] as? Number)?.toInt()
        )
    }
}

/**
 * Minimalny parser JSON do odpowiedzi serwera (obiekt/tablica/string/
 * liczba/bool/null) — domena celowo bez zależności JSON, jak BackupCodec.
 * Zwraca null przy każdej niezgodności składni (fail-closed).
 */
object MiniJson135 {
    fun quote(value: String): String = buildString {
        append('"')
        for (c in value) when (c) {
            '"' -> append("\\\"")
            '\\' -> append("\\\\")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            '\b' -> append("\\b")
            '' -> append("\\f")
            else -> if (c.code < 0x20) append("\\u%04x".format(c.code)) else append(c)
        }
        append('"')
    }

    fun parseObject(
        text: String,
        maxLength: Int = 65_536
    ): Map<String, Any?>? {
        if (text.length > maxLength) return null
        val parser = Parser(text)
        val value = parser.parseValue()
        parser.skipWhitespace()
        if (!parser.atEnd()) return null
        @Suppress("UNCHECKED_CAST")
        return value as? Map<String, Any?>
    }

    private class Parser(private val text: String) {
        private var pos = 0
        fun atEnd(): Boolean = pos >= text.length
        fun skipWhitespace() {
            while (pos < text.length && text[pos] in " \t\n\r") pos++
        }

        /** FAIL = błąd składni; NULL = JSON null (wywołujący zamienia na null). */
        fun parseValue(): Any {
            skipWhitespace()
            if (pos >= text.length) return FAIL
            return when (text[pos]) {
                '{' -> parseObject() ?: FAIL
                '[' -> parseArray() ?: FAIL
                '"' -> parseString() ?: FAIL
                't' -> parseLiteral("true", true)
                'f' -> parseLiteral("false", false)
                'n' -> parseLiteral("null", NULL)
                else -> parseNumber() ?: FAIL
            }
        }

        private fun unwrap(value: Any): Any? = if (value === NULL) null else value

        private fun parseLiteral(word: String, value: Any): Any {
            if (!text.startsWith(word, pos)) return FAIL
            pos += word.length
            return value
        }

        private fun parseObject(): Map<String, Any?>? {
            pos++ // {
            val out = linkedMapOf<String, Any?>()
            skipWhitespace()
            if (pos < text.length && text[pos] == '}') { pos++; return out }
            while (true) {
                skipWhitespace()
                if (pos >= text.length || text[pos] != '"') return null
                val key = parseString() ?: return null
                skipWhitespace()
                if (pos >= text.length || text[pos] != ':') return null
                pos++
                val value = parseValue()
                if (value === FAIL) return null
                out[key] = unwrap(value)
                skipWhitespace()
                if (pos >= text.length) return null
                when (text[pos]) {
                    ',' -> pos++
                    '}' -> { pos++; return out }
                    else -> return null
                }
            }
        }

        private fun parseArray(): List<Any?>? {
            pos++ // [
            val out = mutableListOf<Any?>()
            skipWhitespace()
            if (pos < text.length && text[pos] == ']') { pos++; return out }
            while (true) {
                val value = parseValue()
                if (value === FAIL) return null
                out += unwrap(value)
                skipWhitespace()
                if (pos >= text.length) return null
                when (text[pos]) {
                    ',' -> pos++
                    ']' -> { pos++; return out }
                    else -> return null
                }
            }
        }

        private fun parseString(): String? {
            pos++ // "
            val out = StringBuilder()
            while (pos < text.length) {
                when (val c = text[pos++]) {
                    '"' -> return out.toString()
                    '\\' -> {
                        if (pos >= text.length) return null
                        when (text[pos++]) {
                            '"' -> out.append('"')
                            '\\' -> out.append('\\')
                            '/' -> out.append('/')
                            'b' -> out.append('\b')
                            'f' -> out.append('\u000C')
                            'n' -> out.append('\n')
                            'r' -> out.append('\r')
                            't' -> out.append('\t')
                            'u' -> {
                                if (pos + 4 > text.length) return null
                                val code = text.substring(pos, pos + 4).toIntOrNull(16)
                                    ?: return null
                                out.append(code.toChar()); pos += 4
                            }
                            else -> return null
                        }
                    }
                    else -> out.append(c)
                }
            }
            return null
        }

        private fun parseNumber(): Any? {
            val start = pos
            if (pos < text.length && text[pos] == '-') pos++
            while (pos < text.length && text[pos] in "0123456789.eE+-") pos++
            if (pos == start) return null
            val raw = text.substring(start, pos)
            return raw.toLongOrNull() ?: raw.toDoubleOrNull()
        }

        companion object {
            private val NULL = Any()
            private val FAIL = Any()
        }
    }
}
