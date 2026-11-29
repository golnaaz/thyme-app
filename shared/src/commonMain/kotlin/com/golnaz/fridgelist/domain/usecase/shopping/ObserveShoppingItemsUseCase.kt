package com.golnaz.fridgelist.domain.usecase.shopping

import com.golnaz.fridgelist.domain.model.ShoppingItem
import com.golnaz.fridgelist.domain.repository.ShoppingListRepository
import kotlinx.coroutines.flow.Flow

class ObserveShoppingItemsUseCase(private val repository: ShoppingListRepository) {
    operator fun invoke(): Flow<List<ShoppingItem>> = repository.observeAll()
}
