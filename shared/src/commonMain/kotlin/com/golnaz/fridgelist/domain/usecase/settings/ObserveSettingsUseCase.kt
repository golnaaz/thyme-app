package com.golnaz.fridgelist.domain.usecase.settings

import com.golnaz.fridgelist.domain.model.AppSettings
import com.golnaz.fridgelist.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveSettingsUseCase(private val repository: SettingsRepository) {
    operator fun invoke(): Flow<AppSettings> = repository.observe()
}
