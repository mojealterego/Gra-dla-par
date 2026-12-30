package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

/** Punkt 135: kolejka losowa, MATCH_FOUND, BLOCK, pokoje zaproszeń. */
class QueueClient135Test {

    private fun coupleRequest() = QueueRequest135(
        gameId = "journey", audience = OnlineAudience.COUPLE,
        gender = PlayerGender.FEMALE,
        genderPreference = GenderPreference.OPPOSITE_GENDER,
        consentRandom = true, consentGroup = false, desiredPlayers = 2
    )

    @Test fun queueFieldsMatchServerContractWithoutAgeVerified() {
        val fields = coupleRequest().toFields()
        assertEquals(
            setOf("gameId", "audience", "gender", "genderPreference",
                "consentRandom", "consentGroup", "desiredPlayers"),
            fields.keys
        )
        // Klient NIE deklaruje wieku — serwer odrzuca pole ageVerified.
        assertFalse(fields.containsKey("ageVerified"))
        assertEquals("journey", fields["gameId"])
        assertEquals("COUPLE", fields["audience"])
        assertEquals("FEMALE", fields["gender"])
        assertEquals("OPPOSITE_GENDER", fields["genderPreference"])
        assertEquals("1", fields["consentRandom"])
        assertEquals("0", fields["consentGroup"])
        assertEquals("2", fields["desiredPlayers"])
        assertTrue(coupleRequest().isValid)
    }

    @Test fun queueValidationCoupleGroupAndConsents() {
        assertTrue(QueueRequest135("journey", desiredPlayers = 3, consentRandom = true)
            .validationErrors().contains(QueueError135.DESIRED_PLAYERS_OUT_OF_RANGE))
        assertTrue(QueueRequest135("journey", OnlineAudience.GROUP_SWINGERS,
            consentRandom = true, consentGroup = true, desiredPlayers = 2)
            .validationErrors().contains(QueueError135.DESIRED_PLAYERS_OUT_OF_RANGE))
        assertTrue(QueueRequest135("journey", OnlineAudience.GROUP_SWINGERS,
            consentRandom = true, consentGroup = true, desiredPlayers = 9)
            .validationErrors().contains(QueueError135.DESIRED_PLAYERS_OUT_OF_RANGE))
        assertTrue(QueueRequest135("journey", consentRandom = false)
            .validationErrors().contains(QueueError135.CONSENT_RANDOM_MISSING))
        assertTrue(QueueRequest135("journey", OnlineAudience.GROUP_SWINGERS,
            consentRandom = true, consentGroup = false, desiredPlayers = 4)
            .validationErrors().contains(QueueError135.CONSENT_GROUP_MISSING))
        // Grupa 3–8 z obiema zgodami przechodzi.
        assertTrue(QueueRequest135("journey", OnlineAudience.GROUP_SWINGERS,
            consentRandom = true, consentGroup = true, desiredPlayers = 8).isValid)
        assertTrue(QueueRequest135("journey", OnlineAudience.GROUP_SWINGERS,
            consentRandom = true, consentGroup = true, desiredPlayers = 3).isValid)
    }

    @Test fun queueValidationGameIdAndGameRange() {
        assertTrue(QueueRequest135("unknown", consentRandom = true)
            .validationErrors().contains(QueueError135.BAD_GAME_ID))
        assertTrue(QueueRequest135("zła gra!", consentRandom = true)
            .validationErrors().contains(QueueError135.BAD_GAME_ID))
        assertTrue(QueueRequest135("", consentRandom = true)
            .validationErrors().contains(QueueError135.BAD_GAME_ID))
        // Ludo unosi maks. 4 graczy — grupa 8 to błąd zakresu gry.
        assertTrue(QueueRequest135("ludo_spicy", OnlineAudience.GROUP_SWINGERS,
            consentRandom = true, consentGroup = true, desiredPlayers = 8)
            .validationErrors().contains(QueueError135.GAME_PLAYER_RANGE))
        assertTrue(QueueRequest135("ludo_spicy", OnlineAudience.GROUP_SWINGERS,
            consentRandom = true, consentGroup = true, desiredPlayers = 4).isValid)
    }

    @Test fun waitingStateFromQueueJoinResponse() {
        val msg = OnlineMessage(OnlineMessageType.QUEUE_JOIN, idempotencyKey = "q1",
            fields = mapOf("status" to "waiting", "game" to "journey",
                "audience" to "COUPLE", "queueSize" to "3"))
        val state = QueueClient135.stateFromMessage(msg)
        assertTrue(state is QueueState135.Waiting)
        state as QueueState135.Waiting
        assertEquals("journey", state.gameId)
        assertEquals(3, state.queueSize)
    }

    @Test fun matchFoundParsesRoomPartnerAndPlayers() {
        val msg = OnlineMessage(OnlineMessageType.MATCH_FOUND, idempotencyKey = "q1",
            sessionId = "match-abc",
            fields = mapOf("status" to "matched", "room" to "match-abc",
                "game" to "journey", "audience" to "GROUP_SWINGERS",
                "player" to "me-1", "partner" to "partner-2",
                "players" to "2", "maxPlayers" to "6"))
        val state = QueueClient135.stateFromMessage(msg)
        assertTrue(state is QueueState135.Matched)
        val match = (state as QueueState135.Matched).match
        assertEquals("match-abc", match.room)
        assertEquals("partner-2", match.partnerId)
        assertEquals("me-1", match.playerId)
        assertEquals(2, match.players)
        assertEquals(6, match.maxPlayers)
        // Brak pola room: pokój z session wiadomości.
        val fromSession = MatchFound135.fromMessage(
            msg.copy(fields = msg.fields - "room"))
        assertEquals("match-abc", fromSession?.room)
        // Bez pokoju w ogóle: brak dopasowania, stan Failed.
        assertNull(MatchFound135.fromMessage(
            msg.copy(sessionId = null, fields = msg.fields - "room")))
    }

    @Test fun queueLeaveBlockAndErrorsMapToStates() {
        assertEquals(QueueState135.Left, QueueClient135.stateFromMessage(
            OnlineMessage(OnlineMessageType.QUEUE_LEAVE, idempotencyKey = "q2",
                fields = mapOf("status" to "left"))))
        val blocked = QueueClient135.stateFromMessage(
            OnlineMessage(OnlineMessageType.BLOCK, idempotencyKey = "b1",
                fields = mapOf("status" to "blocked", "blocked" to "partner-2")))
        assertEquals(QueueState135.Blocked("partner-2"), blocked)
        for (code in listOf("AGE_NOT_VERIFIED", "CONSENT_REQUIRED", "QUEUE_FULL",
            "CONFLICT", "VALIDATION", "BLOCKED")) {
            assertEquals(QueueState135.Failed(code), QueueClient135.stateFromMessage(
                OnlineMessage(OnlineMessageType.ERROR, idempotencyKey = "e1",
                    fields = mapOf("code" to code))))
        }
        // Błąd spoza kolejki nie kasuje jej stanu; GAME_STATE też nie.
        assertNull(QueueClient135.stateFromMessage(
            OnlineMessage(OnlineMessageType.ERROR, idempotencyKey = "e2",
                fields = mapOf("code" to "RTC_NO_CONSENT"))))
        assertNull(QueueClient135.stateFromMessage(
            OnlineMessage(OnlineMessageType.GAME_STATE, idempotencyKey = "g1")))
    }

    @Test fun blockValidationAndFields() {
        assertTrue(QueueClient135.validateBlockTarget("partner-2", "me-1").isEmpty())
        assertTrue(QueueClient135.validateBlockTarget("", "me-1").isNotEmpty())
        assertTrue(QueueClient135.validateBlockTarget("me-1", "me-1").isNotEmpty())
        assertTrue(QueueClient135.validateBlockTarget("a=b", null).isNotEmpty())
        assertTrue(QueueClient135.validateBlockTarget("x".repeat(65), null).isNotEmpty())
        assertEquals(mapOf("blocked" to "partner-2"),
            QueueClient135.blockFields(" partner-2 "))
    }

    @Test fun inviteCodeGenerationAndValidation() {
        val code = InviteRoom135.generate(ByteArray(16) { it.toByte() })
        assertTrue(code.startsWith(InviteRoom135.PREFIX))
        assertEquals(InviteRoom135.PREFIX.length + InviteRoom135.CODE_LENGTH, code.length)
        assertTrue(InviteRoom135.isValidCode(code))
        // Deterministyczne z tej samej entropii; inna entropia = inny kod.
        assertEquals(code, InviteRoom135.generate(ByteArray(16) { it.toByte() }))
        assertNotEquals(code, InviteRoom135.generate(ByteArray(16) { (it + 7).toByte() }))
        assertTrue(InviteRoom135.isValidCode(" room-ABCD2345 "))
        assertFalse(InviteRoom135.isValidCode("ab"))
        assertFalse(InviteRoom135.isValidCode("kod ze spacją"))
        assertFalse(InviteRoom135.isValidCode("kod=zly"))
        assertFalse(InviteRoom135.isValidCode(""))
    }

    @Test fun roomJoinValidationGroupAndKnownPlayer() {
        assertTrue(QueueClient135.validateRoomJoin(
            "room-ABCD2345", "journey", OnlineAudience.GROUP_SWINGERS, 6).isEmpty())
        assertTrue(QueueClient135.validateRoomJoin(
            "room-ABCD2345", "journey", OnlineAudience.COUPLE, 2).isEmpty())
        assertTrue(QueueClient135.validateRoomJoin(
            "zły kod!", "journey", OnlineAudience.COUPLE, 2)
            .contains(QueueError135.BAD_ROOM_CODE))
        assertTrue(QueueClient135.validateRoomJoin(
            "room-ABCD2345", "journey", OnlineAudience.GROUP_SWINGERS, 2)
            .contains(QueueError135.DESIRED_PLAYERS_OUT_OF_RANGE))
        assertTrue(QueueClient135.validateRoomJoin(
            "room-ABCD2345", "ludo_classic", OnlineAudience.GROUP_SWINGERS, 8)
            .contains(QueueError135.GAME_PLAYER_RANGE))
        assertEquals(mapOf("game" to "journey", "maxPlayers" to "6"),
            QueueClient135.roomJoinFields("journey", 6))
    }

    @Test fun queueConnectionNeedsServerAndTokenNotRoom() {
        assertEquals(QueueError135.MISSING_SERVER,
            QueueClient135.validateQueueConnection(OnlineClientConfig()))
        assertEquals(QueueError135.MISSING_TOKEN,
            QueueClient135.validateQueueConnection(
                OnlineClientConfig(serverUrl = "https://example.com")))
        assertNull(QueueClient135.validateQueueConnection(
            OnlineClientConfig(serverUrl = "https://example.com",
                sessionToken = "token-123")))
    }
}
