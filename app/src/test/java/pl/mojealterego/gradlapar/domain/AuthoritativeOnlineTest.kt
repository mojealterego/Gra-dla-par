package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthoritativeOnlineTest {
    @Test fun parsesServerSnapshot() {
        val state = AuthoritativeState.fromFields(mapOf(
            "version" to "7", "turn" to "ala", "scores" to "{\"ala\":3,\"ola\":-1}",
            "data" to "{\"phase\":\"play\"}", "snapshot" to "tok", "node" to "oracle"))
        assertEquals(7L, state?.version)
        assertEquals("ala", state?.turnPlayerId)
        assertEquals(3, state?.scores?.get("ala"))
        assertEquals(-1, state?.scores?.get("ola"))
        assertEquals("play", state?.data?.get("phase"))
        assertEquals("tok", state?.snapshotToken)
    }

    @Test fun noVersionNoState() {
        assertNull(AuthoritativeState.fromFields(mapOf("status" to "joined")))
    }

    @Test fun moveFieldsCarryExpectedVersion() {
        val fields = OnlineMove("card", 4, scoreDelta = 2, setFields = mapOf("phase" to "end")).toFields("online")
        assertEquals("4", fields["expectedVersion"])
        assertEquals("2", fields["scoreDelta"])
        assertEquals("end", fields["data.phase"])
        assertEquals("1", fields["endTurn"])
    }

    @Test fun cameraConsentGatesSignalingAndRevokesInstantly() {
        var consent = CameraConsentState()
        assertFalse(consent.canSignal)
        consent = consent.grant()
        assertTrue(consent.indicatorVisible)
        assertFalse(consent.canSignal) // partner jeszcze bez zgody
        consent = consent.peerChanged(true)
        assertTrue(consent.canSignal)
        consent = consent.revoke()
        assertFalse(consent.canSignal)
        assertFalse(consent.indicatorVisible)
    }

    @Test fun iceConfigParses() {
        val ice = IceConfig.fromFields(mapOf("stun" to "stun:a,stun:b", "turn" to "turn:t:3478"))
        assertEquals(2, ice.stunUrls.size)
        assertEquals("turn:t:3478", ice.turnUrl)
        assertNull(ice.turnCredential)
    }

    @Test fun rtcTypesRoundTrip() {
        val msg = OnlineMessage(OnlineMessageType.RTC_OFFER, idempotencyKey = "r1",
            sessionId = "room", fields = mapOf("to" to "ola", "sdp" to "v=0"))
        assertEquals(OnlineMessageType.RTC_OFFER, OnlineMessage.decode(msg.encode())?.type)
    }
}
