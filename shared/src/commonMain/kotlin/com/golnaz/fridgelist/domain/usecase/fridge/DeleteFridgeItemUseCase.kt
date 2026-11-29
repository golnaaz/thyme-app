package com.golnaz.fridgelist.domain.usecase.fridge

import com.golnaz.fridgelist.domain.repository.FridgeItemRepository

class DeleteFridgeItemUseCase(private val repository: FridgeItemRepository) {
    suspend operator fun invoke(id: Long) = repository.delete(id)
}
