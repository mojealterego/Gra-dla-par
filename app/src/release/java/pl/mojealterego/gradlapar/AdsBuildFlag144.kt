package pl.mojealterego.gradlapar

/**
 * Punkt 144: release nigdy nie używa testowych ID Google; prawdziwe ID
 * właściciela wchodzą przez właściwości Gradle admob* (placeholdery
 * manifestu), brak konfiguracji = reklamy wyłączone.
 */
object AdsBuildFlag144 {
    const val DEBUG: Boolean = false
}
