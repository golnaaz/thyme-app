package com.golnaz.fridgelist.ui.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.golnaz.fridgelist.data.AppDependencies
import com.golnaz.fridgelist.data.iap.PurchaseResult
import com.golnaz.fridgelist.domain.usecase.premium.LoadPremiumPriceUseCase
import com.golnaz.fridgelist.domain.usecase.premium.PurchasePremiumUseCase
import com.golnaz.fridgelist.domain.usecase.premium.RestorePurchasesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class PremiumGateUiState {
    object Loading : PremiumGateUiState()
    data class Ready(val formattedPrice: String) : PremiumGateUiState()
    object Purchasing : PremiumGateUiState()
    object Restoring : PremiumGateUiState()
    data class Error(val message: String) : PremiumGateUiState()
}

class PremiumGateViewModel : ViewModel() {
    private val loadPriceUseCase: LoadPremiumPriceUseCase = AppDependencies.loadPremiumPriceUseCase
    private val purchaseUseCase: PurchasePremiumUseCase = AppDependencies.purchasePremiumUseCase
    private val restoreUseCase: RestorePurchasesUseCase = AppDependencies.restorePurchasesUseCase

    private val _uiState = MutableStateFlow<PremiumGateUiState>(PremiumGateUiState.Loading)
    val uiState: StateFlow<PremiumGateUiState> = _uiState.asStateFlow()

    init {
        loadPrice()
    }

    private fun loadPrice() = viewModelScope.launch {
        _uiState.value = PremiumGateUiState.Loading
        _uiState.value = PremiumGateUiState.Ready(loadPriceUseCase())
    }

    fun purchase() = viewModelScope.launch {
        _uiState.value = PremiumGateUiState.Purchasing
        when (val result = purchaseUseCase()) {
            is PurchaseResult.Success -> Unit
            is PurchaseResult.Cancelled -> loadPrice()
            is PurchaseResult.Error -> _uiState.value = PremiumGateUiState.Error(result.message)
        }
    }

    fun restorePurchases() = viewModelScope.launch {
        _uiState.value = PremiumGateUiState.Restoring
        when (val result = restoreUseCase()) {
            is PurchaseResult.Success -> Unit
            is PurchaseResult.Cancelled -> loadPrice()
            is PurchaseResult.Error -> _uiState.value = PremiumGateUiState.Error(result.message)
        }
    }

    fun dismissError() = loadPrice()
}
