package com.golnaz.fridgelist.domain.usecase.fridge

import com.golnaz.fridgelist.domain.model.NewFridgeItem
import com.golnaz.fridgelist.domain.repository.FridgeItemRepository

class UpdateFridgeItemUseCase(private val repository: FridgeItemRepository) {
    suspend operator fun invoke(id: Long, item: NewFridgeItem) = repository.update(id, item)
}
