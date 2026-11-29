package com.golnaz.fridgelist.domain.usecase.recipes

import com.golnaz.fridgelist.domain.model.RecipeSuggestion
import com.golnaz.fridgelist.domain.repository.SettingsRepository

class MarkRecipeCookedUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(recipe: RecipeSuggestion) {
        val calories = recipe.calories ?: return
        repository.addDailyMacros(
            calories = calories,
            protein = recipe.protein ?: 0.0,
            carbs = recipe.carbs ?: 0.0,
            fat = recipe.fat ?: 0.0,
        )
    }
}
