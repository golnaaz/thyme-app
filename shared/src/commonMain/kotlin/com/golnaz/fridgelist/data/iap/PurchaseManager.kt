package com.golnaz.fridgelist.data.iap

import com.golnaz.fridgelist.domain.model.StoreProduct

expect class PurchaseManager {
    suspend fun loadProductDetails(): StoreProduct?
    suspend fun purchase(): PurchaseResult
    suspend fun restorePurchases(): PurchaseResult
}

expect fun createPurchaseManager(): PurchaseManager
