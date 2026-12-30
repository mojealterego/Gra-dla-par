package pl.mojealterego.gradlapar.data

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient as PlayBillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult as PlayBillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase as PlayPurchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import pl.mojealterego.gradlapar.domain.PlayCatalogResult141
import pl.mojealterego.gradlapar.domain.PlayOffer141
import pl.mojealterego.gradlapar.domain.PlayOfferPolicy141
import pl.mojealterego.gradlapar.domain.PlayPurchaseEvent141
import pl.mojealterego.gradlapar.domain.PlayPurchaseMapping141
import pl.mojealterego.gradlapar.domain.PlayReconnectPolicy141
import pl.mojealterego.gradlapar.domain.PlayResponse141
import pl.mojealterego.gradlapar.domain.ProductCatalog
import pl.mojealterego.gradlapar.domain.Purchase
import kotlin.coroutines.resume

/**
 * Punkt 141 — prawdziwy klient Google Play Billing (Play Billing
 * Library 9.2.1, artefakt `billing`; `billing-ktx` 9.2.1 wymaga
 * kotlin-stdlib 2.3, a projekt kompiluje Kotlin 2.0.21, więc korutynowe
 * opakowania robimy sami na listenerach — ta sama biblioteka Play).
 *
 * Przepływ: connect() -> queryProducts() (queryProductDetails dla 8
 * produktów katalogu Basic/Pro/Ultra/Max) -> launchPurchase(activity)
 * (launchBillingFlow) -> PurchasesUpdatedListener -> token zakupu do
 * POST /billing/verify z Bearer konta (AccountHttpClient135, plan
 * nadaje serwer) -> acknowledgePurchase po potwierdzeniu serwera.
 * Restore: queryPurchasesAsync(SUBS) -> POST /billing/restore.
 *
 * Uczciwość: bez Play Console/produktów queryProducts zwraca
 * Unavailable albo listę unfetched, a UI pokazuje komunikat — żaden
 * zakup nie jest udawany i plan lokalnie się nie zmienia. Tokeny
 * zakupów nigdy nie trafiają do logów.
 */
class PlayBillingClient141(
    context: Context,
    private val onPurchaseEvent: (PlayPurchaseEvent141) -> Unit
) : PurchasesUpdatedListener {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val connectMutex = Mutex()
    private var reconnectJob: Job? = null
    @Volatile private var closed = false

    /** ProductDetails z ostatniego queryProducts (do launchBillingFlow). */
    @Volatile private var productDetailsById: Map<String, ProductDetails> = emptyMap()

    private val client: PlayBillingClient = PlayBillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build()
        )
        .enableAutoServiceReconnection()
        .build()

    val isReady: Boolean get() = client.isReady

    /**
     * Połączenie z usługą Play z ponawianiem (backoff z polityki
     * domenowej) przy błędach przejściowych. Zwraca kod odpowiedzi Play
     * (0 = OK); wywołania współbieżne są serializowane mutexem.
     */
    suspend fun connect(): Int = connectMutex.withLock {
        if (client.isReady) return@withLock PlayResponse141.OK
        var attempt = 0
        while (true) {
            val code = startConnectionOnce()
            if (code == PlayResponse141.OK) return@withLock code
            if (!PlayResponse141.isRetryable(code)) return@withLock code
            val waitMs = PlayReconnectPolicy141.delayBeforeRetryMs(attempt)
                ?: return@withLock code
            attempt++
            delay(waitMs)
            if (closed) return@withLock PlayResponse141.SERVICE_DISCONNECTED
        }
        @Suppress("UNREACHABLE_CODE") PlayResponse141.ERROR
    }

    private suspend fun startConnectionOnce(): Int =
        suspendCancellableCoroutine { continuation ->
            client.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: PlayBillingResult) {
                    if (continuation.isActive) continuation.resume(result.responseCode)
                }

                override fun onBillingServiceDisconnected() {
                    // Rozłączenie w trakcie łączenia: wynik tej próby to
                    // SERVICE_DISCONNECTED (retry w connect()); rozłączenie
                    // po udanym połączeniu obsługuje scheduleReconnect().
                    if (continuation.isActive) {
                        continuation.resume(PlayResponse141.SERVICE_DISCONNECTED)
                    } else {
                        scheduleReconnect()
                    }
                }
            })
        }

    /** Po utracie połączenia: ponowne łączenie w tle z backoffem. */
    private fun scheduleReconnect() {
        if (closed || reconnectJob?.isActive == true) return
        reconnectJob = scope.launch { connect() }
    }

    /**
     * Katalog produktów planów z Play. Brak produktu w Play Console =
     * wpis na liście unfetched (UI: komunikat, przycisk bez udawanego
     * zakupu); błąd usługi = Unavailable z kodem domenowym.
     */
    suspend fun queryProducts(): PlayCatalogResult141 {
        val connectCode = connect()
        if (connectCode != PlayResponse141.OK) {
            return PlayCatalogResult141.Unavailable(PlayResponse141.errorCode(connectCode))
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                ProductCatalog.products.map { product ->
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(product.productId)
                        .setProductType(PlayBillingClient.ProductType.SUBS)
                        .build()
                }
            )
            .build()
        return suspendCancellableCoroutine { continuation ->
            client.queryProductDetailsAsync(params) { result, queryResult ->
                if (!continuation.isActive) return@queryProductDetailsAsync
                if (result.responseCode != PlayResponse141.OK) {
                    continuation.resume(
                        PlayCatalogResult141.Unavailable(
                            PlayResponse141.errorCode(result.responseCode)
                        )
                    )
                    return@queryProductDetailsAsync
                }
                val details = queryResult.productDetailsList
                productDetailsById = details.associateBy { it.productId }
                val offers = mutableMapOf<String, PlayOffer141>()
                for (detail in details) {
                    val product = ProductCatalog.byId(detail.productId) ?: continue
                    val playOffers = detail.subscriptionOfferDetails.orEmpty().map { offer ->
                        val phases = offer.pricingPhases.pricingPhaseList
                        PlayOffer141(
                            productId = detail.productId,
                            basePlanId = offer.basePlanId,
                            offerId = offer.offerId,
                            offerToken = offer.offerToken,
                            billingPeriod = phases.lastOrNull()?.billingPeriod,
                            formattedPrice = phases.lastOrNull()?.formattedPrice
                        )
                    }
                    PlayOfferPolicy141.chooseOffer(product, playOffers)
                        ?.let { offers[detail.productId] = it }
                }
                val unfetched = queryResult.unfetchedProductList.map { it.productId } +
                    ProductCatalog.products.map { it.productId }.filter { it !in offers }
                continuation.resume(
                    PlayCatalogResult141.Available(offers, unfetched.distinct())
                )
            }
        }
    }

    /**
     * Start przepływu zakupu Play dla produktu katalogu. Wymaga
     * wcześniejszego queryProducts() (ProductDetails + offerToken) i
     * Activity (arkusz płatności Play). Wynik zakupu przychodzi
     * asynchronicznie przez onPurchaseEvent. Zwraca kod domenowy:
     * "ok" = arkusz otwarty, inaczej powód odmowy (bez udawania zakupu).
     * [obfuscatedAccountId] = hash id konta (serwer odrzuca zakup
     * przypisany do innego konta); nigdy surowe dane użytkownika.
     */
    fun launchPurchase(
        activity: Activity,
        productId: String,
        offer: PlayOffer141?,
        obfuscatedAccountId: String?
    ): String {
        val details = productDetailsById[productId]
            ?: return "play_product_not_loaded"
        if (offer == null || offer.offerToken.isBlank()) return "play_offer_unavailable"
        if (!client.isReady) return PlayResponse141.errorCode(PlayResponse141.SERVICE_DISCONNECTED)
        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .setOfferToken(offer.offerToken)
            .build()
        val flowBuilder = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
        if (!obfuscatedAccountId.isNullOrBlank()) {
            flowBuilder.setObfuscatedAccountId(obfuscatedAccountId)
        }
        val result = client.launchBillingFlow(activity, flowBuilder.build())
        return if (result.responseCode == PlayResponse141.OK) "ok"
        else PlayResponse141.errorCode(result.responseCode)
    }

    /** Restore: bieżące zakupy subskrypcyjne konta Google (queryPurchasesAsync). */
    suspend fun queryPurchases(): Result<List<Purchase>> {
        val connectCode = connect()
        if (connectCode != PlayResponse141.OK) {
            return Result.failure(IllegalStateException(PlayResponse141.errorCode(connectCode)))
        }
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(PlayBillingClient.ProductType.SUBS)
            .build()
        return suspendCancellableCoroutine { continuation ->
            client.queryPurchasesAsync(params) { result, purchases ->
                if (!continuation.isActive) return@queryPurchasesAsync
                if (result.responseCode != PlayResponse141.OK) {
                    continuation.resume(
                        Result.failure(
                            IllegalStateException(PlayResponse141.errorCode(result.responseCode))
                        )
                    )
                } else {
                    continuation.resume(Result.success(purchases.mapNotNull { it.toDomain() }))
                }
            }
        }
    }

    /**
     * Potwierdzenie zakupu (acknowledgePurchase) — Play wymaga do 3 dni,
     * inaczej zwrot. Wołane dopiero po potwierdzeniu planu przez serwer
     * (albo przy restore potwierdzonym przez serwer).
     */
    suspend fun acknowledge(purchaseToken: String): Boolean {
        if (purchaseToken.isBlank()) return false
        val connectCode = connect()
        if (connectCode != PlayResponse141.OK) return false
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchaseToken)
            .build()
        return suspendCancellableCoroutine { continuation ->
            client.acknowledgePurchase(params) { result ->
                if (continuation.isActive) {
                    continuation.resume(result.responseCode == PlayResponse141.OK)
                }
            }
        }
    }

    override fun onPurchasesUpdated(
        result: PlayBillingResult,
        purchases: MutableList<PlayPurchase>?
    ) {
        when {
            result.responseCode == PlayResponse141.OK -> {
                val mapped = purchases.orEmpty().mapNotNull { it.toDomain() }
                onPurchaseEvent(PlayPurchaseEvent141.Updated(mapped))
            }
            PlayResponse141.isUserCancelled(result.responseCode) ->
                onPurchaseEvent(PlayPurchaseEvent141.UserCancelled)
            else -> onPurchaseEvent(
                PlayPurchaseEvent141.Failed(PlayResponse141.errorCode(result.responseCode))
            )
        }
    }

    private fun PlayPurchase.toDomain(): Purchase? = PlayPurchaseMapping141.toDomain(
        productIds = productsList.map { it.productId },
        purchaseToken = purchaseToken,
        playState = purchaseState,
        acknowledged = isAcknowledged
    )

    fun close() {
        closed = true
        reconnectJob?.cancel()
        runCatching { client.endConnection() }
    }
}
