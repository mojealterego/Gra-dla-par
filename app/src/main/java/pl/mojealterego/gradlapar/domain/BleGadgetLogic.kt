package pl.mojealterego.gradlapar.domain

// Punkt 119 AAA: czysta logika klienta BLE gadżetów — maszyna stanów
// połączenia + egzekwowanie zasad GadgetControl (limit właściciela, zgoda
// z wygaśnięciem, STOP zawsze działa) PRZED wysłaniem czegokolwiek do
// transportu. Bez Androida: testowalna na JVM. Transport generyczny:
// payload na dowolną zapisywalną charakterystykę GATT; ŻADNYCH protokołów
// własnościowych producentów (bez reverse-engineeringu Lush itp.) —
// urządzenie musi akceptować generyczny payload opisany niżej, inaczej
// połączenie kończy się błędem NO_WRITABLE_CHARACTERISTIC. Schema v9 bez zmian.

enum class BleConnectionState { IDLE, SCANNING, CONNECTING, DISCOVERING, READY, DISCONNECTED, ERROR }

enum class BleError {
    BLUETOOTH_OFF, PERMISSION_DENIED, NO_WRITABLE_CHARACTERISTIC,
    CONNECT_FAILED, SCAN_FAILED, CONSENT_EXPIRED
}

data class BleDeviceInfo(
    val deviceId: String,           // adres MAC / id systemowe
    val name: String,               // nazwa z ogłoszenia (może być pusta)
    val rssi: Int = 0
)

/** Komenda do wykonania przez warstwę Android (BleGadgetClient). */
sealed interface BleCommand {
    data class WriteIntensity(val deviceId: String, val intensityPercent: Int,
                              val pattern: GadgetPattern) : BleCommand
    data class WriteStop(val deviceId: String) : BleCommand
    data class Disconnect(val deviceId: String) : BleCommand
}

data class BleGadgetLogic(
    val state: BleConnectionState = BleConnectionState.IDLE,
    val session: GadgetSession = GadgetSession(),
    val foundDevices: List<BleDeviceInfo> = emptyList(),
    val connectedDeviceId: String = "",
    val error: BleError? = null
) {
    val isConnected: Boolean get() =
        state == BleConnectionState.READY || state == BleConnectionState.DISCOVERING

    // --- Skanowanie: tylko po akcji użytkownika (panel woła po zgodzie na uprawnienia).
    fun startScan(): BleGadgetLogic =
        if (state == BleConnectionState.CONNECTING || state == BleConnectionState.DISCOVERING ||
            state == BleConnectionState.READY) this
        else copy(state = BleConnectionState.SCANNING, foundDevices = emptyList(), error = null)

    fun stopScan(): BleGadgetLogic =
        if (state == BleConnectionState.SCANNING) copy(state = BleConnectionState.IDLE) else this

    fun onDeviceFound(device: BleDeviceInfo): BleGadgetLogic {
        if (state != BleConnectionState.SCANNING || device.deviceId.isBlank()) return this
        val existing = foundDevices.indexOfFirst { it.deviceId == device.deviceId }
        val updated = if (existing >= 0) {
            // Odśwież RSSI/nazwę, nie duplikuj.
            foundDevices.toMutableList().also {
                it[existing] = device.copy(name = device.name.ifBlank { it[existing].name })
            }
        } else (foundDevices + device).take(MAX_FOUND_DEVICES)
        return copy(foundDevices = updated.sortedByDescending { it.rssi })
    }

    fun onScanFailed(): BleGadgetLogic =
        copy(state = BleConnectionState.ERROR, error = BleError.SCAN_FAILED)

    // --- Połączenie / parowanie GATT.
    fun connect(deviceId: String): BleGadgetLogic =
        if (deviceId.isBlank() || state == BleConnectionState.CONNECTING ||
            state == BleConnectionState.READY) this
        else copy(state = BleConnectionState.CONNECTING, connectedDeviceId = deviceId, error = null)

    fun onGattConnected(): BleGadgetLogic =
        if (state == BleConnectionState.CONNECTING)
            copy(state = BleConnectionState.DISCOVERING) else this

    /** Po odkryciu usług: READY tylko, gdy jest zapisywalna charakterystyka generyczna. */
    fun onServicesDiscovered(hasWritableCharacteristic: Boolean, ownerId: String,
                             atMillis: Long): BleGadgetLogic =
        if (state != BleConnectionState.DISCOVERING) this
        else if (!hasWritableCharacteristic) copy(
            state = BleConnectionState.ERROR, error = BleError.NO_WRITABLE_CHARACTERISTIC)
        else copy(
            state = BleConnectionState.READY, error = null,
            session = session.pair(connectedDeviceId, ownerId, atMillis))

    fun onDisconnected(): BleGadgetLogic = copy(
        state = BleConnectionState.DISCONNECTED, connectedDeviceId = "",
        session = session.copy(intensityPercent = 0))

    fun onError(error: BleError): BleGadgetLogic = copy(
        state = BleConnectionState.ERROR, error = error,
        session = session.copy(intensityPercent = 0))

    // --- Zgoda właściciela (delegacja do GadgetControl).
    fun grantConsent(ownerId: String, controllers: Set<String>, maxIntensity: Int,
                     expiresAtMillis: Long, atMillis: Long): BleGadgetLogic =
        copy(session = session.grantConsent(ownerId, controllers, maxIntensity,
            expiresAtMillis, atMillis))

    /**
     * Żądanie intensywności. Komenda zapisu powstaje TYLKO gdy: połączenie
     * READY i GadgetControl pozwala (zgoda aktywna, sterujący na liście).
     * Wartość zawsze przycięta do limitu właściciela przez GadgetSession.
     */
    fun requestIntensity(controllerId: String, requestedPercent: Int,
                         pattern: GadgetPattern, nowMillis: Long): Pair<BleGadgetLogic, BleCommand?> {
        // Bez połączenia READY nic się nie zmienia (też w sesji) — inaczej UI
        // pokazywałoby intensywność, która nigdy nie trafiła do gadżetu.
        if (state != BleConnectionState.READY) return this to null
        val nextSession = session.setIntensity(controllerId, requestedPercent, pattern, nowMillis)
        val allowed = session.canControl(controllerId, nowMillis)
        val command = if (allowed) BleCommand.WriteIntensity(
            connectedDeviceId, nextSession.intensityPercent, pattern) else null
        return copy(session = nextSession) to command
    }

    /**
     * STOP lokalny: ZAWSZE działa, niezależnie od aktora i stanu zgody —
     * bezpieczeństwo ważniejsze niż log. Zeruje intensywność, blokuje sesję
     * do ponownej zgody właściciela i (gdy połączono) każe wysłać stop
     * natychmiast, bez kolejki.
     */
    fun stopLocal(actorId: String, atMillis: Long): Pair<BleGadgetLogic, BleCommand?> {
        val viaDomain = session.stop(actorId, atMillis)
        val forced = if (viaDomain.stopped) viaDomain else viaDomain.copy(
            intensityPercent = 0, stopped = true,
            log = viaDomain.log + GadgetLogEntry(GadgetEvent.STOPPED, actorId, 0, atMillis))
        val command = if (isConnected && connectedDeviceId.isNotBlank())
            BleCommand.WriteStop(connectedDeviceId) else null
        return copy(session = forced) to command
    }

    fun revokeConsent(ownerId: String, atMillis: Long): Pair<BleGadgetLogic, BleCommand?> {
        val next = session.revokeConsent(ownerId, atMillis)
        val command = if (next.intensityPercent == 0 && isConnected &&
            connectedDeviceId.isNotBlank()) BleCommand.WriteStop(connectedDeviceId) else null
        return copy(session = next) to command
    }

    /**
     * Zegar sesji (panel woła co sekundę): po wygaśnięciu zgody intensywność
     * zerowana, wysyłany stop i ROZŁĄCZENIE — gadżet nie zostaje podłączony
     * bez aktywnej zgody właściciela.
     */
    fun tick(nowMillis: Long): Pair<BleGadgetLogic, List<BleCommand>> {
        val expired = session.paired && session.consentExpiresAtMillis in 1..nowMillis
        if (!expired) return this to emptyList()
        val nextSession = session.expireIfNeeded(nowMillis)
            .copy(intensityPercent = 0, consentExpiresAtMillis = 0L)
        if (!isConnected || connectedDeviceId.isBlank())
            return copy(session = nextSession) to emptyList()
        return copy(
            session = nextSession, state = BleConnectionState.DISCONNECTED,
            connectedDeviceId = "", error = BleError.CONSENT_EXPIRED
        ) to listOf(BleCommand.WriteStop(connectedDeviceId),
            BleCommand.Disconnect(connectedDeviceId))
    }

    companion object {
        const val MAX_FOUND_DEVICES = 30

        /**
         * Generyczny payload charakterystyki (3 bajty):
         * [wersja=1, intensywność 0..100, wzorzec: 0=STEADY 1=PULSE 2=WAVE 3=ESCALATE].
         * To NASZ otwarty format dla urządzeń akceptujących generyczny zapis;
         * nie jest protokołem żadnego producenta.
         */
        fun encodeIntensityPayload(intensityPercent: Int, pattern: GadgetPattern): ByteArray =
            byteArrayOf(1, intensityPercent.coerceIn(0, 100).toByte(), pattern.ordinal.toByte())

        fun encodeStopPayload(): ByteArray = byteArrayOf(1, 0, 0)

        /**
         * Uprawnienia runtime wg wersji Androida. Android 12+ (API 31):
         * BLUETOOTH_SCAN (neverForLocation w manifeście) + BLUETOOTH_CONNECT,
         * bez lokalizacji. Starsze (API 26–30): skan BLE wymagał lokalizacji.
         * Prośba o uprawnienia tylko po akcji użytkownika (panel).
         */
        fun requiredPermissions(sdkInt: Int): List<String> =
            if (sdkInt >= 31) listOf(
                "android.permission.BLUETOOTH_SCAN",
                "android.permission.BLUETOOTH_CONNECT")
            else listOf("android.permission.ACCESS_FINE_LOCATION")
    }
}
