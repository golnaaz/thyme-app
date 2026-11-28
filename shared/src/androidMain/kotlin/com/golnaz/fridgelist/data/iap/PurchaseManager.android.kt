package com.golnaz.fridgelist.data.iap

import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.golnaz.fridgelist.data.ActivityHolder
import com.golnaz.fridgelist.data.AppContextHolder
import com.golnaz.fridgelist.domain.model.StoreProduct
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

private const val PRODUCT_ID = "premium_unlock"

actual fun createPurchaseManager(): PurchaseManager = PurchaseManager()

actual class PurchaseManager {
    private val context = AppContextHolder.context
    private var pendingPurchase: CompletableDeferred<PurchaseResult>? = null

    private val purchasesListener = PurchasesUpdatedListener { result, purchases ->
        val deferred = pendingPurchase ?: return@PurchasesUpdatedListener
        pendingPurchase = null
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                val purchase = purchases?.firstOrNull { it.products.contains(PRODUCT_ID) }
                if (purchase != null && purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                    acknowledgeIfNeeded(purchase)
                    deferred.complete(PurchaseResult.Success)
                } else {
                    deferred.complete(PurchaseResult.Error("Kauf nicht bestätigt"))
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED ->
                deferred.complete(PurchaseResult.Cancelled)
            else ->
                deferred.complete(PurchaseResult.Error(result.debugMessage))
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(context)
        .setListener(purchasesListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()
        )
        .build()

    private suspend fun ensureConnected(): Boolean = suspendCancellableCoroutine { cont ->
        if (billingClient.isReady) { cont.resume(true); return@suspendCancellableCoroutine }
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                cont.resume(result.responseCode == BillingClient.BillingResponseCode.OK)
            }
            override fun onBillingServiceDisconnected() {}
        })
    }

    private suspend fun queryBillingProductDetails(): com.android.billingclient.api.ProductDetails? =
        suspendCancellableCoroutine { cont ->
            val params = QueryProductDetailsParams.newBuilder()
                .setProductList(
                    listOf(
                        QueryProductDetailsParams.Product.newBuilder()
                            .setProductId(PRODUCT_ID)
                            .setProductType(BillingClient.ProductType.INAPP)
                            .build()
                    )
                )
                .build()
            billingClient.queryProductDetailsAsync(params) { result, list ->
                cont.resume(
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) list.firstOrNull()
                    else null
                )
            }
        }

    actual suspend fun loadProductDetails(): StoreProduct? {
        if (!ensureConnected()) return null
        val pd = queryBillingProductDetails() ?: return null
        val price = pd.oneTimePurchaseOfferDetails?.formattedPrice ?: "3,99 €"
        return StoreProduct(formattedPrice = price, productId = pd.productId)
    }

    actual suspend fun purchase(): PurchaseResult {
        val activity = ActivityHolder.activity
            ?: return PurchaseResult.Error("Keine aktive Ansicht")
        if (!ensureConnected()) return PurchaseResult.Error("Store nicht erreichbar")
        val pd = queryBillingProductDetails()
            ?: return PurchaseResult.Error("Produkt nicht gefunden")

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(pd)
                        .build()
                )
            )
            .build()

        val deferred = CompletableDeferred<PurchaseResult>()
        pendingPurchase = deferred

        val launchResult = billingClient.launchBillingFlow(activity, flowParams)
        if (launchResult.responseCode != BillingClient.BillingResponseCode.OK) {
            pendingPurchase = null
            return PurchaseResult.Error(launchResult.debugMessage)
        }
        return deferred.await()
    }

    actual suspend fun restorePurchases(): PurchaseResult {
        if (!ensureConnected()) return PurchaseResult.Error("Store nicht erreichbar")
        return suspendCancellableCoroutine { cont ->
            val params = QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
            billingClient.queryPurchasesAsync(params) { result, purchases ->
                when {
                    result.responseCode != BillingClient.BillingResponseCode.OK ->
                        cont.resume(PurchaseResult.Error(result.debugMessage))
                    purchases.any {
                        it.products.contains(PRODUCT_ID) &&
                            it.purchaseState == Purchase.PurchaseState.PURCHASED
                    } -> cont.resume(PurchaseResult.Success)
                    else -> cont.resume(PurchaseResult.Error("Kein Kauf gefunden"))
                }
            }
        }
    }

    private fun acknowledgeIfNeeded(purchase: Purchase) {
        if (purchase.isAcknowledged) return
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        billingClient.acknowledgePurchase(params) { }
    }
}
