package pl.mojealterego.gradlapar.domain

/**
 * Deterministic guard for duplicate UI actions.
 * The caller supplies a monotonic timestamp (System.nanoTime on Android).
 */
class ActionDebouncer(private val minimumIntervalNanos: Long) {
    init {
        require(minimumIntervalNanos > 0) { "minimumIntervalNanos must be positive" }
    }

    private var lastAcceptedNanos: Long? = null

    @Synchronized
    fun tryAcquire(nowNanos: Long): Boolean {
        val last = lastAcceptedNanos
        if (last != null && nowNanos - last < minimumIntervalNanos) return false
        lastAcceptedNanos = nowNanos
        return true
    }

    @Synchronized
    fun reset() {
        lastAcceptedNanos = null
    }
}