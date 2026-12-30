package pl.mojealterego.gradlapar.ui

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import pl.mojealterego.gradlapar.domain.FeedbackEvent
import pl.mojealterego.gradlapar.domain.FeedbackPolicy
import pl.mojealterego.gradlapar.domain.HapticKind
import pl.mojealterego.gradlapar.domain.ToneKind

/**
 * Jedyny moduł wykonawczy dźwięku i haptyki w UI.
 * Decyzję „co zagrać" podejmuje czysta domena (FeedbackPolicy);
 * tutaj następuje tylko mapowanie na ToneGenerator i HapticFeedback.
 */
class GameFeedbackPlayer internal constructor(
    private val toneGenerator: ToneGenerator?,
    private val haptic: HapticFeedback
) {
    fun play(event: FeedbackEvent, soundEnabled: Boolean, reducedMotion: Boolean) {
        val spec = FeedbackPolicy.spec(event, soundEnabled, reducedMotion)
        if (spec.isSilent) return
        when (spec.haptic) {
            HapticKind.NONE -> Unit
            HapticKind.LIGHT -> haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            HapticKind.STRONG -> haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        val tone = when (spec.tone) {
            ToneKind.NONE -> null
            ToneKind.BEEP -> ToneGenerator.TONE_PROP_BEEP
            ToneKind.ACK -> ToneGenerator.TONE_PROP_ACK
        }
        if (tone != null && spec.toneDurationMs > 0) {
            runCatching { toneGenerator?.startTone(tone, spec.toneDurationMs) }
        }
    }

    internal fun release() {
        runCatching { toneGenerator?.release() }
    }
}

@Composable
fun rememberGameFeedback(): GameFeedbackPlayer {
    val haptic = LocalHapticFeedback.current
    val player = remember(haptic) {
        GameFeedbackPlayer(
            toneGenerator = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 55) }.getOrNull(),
            haptic = haptic
        )
    }
    DisposableEffect(player) { onDispose { player.release() } }
    return player
}
