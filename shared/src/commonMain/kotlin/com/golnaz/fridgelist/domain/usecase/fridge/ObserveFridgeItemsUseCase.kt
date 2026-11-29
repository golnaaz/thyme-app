package com.golnaz.fridgelist.domain.usecase.fridge

import com.golnaz.fridgelist.domain.model.FridgeItem
import com.golnaz.fridgelist.domain.repository.FridgeItemRepository
import kotlinx.coroutines.flow.Flow

class ObserveFridgeItemsUseCase(private val repository: FridgeItemRepository) {
    operator fun invoke(): Flow<List<FridgeItem>> = repository.observeAll()
}
