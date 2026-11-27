package com.golnaz.fridgelist.domain.model

data class ProductInfo(
    val name: String?,
    val caloriesPer100g: Double?,
    val proteinPer100g: Double?,
    val carbsPer100g: Double?,
    val fatPer100g: Double?,
    val categoryTags: List<String>,
)