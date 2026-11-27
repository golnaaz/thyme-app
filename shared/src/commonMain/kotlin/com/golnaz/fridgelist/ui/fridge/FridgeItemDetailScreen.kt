package com.golnaz.fridgelist.ui.fridge

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FridgeItemDetailScreen(
    itemId: Long,
    onBack: () -> Unit,
) {
    val viewModel: FridgeItemDetailViewModel = key(itemId) { viewModel { FridgeItemDetailViewModel(itemId) } }
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is DetailEffect.Saved -> onBack()
                is DetailEffect.Deleted -> onBack()
            }
        }
    }

    if (uiState.showUsedUpPrompt) {
        AlertDialog(
            onDismissRequest = viewModel::dismissUsedUpPrompt,
            title = { Text("Aufgebraucht?") },
            text = { Text("Aus dem Kühlschrank entfernen?") },
            confirmButton = {
                TextButton(onClick = viewModel::delete) {
                    Text("Entfernen")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissUsedUpPrompt) {
                    Text("Abbrechen")
                }
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Artikel bearbeiten") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Zurück")
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::delete) {
                        Icon(Icons.Filled.Delete, contentDescription = "Löschen")
                    }
                    TextButton(
                        onClick = viewModel::save,
                        enabled = uiState.loaded && uiState.name.isNotBlank(),
                    ) {
                        Text("Speichern")
                    }
                },
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = uiState.name,
                onValueChange = viewModel::updateName,
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value = uiState.quantityValue,
                    onValueChange = viewModel::updateQuantityValue,
                    label = { Text("Menge") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                OutlinedTextField(
                    value = uiState.quantityUnit,
                    onValueChange = viewModel::updateQuantityUnit,
                    label = { Text("Einheit") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
            }

            OutlinedTextField(
                value = uiState.expiryDate,
                onValueChange = viewModel::updateExpiryDate,
                label = { Text("Ablaufdatum (JJJJ-MM-TT)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )

            Text(
                "Nährwerte pro 100 g",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                MacroField(
                    value = uiState.calories,
                    onValueChange = viewModel::updateCalories,
                    label = "Kalorien",
                    modifier = Modifier.weight(1f),
                )
                MacroField(
                    value = uiState.protein,
                    onValueChange = viewModel::updateProtein,
                    label = "Protein (g)",
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                MacroField(
                    value = uiState.carbs,
                    onValueChange = viewModel::updateCarbs,
                    label = "Kohlenhydrate (g)",
                    modifier = Modifier.weight(1f),
                )
                MacroField(
                    value = uiState.fat,
                    onValueChange = viewModel::updateFat,
                    label = "Fett (g)",
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun MacroField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
    )
}
