package com.golnaz.fridgelist.ui.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.golnaz.fridgelist.data.AppDependencies
import com.golnaz.fridgelist.domain.model.AppSettings
import com.golnaz.fridgelist.domain.model.FridgeItem
import com.golnaz.fridgelist.domain.model.RecipeSuggestion
import com.golnaz.fridgelist.domain.usecase.fridge.ObserveFridgeItemsUseCase
import com.golnaz.fridgelist.domain.usecase.recipes.GetRecipeSuggestionsUseCase
import com.golnaz.fridgelist.domain.usecase.recipes.MarkRecipeCookedUseCase
import com.golnaz.fridgelist.domain.usecase.settings.ObserveSettingsUseCase
import com.golnaz.fridgelist.domain.usecase.shopping.AddShoppingItemUseCase
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class RecipesViewModel : ViewModel() {

    sealed class UiState {
        object Loading : UiState()
        data class Ready(val suggestions: List<RecipeSuggestion>) : UiState()
        object Empty : UiState()
        data class Error(val message: String) : UiState()
    }

    private val getRecipeSuggestionsUseCase: GetRecipeSuggestionsUseCase = AppDependencies.getRecipeSuggestionsUseCase
    private val observeFridgeItemsUseCase: ObserveFridgeItemsUseCase = AppDependencies.observeFridgeItemsUseCase
    private val observeSettingsUseCase: ObserveSettingsUseCase = AppDependencies.observeSettingsUseCase
    private val addShoppingItemUseCase: AddShoppingItemUseCase = AppDependencies.addShoppingItemUseCase
    private val markRecipeCookedUseCase: MarkRecipeCookedUseCase = AppDependencies.markRecipeCookedUseCase

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    private val _cookedIds = MutableStateFlow<Set<Long>>(emptySet())
    val cookedIds: StateFlow<Set<Long>> = _cookedIds.asStateFlow()

    private var lastItems: List<FridgeItem> = emptyList()
    private var lastSettings: AppSettings = AppSettings()

    init {
        viewModelScope.launch {
            combine(
                observeFridgeItemsUseCase(),
                observeSettingsUseCase(),
            ) { items, settings -> items to settings }
                .debounce(500L)
                .collectLatest { (items, settings) ->
                    lastItems = items
                    lastSettings = settings
                    fetchRecipes(items, settings)
                }
        }
    }

    fun retry() {
        viewModelScope.launch { fetchRecipes(lastItems, lastSettings) }
    }

    fun markRecipeCooked(recipe: RecipeSuggestion) {
        viewModelScope.launch {
            markRecipeCookedUseCase(recipe)
            _cookedIds.value = _cookedIds.value + recipe.id
            _snackbarMessage.emit("Macros added to daily goal")
        }
    }

    fun addToShoppingList(ingredientName: String) {
        viewModelScope.launch {
            addShoppingItemUseCase(ingredientName)
            _snackbarMessage.emit("\"$ingredientName\" added to shopping list")
        }
    }

    private suspend fun fetchRecipes(items: List<FridgeItem>, settings: AppSettings) {
        _uiState.value = UiState.Loading
        val result = runCatching {
            getRecipeSuggestionsUseCase(items.map { it.name }, settings.dietaryPreference)
        }
        _uiState.value = when {
            result.isFailure ->
                UiState.Error(result.exceptionOrNull()?.message ?: "Unbekannter Fehler")
            result.getOrNull().isNullOrEmpty() -> UiState.Empty
            else -> UiState.Ready(result.getOrNull()!!)
        }
    }
}
