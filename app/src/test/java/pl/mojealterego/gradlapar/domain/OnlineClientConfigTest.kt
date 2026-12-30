package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Punkt 80: domyślnie offline; adres lokalny dev, publiczny tylko HTTPS. */
class OnlineClientConfigTest {

    @Test
    fun defaultIsDisabledOffline() {
        val config = OnlineClientConfig()
        assertFalse(config.enabled)
        assertEquals("online_disabled", config.validate())
        assertEquals("online_disabled", config.validateServerOnly())
    }

    @Test
    fun localServerNeedsTokenAndRoom() {
        val base = OnlineClientConfig(serverUrl = "http://10.0.2.2:8080")
        assertTrue(base.enabled)
        assertNull(base.validateServerOnly())
        assertEquals("ws://10.0.2.2:8080/ws", base.endpoint().webSocketUrl())
        assertEquals("missing_token", base.validate())
        assertEquals("bad_room_code", base.copy(sessionToken = "t").validate())
        assertNull(base.copy(sessionToken = "t", roomCode = "pokoj-1").validate())
    }

    @Test
    fun publicServerRequiresHttps() {
        val http = OnlineClientConfig(
            serverUrl = "http://gra.example.pl", sessionToken = "t", roomCode = "r1"
        )
        assertEquals("insecure_transport", http.validate())
        val https = http.copy(serverUrl = "https://gra.example.pl")
        assertNull(https.validate())
        assertEquals("wss://gra.example.pl/ws", https.endpoint().webSocketUrl())
    }

    @Test
    fun lanAddressIsDevButNotProd() {
        val lan = OnlineClientConfig(
            serverUrl = "http://192.168.1.20:8080", sessionToken = "t", roomCode = "r1"
        )
        assertNull(lan.validate())
        assertEquals(
            "prod_localhost",
            ServerEndpoint(ServerEnvironment.PROD, "http://192.168.1.20:8080").validate()
        )
    }
}
