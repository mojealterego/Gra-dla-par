package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Punkt 87: główny (Oracle) + zapasowy (Render), kolejność prób. */
class ServerFailoverTest {

    @Test
    fun primaryThenFallbackOrder() {
        val config = OnlineClientConfig(
            serverUrl = "https://gra.duckdns.org",
            sessionToken = "t", roomCode = "pokoj-1",
            fallbackServerUrl = "https://gra-dla-par-server.onrender.com"
        )
        assertEquals(
            listOf("https://gra.duckdns.org", "https://gra-dla-par-server.onrender.com"),
            config.serverUrls
        )
        assertEquals(2, config.validEndpoints().size)
        assertNull(config.validate())
    }

    @Test
    fun fallbackOnlyStillConnects() {
        val config = OnlineClientConfig(
            sessionToken = "t", roomCode = "pokoj-1",
            fallbackServerUrl = "https://gra-dla-par-server.onrender.com/"
        )
        assertEquals(listOf("https://gra-dla-par-server.onrender.com"), config.serverUrls)
        assertNull(config.validate())
        assertNull(config.validateServerOnly())
    }

    @Test
    fun badPrimaryDoesNotBlockFallback() {
        val config = OnlineClientConfig(
            serverUrl = "http://gra.example.pl",
            sessionToken = "t", roomCode = "pokoj-1",
            fallbackServerUrl = "https://gra-dla-par-server.onrender.com"
        )
        assertEquals(1, config.validEndpoints().size)
        assertNull(config.validate())
    }

    @Test
    fun duplicatesAndBlanksRemoved() {
        val config = OnlineClientConfig(
            serverUrl = " https://gra.duckdns.org/ ",
            fallbackServerUrl = "https://gra.duckdns.org"
        )
        assertEquals(listOf("https://gra.duckdns.org"), config.serverUrls)
    }
}
