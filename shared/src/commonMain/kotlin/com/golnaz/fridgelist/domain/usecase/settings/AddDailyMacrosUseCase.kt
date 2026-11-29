package com.golnaz.fridgelist.domain.usecase.settings

import com.golnaz.fridgelist.domain.repository.SettingsRepository

class AddDailyMacrosUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(calories: Double, protein: Double, carbs: Double, fat: Double) =
        repository.addDailyMacros(calories, protein, carbs, fat)
}
