package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuickActionGateTest {

    @Test fun firstActionAcceptedDuplicateBlocked() {
        val gate = QuickActionGate(windowNanos = 100)
        assertTrue(gate.tryAcquire("complete", 0))
        assertFalse(gate.tryAcquire("complete", 50))
        assertFalse(gate.tryAcquire("complete", 99))
    }

    @Test fun actionAcceptedAgainAfterWindow() {
        val gate = QuickActionGate(windowNanos = 100)
        assertTrue(gate.tryAcquire("complete", 0))
        assertTrue(gate.tryAcquire("complete", 100))
        assertFalse(gate.tryAcquire("complete", 150))
        assertTrue(gate.tryAcquire("complete", 200))
    }

    @Test fun keysAreIndependent() {
        val gate = QuickActionGate(windowNanos = 100)
        assertTrue(gate.tryAcquire("complete", 0))
        assertTrue(gate.tryAcquire("skip", 10))
        assertTrue(gate.tryAcquire("prize", 20))
        assertFalse(gate.tryAcquire("skip", 30))
    }

    @Test fun blankKeyNeverAccepted() {
        val gate = QuickActionGate(windowNanos = 100)
        assertFalse(gate.tryAcquire("", 0))
        assertFalse(gate.tryAcquire("   ", 0))
        assertFalse(gate.isReady("", 0))
    }

    @Test fun isReadyDoesNotConsume() {
        val gate = QuickActionGate(windowNanos = 100)
        assertTrue(gate.isReady("complete", 0))
        assertTrue(gate.isReady("complete", 0))
        assertTrue(gate.tryAcquire("complete", 0))
        assertFalse(gate.isReady("complete", 50))
        assertTrue(gate.isReady("complete", 100))
    }

    @Test fun releaseAllowsImmediateRetry() {
        val gate = QuickActionGate(windowNanos = 100)
        assertTrue(gate.tryAcquire("complete", 0))
        gate.release("complete")
        assertTrue(gate.tryAcquire("complete", 10))
        gate.release("unknown") // nie rzuca wyjątku
    }

    @Test fun resetClearsAllKeys() {
        val gate = QuickActionGate(windowNanos = 100)
        assertTrue(gate.tryAcquire("a", 0))
        assertTrue(gate.tryAcquire("b", 0))
        gate.reset()
        assertTrue(gate.tryAcquire("a", 10))
        assertTrue(gate.tryAcquire("b", 10))
    }

    @Test fun defaultWindowIs400ms() {
        val gate = QuickActionGate()
        assertTrue(gate.tryAcquire("complete", 0))
        assertFalse(gate.tryAcquire("complete", 399_000_000L))
        assertTrue(gate.tryAcquire("complete", 400_000_000L))
    }
}
