package com.golnaz.fridgelist.data.iap

import com.golnaz.fridgelist.domain.model.StoreProduct
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSError
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterCurrencyStyle
import platform.StoreKit.SKPayment
import platform.StoreKit.SKPaymentQueue
import platform.StoreKit.SKPaymentTransaction
import platform.StoreKit.SKPaymentTransactionObserverProtocol
import platform.StoreKit.SKPaymentTransactionStateFailed
import platform.StoreKit.SKPaymentTransactionStatePurchased
import platform.StoreKit.SKPaymentTransactionStateRestored
import platform.StoreKit.SKProduct
import platform.StoreKit.SKProductsRequest
import platform.StoreKit.SKProductsRequestDelegateProtocol
import platform.StoreKit.SKProductsResponse
import platform.darwin.NSObject
import kotlin.coroutines.resume

// Uses StoreKit 1 — the KMP shared module cannot directly call StoreKit 2 async Swift APIs
// without a Swift bridge. Upgrade path: expose a Swift actor from iosApp and call it here.
private const val PRODUCT_ID = "premium_unlock"

actual fun createPurchaseManager(): PurchaseManager = PurchaseManager()

actual class PurchaseManager :
    NSObject(),
    SKProductsRequestDelegateProtocol,
    SKPaymentTransactionObserverProtocol {

    private var productCont: kotlin.coroutines.Continuation<SKProduct?>? = null
    private var pendingPurchase: CompletableDeferred<PurchaseResult>? = null
    private var isRestoring = false

    init {
        SKPaymentQueue.defaultQueue().addTransactionObserver(this)
    }

    actual suspend fun loadProductDetails(): StoreProduct? {
        val product = suspendCancellableCoroutine<SKProduct?> { cont ->
            productCont = cont
            val request = SKProductsRequest(productIdentifiers = setOf(PRODUCT_ID))
            request.delegate = this
            request.start()
        } ?: return null

        val formatter = NSNumberFormatter()
        formatter.numberStyle = NSNumberFormatterCurrencyStyle
        formatter.locale = product.priceLocale
        val formattedPrice = formatter.stringFromNumber(product.price) ?: "${product.price}"
        return StoreProduct(formattedPrice = formattedPrice, productId = product.productIdentifier)
    }

    override fun productsRequest(request: SKProductsRequest, didReceiveResponse: SKProductsResponse) {
        @Suppress("UNCHECKED_CAST")
        val product = (didReceiveResponse.products as List<SKProduct>).firstOrNull()
        productCont?.resume(product)
        productCont = null
    }

    override fun request(request: platform.StoreKit.SKRequest, didFailWithError: NSError) {
        productCont?.resume(null)
        productCont = null
        pendingPurchase?.complete(PurchaseResult.Error(didFailWithError.localizedDescription))
        pendingPurchase = null
    }

    actual suspend fun purchase(): PurchaseResult {
        if (!SKPaymentQueue.canMakePayments()) {
            return PurchaseResult.Error("Käufe sind auf diesem Gerät deaktiviert")
        }
        val product = suspendCancellableCoroutine<SKProduct?> { cont ->
            productCont = cont
            val request = SKProductsRequest(productIdentifiers = setOf(PRODUCT_ID))
            request.delegate = this
            request.start()
        } ?: return PurchaseResult.Error("Produkt nicht gefunden")

        val deferred = CompletableDeferred<PurchaseResult>()
        pendingPurchase = deferred
        isRestoring = false
        SKPaymentQueue.defaultQueue().addPayment(SKPayment.paymentWithProduct(product))
        return deferred.await()
    }

    actual suspend fun restorePurchases(): PurchaseResult {
        val deferred = CompletableDeferred<PurchaseResult>()
        pendingPurchase = deferred
        isRestoring = true
        SKPaymentQueue.defaultQueue().restoreCompletedTransactions()
        return deferred.await()
    }

    override fun paymentQueue(queue: SKPaymentQueue, updatedTransactions: List<*>) {
        @Suppress("UNCHECKED_CAST")
        val transactions = updatedTransactions as List<SKPaymentTransaction>
        transactions.forEach { transaction ->
            when (transaction.transactionState) {
                SKPaymentTransactionStatePurchased, SKPaymentTransactionStateRestored -> {
                    if (transaction.payment.productIdentifier == PRODUCT_ID) {
                        queue.finishTransaction(transaction)
                        pendingPurchase?.complete(PurchaseResult.Success)
                        pendingPurchase = null
                    }
                }
                SKPaymentTransactionStateFailed -> {
                    queue.finishTransaction(transaction)
                    val error = transaction.error
                    val result = if (error?.code == 2L) PurchaseResult.Cancelled // SKErrorPaymentCancelled
                                 else PurchaseResult.Error(error?.localizedDescription ?: "Unbekannter Fehler")
                    pendingPurchase?.complete(result)
                    pendingPurchase = null
                }
                else -> Unit
            }
        }
    }

    override fun paymentQueueRestoreCompletedTransactionsFinished(queue: SKPaymentQueue) {
        // If pendingPurchase is still open after restore, no prior purchase was found
        if (isRestoring && pendingPurchase?.isActive == true) {
            pendingPurchase?.complete(PurchaseResult.Error("Kein Kauf gefunden"))
            pendingPurchase = null
        }
    }

    override fun paymentQueue(
        queue: SKPaymentQueue,
        restoreCompletedTransactionsFailedWithError: NSError,
    ) {
        pendingPurchase?.complete(
            PurchaseResult.Error(restoreCompletedTransactionsFailedWithError.localizedDescription)
        )
        pendingPurchase = null
    }
}
