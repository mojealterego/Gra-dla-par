package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

/** Punkt 135: konto (walidacja/JSON/parsowanie) i billing konta. */
class AccountClient135Test {

    @Test fun credentialsValidationMirrorsServer() {
        assertTrue(AccountClient135.validateCredentials(
            "  Anna@Example.COM ", "haslo-min-10").isEmpty())
        assertEquals("anna@example.com",
            AccountClient135.normalizeEmail("  Anna@Example.COM "))
        assertTrue(AccountClient135.validateCredentials("nie-email", "haslo-min-10")
            .contains(AccountError135.INVALID_EMAIL))
        assertTrue(AccountClient135.validateCredentials("a@b.c", "haslo-min-10")
            .contains(AccountError135.INVALID_EMAIL))
        assertTrue(AccountClient135.validateCredentials("a@b.pl", "krotkie")
            .contains(AccountError135.WEAK_PASSWORD))
        assertTrue(AccountClient135.validateCredentials("a@b.pl", "x".repeat(129))
            .contains(AccountError135.WEAK_PASSWORD))
        assertTrue(AccountClient135.validateCredentials("a@b.pl", "x".repeat(128))
            .isEmpty())
    }

    @Test fun credentialsJsonEscapesPassword() {
        val json = AccountClient135.credentialsJson(
            "Anna@Example.com", "ha\"s\\lo\n12345")
        assertEquals(
            "{\"email\":\"anna@example.com\",\"password\":\"ha\\\"s\\\\lo\\n12345\"}",
            json
        )
        // I wraca przez parser bez strat.
        val parsed = MiniJson135.parseObject(json)
        assertEquals("ha\"s\\lo\n12345", parsed?.get("password"))
    }

    @Test fun parseRegisterLoginResponse() {
        val body = """{"token":"tok-abc-123","account":{"id":"u1",""" +
            """"email":"anna@example.com","plan":"pro","planExpiresAt":1893456000000,""" +
            """"role":"user","status":"active","ageVerified":true,""" +
            """"ageMethod":"provider","ageExpiresAt":null,"createdAt":1700000000000}}"""
        val parsed = AccountClient135.parseAuthResponse(body)
        assertNotNull(parsed)
        assertEquals("tok-abc-123", parsed!!.first)
        val profile = parsed.second
        assertEquals("u1", profile.id)
        assertEquals(Plan.PRO, profile.plan)
        assertEquals(1893456000000L, profile.planExpiresAtMillis)
        assertTrue(profile.ageVerified)
        assertEquals("active", profile.status)
    }

    @Test fun parseMeAndFailClosedOnGarbage() {
        val me = AccountClient135.parseMeResponse(
            """{"account":{"id":"u2","email":"b@c.pl","plan":"free",""" +
                """"planExpiresAt":null,"role":"user","status":"warned",""" +
                """"ageVerified":false}}""")
        assertNotNull(me)
        assertEquals(Plan.FREE, me!!.plan)
        assertFalse(me.ageVerified)
        assertNull(me.planExpiresAtMillis)
        assertNull(AccountClient135.parseMeResponse("nie json"))
        assertNull(AccountClient135.parseMeResponse("{}"))
        assertNull(AccountClient135.parseAuthResponse("""{"account":{}}"""))
        assertNull(AccountClient135.parseAuthResponse(
            """{"token":"","account":{"id":"u","email":"e@x.pl"}}"""))
        assertNull(MiniJson135.parseObject("""{"a":}"""))
        assertNull(MiniJson135.parseObject("""{"a":1} nadmiar"""))
    }

    @Test fun errorCodesParse() {
        assertEquals("EMAIL_TAKEN",
            AccountClient135.parseErrorCode("""{"error":"EMAIL_TAKEN"}"""))
        assertEquals("INVALID_CREDENTIALS",
            AccountClient135.parseErrorCode("""{"error":"INVALID_CREDENTIALS"}"""))
        assertNull(AccountClient135.parseErrorCode("""{"ok":true}"""))
        assertNull(AccountClient135.parseErrorCode(""))
    }

    @Test fun tokenMaskingNeverShowsWholeToken() {
        val token = "abcdefghijklmnopqrstuvwxyz0123456789"
        val masked = AccountClient135.maskToken(token)
        assertFalse(masked.contains(token))
        assertTrue(masked.startsWith("abcd…"))
        assertTrue(masked.contains("(36)"))
        assertEquals("", AccountClient135.maskToken(""))
        assertEquals("••••••••", AccountClient135.maskToken("krotki"))
    }

    @Test fun billingVerifyJsonAndResponse() {
        assertEquals(
            """{"productId":"plan.pro.monthly","purchaseToken":"MOCK-1-pro"}""",
            AccountClient135.billingVerifyJson("plan.pro.monthly", "MOCK-1-pro")
        )
        val body = """{"plan":"PRO","state":"ACTIVE","expiresAtMillis":1893456000000,""" +
            """"graceUntilMillis":null,"acknowledgeRequired":false,"accountId":"u1",""" +
            """"account":{"id":"u1","email":"anna@example.com","plan":"pro",""" +
            """"planExpiresAt":1893456000000,"role":"user","status":"active",""" +
            """"ageVerified":true},"planExpiresAtMillis":1893456000000}"""
        val outcome = AccountClient135.parseBillingResponse(body)
        assertNotNull(outcome)
        assertEquals(Plan.PRO, outcome!!.plan)
        assertEquals("ACTIVE", outcome.state)
        assertEquals(1893456000000L, outcome.expiresAtMillis)
        assertEquals(Plan.PRO, outcome.account?.plan)
    }

    @Test fun billingRestoreJsonAndResponse() {
        val purchases = listOf(
            Purchase("plan.basic.monthly", "MOCK-1-basic",
                PurchaseState.ACTIVE, 1000L),
            Purchase("plan.max.yearly", "MOCK-2-max",
                PurchaseState.ACTIVE, 2000L)
        )
        val json = AccountClient135.billingRestoreJson(purchases)
        val parsed = MiniJson135.parseObject(json)
        val list = parsed?.get("purchases") as? List<*>
        assertEquals(2, list?.size)
        assertEquals(
            """{"purchases":[]}""",
            AccountClient135.billingRestoreJson(emptyList())
        )
        val outcome = AccountClient135.parseBillingResponse(
            """{"plan":"MAX","purchases":[],"skipped":1,"accountId":"u1",""" +
                """"account":{"id":"u1","email":"anna@example.com","plan":"max",""" +
                """"planExpiresAt":1893456000000,"role":"user","status":"active",""" +
                """"ageVerified":false},"planExpiresAtMillis":1893456000000}""")
        assertEquals(Plan.MAX, outcome?.plan)
        assertEquals(1, outcome?.skipped)
        assertNull(AccountClient135.parseBillingResponse("""{"error":"x"}"""))
    }

    @Test fun planFromServerIsCaseInsensitiveAndFailClosed() {
        assertEquals(Plan.ULTRA, AccountClient135.planFromServer("ultra"))
        assertEquals(Plan.BASIC, AccountClient135.planFromServer("BASIC"))
        assertEquals(Plan.FREE, AccountClient135.planFromServer("nieznany"))
        assertEquals(Plan.FREE, AccountClient135.planFromServer(null))
    }

    @Test fun miniJsonNestedNullAndUnicode() {
        val parsed = MiniJson135.parseObject(
            """{"a":null,"b":[1,true,"xA"],"c":{"d":-2.5}}""")
        assertNotNull(parsed)
        assertTrue(parsed!!.containsKey("a"))
        assertNull(parsed["a"])
        val list = parsed["b"] as List<*>
        assertEquals(1L, list[0])
        assertEquals(true, list[1])
        assertEquals("xA", list[2])
    }
}
