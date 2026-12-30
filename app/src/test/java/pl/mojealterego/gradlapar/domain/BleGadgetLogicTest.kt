package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Punkt 119: maszyna stanów BLE + egzekwowanie limitu/zgody/STOP/wygaśnięcia.
class BleGadgetLogicTest {

    private fun readyLogic(limit: Int = 40, now: Long = 1_000L): BleGadgetLogic =
        BleGadgetLogic().startScan()
            .onDeviceFound(BleDeviceInfo("AA:BB", "Gadget", -50))
            .connect("AA:BB").onGattConnected()
            .onServicesDiscovered(true, "owner", now)
            .grantConsent("owner", setOf("partner"), limit, now + 15 * 60_000, now)

    @Test fun scanDedupesAndSortsByRssi() {
        val logic = BleGadgetLogic().startScan()
            .onDeviceFound(BleDeviceInfo("A", "One", -80))
            .onDeviceFound(BleDeviceInfo("B", "Two", -40))
            .onDeviceFound(BleDeviceInfo("A", "", -60))
        assertEquals(2, logic.foundDevices.size)
        assertEquals("B", logic.foundDevices[0].deviceId)
        assertEquals("One", logic.foundDevices[1].name) // nazwa zachowana
        assertEquals(-60, logic.foundDevices[1].rssi)
    }

    @Test fun deviceFoundIgnoredWhenNotScanning() {
        val logic = BleGadgetLogic().onDeviceFound(BleDeviceInfo("A", "One", -40))
        assertTrue(logic.foundDevices.isEmpty())
    }

    @Test fun noWritableCharacteristicIsErrorNotReady() {
        val logic = BleGadgetLogic().startScan().connect("AA:BB")
            .onGattConnected().onServicesDiscovered(false, "owner", 0L)
        assertEquals(BleConnectionState.ERROR, logic.state)
        assertEquals(BleError.NO_WRITABLE_CHARACTERISTIC, logic.error)
        assertFalse(logic.session.paired)
    }

    @Test fun intensityClampedToOwnerLimit() {
        val (next, command) = readyLogic(limit = 40)
            .requestIntensity("partner", 95, GadgetPattern.PULSE, 2_000L)
        assertEquals(40, next.session.intensityPercent)
        assertEquals(BleCommand.WriteIntensity("AA:BB", 40, GadgetPattern.PULSE), command)
    }

    @Test fun intensityWithoutConsentProducesNoCommand() {
        val logic = BleGadgetLogic().startScan().connect("AA:BB").onGattConnected()
            .onServicesDiscovered(true, "owner", 1_000L) // bez zgody
        val (_, command) = logic.requestIntensity("partner", 50, GadgetPattern.STEADY, 2_000L)
        assertNull(command)
    }

    @Test fun intensityFromStrangerRejected() {
        val (_, command) = readyLogic()
            .requestIntensity("stranger", 50, GadgetPattern.STEADY, 2_000L)
        assertNull(command)
    }

    @Test fun intensityWhenNotConnectedProducesNoCommand() {
        val (next, command) = readyLogic().onDisconnected()
            .requestIntensity("partner", 50, GadgetPattern.STEADY, 2_000L)
        assertNull(command)
        assertEquals(0, next.session.intensityPercent)
    }

    @Test fun stopAlwaysWorksEvenForUnknownActor() {
        val active = readyLogic()
            .requestIntensity("partner", 30, GadgetPattern.WAVE, 2_000L).first
        val (next, command) = active.stopLocal("ktokolwiek", 3_000L)
        assertEquals(0, next.session.intensityPercent)
        assertTrue(next.session.stopped)
        assertEquals(BleCommand.WriteStop("AA:BB"), command)
        // Po STOP intensywność zablokowana do nowej zgody właściciela.
        val (_, after) = next.requestIntensity("partner", 30, GadgetPattern.WAVE, 4_000L)
        assertNull(after)
    }

    @Test fun consentExpiryStopsAndDisconnects() {
        val active = readyLogic(now = 1_000L)
            .requestIntensity("partner", 30, GadgetPattern.STEADY, 2_000L).first
        val expiry = 1_000L + 15 * 60_000
        val (before, none) = active.tick(expiry - 1)
        assertTrue(none.isEmpty()); assertEquals(active, before)
        val (next, commands) = active.tick(expiry)
        assertEquals(listOf(BleCommand.WriteStop("AA:BB"),
            BleCommand.Disconnect("AA:BB")), commands)
        assertEquals(BleConnectionState.DISCONNECTED, next.state)
        assertEquals(0, next.session.intensityPercent)
        assertEquals(BleError.CONSENT_EXPIRED, next.error)
    }

    @Test fun revokeConsentStopsImmediately() {
        val active = readyLogic()
            .requestIntensity("partner", 30, GadgetPattern.STEADY, 2_000L).first
        val (next, command) = active.revokeConsent("owner", 3_000L)
        assertEquals(0, next.session.intensityPercent)
        assertEquals(BleCommand.WriteStop("AA:BB"), command)
        assertFalse(next.session.consentActive(3_000L))
    }

    @Test fun payloadEncoding() {
        assertTrue(BleGadgetLogic.encodeIntensityPayload(150, GadgetPattern.ESCALATE)
            .contentEquals(byteArrayOf(1, 100, 3)))
        assertTrue(BleGadgetLogic.encodeIntensityPayload(-5, GadgetPattern.STEADY)
            .contentEquals(byteArrayOf(1, 0, 0)))
        assertTrue(BleGadgetLogic.encodeStopPayload().contentEquals(byteArrayOf(1, 0, 0)))
    }

    @Test fun permissionsBySdk() {
        assertEquals(listOf("android.permission.BLUETOOTH_SCAN",
            "android.permission.BLUETOOTH_CONNECT"),
            BleGadgetLogic.requiredPermissions(31))
        assertEquals(listOf("android.permission.BLUETOOTH_SCAN",
            "android.permission.BLUETOOTH_CONNECT"),
            BleGadgetLogic.requiredPermissions(35))
        assertEquals(listOf("android.permission.ACCESS_FINE_LOCATION"),
            BleGadgetLogic.requiredPermissions(30))
        assertEquals(listOf("android.permission.ACCESS_FINE_LOCATION"),
            BleGadgetLogic.requiredPermissions(26))
    }

    @Test fun disconnectZeroesIntensity() {
        val active = readyLogic()
            .requestIntensity("partner", 30, GadgetPattern.STEADY, 2_000L).first
        val next = active.onDisconnected()
        assertEquals(0, next.session.intensityPercent)
        assertEquals(BleConnectionState.DISCONNECTED, next.state)
    }
}
