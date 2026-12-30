package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GadgetControlTest {
    private fun ready(): GadgetSession = GadgetSession()
        .pair("lush-1", "owner", 0)
        .grantConsent("owner", setOf("partner"), maxIntensity = 60,
            expiresAtMillis = 10_000, atMillis = 0)

    @Test fun pairingNeedsDeviceAndOwner() {
        assertFalse(GadgetSession().pair("", "owner", 0).paired)
        assertFalse(GadgetSession().pair("lush-1", "", 0).paired)
        assertTrue(ready().paired)
    }

    @Test fun noConsentNoControl() {
        val pairedOnly = GadgetSession().pair("lush-1", "owner", 0)
        val attempt = pairedOnly.setIntensity("partner", 50, GadgetPattern.PULSE, 100)
        assertEquals(0, attempt.intensityPercent)
        assertEquals(GadgetEvent.REJECTED, attempt.log.last().event)
    }

    @Test fun onlyOwnerGrantsAndOwnerNotController() {
        val forged = GadgetSession().pair("lush-1", "owner", 0)
            .grantConsent("intruder", setOf("intruder"), 100, 10_000, 0)
        assertFalse(forged.canControl("intruder", 100))
        val session = GadgetSession().pair("lush-1", "owner", 0)
            .grantConsent("owner", setOf("owner", "partner"), 60, 10_000, 0)
        assertFalse(session.canControl("owner", 100))
        assertTrue(session.canControl("partner", 100))
    }

    @Test fun intensityClampedToOwnerLimit() {
        val session = ready().setIntensity("partner", 100, GadgetPattern.WAVE, 100)
        assertEquals(60, session.intensityPercent)
        assertEquals(GadgetPattern.WAVE, session.pattern)
        val negative = ready().setIntensity("partner", -20, GadgetPattern.STEADY, 100)
        assertEquals(0, negative.intensityPercent)
    }

    @Test fun stopBlocksUntilOwnerRearms() {
        var session = ready().setIntensity("partner", 40, GadgetPattern.PULSE, 100)
        session = session.stop("partner", 200)
        assertEquals(0, session.intensityPercent); assertTrue(session.stopped)
        val attempt = session.setIntensity("partner", 40, GadgetPattern.PULSE, 300)
        assertEquals(0, attempt.intensityPercent)
        session = session.grantConsent("owner", setOf("partner"), 60, 20_000, 400)
        assertTrue(session.canControl("partner", 500))
    }

    @Test fun strangerCannotStop() {
        val session = ready().setIntensity("partner", 40, GadgetPattern.PULSE, 100)
            .stop("stranger", 200)
        assertEquals(40, session.intensityPercent); assertFalse(session.stopped)
    }

    @Test fun consentExpiryZeroesIntensity() {
        var session = ready().setIntensity("partner", 40, GadgetPattern.PULSE, 100)
        assertFalse(session.canControl("partner", 10_000))
        session = session.expireIfNeeded(10_000)
        assertEquals(0, session.intensityPercent)
        assertEquals(GadgetEvent.EXPIRED, session.log.last().event)
    }

    @Test fun revokeConsentCutsControl() {
        var session = ready().setIntensity("partner", 40, GadgetPattern.PULSE, 100)
        session = session.revokeConsent("owner", 200)
        assertEquals(0, session.intensityPercent)
        assertFalse(session.canControl("partner", 300))
        val forged = ready().revokeConsent("partner", 200)
        assertTrue(forged.canControl("partner", 300))
    }

    @Test fun logHasNoIntimateData() {
        val session = ready().setIntensity("partner", 40, GadgetPattern.PULSE, 100)
            .stop("owner", 200)
        assertEquals(
            listOf(GadgetEvent.PAIRED, GadgetEvent.CONSENT_GRANTED,
                GadgetEvent.INTENSITY_SET, GadgetEvent.STOPPED),
            session.log.map { it.event })
        assertTrue(session.log.all { it.intensityPercent in 0..60 })
    }
}
