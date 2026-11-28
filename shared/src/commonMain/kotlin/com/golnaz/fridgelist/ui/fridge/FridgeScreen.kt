package com.golnaz.fridgelist.ui.fridge

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.golnaz.fridgelist.domain.model.AppSettings
import com.golnaz.fridgelist.domain.model.FridgeItem
import com.golnaz.fridgelist.ui.settings.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FridgeScreen(
    onAddByBarcode: () -> Unit = {},
    onAddByName: () -> Unit = {},
    onAddManually: () -> Unit = {},
    onItemClick: (Long) -> Unit = {},
) {
    val viewModel: FridgeItemViewModel = viewModel()
    val settingsViewModel: SettingsViewModel = viewModel()
    val items by viewModel.fridgeItems.collectAsState()
    val settings by settingsViewModel.settings.collectAsState()
    var showAddSheet by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        MacroProgressSection(settings)

        Box(modifier = Modifier.weight(1f)) {
            if (items.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Dein Kühlschrank ist leer",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Füge deinen ersten Artikel hinzu",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(onClick = { showAddSheet = true }) {
                        Text("Artikel hinzufügen")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(items, key = { it.id }) { item ->
                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { value ->
                                if (value == SwipeToDismissBoxValue.EndToStart) {
                                    viewModel.delete(item.id)
                                    true
                                } else {
                                    false
                                }
                            }
                        )
                        SwipeToDismissBox(
                            state = dismissState,
                            backgroundContent = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(end = 16.dp),
                                    contentAlignment = Alignment.CenterEnd,
                                ) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "Löschen",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            },
                            enableDismissFromStartToEnd = false,
                        ) {
                            FridgeItemCard(item = item, onClick = { onItemClick(item.id) })
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = { showAddSheet = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Artikel hinzufügen")
            }
        }
    }

    if (showAddSheet) {
        ModalBottomSheet(onDismissRequest = { showAddSheet = false }) {
            Text(
                "Artikel hinzufügen",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            ListItem(
                headlineContent = { Text("Barcode scannen") },
                supportingContent = { Text("Produkt per Kamera erfassen") },
                leadingContent = { Icon(Icons.Filled.Search, contentDescription = null) },
                modifier = Modifier.clickable {
                    showAddSheet = false
                    onAddByBarcode()
                },
            )
            ListItem(
                headlineContent = { Text("Name suchen") },
                supportingContent = { Text("Produkt per Name in der Datenbank suchen") },
                leadingContent = { Icon(Icons.Filled.Search, contentDescription = null) },
                modifier = Modifier.clickable {
                    showAddSheet = false
                    onAddByName()
                },
            )
            ListItem(
                headlineContent = { Text("Manuell eingeben") },
                supportingContent = { Text("Alle Felder selbst ausfüllen") },
                leadingContent = { Icon(Icons.Filled.Edit, contentDescription = null) },
                modifier = Modifier.clickable {
                    showAddSheet = false
                    onAddManually()
                },
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FridgeItemCard(item: FridgeItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(item.name, style = MaterialTheme.typography.titleSmall)
            item.expiryDate?.let {
                Text(
                    "Läuft ab: $it",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            val kcal = item.calories
            val protein = item.protein
            if (kcal != null || protein != null) {
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    kcal?.let { CompactMacroChip("${it.toInt()} kcal") }
                    protein?.let { CompactMacroChip("P ${it.toInt()}g") }
                }
            }
        }
    }
}

@Composable
private fun CompactMacroChip(label: String) {
    Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MacroProgressSection(settings: AppSettings) {
    if (!settings.isPremium) return
    val hasGoal = settings.dailyCalorieGoal != null || settings.dailyProteinGoal != null ||
        settings.dailyCarbsGoal != null || settings.dailyFatGoal != null
    if (!hasGoal) return

    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(
                "Heutige Tagesziele",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(6.dp))
            settings.dailyCalorieGoal?.let { goal ->
                MacroProgressRow("Kalorien", settings.dailyCaloriesConsumed, goal.toDouble(), "kcal")
                Spacer(Modifier.height(4.dp))
            }
            settings.dailyProteinGoal?.let { goal ->
                MacroProgressRow("Protein", settings.dailyProteinConsumed, goal.toDouble(), "g")
                Spacer(Modifier.height(4.dp))
            }
            settings.dailyCarbsGoal?.let { goal ->
                MacroProgressRow("Kohlenhydrate", settings.dailyCarbsConsumed, goal.toDouble(), "g")
                Spacer(Modifier.height(4.dp))
            }
            settings.dailyFatGoal?.let { goal ->
                MacroProgressRow("Fett", settings.dailyFatConsumed, goal.toDouble(), "g")
            }
        }
    }
}

@Composable
private fun MacroProgressRow(
    label: String,
    consumed: Double,
    goal: Double,
    unit: String,
) {
    val progress = if (goal > 0) (consumed / goal).coerceIn(0.0, 1.0).toFloat() else 0f
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text(
                "${consumed.toInt()} / ${goal.toInt()} $unit",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(2.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
