package com.golnaz.fridgelist.domain.usecase.settings

import com.golnaz.fridgelist.domain.repository.SettingsRepository

class UpdateMacroGoalsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(calories: Int?, protein: Int?, carbs: Int?, fat: Int?) =
        repository.updateMacroGoals(calories, protein, carbs, fat)
}
