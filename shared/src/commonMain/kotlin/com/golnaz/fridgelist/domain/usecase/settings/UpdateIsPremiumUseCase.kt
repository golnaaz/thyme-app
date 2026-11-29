package com.golnaz.fridgelist.domain.usecase.settings

import com.golnaz.fridgelist.domain.repository.SettingsRepository

class UpdateIsPremiumUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(premium: Boolean) = repository.updateIsPremium(premium)
}
