package com.golnaz.fridgelist.ui.fridge.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.golnaz.fridgelist.data.AppDependencies
import com.golnaz.fridgelist.domain.model.NewFridgeItem
import com.golnaz.fridgelist.domain.usecase.fridge.DeleteFridgeItemUseCase
import com.golnaz.fridgelist.domain.usecase.fridge.GetFridgeItemUseCase
import com.golnaz.fridgelist.domain.usecase.fridge.UpdateFridgeItemUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val name: String = "",
    val quantityValue: String = "1",
    val quantityUnit: String = "Stück",
    val expiryDate: String = "",
    val calories: String = "",
    val protein: String = "",
    val carbs: String = "",
    val fat: String = "",
    val showUsedUpPrompt: Boolean = false,
    val loaded: Boolean = false,
)

sealed class DetailEffect {
    object Saved : DetailEffect()
    object Deleted : DetailEffect()
}

class FridgeItemDetailViewModel(private val itemId: Long) : ViewModel() {
    private val getItemUseCase: GetFridgeItemUseCase = AppDependencies.getFridgeItemUseCase
    private val updateItemUseCase: UpdateFridgeItemUseCase = AppDependencies.updateFridgeItemUseCase
    private val deleteItemUseCase: DeleteFridgeItemUseCase = AppDependencies.deleteFridgeItemUseCase

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<DetailEffect>()
    val effect: SharedFlow<DetailEffect> = _effect.asSharedFlow()

    init {
        viewModelScope.launch {
            getItemUseCase(itemId)?.let { item ->
                _uiState.value = DetailUiState(
                    name = item.name,
                    quantityValue = item.quantityValue.formatDisplay(),
                    quantityUnit = item.quantityUnit,
                    expiryDate = item.expiryDate ?: "",
                    calories = item.calories?.formatDisplay() ?: "",
                    protein = item.protein?.formatDisplay() ?: "",
                    carbs = item.carbs?.formatDisplay() ?: "",
                    fat = item.fat?.formatDisplay() ?: "",
                    loaded = true,
                )
            }
        }
    }

    fun updateName(value: String) = _uiState.update { it.copy(name = value) }

    fun updateQuantityValue(value: String) {
        val isZero = value.toDoubleOrNull()?.let { it == 0.0 } ?: false
        _uiState.update { it.copy(quantityValue = value, showUsedUpPrompt = isZero) }
    }

    fun updateQuantityUnit(value: String) = _uiState.update { it.copy(quantityUnit = value) }
    fun updateExpiryDate(value: String) = _uiState.update { it.copy(expiryDate = value) }
    fun updateCalories(value: String) = _uiState.update { it.copy(calories = value) }
    fun updateProtein(value: String) = _uiState.update { it.copy(protein = value) }
    fun updateCarbs(value: String) = _uiState.update { it.copy(carbs = value) }
    fun updateFat(value: String) = _uiState.update { it.copy(fat = value) }

    fun dismissUsedUpPrompt() = _uiState.update { it.copy(showUsedUpPrompt = false) }

    fun save() {
        val state = _uiState.value
        viewModelScope.launch {
            updateItemUseCase(
                itemId,
                NewFridgeItem(
                    name = state.name,
                    quantityValue = state.quantityValue.toDoubleOrNull() ?: 1.0,
                    quantityUnit = state.quantityUnit,
                    expiryDate = state.expiryDate.ifBlank { null },
                    calories = state.calories.toDoubleOrNull(),
                    protein = state.protein.toDoubleOrNull(),
                    carbs = state.carbs.toDoubleOrNull(),
                    fat = state.fat.toDoubleOrNull(),
                ),
            )
            _effect.emit(DetailEffect.Saved)
        }
    }

    fun delete() {
        viewModelScope.launch {
            deleteItemUseCase(itemId)
            _effect.emit(DetailEffect.Deleted)
        }
    }
}

private fun Double.formatDisplay(): String =
    if (this == toLong().toDouble()) toLong().toString() else toString()
