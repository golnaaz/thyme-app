package com.golnaz.fridgelist.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.golnaz.fridgelist.db.ThymeDatabase
import com.golnaz.fridgelist.domain.model.AppSettings
import com.golnaz.fridgelist.domain.model.DietaryPreference
import com.golnaz.fridgelist.domain.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SettingsRepositoryImpl(database: ThymeDatabase) : SettingsRepository {
    private val queries = database.appSettingsQueries

    init {
        queries.insertDefaults()
    }

    override fun observe(): Flow<AppSettings> =
        queries.selectSettings().asFlow().mapToOneOrNull(Dispatchers.Default).map { row ->
            row?.toDomain() ?: AppSettings()
        }

    override suspend fun updateExpiryDays(days: Int) = withContext(Dispatchers.Default) {
        queries.updateExpiryDays(days.toLong())
    }

    override suspend fun updateDietaryPreference(preference: DietaryPreference) =
        withContext(Dispatchers.Default) {
            queries.updateDietaryPreference(preference.name)
        }

    override suspend fun updateMacroGoals(calories: Int?, protein: Int?, carbs: Int?, fat: Int?) =
        withContext(Dispatchers.Default) {
            queries.updateMacroGoals(
                calories = calories?.toLong(),
                protein = protein?.toLong(),
                carbs = carbs?.toLong(),
                fat = fat?.toLong(),
            )
        }

    override suspend fun updateIsPremium(premium: Boolean) = withContext(Dispatchers.Default) {
        queries.updateIsPremium(if (premium) 1L else 0L)
    }

    private fun com.golnaz.fridgelist.db.AppSettings.toDomain() = AppSettings(
        expiryNotificationDays = expiry_notification_days.toInt(),
        dietaryPreference = DietaryPreference.entries.firstOrNull { it.name == dietary_preference }
            ?: DietaryPreference.None,
        dailyCalorieGoal = daily_calorie_goal?.toInt(),
        dailyProteinGoal = daily_protein_goal?.toInt(),
        dailyCarbsGoal = daily_carbs_goal?.toInt(),
        dailyFatGoal = daily_fat_goal?.toInt(),
        isPremium = is_premium == 1L,
    )
}
