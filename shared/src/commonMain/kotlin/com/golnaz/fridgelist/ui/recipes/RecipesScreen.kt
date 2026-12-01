package com.golnaz.fridgelist.ui.recipes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.golnaz.fridgelist.Res
import com.golnaz.fridgelist.add_to_shopping_list
import com.golnaz.fridgelist.domain.model.RecipeSuggestion
import com.golnaz.fridgelist.recipe_cooked
import com.golnaz.fridgelist.recipes_available
import com.golnaz.fridgelist.recipes_empty
import com.golnaz.fridgelist.recipes_load_error
import com.golnaz.fridgelist.recipes_missing_label
import com.golnaz.fridgelist.recipes_refresh
import com.golnaz.fridgelist.recipes_title
import com.golnaz.fridgelist.retry
import org.jetbrains.compose.resources.stringResource

@Composable
fun RecipesScreen() {
    val vm: RecipesViewModel = viewModel { RecipesViewModel() }
    val uiState by vm.uiState.collectAsState()
    val cookedIds by vm.cookedIds.collectAsState()
    val snackbarState = remember { SnackbarHostState() }

    LaunchedEffect(vm) {
        vm.snackbarMessage.collect { msg ->
            snackbarState.showSnackbar(msg)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.recipes_title)) },
                actions = {
                    if (uiState is RecipesViewModel.UiState.Error ||
                        uiState is RecipesViewModel.UiState.Empty
                    ) {
                        IconButton(onClick = vm::retry) {
                            Icon(Icons.Filled.Refresh, contentDescription = stringResource(Res.string.recipes_refresh))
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
                            stringResource(Res.string.recipes_load_error),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        OutlinedButton(onClick = vm::retry) { Text(stringResource(Res.string.retry)) }
                    }

                is RecipesViewModel.UiState.Empty ->
                    Text(
                        stringResource(Res.string.recipes_empty),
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
                                isCooked = recipe.id in cookedIds,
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
    isCooked: Boolean,
    onMissingIngredientTap: (String) -> Unit,
    onRecipeCooked: (RecipeSuggestion) -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = recipe.sourceUrl?.let {
                    Modifier.clickable { uriHandler.openUri(it) }
                } ?: Modifier,
            ) {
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
                    stringResource(Res.string.recipes_available, recipe.usedIngredients.joinToString(", ")),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (recipe.missedIngredients.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(Res.string.recipes_missing_label),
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
                                    contentDescription = stringResource(Res.string.add_to_shopping_list),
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
                    onClick = { if (!isCooked) onRecipeCooked(recipe) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = if (isCooked) androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ) else androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(),
                ) {
                    if (isCooked) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Macros logged")
                    } else {
                        Text(stringResource(Res.string.recipe_cooked))
                    }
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
