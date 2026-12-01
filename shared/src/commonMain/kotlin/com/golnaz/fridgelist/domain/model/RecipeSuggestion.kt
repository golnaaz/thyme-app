package com.golnaz.fridgelist.domain.model

data class RecipeSuggestion(
    val id: Long,
    val title: String,
    val imageUrl: String,
    val sourceUrl: String?,
    val usedIngredients: List<String>,
    val missedIngredients: List<String>,
    val calories: Double?,
    val protein: Double?,
    val carbs: Double?,
    val fat: Double?,
)
