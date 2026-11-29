package com.golnaz.fridgelist.domain.usecase.additem

import com.golnaz.fridgelist.data.api.OpenFoodFactsApi
import com.golnaz.fridgelist.domain.service.ShelfLifeService

class FetchProductByBarcodeUseCase(
    private val api: OpenFoodFactsApi,
    private val shelfLifeService: ShelfLifeService,
) {
    data class ProductData(
        val name: String,
        val suggestedExpiry: String,
        val caloriesPer100g: Double?,
        val proteinPer100g: Double?,
        val carbsPer100g: Double?,
        val fatPer100g: Double?,
    )

    suspend operator fun invoke(barcode: String): ProductData? {
        val product = runCatching { api.fetchProduct(barcode) }.getOrNull() ?: return null
        return ProductData(
            name = product.name ?: "",
            suggestedExpiry = shelfLifeService.suggestExpiryDate(product.categoryTags),
            caloriesPer100g = product.caloriesPer100g,
            proteinPer100g = product.proteinPer100g,
            carbsPer100g = product.carbsPer100g,
            fatPer100g = product.fatPer100g,
        )
    }
}
