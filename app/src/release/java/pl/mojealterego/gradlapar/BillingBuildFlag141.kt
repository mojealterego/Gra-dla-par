package pl.mojealterego.gradlapar

/**
 * Punkt 141: produkcja — mock billingu wyłączony. Zawsze prawdziwy
 * Google Play Billing; brak Play Console/produktów = komunikat w UI,
 * nigdy udawany zakup ani lokalne nadanie planu.
 */
object BillingBuildFlag141 {
    const val DEV_MOCK: Boolean = false
}
