package pl.mojealterego.gradlapar.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import org.webrtc.EglBase
import org.webrtc.RendererCommon
import org.webrtc.SurfaceViewRenderer
import pl.mojealterego.gradlapar.domain.PrestigeDesign
import pl.mojealterego.gradlapar.domain.RtcCallPhase

/**
 * Punkt 122: widok rozmowy wideo WebRTC w panelu Online — obraz partnera
 * (duży) i własny podgląd (lustrzany), status fazy i sterowanie rozmową.
 * Renderery SurfaceViewRenderer współdzielą kontekst EGL z silnikiem
 * (WebRtcCallClient); zwalniane przy wyjściu z kompozycji. Brak
 * nagrywania: renderery tylko wyświetlają strumień na żywo.
 */
@Composable
fun WebRtcCallPanel(
    strings: GameStrings,
    eglBase: EglBase,
    phase: RtcCallPhase,
    microphoneOn: Boolean,
    cameraPaused: Boolean,
    onRenderersReady: (local: SurfaceViewRenderer, remote: SurfaceViewRenderer) -> Unit,
    onToggleMicrophone: () -> Unit,
    onToggleCameraPause: () -> Unit,
    onSwitchCamera: () -> Unit,
    onEndCall: () -> Unit
) {
    val gold = androidx.compose.ui.graphics.Color(PrestigeDesign.GOLD)
    val ivory = androidx.compose.ui.graphics.Color(PrestigeDesign.IVORY)
    val rose = androidx.compose.ui.graphics.Color(PrestigeDesign.ROSE_PEARL)

    // Renderery tworzone raz na życie panelu; init z kontekstem EGL silnika.
    val renderers = remember { arrayOfNulls<SurfaceViewRenderer>(2) }
    DisposableEffect(Unit) {
        onDispose {
            renderers.forEach { it?.release() }
            renderers.fill(null)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(strings[PanelText.T561], color = gold,
            fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp,
            modifier = Modifier.semantics { heading() })
        val phaseText = when (phase) {
            RtcCallPhase.WAITING_PEER -> strings[PanelText.T562]
            RtcCallPhase.CONNECTING -> strings[PanelText.T563]
            RtcCallPhase.CONNECTED -> strings[PanelText.T564]
            RtcCallPhase.ENDED -> strings[PanelText.T565]
            RtcCallPhase.FAILED -> strings[PanelText.T566]
            RtcCallPhase.IDLE -> strings[PanelText.T562]
        }
        Text(
            "● $phaseText",
            color = if (phase == RtcCallPhase.CONNECTED) gold else rose,
            fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp,
            // Punkt 129: zmiana fazy ogłaszana przez TalkBack.
            modifier = Modifier.semantics {
                contentDescription = phaseText
                liveRegion = LiveRegionMode.Polite
            }
        )
        Box(Modifier.fillMaxWidth()) {
            AndroidView(
                factory = { ctx ->
                    SurfaceViewRenderer(ctx).apply {
                        init(eglBase.eglBaseContext, null)
                        setScalingType(RendererCommon.ScalingType.SCALE_ASPECT_FILL)
                        setEnableHardwareScaler(true)
                        renderers[1] = this
                        renderers[0]?.let { onRenderersReady(it, this) }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .semantics { contentDescription = strings[PanelText.T575] }
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AndroidView(
                factory = { ctx ->
                    SurfaceViewRenderer(ctx).apply {
                        init(eglBase.eglBaseContext, null)
                        setScalingType(RendererCommon.ScalingType.SCALE_ASPECT_FILL)
                        setMirror(true) // własny podgląd jak w lustrze
                        setEnableHardwareScaler(true)
                        renderers[0] = this
                        renderers[1]?.let { onRenderersReady(this, it) }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(4f / 3f)
                    .semantics { contentDescription = strings[PanelText.T574] }
            )
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onToggleMicrophone,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(
                        if (microphoneOn) strings[PanelText.T567]
                        else strings[PanelText.T568],
                        color = ivory, fontSize = PrestigeDesign.TYPE_OVERLINE_SP.sp
                    )
                }
                OutlinedButton(
                    onClick = onToggleCameraPause,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(
                        if (cameraPaused) strings[PanelText.T570]
                        else strings[PanelText.T569],
                        color = ivory, fontSize = PrestigeDesign.TYPE_OVERLINE_SP.sp
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(
                onClick = onSwitchCamera,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) { Text(strings[PanelText.T571], color = ivory, fontSize = PrestigeDesign.TYPE_OVERLINE_SP.sp) }
            OutlinedButton(
                onClick = onEndCall,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) { Text(strings[PanelText.T572], color = rose, fontSize = PrestigeDesign.TYPE_OVERLINE_SP.sp) }
        }
    }
}
