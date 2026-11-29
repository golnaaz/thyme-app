package com.golnaz.fridgelist.ui.fridge.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.golnaz.fridgelist.Res
import com.golnaz.fridgelist.back
import com.golnaz.fridgelist.cancel
import com.golnaz.fridgelist.delete
import com.golnaz.fridgelist.edit_item
import com.golnaz.fridgelist.field_expiry_date
import com.golnaz.fridgelist.field_name
import com.golnaz.fridgelist.field_quantity
import com.golnaz.fridgelist.field_unit
import com.golnaz.fridgelist.macro_calories
import com.golnaz.fridgelist.macro_carbs_g
import com.golnaz.fridgelist.macro_fat_g
import com.golnaz.fridgelist.macro_protein_g
import com.golnaz.fridgelist.nutrition_per_100g
import com.golnaz.fridgelist.remove
import com.golnaz.fridgelist.save
import com.golnaz.fridgelist.used_up_msg
import com.golnaz.fridgelist.used_up_title
import org.jetbrains.compose.resources.stringResource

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
            title = { Text(stringResource(Res.string.used_up_title)) },
            text = { Text(stringResource(Res.string.used_up_msg)) },
            confirmButton = {
                TextButton(onClick = viewModel::delete) {
                    Text(stringResource(Res.string.remove))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissUsedUpPrompt) {
                    Text(stringResource(Res.string.cancel))
                }
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.edit_item)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.back))
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::delete) {
                        Icon(Icons.Filled.Delete, contentDescription = stringResource(Res.string.delete))
                    }
                    TextButton(
                        onClick = viewModel::save,
                        enabled = uiState.loaded && uiState.name.isNotBlank(),
                    ) {
                        Text(stringResource(Res.string.save))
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
                label = { Text(stringResource(Res.string.field_name)) },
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
                    label = { Text(stringResource(Res.string.field_quantity)) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                OutlinedTextField(
                    value = uiState.quantityUnit,
                    onValueChange = viewModel::updateQuantityUnit,
                    label = { Text(stringResource(Res.string.field_unit)) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
            }

            OutlinedTextField(
                value = uiState.expiryDate,
                onValueChange = viewModel::updateExpiryDate,
                label = { Text(stringResource(Res.string.field_expiry_date)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )

            Text(
                stringResource(Res.string.nutrition_per_100g),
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
                    label = stringResource(Res.string.macro_calories),
                    modifier = Modifier.weight(1f),
                )
                MacroField(
                    value = uiState.protein,
                    onValueChange = viewModel::updateProtein,
                    label = stringResource(Res.string.macro_protein_g),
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
                    label = stringResource(Res.string.macro_carbs_g),
                    modifier = Modifier.weight(1f),
                )
                MacroField(
                    value = uiState.fat,
                    onValueChange = viewModel::updateFat,
                    label = stringResource(Res.string.macro_fat_g),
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
