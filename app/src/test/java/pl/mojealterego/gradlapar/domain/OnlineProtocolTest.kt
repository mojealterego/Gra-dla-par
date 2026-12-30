package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnlineProtocolTest {
    @Test fun roundTripPreservesFieldsAndEscapes() {
        val message = OnlineMessage(
            type = OnlineMessageType.GAME_EVENT,
            idempotencyKey = "evt-1",
            sessionId = "room-7",
            senderId = "player-a",
            fields = mapOf("game" to "poker", "note" to "a=b\n100%")
        )
        assertTrue(message.isValid)
        assertEquals(message, OnlineMessage.decode(message.encode()))
    }

    @Test fun decodeRejectsGarbage() {
        assertNull(OnlineMessage.decode(""))
        assertNull(OnlineMessage.decode("bez rownosci"))
        assertNull(OnlineMessage.decode("type=NIE_MA\nv=1\nidem=x"))
        assertNull(OnlineMessage.decode("type=PING\nv=abc\nidem=x"))
        assertNull(OnlineMessage.decode("type=PING\nv=1"))
        assertNull(OnlineMessage.decode("type=PING\nv=1\nidem=%ZZ"))
    }

    @Test fun validationCatchesVersionAndPayload() {
        val old = OnlineMessage(OnlineMessageType.PING, version = 99, idempotencyKey = "k")
        assertTrue(OnlineErrorCode.UNSUPPORTED_VERSION in old.validationErrors())
        val blank = OnlineMessage(OnlineMessageType.PING, idempotencyKey = " ")
        assertTrue(OnlineErrorCode.BAD_REQUEST in blank.validationErrors())
        val big = OnlineMessage(
            OnlineMessageType.CHAT_TEXT, idempotencyKey = "k",
            fields = mapOf("text" to "x".repeat(OnlineProtocol.MAX_PAYLOAD_CHARS + 1))
        )
        assertTrue(OnlineErrorCode.PAYLOAD_TOO_LARGE in big.validationErrors())
        val badKey = OnlineMessage(
            OnlineMessageType.PING, idempotencyKey = "k", fields = mapOf("a=b" to "1")
        )
        assertTrue(OnlineErrorCode.BAD_REQUEST in badKey.validationErrors())
    }

    @Test fun everyMessageTypeEncodes() {
        OnlineMessageType.entries.forEach { type ->
            val message = OnlineMessage(type, idempotencyKey = "k-${type.name}")
            assertEquals(type, OnlineMessage.decode(message.encode())?.type)
        }
    }

    @Test fun idempotencyRegistryDeduplicatesAndEvicts() {
        val registry = IdempotencyRegistry(capacity = 2)
        assertTrue(registry.claim("a"))
        assertFalse(registry.claim("a"))
        assertTrue(registry.claim("b"))
        assertTrue(registry.claim("c")) // wypycha "a"
        assertEquals(2, registry.size())
        assertTrue(registry.claim("a"))
    }

    @Test fun errorCodesCoverContract() {
        assertEquals(12, OnlineErrorCode.entries.size)
        assertTrue(OnlineErrorCode.AGE_NOT_VERIFIED in OnlineErrorCode.entries)
        assertTrue(OnlineErrorCode.CONSENT_REQUIRED in OnlineErrorCode.entries)
        assertTrue(OnlineErrorCode.RATE_LIMITED in OnlineErrorCode.entries)
    }
}
