package com.golnaz.fridgelist.domain.model

data class AppSettings(
    val expiryNotificationDays: Int = 3,
    val dietaryPreference: DietaryPreference = DietaryPreference.None,
    val dailyCalorieGoal: Int? = null,
    val dailyProteinGoal: Int? = null,
    val dailyCarbsGoal: Int? = null,
    val dailyFatGoal: Int? = null,
    val isPremium: Boolean = false,
    val dailyCaloriesConsumed: Double = 0.0,
    val dailyProteinConsumed: Double = 0.0,
    val dailyCarbsConsumed: Double = 0.0,
    val dailyFatConsumed: Double = 0.0,
    val lastResetDate: String? = null,
)

enum class DietaryPreference(val displayName: String) {
    None("Keine"),
    Vegetarian("Vegetarisch"),
    Vegan("Vegan"),
    GlutenFree("Glutenfrei"),
}
