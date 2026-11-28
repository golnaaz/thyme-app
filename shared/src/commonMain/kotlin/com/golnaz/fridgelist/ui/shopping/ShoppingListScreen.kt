package com.golnaz.fridgelist.ui.shopping

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.golnaz.fridgelist.domain.model.ShoppingItem

@Composable
fun ShoppingListScreen() {
    val vm: ShoppingListViewModel = viewModel()
    val items by vm.items.collectAsState()
    val hasChecked = items.any { it.isChecked }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Einkaufsliste") },
                actions = {
                    if (hasChecked) {
                        IconButton(onClick = vm::removeChecked) {
                            Icon(Icons.Filled.Delete, contentDescription = "Erledigte entfernen")
                        }
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            if (items.isEmpty()) {
                Text(
                    "Deine Einkaufsliste ist leer.\n" +
                        "Fehlende Zutaten aus Rezeptvorschlägen werden hier angezeigt.",
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(items, key = { it.id }) { item ->
                        ShoppingItemCard(
                            item = item,
                            onCheckedChange = { checked -> vm.setChecked(item.id, checked) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShoppingItemCard(
    item: ShoppingItem,
    onCheckedChange: (Boolean) -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    val reweUrl = "https://www.rewe.de/suche/?search=${item.name.encodeForUrl()}"
    val amazonUrl = "https://www.amazon.de/s?k=${item.name.encodeForUrl()}&i=amazonfresh"

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 4.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Checkbox(
                checked = item.isChecked,
                onCheckedChange = onCheckedChange,
            )
            Spacer(Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.name,
                    style = MaterialTheme.typography.titleSmall,
                    textDecoration = if (item.isChecked) TextDecoration.LineThrough else null,
                    color = if (item.isChecked)
                        MaterialTheme.colorScheme.onSurfaceVariant
                    else
                        MaterialTheme.colorScheme.onSurface,
                )

                val hasMacros = item.calories != null || item.protein != null
                if (hasMacros) {
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item.calories?.let { MacroChip("${it.toInt()} kcal") }
                        item.protein?.let { MacroChip("P ${it.toInt()}g") }
                        item.carbs?.let { MacroChip("K ${it.toInt()}g") }
                        item.fat?.let { MacroChip("F ${it.toInt()}g") }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(
                        onClick = { uriHandler.openUri(reweUrl) },
                        label = { Text("Bei REWE kaufen", style = MaterialTheme.typography.labelSmall) },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.ShoppingCart,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                    )
                    AssistChip(
                        onClick = { uriHandler.openUri(amazonUrl) },
                        label = { Text("Amazon Fresh", style = MaterialTheme.typography.labelSmall) },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.ShoppingBag,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                    )
                }
            }
        }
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

private fun String.encodeForUrl(): String = replace(" ", "+")
    .replace("&", "%26")
    .replace("?", "%3F")
    .replace("#", "%23")
