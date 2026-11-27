package com.golnaz.fridgelist.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.golnaz.fridgelist.ui.AddItemUiState
import com.golnaz.fridgelist.ui.AddItemViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddItemConfirmScreen(
    barcode: String,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    val viewModel: AddItemViewModel = key(barcode) { viewModel { AddItemViewModel(barcode) } }
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState) {
        if (uiState is AddItemUiState.Saved) onSaved()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Artikel hinzufügen") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Zurück")
                    }
                },
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (val state = uiState) {
                is AddItemUiState.Idle, is AddItemUiState.LoadingProduct -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                is AddItemUiState.NotFound -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            "Produkt nicht gefunden",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Barcode: ${state.barcode}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(24.dp))
                        Button(onClick = { viewModel.startManualEntry() }) {
                            Text("Manuell eingeben")
                        }
                    }
                }

                is AddItemUiState.Confirming -> {
                    ConfirmForm(
                        state = state,
                        onNameChange = viewModel::updateName,
                        onQuantityValueChange = { viewModel.updateQuantityValue(it.toDoubleOrNull() ?: state.quantityValue) },
                        onQuantityUnitChange = viewModel::updateQuantityUnit,
                        onExpiryDateChange = { viewModel.updateExpiryDate(it.ifBlank { null }) },
                        onSave = viewModel::save,
                    )
                }

                is AddItemUiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text("Fehler: ${state.message}", color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = onBack) { Text("Zurück") }
                    }
                }

                is AddItemUiState.Saved -> Unit
            }
        }
    }
}

@Composable
private fun ConfirmForm(
    state: AddItemUiState.Confirming,
    onNameChange: (String) -> Unit,
    onQuantityValueChange: (String) -> Unit,
    onQuantityUnitChange: (String) -> Unit,
    onExpiryDateChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = state.name,
            onValueChange = onNameChange,
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = state.quantityValue.toString(),
                onValueChange = onQuantityValueChange,
                label = { Text("Menge") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
            )
            OutlinedTextField(
                value = state.quantityUnit,
                onValueChange = onQuantityUnitChange,
                label = { Text("Einheit") },
                modifier = Modifier.weight(1f),
                singleLine = true,
            )
        }

        OutlinedTextField(
            value = state.expiryDate ?: "",
            onValueChange = onExpiryDateChange,
            label = { Text("Ablaufdatum (JJJJ-MM-TT)") },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("z. B. 2026-12-31") },
            singleLine = true,
        )

        if (state.calories != null || state.protein != null) {
            HorizontalDivider()
            Text("Nährwerte pro 100 g", style = MaterialTheme.typography.labelMedium)
            MacroRow("Kalorien", state.calories, "kcal")
            MacroRow("Protein", state.protein, "g")
            MacroRow("Kohlenhydrate", state.carbs, "g")
            MacroRow("Fett", state.fat, "g")
        }

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            enabled = state.name.isNotBlank(),
        ) {
            Text("Speichern")
        }
    }
}

@Composable
private fun MacroRow(label: String, value: Double?, unit: String) {
    if (value == null) return
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Text(
            "%.1f %s".format(value, unit),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}