package com.golnaz.fridgelist.domain.repository

import com.golnaz.fridgelist.domain.model.FridgeItem
import com.golnaz.fridgelist.domain.model.NewFridgeItem
import kotlinx.coroutines.flow.Flow

interface FridgeItemRepository {
    fun observeAll(): Flow<List<FridgeItem>>
    suspend fun findById(id: Long): FridgeItem?
    suspend fun save(item: NewFridgeItem)
    suspend fun update(id: Long, item: NewFridgeItem)
    suspend fun delete(id: Long)
}