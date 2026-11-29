package com.golnaz.fridgelist.ui.additem

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.golnaz.fridgelist.data.AppDependencies
import com.golnaz.fridgelist.domain.model.NewFridgeItem
import com.golnaz.fridgelist.domain.usecase.additem.FetchProductByBarcodeUseCase
import com.golnaz.fridgelist.domain.usecase.fridge.SaveFridgeItemUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AddItemUiState {
    object Idle : AddItemUiState()
    object LoadingProduct : AddItemUiState()
    data class Confirming(
        val barcode: String,
        val name: String,
        val quantityValue: Double = 1.0,
        val quantityUnit: String = "Stück",
        val expiryDate: String?,
        val calories: Double?,
        val protein: Double?,
        val carbs: Double?,
        val fat: Double?,
    ) : AddItemUiState()
    data class NotFound(val barcode: String) : AddItemUiState()
    object Saved : AddItemUiState()
    data class Error(val message: String) : AddItemUiState()
}

class AddItemViewModel(private val barcode: String) : ViewModel() {
    private val fetchProductUseCase: FetchProductByBarcodeUseCase = AppDependencies.fetchProductByBarcodeUseCase
    private val saveFridgeItemUseCase: SaveFridgeItemUseCase = AppDependencies.saveFridgeItemUseCase

    private val _uiState = MutableStateFlow<AddItemUiState>(AddItemUiState.Idle)
    val uiState: StateFlow<AddItemUiState> = _uiState.asStateFlow()

    init {
        if (barcode.isNotBlank()) loadProduct()
        else _uiState.value = AddItemUiState.Confirming(
            barcode = "", name = "", expiryDate = null,
            calories = null, protein = null, carbs = null, fat = null,
        )
    }

    private fun loadProduct() = viewModelScope.launch {
        _uiState.value = AddItemUiState.LoadingProduct
        val product = fetchProductUseCase(barcode)
        _uiState.value = when (product) {
            null -> AddItemUiState.NotFound(barcode)
            else -> AddItemUiState.Confirming(
                barcode = barcode,
                name = product.name,
                expiryDate = product.suggestedExpiry,
                calories = product.caloriesPer100g,
                protein = product.proteinPer100g,
                carbs = product.carbsPer100g,
                fat = product.fatPer100g,
            )
        }
    }

    fun updateName(name: String) {
        val current = _uiState.value as? AddItemUiState.Confirming ?: return
        _uiState.value = current.copy(name = name)
    }

    fun updateQuantityValue(value: Double) {
        val current = _uiState.value as? AddItemUiState.Confirming ?: return
        _uiState.value = current.copy(quantityValue = value)
    }

    fun updateQuantityUnit(unit: String) {
        val current = _uiState.value as? AddItemUiState.Confirming ?: return
        _uiState.value = current.copy(quantityUnit = unit)
    }

    fun updateExpiryDate(date: String?) {
        val current = _uiState.value as? AddItemUiState.Confirming ?: return
        _uiState.value = current.copy(expiryDate = date)
    }

    fun startManualEntry() {
        val b = (_uiState.value as? AddItemUiState.NotFound)?.barcode ?: barcode
        _uiState.value = AddItemUiState.Confirming(
            barcode = b, name = "", expiryDate = null,
            calories = null, protein = null, carbs = null, fat = null,
        )
    }

    fun save() {
        val state = _uiState.value as? AddItemUiState.Confirming ?: return
        viewModelScope.launch {
            val result = runCatching {
                saveFridgeItemUseCase(
                    NewFridgeItem(
                        name = state.name,
                        quantityValue = state.quantityValue,
                        quantityUnit = state.quantityUnit,
                        expiryDate = state.expiryDate,
                        calories = state.calories,
                        protein = state.protein,
                        carbs = state.carbs,
                        fat = state.fat,
                        barcode = state.barcode,
                    )
                )
            }
            _uiState.value = if (result.isSuccess) AddItemUiState.Saved
                             else AddItemUiState.Error(result.exceptionOrNull()?.message ?: "Save failed")
        }
    }
}
