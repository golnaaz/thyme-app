package com.golnaz.fridgelist.ui.shopping

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.golnaz.fridgelist.data.AppDependencies
import com.golnaz.fridgelist.domain.model.ShoppingItem
import com.golnaz.fridgelist.domain.usecase.shopping.AddShoppingItemUseCase
import com.golnaz.fridgelist.domain.usecase.shopping.ObserveShoppingItemsUseCase
import com.golnaz.fridgelist.domain.usecase.shopping.RemoveCheckedShoppingItemsUseCase
import com.golnaz.fridgelist.domain.usecase.shopping.SetShoppingItemCheckedUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ShoppingListViewModel : ViewModel() {
    private val observeItemsUseCase: ObserveShoppingItemsUseCase = AppDependencies.observeShoppingItemsUseCase
    private val addItemUseCase: AddShoppingItemUseCase = AppDependencies.addShoppingItemUseCase
    private val setCheckedUseCase: SetShoppingItemCheckedUseCase = AppDependencies.setShoppingItemCheckedUseCase
    private val removeCheckedUseCase: RemoveCheckedShoppingItemsUseCase = AppDependencies.removeCheckedShoppingItemsUseCase

    val items: StateFlow<List<ShoppingItem>> = observeItemsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setChecked(id: Long, checked: Boolean) {
        viewModelScope.launch { setCheckedUseCase(id, checked) }
    }

    fun removeChecked() {
        viewModelScope.launch { removeCheckedUseCase() }
    }

    fun addItem(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch { addItemUseCase(trimmed) }
    }
}
