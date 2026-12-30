package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Punkt 122: parser ICE z RTC_CONFIG + bramka zgody/negocjacja. */
class RtcMedia122Test {

    @Test fun parsesServerIceServersJsonStunOnly() {
        // Dokładny kształt z server/src/rtc.js (iceServersFromEnv).
        val json = """[{"urls":["stun:stun.l.google.com:19302"]}]"""
        val servers = RtcIce.parseIceServersJson(json)
        assertEquals(1, servers.size)
        assertEquals(listOf("stun:stun.l.google.com:19302"), servers[0].urls)
        assertFalse(servers[0].isTurn)
    }

    @Test fun parsesTurnWithCredentials() {
        val json = """[{"urls":["stun:a.example:3478"]},""" +
            """{"urls":["turn:turn.example:3478?transport=udp","turns:turn.example:5349"],""" +
            """"username":"u1","credential":"sekret"}]"""
        val servers = RtcIce.parseIceServersJson(json)
        assertEquals(2, servers.size)
        val turn = servers.first { it.isTurn }
        assertEquals(2, turn.urls.size)
        assertEquals("u1", turn.username)
        assertEquals("sekret", turn.credential)
    }

    @Test fun turnWithoutFullCredentialsIsDropped() {
        val json = """[{"urls":["turn:turn.example:3478"],"username":"u1"}]"""
        assertTrue(RtcIce.parseIceServersJson(json).isEmpty())
    }

    @Test fun rejectsForeignSchemesAndGarbage() {
        assertTrue(RtcIce.parseIceServersJson(null).isEmpty())
        assertTrue(RtcIce.parseIceServersJson("nie-json").isEmpty())
        assertTrue(RtcIce.parseIceServersJson("""[{"urls":["https://evil.example"]}]""").isEmpty())
        assertTrue(RtcIce.parseIceServersJson("""[{"urls":["stun:ok.example:3478","javascript:x"]}]""")
            .single().urls == listOf("stun:ok.example:3478"))
    }

    @Test fun urlsAsSingleString() {
        val servers = RtcIce.parseIceServersJson("""[{"urls":"stun:one.example:3478"}]""")
        assertEquals(listOf("stun:one.example:3478"), servers.single().urls)
    }

    @Test fun iceConfigFromFieldsReadsBackendJson() {
        // Regresja punktu 122: wcześniej klient ignorował f.iceServers.
        val ice = IceConfig.fromFields(mapOf(
            "iceServers" to """[{"urls":["stun:s.example:3478"]},{"urls":["turn:t.example:3478"],"username":"u","credential":"c"}]""",
            "turnConfigured" to "1"
        ))
        assertEquals(listOf("stun:s.example:3478"), ice.stunUrls)
        assertEquals("turn:t.example:3478", ice.turnUrl)
        assertEquals("u", ice.turnUsername)
        assertEquals(2, ice.servers.size)
    }

    @Test fun iceConfigLegacyFieldsStillWork() {
        val ice = IceConfig.fromFields(mapOf("stun" to "stun:a,stun:b", "turn" to "turn:t:3478"))
        assertEquals(2, ice.stunUrls.size)
        assertEquals("turn:t:3478", ice.turnUrl)
        assertNull(ice.turnCredential)
        // TURN bez poświadczeń nie trafia na listę silnika.
        assertEquals(1, ice.servers.size)
    }

    @Test fun effectiveIceFallsBackToPublicStun() {
        assertEquals(listOf(RtcIce.DEFAULT_STUN),
            RtcIce.effectiveIceServers(emptyList()).single().urls)
    }

    @Test fun mediaNeedsBothConsentsPermissionsPeerAndIce() {
        assertTrue(RtcNegotiation.canStartMedia(true, true, true, true, true))
        assertFalse(RtcNegotiation.canStartMedia(false, true, true, true, true))
        assertFalse(RtcNegotiation.canStartMedia(true, false, true, true, true))
        assertFalse(RtcNegotiation.canStartMedia(true, true, false, true, true))
        assertFalse(RtcNegotiation.canStartMedia(true, true, true, false, true))
        assertFalse(RtcNegotiation.canStartMedia(true, true, true, true, false))
    }

    @Test fun initiatorIsDeterministicById() {
        assertTrue(RtcNegotiation.isInitiator("ala", "ola"))
        assertFalse(RtcNegotiation.isInitiator("ola", "ala"))
        assertFalse(RtcNegotiation.isInitiator(null, "ola"))
        assertFalse(RtcNegotiation.isInitiator("ala", null))
    }

    @Test fun perfectNegotiationGlare() {
        // Bez kolizji: przyjmujemy ofertę.
        assertEquals(RtcNegotiation.OfferDecision.ACCEPT,
            RtcNegotiation.decideOnRemoteOffer(true, true, makingOffer = false,
                signalingStable = true, polite = true))
        // Kolizja: uprzejmy rollback, nieuprzejmy ignoruje.
        assertEquals(RtcNegotiation.OfferDecision.ACCEPT_WITH_ROLLBACK,
            RtcNegotiation.decideOnRemoteOffer(true, true, makingOffer = true,
                signalingStable = false, polite = true))
        assertEquals(RtcNegotiation.OfferDecision.IGNORE_GLARE,
            RtcNegotiation.decideOnRemoteOffer(true, true, makingOffer = true,
                signalingStable = false, polite = false))
        // Bez zgody którejkolwiek strony: odrzucenie zawsze.
        assertEquals(RtcNegotiation.OfferDecision.REJECT_NO_CONSENT,
            RtcNegotiation.decideOnRemoteOffer(false, true, makingOffer = false,
                signalingStable = true, polite = true))
        assertEquals(RtcNegotiation.OfferDecision.REJECT_NO_CONSENT,
            RtcNegotiation.decideOnRemoteOffer(true, false, makingOffer = false,
                signalingStable = true, polite = false))
    }

    @Test fun iceCandidatesQueuedBeforeRemoteDescription() {
        assertTrue(RtcNegotiation.shouldQueueIceCandidate(remoteDescriptionSet = false))
        assertFalse(RtcNegotiation.shouldQueueIceCandidate(remoteDescriptionSet = true))
    }
}
