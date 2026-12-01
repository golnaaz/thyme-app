package com.golnaz.fridgelist.domain.service

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

class ShelfLifeService(private val clock: kotlin.time.Clock = kotlin.time.Clock.System) {

    fun suggestShelfLifeDays(categoryTags: List<String>): Int {
        val tags = categoryTags.map { it.lowercase() }
        return when {
            tags.anyContains("frozen", "tiefkühl", "congélé") -> 180
            tags.anyContains("canned", "konserv", "conserve", "en-conserve") -> 365
            tags.anyContains("dairy", "milch", "käse", "joghurt", "fromage", "lait") -> 7
            tags.anyContains("meat", "fleisch", "poultry", "geflügel", "fish", "fisch", "seafood") -> 3
            tags.anyContains("bread", "brot", "bakery", "bäckerei", "pastry") -> 5
            tags.anyContains("vegetable", "gemüse", "légume", "fruit", "obst") -> 5
            tags.anyContains("beverage", "getränk", "boisson", "juice", "saft") -> 14
            tags.anyContains("snack", "chips", "cereal", "müsli", "biscuit", "keks") -> 90
            else -> 7
        }
    }

    fun suggestExpiryDate(categoryTags: List<String>): String {
        val days = suggestShelfLifeDays(categoryTags)
        val today = Instant.fromEpochMilliseconds(clock.now().toEpochMilliseconds())
            .toLocalDateTime(TimeZone.currentSystemDefault()).date
        return (today + DatePeriod(days = days)).toString()
    }

    private fun List<String>.anyContains(vararg keywords: String): Boolean =
        any { tag -> keywords.any { kw -> tag.contains(kw) } }
}
