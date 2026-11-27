package com.golnaz.fridgelist.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.golnaz.fridgelist.db.ThymeDatabase
import com.golnaz.fridgelist.domain.model.FridgeItem
import com.golnaz.fridgelist.domain.model.NewFridgeItem
import com.golnaz.fridgelist.domain.repository.FridgeItemRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class FridgeItemRepositoryImpl(database: ThymeDatabase) : FridgeItemRepository {
    private val queries = database.fridgeItemQueries

    override fun observeAll(): Flow<List<FridgeItem>> =
        queries.selectAll().asFlow().mapToList(Dispatchers.Default)
            .map { rows -> rows.map { it.toDomain() } }

    override suspend fun findById(id: Long): FridgeItem? =
        withContext(Dispatchers.Default) {
            queries.selectById(id).executeAsOneOrNull()?.toDomain()
        }

    override suspend fun save(item: NewFridgeItem) = withContext(Dispatchers.Default) {
        queries.insert(
            item.name, item.quantityValue, item.quantityUnit,
            item.expiryDate, item.calories, item.protein, item.carbs, item.fat, item.barcode,
        )
    }

    override suspend fun update(id: Long, item: NewFridgeItem) = withContext(Dispatchers.Default) {
        queries.update(
            item.name, item.quantityValue, item.quantityUnit,
            item.expiryDate, item.calories, item.protein, item.carbs, item.fat, id,
        )
    }

    override suspend fun delete(id: Long) = withContext(Dispatchers.Default) {
        queries.delete(id)
    }
}

private fun com.golnaz.fridgelist.db.FridgeItem.toDomain() = FridgeItem(
    id = id,
    name = name,
    quantityValue = quantityValue,
    quantityUnit = quantityUnit,
    expiryDate = expiryDate,
    calories = calories,
    protein = protein,
    carbs = carbs,
    fat = fat,
    barcode = barcode,
)