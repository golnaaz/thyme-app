package com.golnaz.fridgelist.domain.repository

import com.golnaz.fridgelist.domain.model.AppSettings
import com.golnaz.fridgelist.domain.model.DietaryPreference
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observe(): Flow<AppSettings>
    suspend fun updateExpiryDays(days: Int)
    suspend fun updateDietaryPreference(preference: DietaryPreference)
    suspend fun updateMacroGoals(calories: Int?, protein: Int?, carbs: Int?, fat: Int?)
    suspend fun updateIsPremium(premium: Boolean)
    suspend fun addDailyMacros(calories: Double, protein: Double, carbs: Double, fat: Double)
}
