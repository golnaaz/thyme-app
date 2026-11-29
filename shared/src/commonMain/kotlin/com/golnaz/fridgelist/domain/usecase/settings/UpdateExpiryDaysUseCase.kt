package com.golnaz.fridgelist.domain.usecase.settings

import com.golnaz.fridgelist.domain.repository.SettingsRepository

class UpdateExpiryDaysUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(days: Int) = repository.updateExpiryDays(days)
}
