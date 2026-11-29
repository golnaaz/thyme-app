package com.golnaz.fridgelist.data

import com.golnaz.fridgelist.data.api.OpenFoodFactsApi
import com.golnaz.fridgelist.data.api.SpoonacularApi
import com.golnaz.fridgelist.data.iap.PurchaseManager
import com.golnaz.fridgelist.data.iap.createPurchaseManager
import com.golnaz.fridgelist.db.ThymeDatabase
import com.golnaz.fridgelist.domain.repository.FridgeItemRepository
import com.golnaz.fridgelist.domain.repository.RecipeRepository
import com.golnaz.fridgelist.domain.repository.SettingsRepository
import com.golnaz.fridgelist.domain.repository.ShoppingListRepository
import com.golnaz.fridgelist.domain.service.ShelfLifeService

object AppDependencies {
    private var _repository: FridgeItemRepository? = null
    private var _settingsRepository: SettingsRepository? = null
    private var _recipeRepository: RecipeRepository? = null
    private var _shoppingListRepository: ShoppingListRepository? = null

    val repository: FridgeItemRepository
        get() = _repository ?: error("AppDependencies not initialized. Call initialize() first.")

    val settingsRepository: SettingsRepository
        get() = _settingsRepository ?: error("AppDependencies not initialized. Call initialize() first.")

    val recipeRepository: RecipeRepository
        get() = _recipeRepository ?: error("AppDependencies not initialized. Call initialize() first.")

    val shoppingListRepository: ShoppingListRepository
        get() = _shoppingListRepository ?: error("AppDependencies not initialized. Call initialize() first.")

    val openFoodFactsApi: OpenFoodFactsApi by lazy { OpenFoodFactsApi() }
    val shelfLifeService: ShelfLifeService by lazy { ShelfLifeService() }
    val purchaseManager: PurchaseManager by lazy { createPurchaseManager() }

    private var _spoonacularApiKey = ""
    val spoonacularApiKey: String get() = _spoonacularApiKey

    fun initialize(driverFactory: DatabaseDriverFactory, spoonacularApiKey: String = "") {
        if (_repository == null) {
            _spoonacularApiKey = spoonacularApiKey
            val db = ThymeDatabase(driverFactory.createDriver())
            _repository = FridgeItemRepositoryImpl(db)
            _settingsRepository = SettingsRepositoryImpl(db)
            val spoonacularApi = SpoonacularApi(spoonacularApiKey)
            _recipeRepository = RecipeRepositoryImpl(spoonacularApi)
            _shoppingListRepository = ShoppingListRepositoryImpl(db)
        }
    }
}
