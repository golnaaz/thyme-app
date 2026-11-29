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
import com.golnaz.fridgelist.domain.usecase.additem.FetchProductByBarcodeUseCase
import com.golnaz.fridgelist.domain.usecase.additem.SearchProductsByNameUseCase
import com.golnaz.fridgelist.domain.usecase.fridge.DeleteFridgeItemUseCase
import com.golnaz.fridgelist.domain.usecase.fridge.GetFridgeItemUseCase
import com.golnaz.fridgelist.domain.usecase.fridge.ObserveFridgeItemsUseCase
import com.golnaz.fridgelist.domain.usecase.fridge.SaveFridgeItemUseCase
import com.golnaz.fridgelist.domain.usecase.fridge.UpdateFridgeItemUseCase
import com.golnaz.fridgelist.domain.usecase.premium.LoadPremiumPriceUseCase
import com.golnaz.fridgelist.domain.usecase.premium.PurchasePremiumUseCase
import com.golnaz.fridgelist.domain.usecase.premium.RestorePurchasesUseCase
import com.golnaz.fridgelist.domain.usecase.recipes.GetRecipeSuggestionsUseCase
import com.golnaz.fridgelist.domain.usecase.recipes.MarkRecipeCookedUseCase
import com.golnaz.fridgelist.domain.usecase.settings.AddDailyMacrosUseCase
import com.golnaz.fridgelist.domain.usecase.settings.ObserveSettingsUseCase
import com.golnaz.fridgelist.domain.usecase.settings.UpdateDietaryPreferenceUseCase
import com.golnaz.fridgelist.domain.usecase.settings.UpdateExpiryDaysUseCase
import com.golnaz.fridgelist.domain.usecase.settings.UpdateIsPremiumUseCase
import com.golnaz.fridgelist.domain.usecase.settings.UpdateMacroGoalsUseCase
import com.golnaz.fridgelist.domain.usecase.shopping.AddShoppingItemUseCase
import com.golnaz.fridgelist.domain.usecase.shopping.ObserveShoppingItemsUseCase
import com.golnaz.fridgelist.domain.usecase.shopping.RemoveCheckedShoppingItemsUseCase
import com.golnaz.fridgelist.domain.usecase.shopping.SetShoppingItemCheckedUseCase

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

    // Fridge use cases
    val observeFridgeItemsUseCase: ObserveFridgeItemsUseCase by lazy { ObserveFridgeItemsUseCase(repository) }
    val getFridgeItemUseCase: GetFridgeItemUseCase by lazy { GetFridgeItemUseCase(repository) }
    val saveFridgeItemUseCase: SaveFridgeItemUseCase by lazy { SaveFridgeItemUseCase(repository) }
    val updateFridgeItemUseCase: UpdateFridgeItemUseCase by lazy { UpdateFridgeItemUseCase(repository) }
    val deleteFridgeItemUseCase: DeleteFridgeItemUseCase by lazy { DeleteFridgeItemUseCase(repository) }

    // Settings use cases
    val observeSettingsUseCase: ObserveSettingsUseCase by lazy { ObserveSettingsUseCase(settingsRepository) }
    val updateExpiryDaysUseCase: UpdateExpiryDaysUseCase by lazy { UpdateExpiryDaysUseCase(settingsRepository) }
    val updateDietaryPreferenceUseCase: UpdateDietaryPreferenceUseCase by lazy { UpdateDietaryPreferenceUseCase(settingsRepository) }
    val updateMacroGoalsUseCase: UpdateMacroGoalsUseCase by lazy { UpdateMacroGoalsUseCase(settingsRepository) }
    val addDailyMacrosUseCase: AddDailyMacrosUseCase by lazy { AddDailyMacrosUseCase(settingsRepository) }
    val updateIsPremiumUseCase: UpdateIsPremiumUseCase by lazy { UpdateIsPremiumUseCase(settingsRepository) }

    // Shopping use cases
    val observeShoppingItemsUseCase: ObserveShoppingItemsUseCase by lazy { ObserveShoppingItemsUseCase(shoppingListRepository) }
    val addShoppingItemUseCase: AddShoppingItemUseCase by lazy { AddShoppingItemUseCase(shoppingListRepository) }
    val setShoppingItemCheckedUseCase: SetShoppingItemCheckedUseCase by lazy { SetShoppingItemCheckedUseCase(shoppingListRepository) }
    val removeCheckedShoppingItemsUseCase: RemoveCheckedShoppingItemsUseCase by lazy { RemoveCheckedShoppingItemsUseCase(shoppingListRepository) }

    // Recipe use cases
    val getRecipeSuggestionsUseCase: GetRecipeSuggestionsUseCase by lazy { GetRecipeSuggestionsUseCase(recipeRepository) }
    val markRecipeCookedUseCase: MarkRecipeCookedUseCase by lazy { MarkRecipeCookedUseCase(settingsRepository) }

    // Add item use cases
    val fetchProductByBarcodeUseCase: FetchProductByBarcodeUseCase by lazy { FetchProductByBarcodeUseCase(openFoodFactsApi, shelfLifeService) }
    val searchProductsByNameUseCase: SearchProductsByNameUseCase by lazy { SearchProductsByNameUseCase(openFoodFactsApi) }

    // Premium use cases
    val loadPremiumPriceUseCase: LoadPremiumPriceUseCase by lazy { LoadPremiumPriceUseCase(purchaseManager) }
    val purchasePremiumUseCase: PurchasePremiumUseCase by lazy { PurchasePremiumUseCase(purchaseManager, settingsRepository) }
    val restorePurchasesUseCase: RestorePurchasesUseCase by lazy { RestorePurchasesUseCase(purchaseManager, settingsRepository) }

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
