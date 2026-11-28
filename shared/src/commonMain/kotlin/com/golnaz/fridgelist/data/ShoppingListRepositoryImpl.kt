package com.golnaz.fridgelist.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.golnaz.fridgelist.db.ThymeDatabase
import com.golnaz.fridgelist.domain.model.ShoppingItem
import com.golnaz.fridgelist.domain.repository.ShoppingListRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ShoppingListRepositoryImpl(database: ThymeDatabase) : ShoppingListRepository {
    private val queries = database.shoppingItemQueries

    override fun observeAll(): Flow<List<ShoppingItem>> =
        queries.selectAll().asFlow().mapToList(Dispatchers.Default)
            .map { rows -> rows.map { it.toDomain() } }

    override suspend fun addItem(
        name: String,
        calories: Double?,
        protein: Double?,
        carbs: Double?,
        fat: Double?,
    ) = withContext(Dispatchers.Default) {
        queries.insertOrIgnore(name, calories, protein, carbs, fat)
    }

    override suspend fun setChecked(id: Long, checked: Boolean) =
        withContext(Dispatchers.Default) {
            queries.setChecked(isChecked = if (checked) 1L else 0L, id = id)
        }

    override suspend fun removeChecked() = withContext(Dispatchers.Default) {
        queries.removeChecked()
    }
}

private fun com.golnaz.fridgelist.db.ShoppingItem.toDomain() = ShoppingItem(
    id = id,
    name = name,
    calories = calories,
    protein = protein,
    carbs = carbs,
    fat = fat,
    isChecked = is_checked == 1L,
)
