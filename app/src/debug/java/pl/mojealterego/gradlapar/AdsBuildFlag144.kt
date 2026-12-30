package pl.mojealterego.gradlapar

/**
 * Punkt 144: build debug używa testowych ID Google (placeholdery
 * manifestu w build.gradle.kts); release ma DEBUG=false i testowe ID
 * są odrzucane przez AdMobPolicy144 (fail-closed).
 */
object AdsBuildFlag144 {
    const val DEBUG: Boolean = true
}
