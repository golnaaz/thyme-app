package com.golnaz.fridgelist.ui.additem

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.golnaz.fridgelist.data.AppDependencies
import com.golnaz.fridgelist.domain.model.SearchResultItem
import com.golnaz.fridgelist.domain.usecase.additem.SearchProductsByNameUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class NameSearchUiState {
    object Idle : NameSearchUiState()
    object Searching : NameSearchUiState()
    data class Results(val items: List<SearchResultItem>) : NameSearchUiState()
    object Empty : NameSearchUiState()
    object Error : NameSearchUiState()
}

class NameSearchViewModel : ViewModel() {
    private val searchProductsUseCase: SearchProductsByNameUseCase = AppDependencies.searchProductsByNameUseCase

    private val _uiState = MutableStateFlow<NameSearchUiState>(NameSearchUiState.Idle)
    val uiState: StateFlow<NameSearchUiState> = _uiState.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun search() {
        val q = _query.value.trim()
        if (q.isBlank()) return
        viewModelScope.launch {
            _uiState.value = NameSearchUiState.Searching
            val result = runCatching { searchProductsUseCase(q) }
            _uiState.value = when {
                result.isFailure -> NameSearchUiState.Error
                result.getOrNull().isNullOrEmpty() -> NameSearchUiState.Empty
                else -> NameSearchUiState.Results(result.getOrNull()!!)
            }
        }
    }
}
