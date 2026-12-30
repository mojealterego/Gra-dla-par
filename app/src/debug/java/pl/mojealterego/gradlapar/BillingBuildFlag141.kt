package pl.mojealterego.gradlapar

/**
 * Punkt 141: jawny tryb testowy/dev billingu — TYLKO build debug.
 * MockBillingClient z tokenami MOCK-, oznaczony w UI; release ma
 * DEV_MOCK=false i zawsze używa prawdziwego Google Play Billing.
 */
object BillingBuildFlag141 {
    const val DEV_MOCK: Boolean = true
}
