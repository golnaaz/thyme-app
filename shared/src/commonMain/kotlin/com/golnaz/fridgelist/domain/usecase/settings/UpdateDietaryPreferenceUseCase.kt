package com.golnaz.fridgelist.domain.usecase.settings

import com.golnaz.fridgelist.domain.model.DietaryPreference
import com.golnaz.fridgelist.domain.repository.SettingsRepository

class UpdateDietaryPreferenceUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(preference: DietaryPreference) =
        repository.updateDietaryPreference(preference)
}
