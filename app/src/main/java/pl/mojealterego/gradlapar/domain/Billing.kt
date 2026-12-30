package pl.mojealterego.gradlapar.domain

/**
 * Punkt 96 — przygotowanie pod Google Play Billing. BEZ prawdziwych
 * transakcji i bez konta Play Console: katalog produktów, interfejs
 * klienta i mock do testów/UI. Prawdziwy klient (Play Billing Library)
 * wpina się za [BillingClient]; nadanie planu zawsze potwierdza backend
 * (kontrakt w server/src/billing.js), nigdy sam klient.
 */

/** Okres rozliczeniowy subskrypcji. */
enum class BillingPeriod { MONTHLY, YEARLY }

/**
 * Produkt subskrypcyjny. Id zgodne z konwencją Play Console
 * (małe litery, kropki/podkreślenia) — te same id trzeba utworzyć
 * w Play Console przed startem (docs/MONETIZATION.md).
 */
data class SubscriptionProduct(
    val productId: String,
    val plan: Plan,
    val period: BillingPeriod,
    /** Proponowana cena PLN brutto (punkt 94); Play pokaże własną. */
    val proposedPricePln: Double
)

object ProductCatalog {
    val products: List<SubscriptionProduct> = listOf(
        SubscriptionProduct("plan.basic.monthly", Plan.BASIC, BillingPeriod.MONTHLY, 9.99),
        SubscriptionProduct("plan.basic.yearly", Plan.BASIC, BillingPeriod.YEARLY, 79.99),
        SubscriptionProduct("plan.pro.monthly", Plan.PRO, BillingPeriod.MONTHLY, 19.99),
        SubscriptionProduct("plan.pro.yearly", Plan.PRO, BillingPeriod.YEARLY, 159.99),
        SubscriptionProduct("plan.ultra.monthly", Plan.ULTRA, BillingPeriod.MONTHLY, 34.99),
        SubscriptionProduct("plan.ultra.yearly", Plan.ULTRA, BillingPeriod.YEARLY, 279.99),
        SubscriptionProduct("plan.max.monthly", Plan.MAX, BillingPeriod.MONTHLY, 54.99),
        SubscriptionProduct("plan.max.yearly", Plan.MAX, BillingPeriod.YEARLY, 439.99)
    )

    fun byId(productId: String): SubscriptionProduct? =
        products.firstOrNull { it.productId == productId }

    fun forPlan(plan: Plan): List<SubscriptionProduct> =
        products.filter { it.plan == plan }
}

/** Stan zakupu/subskrypcji (odpowiednik stanów Play Billing). */
enum class PurchaseState {
    /** Aktywna, opłacona. */
    ACTIVE,

    /** Płatność w toku (np. odroczona) — plan jeszcze nie nadany. */
    PENDING,

    /**
     * Grace period: płatność nie przeszła, ale plan działa jeszcze
     * przez [BillingPolicy.GRACE_PERIOD_DAYS] dni (jak w Play).
     */
    GRACE_PERIOD,

    /** Wygasła/anulowana po końcu okresu — powrót do Free. */
    EXPIRED,

    /** Zwrócona/odwołana — plan odbierany od razu. */
    REVOKED
}

data class Purchase(
    val productId: String,
    /** Token zakupu z Play; w mocku generowany lokalnie, oznaczony MOCK-. */
    val purchaseToken: String,
    val state: PurchaseState,
    val expiresAtMillis: Long,
    /** Czy zakup potwierdzony (acknowledge) — Play wymaga do 3 dni. */
    val acknowledged: Boolean = false
) {
    val plan: Plan get() = ProductCatalog.byId(productId)?.plan ?: Plan.FREE

    /** Czy plan ma działać w danym momencie (grace period wliczony). */
    fun grantsPlanAt(nowMillis: Long): Boolean = when (state) {
        PurchaseState.ACTIVE -> nowMillis < expiresAtMillis
        PurchaseState.GRACE_PERIOD ->
            nowMillis < expiresAtMillis +
                BillingPolicy.GRACE_PERIOD_DAYS * 24L * 60 * 60 * 1000
        else -> false
    }
}

object BillingPolicy {
    /** Dni grace period po nieudanej płatności (ustawiane też w Play). */
    const val GRACE_PERIOD_DAYS: Long = 7

    /** Play wymaga acknowledge zakupu w ciągu 3 dni, inaczej zwrot. */
    const val ACKNOWLEDGE_WITHIN_DAYS: Long = 3

    /** Najwyższy aktywny plan z listy zakupów (przywracanie zakupów). */
    fun effectivePlan(purchases: List<Purchase>, nowMillis: Long): Plan =
        purchases.filter { it.grantsPlanAt(nowMillis) }
            .maxByOrNull { it.plan.rank }?.plan ?: Plan.FREE

    fun entitlementsFrom(purchases: List<Purchase>, nowMillis: Long): Entitlements =
        Entitlements(plan = effectivePlan(purchases, nowMillis))
}

sealed interface BillingResult {
    data class Success(val purchase: Purchase) : BillingResult
    data object UserCancelled : BillingResult
    data class Error(val code: String) : BillingResult
}

/**
 * Interfejs klienta zakupów. Docelowo: Play Billing Library.
 * Teraz: [MockBillingClient] — zero prawdziwych transakcji.
 */
interface BillingClient {
    val isMock: Boolean
    fun products(): List<SubscriptionProduct>
    fun purchase(productId: String, nowMillis: Long): BillingResult

    /** Przywracanie zakupów (np. po zmianie telefonu). */
    fun restorePurchases(nowMillis: Long): List<Purchase>
    fun acknowledge(purchaseToken: String): Boolean
}

/**
 * Mock do UI/testów: „kupuje" lokalnie, tokeny z prefiksem MOCK-,
 * żeby nigdy nie pomylić ich z prawdziwymi. Backend odrzuca tokeny
 * MOCK- w produkcji (server/src/billing.js).
 */
class MockBillingClient(
    private val failNextPurchase: Boolean = false,
    private val cancelNextPurchase: Boolean = false
) : BillingClient {
    override val isMock: Boolean = true
    private val owned = mutableListOf<Purchase>()
    private var counter = 0

    override fun products(): List<SubscriptionProduct> = ProductCatalog.products

    override fun purchase(productId: String, nowMillis: Long): BillingResult {
        val product = ProductCatalog.byId(productId)
            ?: return BillingResult.Error("unknown_product")
        if (cancelNextPurchase) return BillingResult.UserCancelled
        if (failNextPurchase) return BillingResult.Error("mock_payment_failed")
        counter++
        val periodMillis = when (product.period) {
            BillingPeriod.MONTHLY -> 30L * 24 * 60 * 60 * 1000
            BillingPeriod.YEARLY -> 365L * 24 * 60 * 60 * 1000
        }
        val purchase = Purchase(
            productId = productId,
            purchaseToken = "MOCK-$counter-${product.plan.name.lowercase()}",
            state = PurchaseState.ACTIVE,
            expiresAtMillis = nowMillis + periodMillis,
            acknowledged = true // mock potwierdza od razu
        )
        owned.removeAll { it.plan == product.plan }
        owned += purchase
        return BillingResult.Success(purchase)
    }

    override fun restorePurchases(nowMillis: Long): List<Purchase> =
        owned.filter { it.grantsPlanAt(nowMillis) }

    override fun acknowledge(purchaseToken: String): Boolean =
        owned.any { it.purchaseToken == purchaseToken }

    /** Tylko do testów: wstrzyknięcie zakupu w dowolnym stanie. */
    fun seed(purchase: Purchase) { owned += purchase }
}
