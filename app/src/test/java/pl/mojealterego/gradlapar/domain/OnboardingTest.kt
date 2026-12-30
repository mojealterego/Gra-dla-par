package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

class OnboardingTest {
    @Test fun startsAtWelcomeUnfinished() {
        val state = OnboardingState()
        assertEquals(OnboardingStep.WELCOME, state.step)
        assertFalse(state.isFinished)
        assertTrue(state.canAdvance)
        assertEquals(0.25f, state.progress, 0.001f)
    }

    @Test fun consentStepBlocksAdvanceUntilAcknowledged() {
        var state = OnboardingFlow.advance(OnboardingState())
        assertEquals(OnboardingStep.CONSENT, state.step)
        assertFalse(state.canAdvance)
        assertEquals(state, OnboardingFlow.advance(state))
        state = OnboardingFlow.acknowledgeConsent(state, true)
        // Punkt 129: sama zgoda nie wystarcza — osobna deklaracja 18+.
        assertFalse(state.canAdvance)
        state = OnboardingFlow.confirmAge18(state, true)
        assertTrue(state.canAdvance)
        assertEquals(OnboardingStep.LANGUAGE_MOOD, OnboardingFlow.advance(state).step)
    }

    @Test fun consentCanBeWithdrawnBeforeAdvancing() {
        var state = OnboardingFlow.advance(OnboardingState())
        state = OnboardingFlow.acknowledgeConsent(state, true)
        state = OnboardingFlow.acknowledgeConsent(state, false)
        assertFalse(state.canAdvance)
    }

    @Test fun fullPathCompletesOnLastStep() {
        var state = OnboardingState()
        state = OnboardingFlow.advance(state)
        state = OnboardingFlow.acknowledgeConsent(state, true)
        state = OnboardingFlow.confirmAge18(state, true)
        state = OnboardingFlow.advance(state)
        state = OnboardingFlow.chooseMood(state, Mood.ROMANTIC)
        state = OnboardingFlow.advance(state)
        assertEquals(OnboardingStep.QUICK_START, state.step)
        assertTrue(state.isLastStep)
        state = OnboardingFlow.advance(state)
        assertTrue(state.completed)
        assertTrue(state.isFinished)
        assertEquals(1f, state.progress, 0.001f)
        assertEquals(Mood.ROMANTIC, state.mood)
    }

    @Test fun skipWorksFromEveryStepWithoutConsent() {
        var state = OnboardingState()
        repeat(OnboardingStep.values().size) {
            val skipped = OnboardingFlow.skip(state)
            assertTrue(skipped.skipped)
            assertTrue(skipped.isFinished)
            state = OnboardingFlow.advance(
                if (state.step == OnboardingStep.CONSENT)
                    OnboardingFlow.confirmAge18(
                        OnboardingFlow.acknowledgeConsent(state, true), true
                    ) else state
            )
        }
    }

    @Test fun backStopsAtFirstStepAndAfterFinish() {
        val first = OnboardingState()
        assertEquals(first, OnboardingFlow.back(first))
        val second = OnboardingFlow.advance(first)
        assertEquals(first, OnboardingFlow.back(second))
        val done = OnboardingFlow.skip(second)
        assertEquals(done, OnboardingFlow.back(done))
        assertEquals(done, OnboardingFlow.advance(done))
        assertEquals(done, OnboardingFlow.chooseMood(done, Mood.SPICY))
    }

    @Test fun codecRoundTripPreservesState() {
        val state = OnboardingState(
            OnboardingStep.LANGUAGE_MOOD, true, Mood.PLAYFUL, false, false
        )
        assertEquals(state, OnboardingCodec.decode(OnboardingCodec.encode(state)))
        val done = OnboardingState(OnboardingStep.QUICK_START, true, Mood.MIXED, true, false)
        assertEquals(done, OnboardingCodec.decode(OnboardingCodec.encode(done)))
    }

    @Test fun codecRejectsCorruptAndUnknown() {
        assertNull(OnboardingCodec.decode(null))
        assertNull(OnboardingCodec.decode(""))
        assertNull(OnboardingCodec.decode("v2|WELCOME|false|MIXED|false|false"))
        assertNull(OnboardingCodec.decode("v2|WELCOME|false|MIXED|false|false|yes"))
        assertNull(OnboardingCodec.decode("v3|WELCOME|false|MIXED|false|false|false"))
        assertNull(OnboardingCodec.decode("v1|NOPE|false|MIXED|false|false"))
        assertNull(OnboardingCodec.decode("v1|WELCOME|yes|MIXED|false|false"))
        assertNull(OnboardingCodec.decode("v1|WELCOME|false|MIXED|true|true"))
        assertNull(OnboardingCodec.decode("x".repeat(201)))
        assertEquals(OnboardingState(), OnboardingCodec.decodeOrFresh("garbage"))
    }

    // Punkt 129: deklaracja 18+ osobna od zgody, kodek v2 + odczyt v1.
    @Test fun ageConfirmationIsSeparateFromConsent() {
        var state = OnboardingFlow.advance(OnboardingState())
        state = OnboardingFlow.confirmAge18(state, true)
        assertTrue(state.ageConfirmed18)
        assertFalse(state.consentAcknowledged)
        assertFalse(state.canAdvance)
        state = OnboardingFlow.acknowledgeConsent(state, true)
        assertTrue(state.canAdvance)
        state = OnboardingFlow.confirmAge18(state, false)
        assertFalse(state.canAdvance)
        val done = OnboardingFlow.skip(state)
        assertEquals(done, OnboardingFlow.confirmAge18(done, true))
    }

    @Test fun codecV2RoundTripAndV1BackwardRead() {
        val state = OnboardingState(
            OnboardingStep.CONSENT, true, Mood.MIXED, false, false,
            ageConfirmed18 = true
        )
        assertTrue(OnboardingCodec.encode(state).startsWith("v2|"))
        assertEquals(state, OnboardingCodec.decode(OnboardingCodec.encode(state)))
        val legacy = OnboardingCodec.decode("v1|CONSENT|true|MIXED|false|false")
        assertEquals(true, legacy?.consentAcknowledged)
        assertEquals(false, legacy?.ageConfirmed18)
    }

    @Test fun restartReturnsFreshState() {
        assertEquals(OnboardingState(), OnboardingFlow.restart())
    }
}
