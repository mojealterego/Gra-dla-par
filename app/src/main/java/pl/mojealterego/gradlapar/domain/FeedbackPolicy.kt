package pl.mojealterego.gradlapar.domain

/** Zdarzenia gry, które mogą wywołać dźwięk i/lub wibrację. */
enum class FeedbackEvent {
    STATUS, VICTORY, ROLL, CARD_COMPLETE, CARD_SKIP, TIMER_DONE, PAWN_MOVE,
    // Punkt 92: szata premium — wejście maison, flip karty 3D, odsłona dopasowania.
    SPLASH_ENTER, CARD_FLIP, MATCH_REVEAL,
    // Punkt 97: monetyzacja — zmiana planu (mock), nagroda rewarded, zgoda RODO.
    PLAN_CHANGED, REWARDED_EARNED, CONSENT_SAVED
}

enum class ToneKind { NONE, BEEP, ACK }
enum class HapticKind { NONE, LIGHT, STRONG }

data class FeedbackSpec(
    val tone: ToneKind,
    val toneDurationMs: Int,
    val haptic: HapticKind
) {
    val isSilent: Boolean get() = tone == ToneKind.NONE && haptic == HapticKind.NONE
}

/**
 * Czysta logika wyboru feedbacku (dźwięk + haptyka), niezależna od Androida,
 * dzięki czemu mapowanie zdarzeń jest w pełni testowalne jednostkowo.
 *
 * Zasady:
 * - soundEnabled=false wyłącza cały feedback (dźwięk i wibracje mają wspólny przełącznik).
 * - reducedMotion=true łagodzi feedback: silna haptyka staje się lekka,
 *   a długie tony finału/timera są skracane.
 */
object FeedbackPolicy {
    private val silent = FeedbackSpec(ToneKind.NONE, 0, HapticKind.NONE)

    fun spec(event: FeedbackEvent, soundEnabled: Boolean, reducedMotion: Boolean): FeedbackSpec {
        if (!soundEnabled) return silent
        val base = when (event) {
            FeedbackEvent.STATUS -> FeedbackSpec(ToneKind.BEEP, 75, HapticKind.NONE)
            FeedbackEvent.VICTORY -> FeedbackSpec(ToneKind.ACK, 240, HapticKind.STRONG)
            FeedbackEvent.ROLL -> FeedbackSpec(ToneKind.NONE, 0, HapticKind.STRONG)
            FeedbackEvent.CARD_COMPLETE -> FeedbackSpec(ToneKind.ACK, 120, HapticKind.STRONG)
            FeedbackEvent.CARD_SKIP -> FeedbackSpec(ToneKind.BEEP, 60, HapticKind.LIGHT)
            FeedbackEvent.TIMER_DONE -> FeedbackSpec(ToneKind.ACK, 180, HapticKind.STRONG)
            FeedbackEvent.PAWN_MOVE -> FeedbackSpec(ToneKind.NONE, 0, HapticKind.STRONG)
            FeedbackEvent.SPLASH_ENTER -> FeedbackSpec(ToneKind.ACK, 160, HapticKind.LIGHT)
            FeedbackEvent.CARD_FLIP -> FeedbackSpec(ToneKind.NONE, 0, HapticKind.LIGHT)
            FeedbackEvent.MATCH_REVEAL -> FeedbackSpec(ToneKind.ACK, 200, HapticKind.STRONG)
            FeedbackEvent.PLAN_CHANGED -> FeedbackSpec(ToneKind.ACK, 180, HapticKind.LIGHT)
            FeedbackEvent.REWARDED_EARNED -> FeedbackSpec(ToneKind.ACK, 140, HapticKind.LIGHT)
            FeedbackEvent.CONSENT_SAVED -> FeedbackSpec(ToneKind.BEEP, 60, HapticKind.LIGHT)
        }
        if (!reducedMotion) return base
        return base.copy(
            toneDurationMs = if (base.toneDurationMs > 120) 120 else base.toneDurationMs,
            haptic = if (base.haptic == HapticKind.STRONG) HapticKind.LIGHT else base.haptic
        )
    }
}
