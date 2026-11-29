package com.golnaz.fridgelist.ui.shopping

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.golnaz.fridgelist.data.AppDependencies
import com.golnaz.fridgelist.domain.model.ShoppingItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ShoppingListViewModel : ViewModel() {
    val items: StateFlow<List<ShoppingItem>> =
        AppDependencies.shoppingListRepository.observeAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setChecked(id: Long, checked: Boolean) {
        viewModelScope.launch { AppDependencies.shoppingListRepository.setChecked(id, checked) }
    }

    fun removeChecked() {
        viewModelScope.launch { AppDependencies.shoppingListRepository.removeChecked() }
    }

    fun addItem(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            AppDependencies.shoppingListRepository.addItem(trimmed, null, null, null, null)
        }
    }
}
