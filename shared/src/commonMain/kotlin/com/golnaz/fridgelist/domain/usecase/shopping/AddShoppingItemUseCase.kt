package com.golnaz.fridgelist.domain.usecase.shopping

import com.golnaz.fridgelist.domain.repository.ShoppingListRepository

class AddShoppingItemUseCase(private val repository: ShoppingListRepository) {
    suspend operator fun invoke(
        name: String,
        calories: Double? = null,
        protein: Double? = null,
        carbs: Double? = null,
        fat: Double? = null,
    ) = repository.addItem(name, calories, protein, carbs, fat)
}
