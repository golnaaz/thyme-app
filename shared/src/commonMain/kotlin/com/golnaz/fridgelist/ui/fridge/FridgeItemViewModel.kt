package com.golnaz.fridgelist.ui.fridge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.golnaz.fridgelist.data.AppDependencies
import com.golnaz.fridgelist.domain.model.FridgeItem
import com.golnaz.fridgelist.domain.model.NewFridgeItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FridgeItemViewModel : ViewModel() {
    private val repository = AppDependencies.repository

    val fridgeItems: StateFlow<List<FridgeItem>> = repository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun save(item: NewFridgeItem) = viewModelScope.launch { repository.save(item) }

    fun update(id: Long, item: NewFridgeItem) = viewModelScope.launch { repository.update(id, item) }

    fun delete(id: Long) = viewModelScope.launch { repository.delete(id) }
}
