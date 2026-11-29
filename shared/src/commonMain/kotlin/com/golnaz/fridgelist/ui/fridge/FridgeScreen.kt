package com.golnaz.fridgelist.ui.fridge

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.golnaz.fridgelist.Res
import com.golnaz.fridgelist.add_item
import com.golnaz.fridgelist.add_item_title
import com.golnaz.fridgelist.daily_goals_header
import com.golnaz.fridgelist.delete
import com.golnaz.fridgelist.domain.model.AppSettings
import com.golnaz.fridgelist.domain.model.FridgeItem
import com.golnaz.fridgelist.enter_manually
import com.golnaz.fridgelist.enter_manually_desc
import com.golnaz.fridgelist.fridge_empty_subtitle
import com.golnaz.fridgelist.fridge_empty_title
import com.golnaz.fridgelist.fridge_expires_on
import com.golnaz.fridgelist.macro_calories
import com.golnaz.fridgelist.macro_carbs
import com.golnaz.fridgelist.macro_fat
import com.golnaz.fridgelist.macro_protein
import com.golnaz.fridgelist.scan_barcode
import com.golnaz.fridgelist.scan_barcode_camera_desc
import com.golnaz.fridgelist.search_by_name
import com.golnaz.fridgelist.search_by_name_desc
import com.golnaz.fridgelist.ui.emojiFor
import com.golnaz.fridgelist.ui.settings.SettingsViewModel
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource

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
                        text = stringResource(Res.string.fridge_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(Res.string.fridge_empty_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(onClick = { showAddSheet = true }) {
                        Text(stringResource(Res.string.add_item))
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
                                        contentDescription = stringResource(Res.string.delete),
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
                Icon(Icons.Filled.Add, contentDescription = stringResource(Res.string.add_item))
            }
        }
    }

    if (showAddSheet) {
        ModalBottomSheet(onDismissRequest = { showAddSheet = false }) {
            Text(
                stringResource(Res.string.add_item_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            ListItem(
                headlineContent = { Text(stringResource(Res.string.scan_barcode)) },
                supportingContent = { Text(stringResource(Res.string.scan_barcode_camera_desc)) },
                leadingContent = { Icon(Icons.Filled.Search, contentDescription = null) },
                modifier = Modifier.clickable {
                    showAddSheet = false
                    onAddByBarcode()
                },
            )
            ListItem(
                headlineContent = { Text(stringResource(Res.string.search_by_name)) },
                supportingContent = { Text(stringResource(Res.string.search_by_name_desc)) },
                leadingContent = { Icon(Icons.Filled.Search, contentDescription = null) },
                modifier = Modifier.clickable {
                    showAddSheet = false
                    onAddByName()
                },
            )
            ListItem(
                headlineContent = { Text(stringResource(Res.string.enter_manually)) },
                supportingContent = { Text(stringResource(Res.string.enter_manually_desc)) },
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
    val daysLeft = item.expiryDate?.let { dateStr ->
        runCatching {
            val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
            today.daysUntil(LocalDate.parse(dateStr))
        }.getOrNull()
    }
    val expiryColor = when {
        daysLeft == null -> MaterialTheme.colorScheme.onSurfaceVariant
        daysLeft < 0 -> MaterialTheme.colorScheme.error
        daysLeft <= 3 -> Color(0xFFB25E00)
        daysLeft <= 7 -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(emojiFor(item.name), fontSize = 22.sp)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleSmall)
                item.expiryDate?.let {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        stringResource(Res.string.fridge_expires_on, it),
                        style = MaterialTheme.typography.bodySmall,
                        color = expiryColor,
                    )
                }
                val kcal = item.calories
                val protein = item.protein
                if (kcal != null || protein != null) {
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        kcal?.let { CompactMacroChip("${it.toInt()} kcal") }
                        protein?.let { CompactMacroChip("P ${it.toInt()}g") }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactMacroChip(label: String) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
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
                stringResource(Res.string.daily_goals_header),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(6.dp))
            settings.dailyCalorieGoal?.let { goal ->
                MacroProgressRow(
                    stringResource(Res.string.macro_calories),
                    settings.dailyCaloriesConsumed,
                    goal.toDouble(),
                    "kcal",
                )
                Spacer(Modifier.height(4.dp))
            }
            settings.dailyProteinGoal?.let { goal ->
                MacroProgressRow(
                    stringResource(Res.string.macro_protein),
                    settings.dailyProteinConsumed,
                    goal.toDouble(),
                    "g",
                )
                Spacer(Modifier.height(4.dp))
            }
            settings.dailyCarbsGoal?.let { goal ->
                MacroProgressRow(
                    stringResource(Res.string.macro_carbs),
                    settings.dailyCarbsConsumed,
                    goal.toDouble(),
                    "g",
                )
                Spacer(Modifier.height(4.dp))
            }
            settings.dailyFatGoal?.let { goal ->
                MacroProgressRow(
                    stringResource(Res.string.macro_fat),
                    settings.dailyFatConsumed,
                    goal.toDouble(),
                    "g",
                )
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
