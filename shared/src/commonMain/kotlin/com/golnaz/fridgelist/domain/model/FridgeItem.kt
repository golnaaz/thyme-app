package com.golnaz.fridgelist.domain.model

data class FridgeItem(
    val id: Long,
    val name: String,
    val quantityValue: Double,
    val quantityUnit: String,
    val expiryDate: String?,
    val calories: Double?,
    val protein: Double?,
    val carbs: Double?,
    val fat: Double?,
    val barcode: String?,
)

data class NewFridgeItem(
    val name: String,
    val quantityValue: Double = 1.0,
    val quantityUnit: String = "Stück",
    val expiryDate: String? = null,
    val calories: Double? = null,
    val protein: Double? = null,
    val carbs: Double? = null,
    val fat: Double? = null,
    val barcode: String? = null,
)