package app.solina.kids.data

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

/**
 * Payment architecture — swappable billing backend.
 *
 * [BillingProvider] is the only interface the UI talks to. Two implementations:
 *  - [FakeBillingProvider]: test / offline mode. Simulates a purchase (short delay)
 *    and stores the bought product in DataStore. No real money, no store account.
 *    This is the DEFAULT, so the app can be tested without any store setup.
 *  - [PlayBillingProvider]: real Google Play Billing (BillingClient 7).
 *
 * For the Iranian market (Cafe Bazaar), add a third implementation of this
 * same interface (e.g. `BazaarBillingProvider` using the Bazaar IAB SDK) and
 * switch it in [BillingProviderFactory] — no UI or lock-logic code changes.
 *
 * NO real prices are written in the app code. Real prices always come from
 * the store itself (Play / Bazaar product details). The fake provider only
 * shows a "test price" label.
 */

/** One product as shown in the in-app store. */
data class StoreProduct(
    val id: String,
    val title: String,
    val description: String,
    val price: String,
)

sealed interface PurchaseResult {
    data object Success : PurchaseResult
    data object Cancelled : PurchaseResult
    data class Failed(val message: String) : PurchaseResult
}

interface BillingProvider {
    /** True for the fake/test implementation, false for a real store. */
    val testMode: Boolean

    /** Currently owned product IDs (from DataStore / the store). */
    val purchasedIds: Flow<Set<String>>

    /** Products available for sale, with localized titles and store prices. */
    suspend fun products(language: AppLanguage): List<StoreProduct>

    /** Start a purchase. Returns when the store flow finishes. */
    suspend fun purchase(activity: Activity, productId: String): PurchaseResult

    /** Re-read owned products from the store (Play: queryPurchases). */
    suspend fun restore()
}

fun BillingProvider.isPurchased(productId: String): Flow<Boolean> =
    purchasedIds.map { productId in it }

/** Factory: flip [testMode] to false for a real Play release build. */
object BillingProviderFactory {
    fun create(context: Context, store: ProgressStore, testMode: Boolean = true): BillingProvider =
        if (testMode) FakeBillingProvider(store)
        else PlayBillingProvider(context.applicationContext, store)
}

/** Test / offline billing: simulates a purchase and saves it in DataStore. */
class FakeBillingProvider(private val store: ProgressStore) : BillingProvider {
    override val testMode: Boolean = true

    override val purchasedIds: Flow<Set<String>> = store.purchasedFlow

    override suspend fun products(language: AppLanguage): List<StoreProduct> {
        val s = stringsFor(language)
        return ALL_PRODUCT_IDS.map { id ->
            StoreProduct(
                id = id,
                title = productTitle(language, id),
                description = productDescription(language, id),
                price = s.testPrice,
            )
        }
    }

    override suspend fun purchase(activity: Activity, productId: String): PurchaseResult {
        // Simulate the store payment sheet with a short delay.
        delay(1200)
        store.addPurchase(productId)
        return PurchaseResult.Success
    }

    override suspend fun restore() {
        // Nothing to restore: purchases already live in DataStore.
    }
}

/** Real Google Play Billing (BillingClient 7, one-time INAPP products). */
class PlayBillingProvider(
    context: Context,
    private val store: ProgressStore,
) : BillingProvider {
    override val testMode: Boolean = false

    override val purchasedIds: Flow<Set<String>> = store.purchasedFlow

    private val scope = CoroutineScope(Dispatchers.IO)
    private var pendingPurchase: CancellableContinuation<PurchaseResult>? = null

    private val purchasesListener = PurchasesUpdatedListener { result, purchases ->
        val cont = pendingPurchase ?: return@PurchasesUpdatedListener
        pendingPurchase = null
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                val bought = purchases.orEmpty()
                if (bought.isEmpty()) {
                    cont.resume(PurchaseResult.Failed("Empty purchase"))
                    return@PurchasesUpdatedListener
                }
                scope.launch {
                    bought.forEach { purchase ->
                        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                            acknowledge(purchase)
                            purchase.products.forEach { store.addPurchase(it) }
                        }
                    }
                    withContext(Dispatchers.Main) { cont.resume(PurchaseResult.Success) }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED ->
                cont.resume(PurchaseResult.Cancelled)
            else -> cont.resume(PurchaseResult.Failed("Billing error ${result.responseCode}"))
        }
    }

    private val client: BillingClient = BillingClient.newBuilder(context)
        .setListener(purchasesListener)
        .enablePendingPurchases()
        .build()

    private suspend fun ensureConnected(): Boolean =
        suspendCancellableCoroutine { cont ->
            if (client.isReady) {
                cont.resume(true)
                return@suspendCancellableCoroutine
            }
            client.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    if (cont.isActive) {
                        cont.resume(result.responseCode == BillingClient.BillingResponseCode.OK)
                    }
                }

                override fun onBillingServiceDisconnected() {
                    if (cont.isActive) cont.resume(false)
                }
            })
        }

    override suspend fun products(language: AppLanguage): List<StoreProduct> {
        if (!ensureConnected()) return emptyList()
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                ALL_PRODUCT_IDS.map { id ->
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(id)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                },
            )
            .build()
        return suspendCancellableCoroutine { cont ->
            client.queryProductDetailsAsync(params) { _, detailsList ->
                val products = detailsList.map { details ->
                    StoreProduct(
                        id = details.productId,
                        title = details.title,
                        description = details.description,
                        price = details.oneTimePurchaseOfferDetails?.formattedPrice ?: "",
                    )
                }
                // Keep store order (grade 0..6, then Unlock All).
                val ordered = ALL_PRODUCT_IDS.mapNotNull { id -> products.firstOrNull { it.id == id } }
                if (cont.isActive) cont.resume(ordered)
            }
        }
    }

    override suspend fun purchase(activity: Activity, productId: String): PurchaseResult {
        if (!ensureConnected()) return PurchaseResult.Failed("Billing not connected")
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(productId)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build(),
                ),
            )
            .build()
        val details = suspendCancellableCoroutine<ProductDetails?> { cont ->
            client.queryProductDetailsAsync(params) { _, detailsList ->
                if (cont.isActive) cont.resume(detailsList.firstOrNull())
            }
        } ?: return PurchaseResult.Failed("Product not found")
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(details)
                        .build(),
                ),
            )
            .build()
        val result = client.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            return PurchaseResult.Failed("Could not open payment (${result.responseCode})")
        }
        return suspendCancellableCoroutine { cont ->
            pendingPurchase = cont
            cont.invokeOnCancellation { pendingPurchase = null }
        }
    }

    override suspend fun restore() {
        if (!ensureConnected()) return
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        suspendCancellableCoroutine { cont ->
            client.queryPurchasesAsync(params) { _, purchases ->
                scope.launch {
                    purchases.forEach { purchase ->
                        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                            acknowledge(purchase)
                            purchase.products.forEach { store.addPurchase(it) }
                        }
                    }
                    if (cont.isActive) cont.resume(Unit)
                }
            }
        }
    }

    private suspend fun acknowledge(purchase: Purchase) {
        if (!purchase.isAcknowledged) {
            val params = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            suspendCancellableCoroutine { cont ->
                client.acknowledgePurchase(params) {
                    if (cont.isActive) cont.resume(Unit)
                }
            }
        }
    }
}
