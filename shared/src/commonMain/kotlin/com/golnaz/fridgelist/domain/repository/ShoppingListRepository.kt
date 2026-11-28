package com.golnaz.fridgelist.domain.repository

import com.golnaz.fridgelist.domain.model.ShoppingItem
import kotlinx.coroutines.flow.Flow

interface ShoppingListRepository {
    fun observeAll(): Flow<List<ShoppingItem>>
    suspend fun addItem(
        name: String,
        calories: Double? = null,
        protein: Double? = null,
        carbs: Double? = null,
        fat: Double? = null,
    )
    suspend fun setChecked(id: Long, checked: Boolean)
    suspend fun removeChecked()
}
