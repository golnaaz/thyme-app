package com.golnaz.fridgelist.data

import com.golnaz.fridgelist.data.api.OpenFoodFactsApi
import com.golnaz.fridgelist.db.ThymeDatabase
import com.golnaz.fridgelist.domain.repository.FridgeItemRepository
import com.golnaz.fridgelist.domain.service.ShelfLifeService

object AppDependencies {
    private var _repository: FridgeItemRepository? = null

    val repository: FridgeItemRepository
        get() = _repository ?: error("AppDependencies not initialized. Call initialize() first.")

    val openFoodFactsApi: OpenFoodFactsApi by lazy { OpenFoodFactsApi() }

    val shelfLifeService: ShelfLifeService by lazy { ShelfLifeService() }

    fun initialize(driverFactory: DatabaseDriverFactory) {
        if (_repository == null) {
            _repository = FridgeItemRepositoryImpl(ThymeDatabase(driverFactory.createDriver()))
        }
    }
}