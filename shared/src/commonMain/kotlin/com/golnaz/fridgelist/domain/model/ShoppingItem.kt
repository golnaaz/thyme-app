package com.golnaz.fridgelist.domain.model

data class ShoppingItem(
    val id: Long,
    val name: String,
    val calories: Double?,
    val protein: Double?,
    val carbs: Double?,
    val fat: Double?,
    val isChecked: Boolean,
)
