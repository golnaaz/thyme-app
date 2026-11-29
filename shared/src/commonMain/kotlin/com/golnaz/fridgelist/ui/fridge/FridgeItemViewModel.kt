package com.golnaz.fridgelist.ui.fridge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.golnaz.fridgelist.data.AppDependencies
import com.golnaz.fridgelist.domain.model.AppSettings
import com.golnaz.fridgelist.domain.model.FridgeItem
import com.golnaz.fridgelist.domain.model.NewFridgeItem
import com.golnaz.fridgelist.domain.usecase.fridge.DeleteFridgeItemUseCase
import com.golnaz.fridgelist.domain.usecase.fridge.ObserveFridgeItemsUseCase
import com.golnaz.fridgelist.domain.usecase.fridge.SaveFridgeItemUseCase
import com.golnaz.fridgelist.domain.usecase.fridge.UpdateFridgeItemUseCase
import com.golnaz.fridgelist.domain.usecase.settings.ObserveSettingsUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FridgeItemViewModel : ViewModel() {
    private val observeFridgeItemsUseCase: ObserveFridgeItemsUseCase = AppDependencies.observeFridgeItemsUseCase
    private val saveFridgeItemUseCase: SaveFridgeItemUseCase = AppDependencies.saveFridgeItemUseCase
    private val updateFridgeItemUseCase: UpdateFridgeItemUseCase = AppDependencies.updateFridgeItemUseCase
    private val deleteFridgeItemUseCase: DeleteFridgeItemUseCase = AppDependencies.deleteFridgeItemUseCase
    private val observeSettingsUseCase: ObserveSettingsUseCase = AppDependencies.observeSettingsUseCase

    val fridgeItems: StateFlow<List<FridgeItem>> = observeFridgeItemsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val settings: StateFlow<AppSettings> = observeSettingsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    fun save(item: NewFridgeItem) = viewModelScope.launch { saveFridgeItemUseCase(item) }

    fun update(id: Long, item: NewFridgeItem) = viewModelScope.launch { updateFridgeItemUseCase(id, item) }

    fun delete(id: Long) = viewModelScope.launch { deleteFridgeItemUseCase(id) }
}
