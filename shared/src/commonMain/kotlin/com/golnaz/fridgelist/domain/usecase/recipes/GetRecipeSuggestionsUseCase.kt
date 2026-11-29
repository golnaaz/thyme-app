package com.golnaz.fridgelist.domain.usecase.recipes

import com.golnaz.fridgelist.domain.model.DietaryPreference
import com.golnaz.fridgelist.domain.model.RecipeSuggestion
import com.golnaz.fridgelist.domain.repository.RecipeRepository

class GetRecipeSuggestionsUseCase(private val repository: RecipeRepository) {
    suspend operator fun invoke(
        fridgeItemNames: List<String>,
        dietaryPreference: DietaryPreference,
    ): List<RecipeSuggestion> = repository.findRecipes(fridgeItemNames, dietaryPreference)
}
