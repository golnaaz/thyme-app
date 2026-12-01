package com.golnaz.fridgelist.data

import com.golnaz.fridgelist.data.api.SpoonacularApi
import com.golnaz.fridgelist.domain.model.DietaryPreference
import com.golnaz.fridgelist.domain.model.RecipeSuggestion
import com.golnaz.fridgelist.domain.repository.RecipeRepository

class RecipeRepositoryImpl(private val api: SpoonacularApi) : RecipeRepository {

    override suspend fun findRecipes(
        fridgeItemNames: List<String>,
        dietaryPreference: DietaryPreference,
        maxMissingIngredients: Int,
    ): List<RecipeSuggestion> {
        val basics = api.findByIngredients(fridgeItemNames, maxMissing = maxMissingIngredients)
            .filter { it.missedIngredients.size <= maxMissingIngredients }
        if (basics.isEmpty()) return emptyList()

        val infoMap = api.getRecipeInfoBulk(basics.map { it.id }).associateBy { it.id }
        val dietTag = dietaryPreference.toSpoonacularTag()

        return basics
            .filter { basic ->
                if (dietTag == null) return@filter true
                val info = infoMap[basic.id] ?: return@filter false
                info.diets.any { it.contains(dietTag, ignoreCase = true) }
            }
            .map { basic ->
                val nutrients = infoMap[basic.id]?.nutrition?.nutrients ?: emptyList()
                RecipeSuggestion(
                    id = basic.id,
                    title = basic.title,
                    imageUrl = basic.image,
                    sourceUrl = infoMap[basic.id]?.sourceUrl,
                    usedIngredients = basic.usedIngredients.map { it.name },
                    missedIngredients = basic.missedIngredients.map { it.name },
                    calories = nutrients.firstOrNull { it.name == "Calories" }?.amount,
                    protein = nutrients.firstOrNull { it.name == "Protein" }?.amount,
                    carbs = nutrients.firstOrNull { it.name == "Carbohydrates" }?.amount,
                    fat = nutrients.firstOrNull { it.name == "Fat" }?.amount,
                )
            }
    }

    private fun DietaryPreference.toSpoonacularTag(): String? = when (this) {
        DietaryPreference.None -> null
        DietaryPreference.Vegetarian -> "vegetarian"
        DietaryPreference.Vegan -> "vegan"
        DietaryPreference.GlutenFree -> "gluten free"
    }
}
