package pl.mojealterego.gradlapar.domain

/**
 * Punkt 122: czysta logika silnika mediów WebRTC (bez zależności Android/
 * org.webrtc — testowalna na JVM jak reszta domeny).
 *
 * Zasady (spójne z punktem 107):
 * - media startują tylko przy aktywnej zgodzie OBU stron i po przyznaniu
 *   uprawnień systemowych CAMERA/RECORD_AUDIO;
 * - odwołanie zgody przez którąkolwiek stronę kończy rozmowę natychmiast;
 * - brak nagrywania: klient nie zapisuje audio/wideo nigdzie (brak
 *   MediaRecorder, brak zapisu klatek do plików/pamięci trwałej);
 * - ICE pochodzi wyłącznie z odpowiedzi RTC_CONFIG backendu (STUN/TURN
 *   z env serwera; TURN tylko zalogowanemu klientowi).
 */

/** Jeden serwer ICE z RTC_CONFIG (format RTCIceServer z backendu). */
data class IceServerSpec(
    val urls: List<String>,
    val username: String? = null,
    val credential: String? = null
) {
    val isTurn: Boolean get() = urls.any { it.startsWith("turn:") || it.startsWith("turns:") }
}

object RtcIce {
    /** Domyślny publiczny STUN — tylko gdy backend nie zwróci nic sensownego. */
    const val DEFAULT_STUN = "stun:stun.l.google.com:19302"
    private val ICE_URL = Regex("^(stun|stuns|turn|turns):[^\\s]{1,250}$")

    fun isValidUrl(url: String): Boolean = ICE_URL.matches(url)

    /**
     * Parsuje f.iceServers z odpowiedzi RTC_CONFIG: JSON tablicy obiektów
     * {"urls": "stun:..." | ["stun:..","turn:.."], "username": "..",
     * "credential": ".."} (server/src/rtc.js). Parser celowo minimalny
     * (domena bez zależności JSON), odrzuca obce schematy i TURN bez
     * kompletu poświadczeń (nie wysyłamy połowy sekretu do silnika).
     */
    fun parseIceServersJson(json: String?): List<IceServerSpec> {
        if (json.isNullOrBlank() || json.length > 8_000) return emptyList()
        val objects = Regex("\\{[^{}]*\\}").findAll(json).map { it.value }.toList()
        val result = mutableListOf<IceServerSpec>()
        for (obj in objects) {
            val urls = mutableListOf<String>()
            // "urls": "stun:..." albo "urls": ["stun:..", "turn:.."]
            val urlsArray = Regex("\"urls\"\\s*:\\s*\\[([^\\]]*)\\]").find(obj)
            if (urlsArray != null) {
                urls += Regex("\"([^\"]+)\"").findAll(urlsArray.groupValues[1])
                    .map { unescapeJson(it.groupValues[1]) }
            } else {
                Regex("\"urls\"\\s*:\\s*\"([^\"]+)\"").find(obj)
                    ?.let { urls += unescapeJson(it.groupValues[1]) }
            }
            val valid = urls.filter { isValidUrl(it) }.distinct()
            if (valid.isEmpty()) continue
            val username = Regex("\"username\"\\s*:\\s*\"([^\"]*)\"").find(obj)
                ?.groupValues?.get(1)?.let { unescapeJson(it) }?.takeIf { it.isNotBlank() }
            val credential = Regex("\"credential\"\\s*:\\s*\"([^\"]*)\"").find(obj)
                ?.groupValues?.get(1)?.let { unescapeJson(it) }?.takeIf { it.isNotBlank() }
            val stunUrls = valid.filter { it.startsWith("stun") }
            val turnUrls = valid.filter { it.startsWith("turn") }
            if (stunUrls.isNotEmpty()) result += IceServerSpec(stunUrls)
            // TURN tylko z kompletem username+credential (jak na serwerze).
            if (turnUrls.isNotEmpty() && username != null && credential != null) {
                result += IceServerSpec(turnUrls, username, credential)
            }
        }
        return result
    }

    /** Lista ICE do silnika: z backendu, a gdy pusta — sam publiczny STUN. */
    fun effectiveIceServers(fromBackend: List<IceServerSpec>): List<IceServerSpec> =
        fromBackend.ifEmpty { listOf(IceServerSpec(listOf(DEFAULT_STUN))) }

    private fun unescapeJson(value: String): String = value
        .replace("\\/", "/").replace("\\\"", "\"").replace("\\\\", "\\")
}

/** Stan rozmowy wideo widziany przez UI (punkt 122). */
enum class RtcCallPhase {
    IDLE,               // zgoda wyłączona
    WAITING_PEER,       // moja zgoda jest, czekamy na partnera / ICE
    CONNECTING,         // obie zgody + ICE: negocjacja SDP/ICE w toku
    CONNECTED,          // ICE connected/completed
    ENDED,              // zakończona (odwołanie zgody / koniec)
    FAILED              // błąd silnika, uprawnień albo ICE failed
}

/**
 * Bramka zgody + negocjacja (perfect negotiation, W3C):
 * - oferta wychodzi tylko, gdy obie strony mają aktywną zgodę, znamy
 *   partnera i mamy konfigurację ICE z backendu;
 * - inicjatorem jest strona o mniejszym id (deterministycznie, bez
 *   wyścigu ofert); przy kolizji ofert (glare) strona "uprzejma"
 *   (mniejsze id) robi rollback własnej oferty i przyjmuje cudzą,
 *   strona "nieuprzejma" ignoruje ofertę partnera.
 */
object RtcNegotiation {
    fun canStartMedia(
        selfConsent: Boolean,
        peerConsent: Boolean,
        systemPermissionsGranted: Boolean,
        peerIdKnown: Boolean,
        iceConfigReceived: Boolean
    ): Boolean = selfConsent && peerConsent && systemPermissionsGranted &&
        peerIdKnown && iceConfigReceived

    /** true = ta strona wysyła pierwszą ofertę. */
    fun isInitiator(selfId: String?, peerId: String?): Boolean {
        if (selfId.isNullOrBlank() || peerId.isNullOrBlank()) return false
        return selfId < peerId
    }

    /** Strona uprzejma przy kolizji ofert = inicjator (mniejsze id). */
    fun isPolite(selfId: String?, peerId: String?): Boolean = isInitiator(selfId, peerId)

    enum class OfferDecision { ACCEPT, ACCEPT_WITH_ROLLBACK, IGNORE_GLARE, REJECT_NO_CONSENT }

    fun decideOnRemoteOffer(
        selfConsent: Boolean,
        peerConsent: Boolean,
        makingOffer: Boolean,
        signalingStable: Boolean,
        polite: Boolean
    ): OfferDecision {
        if (!selfConsent || !peerConsent) return OfferDecision.REJECT_NO_CONSENT
        val collision = makingOffer || !signalingStable
        if (!collision) return OfferDecision.ACCEPT
        return if (polite) OfferDecision.ACCEPT_WITH_ROLLBACK
        else OfferDecision.IGNORE_GLARE
    }

    /** Kandydaci ICE przed remote description kolejkujemy, nie gubimy. */
    fun shouldQueueIceCandidate(remoteDescriptionSet: Boolean): Boolean =
        !remoteDescriptionSet
}
