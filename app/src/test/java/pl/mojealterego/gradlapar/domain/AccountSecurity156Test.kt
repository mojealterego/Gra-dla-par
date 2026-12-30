package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

/** Punkty 156–157: aktywne sesje konta i zmiana adresu e-mail. */
class AccountSecurity156Test {

    private fun sessionsBody(extra: String = ""): String =
        """{"sessions":[{"id":"s2","createdAt":2000,"expiresAt":9000,""" +
            """"current":true},{"id":"s1","createdAt":1000,"expiresAt":8000,""" +
            """"current":false}]$extra}"""

    @Test fun parseSessionsWithCurrentFlag() {
        val sessions = AccountSessions156.parseSessions(sessionsBody())
        assertNotNull(sessions)
        assertEquals(2, sessions!!.size)
        assertEquals("s2", sessions[0].id)
        assertTrue(sessions[0].current)
        assertFalse(sessions[1].current)
        assertEquals(1000L, sessions[1].createdAtMillis)
        assertEquals(8000L, sessions[1].expiresAtMillis)
    }

    @Test fun parseSessionsFailClosed() {
        assertNull(AccountSessions156.parseSessions(""))
        assertNull(AccountSessions156.parseSessions("nie json"))
        assertNull(AccountSessions156.parseSessions("""{"sessions":[]}"""))
        // Brak bieżącej albo dwie bieżące = niespójna odpowiedź serwera.
        assertNull(AccountSessions156.parseSessions(
            sessionsBody().replace("\"current\":true", "\"current\":false")))
        assertNull(AccountSessions156.parseSessions(
            sessionsBody().replace("\"current\":false", "\"current\":true")))
        // Duplikat id, wygaśnięcie przed utworzeniem, brak pola.
        assertNull(AccountSessions156.parseSessions(
            sessionsBody().replace("\"s1\"", "\"s2\"")))
        assertNull(AccountSessions156.parseSessions(
            sessionsBody().replace("\"expiresAt\":8000", "\"expiresAt\":500")))
        assertNull(AccountSessions156.parseSessions(
            """{"sessions":[{"id":"s1","createdAt":1,"current":true}]}"""))
        // Więcej niż limit serwera (10) też odrzucamy.
        val many = (1..11).joinToString(",") {
            """{"id":"s$it","createdAt":$it,"expiresAt":${it + 100},"current":${it == 1}}"""
        }
        assertNull(AccountSessions156.parseSessions("""{"sessions":[$many]}"""))
    }

    @Test fun parseSessionsRejectsSensitiveKeys() {
        assertNull(AccountSessions156.parseSessions(
            sessionsBody(""","tokenHash":"abc"""")))
        assertNull(AccountSessions156.parseSessions(
            sessionsBody().replace(
                "\"current\":true", "\"current\":true,\"tokenHash\":\"abc\"")))
    }

    @Test fun parseRevokedOnlyOnExplicitTrue() {
        assertEquals(1, AccountSessions156.parseRevoked(
            """{"revoked":true,"sessionsRevoked":1}"""))
        assertEquals(0, AccountSessions156.parseRevoked(
            """{"revoked":true,"sessionsRevoked":0}"""))
        assertNull(AccountSessions156.parseRevoked(
            """{"revoked":false,"sessionsRevoked":1}"""))
        assertNull(AccountSessions156.parseRevoked("""{"ok":true}"""))
        assertNull(AccountSessions156.parseRevoked(
            """{"revoked":true,"sessionsRevoked":-1}"""))
        assertNull(AccountSessions156.parseRevoked(""))
    }

    @Test fun emailChangeValidation() {
        assertTrue(AccountEmail157.validate(
            "anna@example.com", "Nowa@Example.com", "nowa@example.com",
            "stare-haslo-123").isEmpty())
        assertTrue(AccountEmail157.validate(
            "anna@example.com", "nie-email", "nie-email", "haslo-123456")
            .contains(EmailChangeError157.INVALID_EMAIL))
        assertTrue(AccountEmail157.validate(
            "anna@example.com", "ANNA@example.com", "anna@example.com",
            "haslo-123456").contains(EmailChangeError157.EMAIL_UNCHANGED))
        assertTrue(AccountEmail157.validate(
            "anna@example.com", "nowa@example.com", "inna@example.com",
            "haslo-123456").contains(EmailChangeError157.CONFIRM_MISMATCH))
        assertTrue(AccountEmail157.validate(
            "anna@example.com", "nowa@example.com", "nowa@example.com", "")
            .contains(EmailChangeError157.CURRENT_BLANK))
    }

    @Test fun emailChangeJsonNormalizesAndEscapes() {
        val json = AccountEmail157.changeEmailJson(
            " Nowa@Example.com ", "haslo\"123\\456")
        val parsed = MiniJson135.parseObject(json)
        assertEquals("nowa@example.com", parsed?.get("newEmail"))
        assertEquals("haslo\"123\\456", parsed?.get("currentPassword"))
    }

    @Test fun emailChangedResponseMustCarryNewAddress() {
        val body = """{"token":"fresh-token","account":{"id":"u1","email":""" +
            """"nowa@example.com","plan":"free","planExpiresAt":null,"role":"user",""" +
            """"status":"active","ageVerified":false},"sessionsRevoked":2}"""
        val changed = AccountEmail157.parseChanged(body, "Nowa@Example.com")
        assertNotNull(changed)
        assertEquals("fresh-token", changed!!.token)
        assertEquals("nowa@example.com", changed.profile.email)
        assertEquals(2, changed.sessionsRevoked)
        // Profil ze starym/inny adresem nie udaje sukcesu.
        assertNull(AccountEmail157.parseChanged(body, "inna@example.com"))
        assertNull(AccountEmail157.parseChanged("""{"ok":true}""", "nowa@example.com"))
        assertNull(AccountEmail157.parseChanged("", "nowa@example.com"))
    }
}
