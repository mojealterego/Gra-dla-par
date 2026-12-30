package pl.mojealterego.gradlapar.data

import android.content.Context
import org.webrtc.AudioSource
import org.webrtc.AudioTrack
import org.webrtc.Camera2Enumerator
import org.webrtc.CameraVideoCapturer
import org.webrtc.DefaultVideoDecoderFactory
import org.webrtc.DefaultVideoEncoderFactory
import org.webrtc.EglBase
import org.webrtc.IceCandidate
import org.webrtc.MediaConstraints
import org.webrtc.MediaStream
import org.webrtc.PeerConnection
import org.webrtc.PeerConnectionFactory
import org.webrtc.RtpTransceiver
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription
import org.webrtc.SurfaceTextureHelper
import org.webrtc.VideoCapturer
import org.webrtc.VideoSink
import org.webrtc.VideoSource
import org.webrtc.VideoTrack
import org.webrtc.audio.JavaAudioDeviceModule
import pl.mojealterego.gradlapar.domain.IceServerSpec
import pl.mojealterego.gradlapar.domain.RtcCallPhase
import pl.mojealterego.gradlapar.domain.RtcIce
import pl.mojealterego.gradlapar.domain.RtcNegotiation

/**
 * Punkt 122: silnik mediów WebRTC (org.webrtc z io.github.webrtc-sdk:android,
 * licencja BSD-3, Maven Central) podpięty pod sygnalizację z punktu 107.
 *
 * - Start wyłącznie po zgodzie obu stron + uprawnieniach systemowych
 *   (bramkę sprawdza UI przez RtcNegotiation.canStartMedia; serwer i tak
 *   blokuje relay bez zgody obu stron).
 * - Odwołanie zgody = stop(): kamera i mikrofon gasną od razu, tracks
 *   i PeerConnection są zamykane i zwalniane.
 * - Brak nagrywania z założenia: nie ma MediaRecorder ani żadnego zapisu
 *   klatek/dźwięku do pliku czy pamięci trwałej; media idą peer-to-peer
 *   (albo przez TURN operatora z env backendu), serwer widzi tylko SDP/ICE.
 * - ICE wyłącznie z RTC_CONFIG backendu (RtcIce), bez kluczy w aplikacji.
 * - Perfect negotiation (RtcNegotiation): inicjator deterministyczny,
 *   kolizja ofert rozwiązywana rollbackiem strony uprzejmej.
 */
class WebRtcCallClient(
    context: Context,
    /** Współdzielony kontekst EGL renderów UI; zwalnia go właściciel (panel). */
    val eglBase: EglBase,
    private val signaling: Signaling,
    private val onPhase: (RtcCallPhase) -> Unit,
    private val onError: (String) -> Unit
) {
    /** Wyjście sygnalizacji do backendu (OnlineSocketClient.sendRtc*). */
    interface Signaling {
        fun sendOffer(sdp: String)
        fun sendAnswer(sdp: String)
        fun sendIceCandidate(candidate: String, sdpMid: String?, sdpMLineIndex: Int)
    }

    private val appContext = context.applicationContext
    private val lock = Any()

    private var factory: PeerConnectionFactory? = null
    private var audioDeviceModule: JavaAudioDeviceModule? = null
    private var peerConnection: PeerConnection? = null
    private var videoCapturer: VideoCapturer? = null
    private var surfaceTextureHelper: SurfaceTextureHelper? = null
    private var videoSource: VideoSource? = null
    private var audioSource: AudioSource? = null
    private var localVideoTrack: VideoTrack? = null
    private var localAudioTrack: AudioTrack? = null
    private var remoteVideoTrack: VideoTrack? = null
    private var localSink: VideoSink? = null
    private var remoteSink: VideoSink? = null

    @Volatile private var started = false
    @Volatile private var makingOffer = false
    @Volatile private var polite = false
    @Volatile private var remoteDescriptionSet = false
    private val pendingIce = mutableListOf<IceCandidate>()

    val isStarted: Boolean get() = started

    /**
     * Startuje kamerę/mikrofon i PeerConnection. [initiator] wysyła ofertę;
     * druga strona czeka na ofertę partnera. Wywoływać tylko po bramce
     * zgody obu stron i przyznanych uprawnieniach systemowych.
     */
    fun start(
        iceServers: List<IceServerSpec>,
        initiator: Boolean,
        polite: Boolean,
        localSink: VideoSink,
        remoteSink: VideoSink
    ) {
        synchronized(lock) {
            if (started) return
            this.polite = polite
            this.localSink = localSink
            this.remoteSink = remoteSink
            try {
                ensureFactoryLocked()
                val pc = createPeerConnectionLocked(iceServers)
                    ?: run { failLocked("peer_connection_null"); return }
                peerConnection = pc
                startLocalMediaLocked(pc)
                started = true
                onPhase(RtcCallPhase.CONNECTING)
                if (initiator) createOfferLocked()
            } catch (e: Exception) {
                failLocked("start:${e.javaClass.simpleName}")
            }
        }
    }

    /** Oferta partnera (RTC_OFFER). Bez zgody obu stron — odrzucenie. */
    fun handleRemoteOffer(sdp: String, selfConsent: Boolean, peerConsent: Boolean) {
        synchronized(lock) {
            val pc = peerConnection ?: return
            val decision = RtcNegotiation.decideOnRemoteOffer(
                selfConsent = selfConsent,
                peerConsent = peerConsent,
                makingOffer = makingOffer,
                signalingStable = pc.signalingState() ==
                    PeerConnection.SignalingState.STABLE,
                polite = polite
            )
            when (decision) {
                RtcNegotiation.OfferDecision.REJECT_NO_CONSENT ->
                    onError("offer_no_consent")
                RtcNegotiation.OfferDecision.IGNORE_GLARE -> Unit // nasza oferta wygrywa
                RtcNegotiation.OfferDecision.ACCEPT ->
                    acceptOfferLocked(pc, sdp)
                RtcNegotiation.OfferDecision.ACCEPT_WITH_ROLLBACK -> {
                    // Perfect negotiation: cofamy własną ofertę i przyjmujemy cudzą.
                    pc.setLocalDescription(sdpObserver(
                        onSuccess = { synchronized(lock) { acceptOfferLocked(pc, sdp) } },
                        onFailure = { synchronized(lock) { acceptOfferLocked(pc, sdp) } }
                    ), SessionDescription(SessionDescription.Type.ROLLBACK, ""))
                }
            }
        }
    }

    /** Odpowiedź partnera (RTC_ANSWER) na naszą ofertę. */
    fun handleRemoteAnswer(sdp: String) {
        synchronized(lock) {
            val pc = peerConnection ?: return
            pc.setRemoteDescription(sdpObserver(
                onSuccess = { synchronized(lock) { onRemoteDescriptionSetLocked() } },
                onFailure = { onError("set_answer_failed") }
            ), SessionDescription(SessionDescription.Type.ANSWER, sdp))
        }
    }

    /** Kandydat ICE partnera (RTC_ICE); przed remote SDP — kolejka. */
    fun handleRemoteIceCandidate(candidate: String, sdpMid: String?, sdpMLineIndex: Int) {
        synchronized(lock) {
            val pc = peerConnection ?: return
            val ice = IceCandidate(sdpMid, sdpMLineIndex, candidate)
            if (RtcNegotiation.shouldQueueIceCandidate(remoteDescriptionSet)) {
                pendingIce += ice
            } else {
                pc.addIceCandidate(ice)
            }
        }
    }

    /** Wyciszenie mikrofonu bez kończenia rozmowy (track disabled). */
    fun setMicrophoneEnabled(enabled: Boolean) {
        synchronized(lock) { localAudioTrack?.setEnabled(enabled) }
    }

    /**
     * Wstrzymanie kamery: track wyłączony i capture zatrzymany (kamera
     * fizycznie gaśnie); wznowienie startuje capture od nowa.
     */
    fun setCameraEnabled(enabled: Boolean) {
        synchronized(lock) {
            localVideoTrack?.setEnabled(enabled)
            try {
                if (enabled) videoCapturer?.startCapture(CAPTURE_WIDTH, CAPTURE_HEIGHT, CAPTURE_FPS)
                else videoCapturer?.stopCapture()
            } catch (_: Exception) { /* stan tracka i tak obowiązuje */ }
        }
    }

    /** Przełączenie przednia/tylna (CameraVideoCapturer), jeśli dostępne. */
    fun switchCamera() {
        synchronized(lock) {
            (videoCapturer as? CameraVideoCapturer)?.switchCamera(
                object : CameraVideoCapturer.CameraSwitchHandler {
                    override fun onCameraSwitchDone(isFrontCamera: Boolean) = Unit
                    override fun onCameraSwitchError(error: String?) {
                        onError("camera_switch_failed")
                    }
                }
            )
        }
    }

    /**
     * Natychmiastowe zakończenie: kamera/mikrofon stop, tracks i połączenie
     * zwolnione. Wołane przy odwołaniu zgody, końcu rozmowy i wyjściu z panelu.
     * Kontekstu EGL nie zwalniamy — należy do panelu UI.
     */
    fun stop() {
        synchronized(lock) {
            if (!started && peerConnection == null) return
            started = false
            makingOffer = false
            remoteDescriptionSet = false
            pendingIce.clear()
            try { videoCapturer?.stopCapture() } catch (_: Exception) { }
            localSink?.let { sink -> localVideoTrack?.removeSink(sink) }
            remoteSink?.let { sink -> remoteVideoTrack?.removeSink(sink) }
            localVideoTrack?.dispose(); localVideoTrack = null
            localAudioTrack?.dispose(); localAudioTrack = null
            remoteVideoTrack = null
            videoCapturer?.dispose(); videoCapturer = null
            surfaceTextureHelper?.dispose(); surfaceTextureHelper = null
            videoSource?.dispose(); videoSource = null
            audioSource?.dispose(); audioSource = null
            peerConnection?.close(); peerConnection?.dispose(); peerConnection = null
            localSink = null; remoteSink = null
        }
    }

    /** Pełne zwolnienie fabryki (wyjście z panelu na dobre). */
    fun releaseFactory() {
        stop()
        synchronized(lock) {
            factory?.dispose(); factory = null
            audioDeviceModule?.release(); audioDeviceModule = null
        }
    }

    // --- wnętrze (wszystko pod lockiem) ---

    private fun ensureFactoryLocked() {
        if (factory != null) return
        ensureInitialized(appContext)
        val adm = JavaAudioDeviceModule.builder(appContext)
            .setUseHardwareAcousticEchoCanceler(
                JavaAudioDeviceModule.isBuiltInAcousticEchoCancelerSupported())
            .setUseHardwareNoiseSuppressor(
                JavaAudioDeviceModule.isBuiltInNoiseSuppressorSupported())
            .createAudioDeviceModule()
        audioDeviceModule = adm
        factory = PeerConnectionFactory.builder()
            .setAudioDeviceModule(adm)
            .setVideoEncoderFactory(
                DefaultVideoEncoderFactory(eglBase.eglBaseContext, true, true))
            .setVideoDecoderFactory(
                DefaultVideoDecoderFactory(eglBase.eglBaseContext))
            .createPeerConnectionFactory()
    }

    private fun createPeerConnectionLocked(
        iceServers: List<IceServerSpec>
    ): PeerConnection? {
        val servers = RtcIce.effectiveIceServers(iceServers).map { spec ->
            val builder = PeerConnection.IceServer.builder(spec.urls)
            if (spec.username != null && spec.credential != null) {
                builder.setUsername(spec.username).setPassword(spec.credential)
            }
            builder.createIceServer()
        }
        val config = PeerConnection.RTCConfiguration(servers).apply {
            sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
            bundlePolicy = PeerConnection.BundlePolicy.MAXBUNDLE
            rtcpMuxPolicy = PeerConnection.RtcpMuxPolicy.REQUIRE
            continualGatheringPolicy =
                PeerConnection.ContinualGatheringPolicy.GATHER_CONTINUALLY
            iceCandidatePoolSize = 4
        }
        return factory?.createPeerConnection(config, peerObserver)
    }

    private fun startLocalMediaLocked(pc: PeerConnection) {
        val f = factory ?: return
        // Mikrofon: echo cancellation / noise suppression w module audio,
        // bez nagrywania do pliku (tylko strumień do PeerConnection).
        val audioConstraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("googEchoCancellation", "true"))
            mandatory.add(MediaConstraints.KeyValuePair("googNoiseSuppression", "true"))
            mandatory.add(MediaConstraints.KeyValuePair("googAutoGainControl", "true"))
        }
        audioSource = f.createAudioSource(audioConstraints)
        localAudioTrack = f.createAudioTrack("audio0", audioSource)
        localAudioTrack?.let { pc.addTrack(it, listOf(STREAM_ID)) }

        // Kamera przednia (Camera2), fallback: pierwsza dostępna.
        val enumerator = Camera2Enumerator(appContext)
        val deviceNames = enumerator.deviceNames.toList()
        val front = deviceNames.firstOrNull { enumerator.isFrontFacing(it) }
            ?: deviceNames.firstOrNull()
        if (front == null) {
            onError("no_camera")
            return
        }
        val capturer = enumerator.createCapturer(front, cameraEventsHandler)
        videoCapturer = capturer
        surfaceTextureHelper = SurfaceTextureHelper.create(
            "GraDlaParCapture", eglBase.eglBaseContext)
        videoSource = f.createVideoSource(capturer.isScreencast)
        capturer.initialize(surfaceTextureHelper, appContext,
            videoSource!!.capturerObserver)
        capturer.startCapture(CAPTURE_WIDTH, CAPTURE_HEIGHT, CAPTURE_FPS)
        localVideoTrack = f.createVideoTrack("video0", videoSource)
        localSink?.let { localVideoTrack?.addSink(it) }
        localVideoTrack?.let { pc.addTrack(it, listOf(STREAM_ID)) }
    }

    private fun createOfferLocked() {
        val pc = peerConnection ?: return
        makingOffer = true
        pc.createOffer(sdpObserver(
            onCreate = { sdp ->
                synchronized(lock) {
                    pc.setLocalDescription(sdpObserver(
                        onSuccess = {
                            makingOffer = false
                            signaling.sendOffer(sdp.description)
                        },
                        onFailure = {
                            makingOffer = false
                            onError("set_local_offer_failed")
                        }
                    ), sdp)
                }
            },
            onFailure = {
                makingOffer = false
                onError("create_offer_failed")
            }
        ), mediaConstraints())
    }

    private fun acceptOfferLocked(pc: PeerConnection, sdp: String) {
        pc.setRemoteDescription(sdpObserver(
            onSuccess = {
                synchronized(lock) {
                    onRemoteDescriptionSetLocked()
                    pc.createAnswer(sdpObserver(
                        onCreate = { answer ->
                            synchronized(lock) {
                                pc.setLocalDescription(sdpObserver(
                                    onSuccess = { signaling.sendAnswer(answer.description) },
                                    onFailure = { onError("set_local_answer_failed") }
                                ), answer)
                            }
                        },
                        onFailure = { onError("create_answer_failed") }
                    ), mediaConstraints())
                }
            },
            onFailure = { onError("set_remote_offer_failed") }
        ), SessionDescription(SessionDescription.Type.OFFER, sdp))
    }

    private fun onRemoteDescriptionSetLocked() {
        remoteDescriptionSet = true
        val pc = peerConnection ?: return
        pendingIce.forEach { pc.addIceCandidate(it) }
        pendingIce.clear()
    }

    private fun mediaConstraints() = MediaConstraints().apply {
        mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
        mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo", "true"))
    }

    private fun failLocked(code: String) {
        onError(code)
        onPhase(RtcCallPhase.FAILED)
        // Sprzątamy częściowy start, żeby zgoda mogła spróbować od nowa.
        started = false
        try { videoCapturer?.stopCapture() } catch (_: Exception) { }
        peerConnection?.close(); peerConnection?.dispose(); peerConnection = null
    }

    private val cameraEventsHandler = object : CameraVideoCapturer.CameraEventsHandler {
        override fun onCameraError(error: String?) = onError("camera_error")
        override fun onCameraDisconnected() = onError("camera_disconnected")
        override fun onCameraFreezed(error: String?) = onError("camera_frozen")
        override fun onCameraOpening(cameraName: String?) = Unit
        override fun onFirstFrameAvailable() = Unit
        override fun onCameraClosed() = Unit
    }

    private val peerObserver = object : PeerConnection.Observer {
        override fun onSignalingChange(state: PeerConnection.SignalingState?) = Unit
        override fun onIceConnectionChange(state: PeerConnection.IceConnectionState?) {
            when (state) {
                PeerConnection.IceConnectionState.CONNECTED,
                PeerConnection.IceConnectionState.COMPLETED ->
                    onPhase(RtcCallPhase.CONNECTED)
                PeerConnection.IceConnectionState.FAILED -> {
                    onError("ice_failed")
                    onPhase(RtcCallPhase.FAILED)
                }
                PeerConnection.IceConnectionState.DISCONNECTED ->
                    onPhase(RtcCallPhase.CONNECTING)
                else -> Unit
            }
        }
        override fun onIceConnectionReceivingChange(receiving: Boolean) = Unit
        override fun onIceGatheringChange(state: PeerConnection.IceGatheringState?) = Unit
        override fun onIceCandidate(candidate: IceCandidate?) {
            candidate ?: return
            signaling.sendIceCandidate(
                candidate.sdp, candidate.sdpMid, candidate.sdpMLineIndex)
        }
        override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) = Unit
        override fun onAddStream(stream: MediaStream?) {
            // Plan B fallback; Unified Plan dostarcza onTrack.
            stream?.videoTracks?.firstOrNull()?.let { attachRemoteLocked(it) }
        }
        override fun onRemoveStream(stream: MediaStream?) = Unit
        override fun onDataChannel(channel: org.webrtc.DataChannel?) = Unit
        override fun onRenegotiationNeeded() = Unit
        override fun onTrack(transceiver: RtpTransceiver?) {
            val track = transceiver?.receiver?.track()
            if (track is VideoTrack) attachRemoteLocked(track)
        }
    }

    private fun attachRemoteLocked(track: VideoTrack) {
        synchronized(lock) {
            if (remoteVideoTrack == track) return
            remoteSink?.let { sink -> remoteVideoTrack?.removeSink(sink) }
            remoteVideoTrack = track
            remoteSink?.let { track.addSink(it) }
        }
    }

    private fun sdpObserver(
        onCreate: (SessionDescription) -> Unit = {},
        onSuccess: () -> Unit = {},
        onFailure: (String?) -> Unit = {}
    ) = object : SdpObserver {
        override fun onCreateSuccess(sdp: SessionDescription?) {
            if (sdp != null) onCreate(sdp) else onFailure("null_sdp")
        }
        override fun onSetSuccess() = onSuccess()
        override fun onCreateFailure(error: String?) = onFailure(error)
        override fun onSetFailure(error: String?) = onFailure(error)
    }

    companion object {
        private const val STREAM_ID = "gra-dla-par-stream"
        private const val CAPTURE_WIDTH = 1280
        private const val CAPTURE_HEIGHT = 720
        private const val CAPTURE_FPS = 30

        @Volatile private var initialized = false

        /** Jednorazowa inicjalizacja natywnej biblioteki org.webrtc. */
        fun ensureInitialized(context: Context) {
            if (initialized) return
            synchronized(this) {
                if (!initialized) {
                    PeerConnectionFactory.initialize(
                        PeerConnectionFactory.InitializationOptions
                            .builder(context.applicationContext)
                            .createInitializationOptions())
                    initialized = true
                }
            }
        }
    }
}
