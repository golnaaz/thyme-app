package com.golnaz.fridgelist.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.golnaz.fridgelist.data.AppDependencies
import com.golnaz.fridgelist.domain.model.AppSettings
import com.golnaz.fridgelist.domain.model.DietaryPreference
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel : ViewModel() {
    private val repository = AppDependencies.settingsRepository

    val settings: StateFlow<AppSettings> = repository.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    fun setExpiryDays(days: Int) = viewModelScope.launch { repository.updateExpiryDays(days) }

    fun setDietaryPreference(preference: DietaryPreference) =
        viewModelScope.launch { repository.updateDietaryPreference(preference) }

    fun setMacroGoals(calories: Int?, protein: Int?, carbs: Int?, fat: Int?) =
        viewModelScope.launch { repository.updateMacroGoals(calories, protein, carbs, fat) }
}
