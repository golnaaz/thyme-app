package com.golnaz.fridgelist.domain.usecase.fridge

import com.golnaz.fridgelist.domain.model.NewFridgeItem
import com.golnaz.fridgelist.domain.repository.FridgeItemRepository

class SaveFridgeItemUseCase(private val repository: FridgeItemRepository) {
    suspend operator fun invoke(item: NewFridgeItem) = repository.save(item)
}
