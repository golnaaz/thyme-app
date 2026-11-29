package com.golnaz.fridgelist.domain.usecase.additem

import com.golnaz.fridgelist.data.api.OpenFoodFactsApi
import com.golnaz.fridgelist.domain.model.SearchResultItem

class SearchProductsByNameUseCase(private val api: OpenFoodFactsApi) {
    suspend operator fun invoke(query: String): List<SearchResultItem> = api.searchProducts(query)
}
