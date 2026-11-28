package com.golnaz.fridgelist.domain.repository

import com.golnaz.fridgelist.domain.model.DietaryPreference
import com.golnaz.fridgelist.domain.model.RecipeSuggestion

interface RecipeRepository {
    suspend fun findRecipes(
        fridgeItemNames: List<String>,
        dietaryPreference: DietaryPreference,
        maxMissingIngredients: Int = 2,
    ): List<RecipeSuggestion>
}
