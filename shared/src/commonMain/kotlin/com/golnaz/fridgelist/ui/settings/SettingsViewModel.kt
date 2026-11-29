package com.golnaz.fridgelist.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.golnaz.fridgelist.data.AppDependencies
import com.golnaz.fridgelist.domain.model.AppSettings
import com.golnaz.fridgelist.domain.model.DietaryPreference
import com.golnaz.fridgelist.domain.usecase.settings.ObserveSettingsUseCase
import com.golnaz.fridgelist.domain.usecase.settings.UpdateDietaryPreferenceUseCase
import com.golnaz.fridgelist.domain.usecase.settings.UpdateExpiryDaysUseCase
import com.golnaz.fridgelist.domain.usecase.settings.UpdateMacroGoalsUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel : ViewModel() {
    private val observeSettingsUseCase: ObserveSettingsUseCase = AppDependencies.observeSettingsUseCase
    private val updateExpiryDaysUseCase: UpdateExpiryDaysUseCase = AppDependencies.updateExpiryDaysUseCase
    private val updateDietaryPreferenceUseCase: UpdateDietaryPreferenceUseCase = AppDependencies.updateDietaryPreferenceUseCase
    private val updateMacroGoalsUseCase: UpdateMacroGoalsUseCase = AppDependencies.updateMacroGoalsUseCase

    val settings: StateFlow<AppSettings> = observeSettingsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    fun setExpiryDays(days: Int) = viewModelScope.launch { updateExpiryDaysUseCase(days) }

    fun setDietaryPreference(preference: DietaryPreference) =
        viewModelScope.launch { updateDietaryPreferenceUseCase(preference) }

    fun setMacroGoals(calories: Int?, protein: Int?, carbs: Int?, fat: Int?) =
        viewModelScope.launch { updateMacroGoalsUseCase(calories, protein, carbs, fat) }
}
