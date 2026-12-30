package pl.mojealterego.gradlapar.domain

// Punkt 26 AAA: sterowanie gadżetem typu Lush i podobnymi (BLE) — czysta
// domena i interfejs transportu. Bez protokołu własnościowego producenta:
// prawdziwa integracja wymaga backendu/BLE, kont i weryfikacji 18+
// (docs/ONLINE_ARCHITECTURE.md). Zasady: właściciel ustawia limit
// intensywności, tylko wskazane osoby sterują, zgoda wygasa, STOP zawsze
// działa, log bez danych intymnych. Bez schematu v9.

enum class GadgetPattern { STEADY, PULSE, WAVE, ESCALATE }
enum class GadgetEvent { PAIRED, CONSENT_GRANTED, CONSENT_REVOKED, INTENSITY_SET, STOPPED, EXPIRED, REJECTED }

data class GadgetLogEntry(
    val event: GadgetEvent, val actorId: String,
    val intensityPercent: Int, val atMillis: Long
)

// Transport BLE wdraża warstwa Android; domena decyduje, czy wolno wysłać.
interface GadgetTransport {
    fun send(deviceId: String, intensityPercent: Int, pattern: GadgetPattern)
    fun stop(deviceId: String)
}

data class GadgetSession(
    val deviceId: String = "",
    val ownerId: String = "",
    val paired: Boolean = false,
    val ownerMaxIntensity: Int = 50,
    val allowedControllerIds: Set<String> = emptySet(),
    val consentExpiresAtMillis: Long = 0L,
    val intensityPercent: Int = 0,
    val pattern: GadgetPattern = GadgetPattern.STEADY,
    val stopped: Boolean = false,
    val log: List<GadgetLogEntry> = emptyList()
) {
    val ownerLimit: Int get() = ownerMaxIntensity.coerceIn(0, 100)

    fun pair(deviceId: String, ownerId: String, atMillis: Long): GadgetSession =
        if (deviceId.isBlank() || ownerId.isBlank()) this else copy(
            deviceId = deviceId, ownerId = ownerId, paired = true,
            log = log + GadgetLogEntry(GadgetEvent.PAIRED, ownerId, 0, atMillis))

    // Tylko właściciel: limit, lista sterujących i czas zgody.
    fun grantConsent(ownerId: String, controllers: Set<String>, maxIntensity: Int,
                     expiresAtMillis: Long, atMillis: Long): GadgetSession =
        if (!paired || ownerId != this.ownerId) reject(ownerId, atMillis) else copy(
            allowedControllerIds = controllers - ownerId,
            ownerMaxIntensity = maxIntensity.coerceIn(0, 100),
            consentExpiresAtMillis = expiresAtMillis, stopped = false,
            log = log + GadgetLogEntry(GadgetEvent.CONSENT_GRANTED, ownerId, 0, atMillis))

    fun consentActive(nowMillis: Long): Boolean =
        paired && !stopped && consentExpiresAtMillis > nowMillis

    fun canControl(controllerId: String, nowMillis: Long): Boolean =
        consentActive(nowMillis) && controllerId in allowedControllerIds

    // Intensywność zawsze przycinana do limitu właściciela; bez zgody — nic.
    fun setIntensity(controllerId: String, requestedPercent: Int,
                     pattern: GadgetPattern, nowMillis: Long): GadgetSession {
        if (!canControl(controllerId, nowMillis)) return reject(controllerId, nowMillis)
        val applied = requestedPercent.coerceIn(0, ownerLimit)
        return copy(intensityPercent = applied, pattern = pattern,
            log = log + GadgetLogEntry(GadgetEvent.INTENSITY_SET, controllerId, applied, nowMillis))
    }

    // STOP: właściciel albo sterujący; blokuje do ponownej zgody właściciela.
    fun stop(actorId: String, atMillis: Long): GadgetSession =
        if (!paired || (actorId != ownerId && actorId !in allowedControllerIds)) reject(actorId, atMillis)
        else copy(intensityPercent = 0, stopped = true,
            log = log + GadgetLogEntry(GadgetEvent.STOPPED, actorId, 0, atMillis))

    fun revokeConsent(ownerId: String, atMillis: Long): GadgetSession =
        if (ownerId != this.ownerId) reject(ownerId, atMillis) else copy(
            allowedControllerIds = emptySet(), consentExpiresAtMillis = 0L,
            intensityPercent = 0,
            log = log + GadgetLogEntry(GadgetEvent.CONSENT_REVOKED, ownerId, 0, atMillis))

    // Wygaśnięcie zgody zeruje intensywność (wołane przez zegar sesji).
    fun expireIfNeeded(nowMillis: Long): GadgetSession =
        if (paired && consentExpiresAtMillis in 1..nowMillis && intensityPercent > 0) copy(
            intensityPercent = 0,
            log = log + GadgetLogEntry(GadgetEvent.EXPIRED, ownerId, 0, nowMillis))
        else this

    private fun reject(actorId: String, atMillis: Long): GadgetSession =
        copy(log = log + GadgetLogEntry(GadgetEvent.REJECTED, actorId, intensityPercent, atMillis))
}
