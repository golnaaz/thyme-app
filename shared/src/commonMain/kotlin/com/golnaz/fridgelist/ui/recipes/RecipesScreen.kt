package com.golnaz.fridgelist.ui.recipes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.golnaz.fridgelist.domain.model.RecipeSuggestion

@Composable
fun RecipesScreen() {
    val vm: RecipesViewModel = viewModel()
    val uiState by vm.uiState.collectAsState()
    val snackbarState = remember { SnackbarHostState() }

    LaunchedEffect(vm) {
        vm.snackbarMessage.collect { msg ->
            snackbarState.showSnackbar(msg)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rezeptvorschläge") },
                actions = {
                    if (uiState is RecipesViewModel.UiState.Error ||
                        uiState is RecipesViewModel.UiState.Empty
                    ) {
                        IconButton(onClick = vm::retry) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Aktualisieren")
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarState) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (val state = uiState) {
                is RecipesViewModel.UiState.Loading ->
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))

                is RecipesViewModel.UiState.Error ->
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            "Rezepte konnten nicht geladen werden",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        OutlinedButton(onClick = vm::retry) { Text("Erneut versuchen") }
                    }

                is RecipesViewModel.UiState.Empty ->
                    Text(
                        "Keine Rezepte für deinen aktuellen Kühlschrankinhalt",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                is RecipesViewModel.UiState.Ready ->
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.suggestions, key = { it.id }) { recipe ->
                            RecipeCard(
                                recipe = recipe,
                                onMissingIngredientTap = vm::addToShoppingList,
                                onRecipeCooked = vm::markRecipeCooked,
                            )
                        }
                    }
            }
        }
    }
}

@Composable
private fun RecipeCard(
    recipe: RecipeSuggestion,
    onMissingIngredientTap: (String) -> Unit,
    onRecipeCooked: (RecipeSuggestion) -> Unit,
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AsyncImage(
                    model = recipe.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(MaterialTheme.shapes.small),
                    contentScale = ContentScale.Crop,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        recipe.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(4.dp))
                    MacroRow(recipe)
                }
            }

            if (recipe.usedIngredients.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Vorhanden: ${recipe.usedIngredients.joinToString(", ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (recipe.missedIngredients.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Fehlt:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    recipe.missedIngredients.forEach { name ->
                        SuggestionChip(
                            onClick = { onMissingIngredientTap(name) },
                            label = { Text(name, style = MaterialTheme.typography.labelSmall) },
                            icon = {
                                Icon(
                                    Icons.Filled.Add,
                                    contentDescription = "Zur Einkaufsliste",
                                    modifier = Modifier.size(14.dp),
                                )
                            },
                        )
                    }
                }
            }

            if (recipe.calories != null) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))
                FilledTonalButton(
                    onClick = { onRecipeCooked(recipe) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Rezept gekocht")
                }
            }
        }
    }
}

@Composable
private fun MacroRow(recipe: RecipeSuggestion) {
    if (recipe.calories == null && recipe.protein == null &&
        recipe.carbs == null && recipe.fat == null
    ) return
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        recipe.calories?.let { MacroChip("${it.toInt()} kcal") }
        recipe.protein?.let { MacroChip("P ${it.toInt()}g") }
        recipe.carbs?.let { MacroChip("K ${it.toInt()}g") }
        recipe.fat?.let { MacroChip("F ${it.toInt()}g") }
    }
}

@Composable
private fun MacroChip(label: String) {
    Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}
