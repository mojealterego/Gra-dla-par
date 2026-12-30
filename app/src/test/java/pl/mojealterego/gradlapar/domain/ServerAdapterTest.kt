package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ServerAdapterTest {

    @Test
    fun prodRequiresHttpsAndRejectsLocalhost() {
        assertNull(ServerEndpoint(ServerEnvironment.PROD, "https://gra.example.pl").validate())
        assertEquals(
            "insecure_transport",
            ServerEndpoint(ServerEnvironment.PROD, "http://gra.example.pl").validate()
        )
        assertEquals(
            "prod_localhost",
            ServerEndpoint(ServerEnvironment.PROD, "https://localhost:8080").validate()
        )
    }

    @Test
    fun devAllowsLocalhostHttp() {
        val dev = ServerEndpoint(ServerEnvironment.DEV, "http://localhost:8080")
        assertNull(dev.validate())
        assertEquals("http://localhost:8080/health", dev.healthUrl())
        assertEquals("ws://localhost:8080/ws", dev.webSocketUrl())
    }

    @Test
    fun stagingWebSocketUsesWss() {
        val staging = ServerEndpoint(ServerEnvironment.STAGING, "https://staging.example.pl")
        assertNull(staging.validate())
        assertEquals("wss://staging.example.pl/ws", staging.webSocketUrl())
    }

    @Test
    fun rejectsBlankAndTrailingSlash() {
        assertEquals("empty_url", ServerEndpoint(ServerEnvironment.DEV, "").validate())
        assertEquals(
            "trailing_slash",
            ServerEndpoint(ServerEnvironment.DEV, "http://localhost:8080/").validate()
        )
    }

    @Test
    fun healthCompatibilityChecksStatusAndProtocol() {
        val ok = ServerAdapter.parseHealth("status=ok\nprotocol=1\n")
        assertNull(ServerAdapter.checkCompatibility(ok))
        assertEquals(
            "server_not_ok",
            ServerAdapter.checkCompatibility(ServerAdapter.parseHealth("status=down\nprotocol=1"))
        )
        assertEquals(
            "protocol_missing",
            ServerAdapter.checkCompatibility(ServerAdapter.parseHealth("status=ok"))
        )
        assertEquals(
            "protocol_mismatch",
            ServerAdapter.checkCompatibility(ServerAdapter.parseHealth("status=ok\nprotocol=2"))
        )
    }

    @Test
    fun reconnectBackoffCapsAtThirtySeconds() {
        assertEquals(1, ServerAdapter.reconnectDelaySeconds(0))
        assertEquals(2, ServerAdapter.reconnectDelaySeconds(1))
        assertEquals(16, ServerAdapter.reconnectDelaySeconds(4))
        assertEquals(30, ServerAdapter.reconnectDelaySeconds(5))
        assertEquals(30, ServerAdapter.reconnectDelaySeconds(20))
    }
}
