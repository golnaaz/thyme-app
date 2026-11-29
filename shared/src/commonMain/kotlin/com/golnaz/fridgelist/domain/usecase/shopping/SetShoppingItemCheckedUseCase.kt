package com.golnaz.fridgelist.domain.usecase.shopping

import com.golnaz.fridgelist.domain.repository.ShoppingListRepository

class SetShoppingItemCheckedUseCase(private val repository: ShoppingListRepository) {
    suspend operator fun invoke(id: Long, checked: Boolean) = repository.setChecked(id, checked)
}
