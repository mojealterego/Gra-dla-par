package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

/** Punkt 138: UNBLOCK/BLOCK_LIST po stronie klienta (domena czysta). */
class Unblock138Test {

    @Test fun unblockFieldsAndValidationMatchServerContract() {
        assertEquals(mapOf("unblocked" to "partner-2"),
            QueueClient135.unblockFields(" partner-2 "))
        assertTrue(QueueClient135.validateBlockTarget("partner-2", "me-1").isEmpty())
        assertTrue(QueueClient135.validateBlockTarget("me-1", "me-1").isNotEmpty())
        assertTrue(QueueClient135.validateBlockTarget("", "me-1").isNotEmpty())
        assertTrue(QueueClient135.validateBlockTarget("a=b", null).isNotEmpty())
    }

    @Test fun unblockedAndBlockListStatesParseBlockedIds() {
        val unblocked = QueueClient135.stateFromMessage(
            OnlineMessage(OnlineMessageType.UNBLOCK, idempotencyKey = "u1",
                fields = mapOf("status" to "unblocked",
                    "unblocked" to "partner-2", "wasBlocked" to "1",
                    "blockedIds" to "[\"inny-3\"]")))
        assertEquals(
            QueueState135.Unblocked("partner-2", true, listOf("inny-3")),
            unblocked)
        val notBlocked = QueueClient135.stateFromMessage(
            OnlineMessage(OnlineMessageType.UNBLOCK, idempotencyKey = "u2",
                fields = mapOf("status" to "unblocked",
                    "unblocked" to "partner-2", "wasBlocked" to "0",
                    "blockedIds" to "[]")))
        assertEquals(
            QueueState135.Unblocked("partner-2", false, emptyList()),
            notBlocked)
        val list = QueueClient135.stateFromMessage(
            OnlineMessage(OnlineMessageType.BLOCK_LIST, idempotencyKey = "l1",
                fields = mapOf("status" to "ok", "count" to "2",
                    "blockedIds" to "[\"a-1\", \"b-2\"]")))
        assertEquals(QueueState135.BlockList(listOf("a-1", "b-2")), list)
        val blocked = QueueClient135.stateFromMessage(
            OnlineMessage(OnlineMessageType.BLOCK, idempotencyKey = "b1",
                fields = mapOf("status" to "blocked", "blocked" to "partner-2",
                    "blockedIds" to "[\"partner-2\"]")))
        assertEquals(
            QueueState135.Blocked("partner-2", listOf("partner-2")), blocked)
    }

    @Test fun parseBlockedIdsHandlesEscapesAndRejectsGarbage() {
        assertEquals(emptyList<String>(), QueueClient135.parseBlockedIds(null))
        assertEquals(emptyList<String>(), QueueClient135.parseBlockedIds("[]"))
        assertEquals(emptyList<String>(), QueueClient135.parseBlockedIds("nie-json"))
        assertEquals(emptyList<String>(), QueueClient135.parseBlockedIds("[123]"))
        assertEquals(listOf("a\"b", "c\\d", "e/f"),
            QueueClient135.parseBlockedIds("[\"a\\\"b\",\"c\\\\d\",\"e\\/f\"]"))
        // Id z =/NL i za długie wypadają (jak walidacja protokołu).
        assertEquals(listOf("ok-1"),
            QueueClient135.parseBlockedIds(
                "[\"zly=id\",\"ok-1\",\"" + "x".repeat(65) + "\"]"))
    }

    @Test fun protocolRoundTripUnblockAndBlockList() {
        val msg = OnlineMessage(OnlineMessageType.UNBLOCK,
            idempotencyKey = "u9", fields = QueueClient135.unblockFields("p-2"))
        val decoded = OnlineMessage.decode(msg.encode())
        assertEquals(OnlineMessageType.UNBLOCK, decoded?.type)
        assertEquals("p-2", decoded?.fields?.get("unblocked"))
        val list = OnlineMessage.decode(
            OnlineMessage(OnlineMessageType.BLOCK_LIST,
                idempotencyKey = "l9").encode())
        assertEquals(OnlineMessageType.BLOCK_LIST, list?.type)
    }
}
