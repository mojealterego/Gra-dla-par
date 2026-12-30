package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

/** Punkty 153–154: eksport/usunięcie konta (RODO) i zmiana hasła. */
class AccountPrivacy153Test {

    private fun exportBody(extra: String = ""): String =
        """{"exportedAt":"2026-12-30T08:00:00.000Z","account":{"id":"u1",""" +
            """"email":"anna@example.com","plan":"pro","planExpiresAt":1893456000000,""" +
            """"role":"user","status":"active","ageVerified":true,"ageMethod":"provider",""" +
            """"ageExpiresAt":null,"createdAt":1700000000000},"sessions":[{"createdAt":1,""" +
            """"expiresAt":2},{"createdAt":3,"expiresAt":4}],"ageVerification":{"status":""" +
            """"verified","method":"provider","verifiedAt":1,"expiresAt":2},"reportsFiled":""" +
            """[{"id":"r1","reasonCategory":"spam","status":"OPEN","createdAt":1}],""" +
            """"reportsAboutMe":[],"suspension":null,"purchases":[{"productId":""" +
            """"plan.pro.monthly","plan":"pro","state":"ACTIVE","expiresAt":1893456000000}]$extra}"""

    @Test fun parseExportSummaryAndRawJson() {
        val body = exportBody()
        val export = AccountPrivacy153.parseExport(body)
        assertNotNull(export)
        assertEquals("2026-12-30T08:00:00.000Z", export!!.exportedAt)
        assertEquals("anna@example.com", export.email)
        assertEquals(Plan.PRO, export.plan)
        assertTrue(export.ageVerified)
        assertEquals(2, export.sessionsCount)
        assertEquals(1, export.reportsFiledCount)
        assertEquals(0, export.reportsAboutMeCount)
        assertEquals(1, export.purchasesCount)
        assertEquals(body, export.rawJson)
    }

    @Test fun parseExportFailClosedOnGarbageAndMissingFields() {
        assertNull(AccountPrivacy153.parseExport(""))
        assertNull(AccountPrivacy153.parseExport("nie json"))
        assertNull(AccountPrivacy153.parseExport("{}"))
        assertNull(AccountPrivacy153.parseExport(
            """{"exportedAt":"2026-12-30","account":{"id":"u","email":"e@x.pl"}}"""))
        assertNull(AccountPrivacy153.parseExport(
            exportBody().replace("\"sessions\":", "\"sesje\":")))
    }

    @Test fun parseExportRejectsSensitiveKeys() {
        // Regresja serwera nie może pokazać hasła/tokenów w UI.
        assertNull(AccountPrivacy153.parseExport(
            exportBody(""","passwordHash":"scrypt-16384-8-1-x-y"""")))
        assertNull(AccountPrivacy153.parseExport(
            exportBody(""","tokenHash":"abc"""")))
        assertNull(AccountPrivacy153.parseExport(
            exportBody(""","purchaseToken":"tok"""")))
        assertTrue(AccountPrivacy153.containsSensitiveKey(
            """{"password":"x"}"""))
        assertFalse(AccountPrivacy153.containsSensitiveKey(exportBody()))
    }

    @Test fun parseDeletedOnlyOnExplicitTrue() {
        assertTrue(AccountPrivacy153.parseDeleted("""{"deleted":true}"""))
        assertFalse(AccountPrivacy153.parseDeleted("""{"deleted":false}"""))
        assertFalse(AccountPrivacy153.parseDeleted("""{"ok":true}"""))
        assertFalse(AccountPrivacy153.parseDeleted(""))
        assertFalse(AccountPrivacy153.parseDeleted("nie json"))
    }

    @Test fun deleteConfirmationPhrase() {
        assertTrue(AccountPrivacy153.isDeleteConfirmed("USUŃ", "USUŃ"))
        assertTrue(AccountPrivacy153.isDeleteConfirmed(" usuń ", "USUŃ"))
        assertTrue(AccountPrivacy153.isDeleteConfirmed("delete", "DELETE"))
        assertFalse(AccountPrivacy153.isDeleteConfirmed("", "USUŃ"))
        assertFalse(AccountPrivacy153.isDeleteConfirmed("USUN", "USUŃ"))
        assertFalse(AccountPrivacy153.isDeleteConfirmed("USUŃ KONTO", "USUŃ"))
        assertFalse(AccountPrivacy153.isDeleteConfirmed("USUŃ", ""))
    }

    @Test fun clearedLocalSessionIsLoggedOutFree() {
        val cleared = AccountPrivacy153.clearedLocalSession()
        assertEquals("", cleared.token)
        assertNull(cleared.profile)
        assertEquals(Plan.FREE, cleared.plan)
        assertNull(cleared.planExpiresAtMillis)
    }

    @Test fun passwordChangeValidation() {
        assertTrue(AccountPassword154.validate(
            "stare-haslo-123", "nowe-haslo-456", "nowe-haslo-456").isEmpty())
        assertEquals(
            listOf(PasswordChangeError154.CURRENT_BLANK),
            AccountPassword154.validate("", "nowe-haslo-456", "nowe-haslo-456"))
        assertTrue(AccountPassword154.validate(
            "stare-haslo-123", "krotkie", "krotkie")
            .contains(PasswordChangeError154.NEW_WEAK))
        assertTrue(AccountPassword154.validate(
            "stare-haslo-123", "x".repeat(129), "x".repeat(129))
            .contains(PasswordChangeError154.NEW_WEAK))
        assertTrue(AccountPassword154.validate(
            "to-samo-haslo-1", "to-samo-haslo-1", "to-samo-haslo-1")
            .contains(PasswordChangeError154.SAME_AS_CURRENT))
        assertTrue(AccountPassword154.validate(
            "stare-haslo-123", "nowe-haslo-456", "inne-haslo-789")
            .contains(PasswordChangeError154.CONFIRM_MISMATCH))
    }

    @Test fun passwordChangeJsonAndResponse() {
        val json = AccountPassword154.changePasswordJson(
            "stare\"haslo-123", "nowe\\haslo-456")
        val parsed = MiniJson135.parseObject(json)
        assertEquals("stare\"haslo-123", parsed?.get("currentPassword"))
        assertEquals("nowe\\haslo-456", parsed?.get("newPassword"))

        val body = """{"token":"fresh-token","account":{"id":"u1","email":""" +
            """"anna@example.com","plan":"free","planExpiresAt":null,"role":"user",""" +
            """"status":"active","ageVerified":false},"sessionsRevoked":3}"""
        val changed = AccountPassword154.parseChanged(body)
        assertNotNull(changed)
        assertEquals("fresh-token", changed!!.token)
        assertEquals("anna@example.com", changed.profile.email)
        assertEquals(3, changed.sessionsRevoked)
        assertNull(AccountPassword154.parseChanged("""{"ok":true}"""))
        assertNull(AccountPassword154.parseChanged(""))
    }
}
