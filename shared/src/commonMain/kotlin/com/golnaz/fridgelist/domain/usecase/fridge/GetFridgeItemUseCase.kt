package com.golnaz.fridgelist.domain.usecase.fridge

import com.golnaz.fridgelist.domain.model.FridgeItem
import com.golnaz.fridgelist.domain.repository.FridgeItemRepository

class GetFridgeItemUseCase(private val repository: FridgeItemRepository) {
    suspend operator fun invoke(id: Long): FridgeItem? = repository.findById(id)
}
