package pl.mojealterego.gradlapar.domain

/**
 * Punkt 153: eksport i usunięcie konta w aplikacji (RODO) — czysta
 * domena. Serwer: GET /auth/export, DELETE /auth/me
 * (server/src/accounts.js exportAccount/deleteMe). Eksport nie zawiera
 * hasła ani tokenów; klient dodatkowo odrzuca odpowiedź, w której
 * pojawiłby się klucz wrażliwy (fail-closed, np. regresja serwera).
 *
 * Punkt 154: zmiana hasła (POST /auth/password) — wcześniej brakowało
 * jej w ogóle: po przejęciu hasła nie było jak odzyskać kontroli nad
 * kontem, a sesje (do 10, TTL 7 dni) żyły dalej. Serwer po zmianie
 * unieważnia WSZYSTKIE sesje konta i wydaje świeżą tylko temu
 * urządzeniu.
 */

data class AccountExport153(
    val exportedAt: String,
    val email: String,
    val plan: Plan,
    val ageVerified: Boolean,
    val sessionsCount: Int,
    val reportsFiledCount: Int,
    val reportsAboutMeCount: Int,
    val purchasesCount: Int,
    /** Surowy JSON z serwera — do podglądu, kopiowania i udostępniania. */
    val rawJson: String
)

object AccountPrivacy153 {
    /** Eksport ze zgłoszeniami może przekroczyć limit odpowiedzi 64 KiB. */
    const val MAX_EXPORT_CHARS = 1_000_000

    private val SENSITIVE_KEYS = listOf(
        "\"passwordHash\"", "\"password_hash\"", "\"tokenHash\"",
        "\"token_hash\"", "\"purchaseToken\"", "\"purchase_token\"",
        "\"password\""
    )

    fun containsSensitiveKey(body: String): Boolean =
        SENSITIVE_KEYS.any { body.contains(it) }

    /** null przy każdej niezgodności (brak pól, śmieci, klucze wrażliwe). */
    fun parseExport(body: String): AccountExport153? {
        if (body.isBlank() || body.length > MAX_EXPORT_CHARS) return null
        if (containsSensitiveKey(body)) return null
        val root = MiniJson135.parseObject(body, MAX_EXPORT_CHARS) ?: return null
        val exportedAt = root["exportedAt"] as? String ?: return null
        if (exportedAt.isBlank()) return null
        val profile = AccountClient135.parseProfile(root["account"]) ?: return null
        fun count(key: String): Int? = (root[key] as? List<*>)?.size
        return AccountExport153(
            exportedAt = exportedAt,
            email = profile.email,
            plan = profile.plan,
            ageVerified = profile.ageVerified,
            sessionsCount = count("sessions") ?: return null,
            reportsFiledCount = count("reportsFiled") ?: return null,
            reportsAboutMeCount = count("reportsAboutMe") ?: return null,
            purchasesCount = count("purchases") ?: return null,
            rawJson = body
        )
    }

    /** Odpowiedź DELETE /auth/me: sukces tylko przy jawnym deleted:true. */
    fun parseDeleted(body: String): Boolean =
        MiniJson135.parseObject(body)?.get("deleted") == true

    /**
     * Potwierdzenie usunięcia: użytkownik przepisuje frazę z UI
     * (PL „USUŃ”, EN „DELETE”). Porównanie bez wielkości liter i bez
     * otaczających spacji; pusta fraza oczekiwana nigdy nie przechodzi.
     */
    fun isDeleteConfirmed(input: String, expectedPhrase: String): Boolean {
        val expected = expectedPhrase.trim().uppercase()
        if (expected.isEmpty()) return false
        return input.trim().uppercase() == expected
    }

    /** Stan lokalny po usunięciu konta / wylogowaniu: sesja i plan czyste. */
    data class ClearedLocalSession(
        val token: String = "",
        val profile: AccountProfile135? = null,
        val plan: Plan = Plan.FREE,
        val planExpiresAtMillis: Long? = null
    )

    fun clearedLocalSession(): ClearedLocalSession = ClearedLocalSession()
}

enum class PasswordChangeError154 {
    CURRENT_BLANK, NEW_WEAK, SAME_AS_CURRENT, CONFIRM_MISMATCH
}

object AccountPassword154 {
    /** Te same reguły co serwer: nowe hasło 10–128 znaków. */
    fun validate(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String
    ): List<PasswordChangeError154> = buildList {
        if (currentPassword.isEmpty()) add(PasswordChangeError154.CURRENT_BLANK)
        if (newPassword.length !in 10..128) add(PasswordChangeError154.NEW_WEAK)
        if (currentPassword.isNotEmpty() && newPassword == currentPassword) {
            add(PasswordChangeError154.SAME_AS_CURRENT)
        }
        if (newPassword != confirmPassword) {
            add(PasswordChangeError154.CONFIRM_MISMATCH)
        }
    }

    /** Body POST /auth/password. Hasła tylko w tym stringu na czas wysyłki. */
    fun changePasswordJson(currentPassword: String, newPassword: String): String =
        "{\"currentPassword\":${MiniJson135.quote(currentPassword)}," +
            "\"newPassword\":${MiniJson135.quote(newPassword)}}"

    data class Changed154(
        val token: String,
        val profile: AccountProfile135,
        val sessionsRevoked: Int?
    )

    /** Odpowiedź serwera: świeży token + profil; null przy braku pól. */
    fun parseChanged(body: String): Changed154? {
        val auth = AccountClient135.parseAuthResponse(body) ?: return null
        val root = MiniJson135.parseObject(body) ?: return null
        return Changed154(
            token = auth.first,
            profile = auth.second,
            sessionsRevoked = (root["sessionsRevoked"] as? Number)?.toInt()
        )
    }
}
