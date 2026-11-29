package com.golnaz.fridgelist.domain.usecase.shopping

import com.golnaz.fridgelist.domain.repository.ShoppingListRepository

class RemoveCheckedShoppingItemsUseCase(private val repository: ShoppingListRepository) {
    suspend operator fun invoke() = repository.removeChecked()
}
