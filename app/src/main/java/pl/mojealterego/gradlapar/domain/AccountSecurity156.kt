package pl.mojealterego.gradlapar.domain

/**
 * Punkt 156: zarządzanie sesjami konta (GET /auth/sessions,
 * DELETE /auth/sessions/{id}, POST /auth/sessions/revoke-others).
 * Wcześniej użytkownik nie widział żywych sesji (do 10, TTL 7 dni)
 * i nie mógł unieważnić jednej ani wszystkich pozostałych.
 * Lista zawiera wyłącznie id sesji, daty i flagę bieżącej — klient
 * odrzuca odpowiedź z kluczem wrażliwym (hash tokenu itp.),
 * fail-closed jak eksport z punktu 153.
 *
 * Punkt 157: zmiana adresu e-mail (POST /auth/email) z potwierdzeniem
 * obecnym hasłem. Serwer po zmianie unieważnia wszystkie sesje
 * i wydaje świeżą tylko temu urządzeniu. Serwer nie wysyła maila
 * potwierdzającego (brak dostawcy poczty) — UI mówi o tym wprost.
 */

data class AccountSession156(
    val id: String,
    val createdAtMillis: Long,
    val expiresAtMillis: Long,
    val current: Boolean
)

object AccountSessions156 {
    /** Serwer trzyma maks. 10 żywych sesji konta (punkt 128). */
    const val MAX_SESSIONS = 10

    /** null przy każdej niezgodności; dokładnie jedna sesja bieżąca. */
    fun parseSessions(body: String): List<AccountSession156>? {
        if (body.isBlank() || AccountPrivacy153.containsSensitiveKey(body)) {
            return null
        }
        val root = MiniJson135.parseObject(body) ?: return null
        val raw = root["sessions"] as? List<*> ?: return null
        if (raw.isEmpty() || raw.size > MAX_SESSIONS) return null
        val sessions = raw.map { item ->
            val map = item as? Map<*, *> ?: return null
            val id = map["id"] as? String ?: return null
            if (id.isBlank() || id.length > 128) return null
            val created = (map["createdAt"] as? Number)?.toLong() ?: return null
            val expires = (map["expiresAt"] as? Number)?.toLong() ?: return null
            if (expires <= created) return null
            val current = map["current"] as? Boolean ?: return null
            AccountSession156(id, created, expires, current)
        }
        if (sessions.count { it.current } != 1) return null
        if (sessions.map { it.id }.toSet().size != sessions.size) return null
        return sessions
    }

    /** Odpowiedź unieważnienia: sukces tylko przy jawnym revoked:true. */
    fun parseRevoked(body: String): Int? {
        val root = MiniJson135.parseObject(body) ?: return null
        if (root["revoked"] != true) return null
        val count = (root["sessionsRevoked"] as? Number)?.toInt() ?: return null
        return if (count >= 0) count else null
    }
}

enum class EmailChangeError157 {
    INVALID_EMAIL, EMAIL_UNCHANGED, CONFIRM_MISMATCH, CURRENT_BLANK
}

object AccountEmail157 {
    /** Te same reguły co serwer; potwierdzenie musi zgadzać się co do znaku. */
    fun validate(
        currentEmail: String,
        newEmail: String,
        confirmEmail: String,
        currentPassword: String
    ): List<EmailChangeError157> = buildList {
        val normalized = AccountClient135.normalizeEmail(newEmail)
        if (AccountClient135.validateCredentials(normalized, "x".repeat(10))
                .contains(AccountError135.INVALID_EMAIL)
        ) {
            add(EmailChangeError157.INVALID_EMAIL)
        }
        if (normalized.isNotEmpty() &&
            normalized == AccountClient135.normalizeEmail(currentEmail)
        ) {
            add(EmailChangeError157.EMAIL_UNCHANGED)
        }
        if (normalized != AccountClient135.normalizeEmail(confirmEmail)) {
            add(EmailChangeError157.CONFIRM_MISMATCH)
        }
        if (currentPassword.isEmpty()) add(EmailChangeError157.CURRENT_BLANK)
    }

    /** Body POST /auth/email. Hasło tylko w tym stringu na czas wysyłki. */
    fun changeEmailJson(newEmail: String, currentPassword: String): String =
        "{\"newEmail\":${MiniJson135.quote(AccountClient135.normalizeEmail(newEmail))}," +
            "\"currentPassword\":${MiniJson135.quote(currentPassword)}}"

    data class Changed157(
        val token: String,
        val profile: AccountProfile135,
        val sessionsRevoked: Int?
    )

    /**
     * Odpowiedź serwera: świeży token + profil z NOWYM adresem.
     * Profil z innym adresem niż żądany = błąd (fail-closed).
     */
    fun parseChanged(body: String, expectedEmail: String): Changed157? {
        val auth = AccountClient135.parseAuthResponse(body) ?: return null
        if (AccountClient135.normalizeEmail(auth.second.email) !=
            AccountClient135.normalizeEmail(expectedEmail)
        ) {
            return null
        }
        val root = MiniJson135.parseObject(body) ?: return null
        return Changed157(
            token = auth.first,
            profile = auth.second,
            sessionsRevoked = (root["sessionsRevoked"] as? Number)?.toInt()
        )
    }
}
