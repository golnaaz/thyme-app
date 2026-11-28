package com.golnaz.fridgelist.ui.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.golnaz.fridgelist.data.AppDependencies
import com.golnaz.fridgelist.domain.model.AppSettings
import com.golnaz.fridgelist.domain.model.FridgeItem
import com.golnaz.fridgelist.domain.model.RecipeSuggestion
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

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    private var lastItems: List<FridgeItem> = emptyList()
    private var lastSettings: AppSettings = AppSettings()

    init {
        viewModelScope.launch {
            combine(
                AppDependencies.repository.observeAll(),
                AppDependencies.settingsRepository.observe(),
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
        if (recipe.calories == null) return
        viewModelScope.launch {
            AppDependencies.settingsRepository.addDailyMacros(
                calories = recipe.calories,
                protein = recipe.protein ?: 0.0,
                carbs = recipe.carbs ?: 0.0,
                fat = recipe.fat ?: 0.0,
            )
            _snackbarMessage.emit("Makros zu Tagesziel hinzugefuegt")
        }
    }

    fun addToShoppingList(ingredientName: String) {
        viewModelScope.launch {
            AppDependencies.shoppingListRepository.addItem(ingredientName)
            _snackbarMessage.emit("\"$ingredientName\" zur Einkaufsliste hinzugefuegt")
        }
    }

    private suspend fun fetchRecipes(items: List<FridgeItem>, settings: AppSettings) {
        _uiState.value = UiState.Loading
        val result = runCatching {
            AppDependencies.recipeRepository.findRecipes(
                fridgeItemNames = items.map { it.name },
                dietaryPreference = settings.dietaryPreference,
            )
        }
        _uiState.value = when {
            result.isFailure ->
                UiState.Error(result.exceptionOrNull()?.message ?: "Unbekannter Fehler")
            result.getOrNull().isNullOrEmpty() -> UiState.Empty
            else -> UiState.Ready(result.getOrNull()!!)
        }
    }
}
