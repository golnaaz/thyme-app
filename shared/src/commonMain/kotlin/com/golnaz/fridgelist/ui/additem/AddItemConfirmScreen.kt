package com.golnaz.fridgelist.ui.additem

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.golnaz.fridgelist.Res
import com.golnaz.fridgelist.add_item_title
import com.golnaz.fridgelist.back
import com.golnaz.fridgelist.enter_manually
import com.golnaz.fridgelist.error_prefix
import com.golnaz.fridgelist.field_expiry_date
import com.golnaz.fridgelist.field_expiry_date_placeholder
import com.golnaz.fridgelist.field_name
import com.golnaz.fridgelist.field_quantity
import com.golnaz.fridgelist.field_unit
import com.golnaz.fridgelist.macro_calories
import com.golnaz.fridgelist.macro_carbs
import com.golnaz.fridgelist.macro_fat
import com.golnaz.fridgelist.macro_protein
import com.golnaz.fridgelist.nutrition_per_100g
import com.golnaz.fridgelist.product_barcode
import com.golnaz.fridgelist.product_not_found
import com.golnaz.fridgelist.save
import org.jetbrains.compose.resources.stringResource

@Composable
fun AddItemConfirmScreen(
    barcode: String,
    sessionId: Int = 0,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    val viewModel: AddItemViewModel = viewModel(key = sessionId.toString()) { AddItemViewModel(barcode) }
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState) {
        if (uiState is AddItemUiState.Saved) onSaved()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.add_item_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.back))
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
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(stringResource(Res.string.product_not_found), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            stringResource(Res.string.product_barcode, state.barcode),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(24.dp))
                        Button(onClick = { viewModel.startManualEntry() }) {
                            Text(stringResource(Res.string.enter_manually))
                        }
                    }
                }

                is AddItemUiState.Confirming -> ConfirmForm(
                    state = state,
                    onNameChange = viewModel::updateName,
                    onQuantityValueChange = { viewModel.updateQuantityValue(it.toDoubleOrNull() ?: state.quantityValue) },
                    onQuantityUnitChange = viewModel::updateQuantityUnit,
                    onExpiryDateChange = { viewModel.updateExpiryDate(it.ifBlank { null }) },
                    onSave = viewModel::save,
                )

                is AddItemUiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            stringResource(Res.string.error_prefix, state.message),
                            color = MaterialTheme.colorScheme.error,
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = onBack) { Text(stringResource(Res.string.back)) }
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
            label = { Text(stringResource(Res.string.field_name)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = state.quantityValue.toString(),
                onValueChange = onQuantityValueChange,
                label = { Text(stringResource(Res.string.field_quantity)) },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
            )
            OutlinedTextField(
                value = state.quantityUnit,
                onValueChange = onQuantityUnitChange,
                label = { Text(stringResource(Res.string.field_unit)) },
                modifier = Modifier.weight(1f),
                singleLine = true,
            )
        }

        OutlinedTextField(
            value = state.expiryDate ?: "",
            onValueChange = onExpiryDateChange,
            label = { Text(stringResource(Res.string.field_expiry_date)) },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(Res.string.field_expiry_date_placeholder)) },
            singleLine = true,
        )

        if (state.calories != null || state.protein != null) {
            HorizontalDivider()
            Text(stringResource(Res.string.nutrition_per_100g), style = MaterialTheme.typography.labelMedium)
            MacroRow(stringResource(Res.string.macro_calories), state.calories, "kcal")
            MacroRow(stringResource(Res.string.macro_protein), state.protein, "g")
            MacroRow(stringResource(Res.string.macro_carbs), state.carbs, "g")
            MacroRow(stringResource(Res.string.macro_fat), state.fat, "g")
        }

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            enabled = state.name.isNotBlank(),
        ) {
            Text(stringResource(Res.string.save))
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
            "${kotlin.math.round(value * 10.0) / 10.0} $unit",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
