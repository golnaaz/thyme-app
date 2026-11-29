package com.golnaz.fridgelist.domain.usecase.premium

import com.golnaz.fridgelist.data.iap.PurchaseManager

class LoadPremiumPriceUseCase(private val purchaseManager: PurchaseManager) {
    suspend operator fun invoke(): String =
        purchaseManager.loadProductDetails()?.formattedPrice ?: "3,99 €"
}
