package com.golnaz.fridgelist.domain.model

data class SearchResultItem(
    val barcode: String,
    val name: String,
    val categoryLabel: String?,
)
