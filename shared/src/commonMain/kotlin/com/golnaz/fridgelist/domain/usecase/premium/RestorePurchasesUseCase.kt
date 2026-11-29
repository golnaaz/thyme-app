package com.golnaz.fridgelist.domain.usecase.premium

import com.golnaz.fridgelist.data.iap.PurchaseManager
import com.golnaz.fridgelist.data.iap.PurchaseResult
import com.golnaz.fridgelist.domain.repository.SettingsRepository

class RestorePurchasesUseCase(
    private val purchaseManager: PurchaseManager,
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(): PurchaseResult {
        val result = purchaseManager.restorePurchases()
        if (result is PurchaseResult.Success) settingsRepository.updateIsPremium(true)
        return result
    }
}
