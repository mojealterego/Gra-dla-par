package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

class FeedbackPolicyTest {

    @Test fun disabledSoundSilencesEveryEvent() {
        for (event in FeedbackEvent.values()) {
            for (reduced in listOf(false, true)) {
                val spec = FeedbackPolicy.spec(event, soundEnabled = false, reducedMotion = reduced)
                assertTrue("$event", spec.isSilent)
                assertEquals(ToneKind.NONE, spec.tone)
                assertEquals(0, spec.toneDurationMs)
                assertEquals(HapticKind.NONE, spec.haptic)
            }
        }
    }

    @Test fun enabledMappingMatchesDesign() {
        fun spec(e: FeedbackEvent) = FeedbackPolicy.spec(e, soundEnabled = true, reducedMotion = false)
        assertEquals(FeedbackSpec(ToneKind.BEEP, 75, HapticKind.NONE), spec(FeedbackEvent.STATUS))
        assertEquals(FeedbackSpec(ToneKind.ACK, 240, HapticKind.STRONG), spec(FeedbackEvent.VICTORY))
        assertEquals(FeedbackSpec(ToneKind.NONE, 0, HapticKind.STRONG), spec(FeedbackEvent.ROLL))
        assertEquals(FeedbackSpec(ToneKind.ACK, 120, HapticKind.STRONG), spec(FeedbackEvent.CARD_COMPLETE))
        assertEquals(FeedbackSpec(ToneKind.BEEP, 60, HapticKind.LIGHT), spec(FeedbackEvent.CARD_SKIP))
        assertEquals(FeedbackSpec(ToneKind.ACK, 180, HapticKind.STRONG), spec(FeedbackEvent.TIMER_DONE))
        assertEquals(FeedbackSpec(ToneKind.NONE, 0, HapticKind.STRONG), spec(FeedbackEvent.PAWN_MOVE))
    }

    @Test fun reducedMotionSoftensHapticsAndLongTones() {
        fun spec(e: FeedbackEvent) = FeedbackPolicy.spec(e, soundEnabled = true, reducedMotion = true)
        assertEquals(FeedbackSpec(ToneKind.ACK, 120, HapticKind.LIGHT), spec(FeedbackEvent.VICTORY))
        assertEquals(FeedbackSpec(ToneKind.ACK, 120, HapticKind.LIGHT), spec(FeedbackEvent.TIMER_DONE))
        assertEquals(FeedbackSpec(ToneKind.ACK, 120, HapticKind.LIGHT), spec(FeedbackEvent.CARD_COMPLETE))
        assertEquals(FeedbackSpec(ToneKind.NONE, 0, HapticKind.LIGHT), spec(FeedbackEvent.ROLL))
        assertEquals(FeedbackSpec(ToneKind.NONE, 0, HapticKind.LIGHT), spec(FeedbackEvent.PAWN_MOVE))
        // Krótkie tony i lekka haptyka bez zmian.
        assertEquals(FeedbackSpec(ToneKind.BEEP, 75, HapticKind.NONE), spec(FeedbackEvent.STATUS))
        assertEquals(FeedbackSpec(ToneKind.BEEP, 60, HapticKind.LIGHT), spec(FeedbackEvent.CARD_SKIP))
    }

    @Test fun toneDurationPositiveExactlyWhenTonePresent() {
        for (event in FeedbackEvent.values()) {
            for (reduced in listOf(false, true)) {
                val spec = FeedbackPolicy.spec(event, soundEnabled = true, reducedMotion = reduced)
                assertEquals("$event/$reduced", spec.tone != ToneKind.NONE, spec.toneDurationMs > 0)
                assertTrue(spec.toneDurationMs in 0..240)
            }
        }
    }

    @Test fun everyEventProducesFeedbackWhenEnabled() {
        for (event in FeedbackEvent.values()) {
            assertFalse("$event", FeedbackPolicy.spec(event, true, false).isSilent)
            assertFalse("$event", FeedbackPolicy.spec(event, true, true).isSilent)
        }
    }
}
