package com.golnaz.fridgelist.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.golnaz.fridgelist.domain.model.AppSettings
import com.golnaz.fridgelist.domain.model.DietaryPreference

@Composable
fun SettingsScreen() {
    val viewModel: SettingsViewModel = viewModel()
    val settings by viewModel.settings.collectAsState()

    var showExpiryPicker by remember { mutableStateOf(false) }
    var showDietaryPicker by remember { mutableStateOf(false) }
    var showPremiumGate by remember { mutableStateOf(false) }

    if (showExpiryPicker) {
        ExpiryDaysPickerDialog(
            current = settings.expiryNotificationDays,
            onSelect = { viewModel.setExpiryDays(it); showExpiryPicker = false },
            onDismiss = { showExpiryPicker = false },
        )
    }

    if (showDietaryPicker) {
        DietaryPreferencePickerDialog(
            current = settings.dietaryPreference,
            onSelect = { viewModel.setDietaryPreference(it); showDietaryPicker = false },
            onDismiss = { showDietaryPicker = false },
        )
    }

    if (showPremiumGate) {
        PremiumGateDialog(onDismiss = { showPremiumGate = false })
    }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item { SettingsSectionHeader("Konto") }
        item {
            ListItem(
                headlineContent = { Text("Tarif") },
                supportingContent = {
                    if (settings.isPremium) Text("Alle Features freigeschaltet")
                    else Text("Makroziele erfordern Premium")
                },
                trailingContent = {
                    Text(
                        if (settings.isPremium) "Premium" else "Free Tier",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (settings.isPremium) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
        }

        item { HorizontalDivider() }
        item { SettingsSectionHeader("Benachrichtigungen") }
        item {
            ListItem(
                headlineContent = { Text("Ablauf-Erinnerung") },
                supportingContent = { Text("Wie viele Tage vor dem Ablaufdatum?") },
                trailingContent = {
                    Text(
                        "${settings.expiryNotificationDays} ${if (settings.expiryNotificationDays == 1) "Tag" else "Tage"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                },
                modifier = Modifier.clickable { showExpiryPicker = true },
            )
        }

        item { HorizontalDivider() }
        item { SettingsSectionHeader("Ernährung") }
        item {
            ListItem(
                headlineContent = { Text("Ernährungspräferenz") },
                supportingContent = { Text("Für Rezeptvorschläge verwendet") },
                trailingContent = {
                    Text(
                        settings.dietaryPreference.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                },
                modifier = Modifier.clickable { showDietaryPicker = true },
            )
        }

        item { HorizontalDivider() }
        item { SettingsSectionHeader("Tagesziele") }

        if (!settings.isPremium) {
            item {
                ListItem(
                    headlineContent = { Text("Tägliche Makroziele") },
                    supportingContent = { Text("Erfordert Premium") },
                    leadingContent = {
                        Icon(
                            Icons.Filled.Lock,
                            contentDescription = "Gesperrt",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    modifier = Modifier.clickable { showPremiumGate = true },
                )
            }
        } else {
            item { MacroGoalsSection(settings, viewModel) }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun MacroGoalsSection(settings: AppSettings, viewModel: SettingsViewModel) {
    var calories by remember(settings.dailyCalorieGoal) {
        mutableStateOf(settings.dailyCalorieGoal?.toString() ?: "")
    }
    var protein by remember(settings.dailyProteinGoal) {
        mutableStateOf(settings.dailyProteinGoal?.toString() ?: "")
    }
    var carbs by remember(settings.dailyCarbsGoal) {
        mutableStateOf(settings.dailyCarbsGoal?.toString() ?: "")
    }
    var fat by remember(settings.dailyFatGoal) {
        mutableStateOf(settings.dailyFatGoal?.toString() ?: "")
    }

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            MacroGoalField(value = calories, onValueChange = { calories = it }, label = "Kalorien (kcal)", modifier = Modifier.weight(1f))
            MacroGoalField(value = protein, onValueChange = { protein = it }, label = "Protein (g)", modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            MacroGoalField(value = carbs, onValueChange = { carbs = it }, label = "Kohlenhydrate (g)", modifier = Modifier.weight(1f))
            MacroGoalField(value = fat, onValueChange = { fat = it }, label = "Fett (g)", modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                viewModel.setMacroGoals(
                    calories = calories.toIntOrNull(),
                    protein = protein.toIntOrNull(),
                    carbs = carbs.toIntOrNull(),
                    fat = fat.toIntOrNull(),
                )
            },
            modifier = Modifier.align(Alignment.End),
        ) {
            Text("Speichern")
        }
    }
}

@Composable
private fun MacroGoalField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier,
    )
}

@Composable
private fun ExpiryDaysPickerDialog(
    current: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val options = listOf(1, 3, 7)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ablauf-Erinnerung") },
        text = {
            Column {
                options.forEach { days ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(days) }
                            .padding(vertical = 4.dp),
                    ) {
                        RadioButton(selected = days == current, onClick = { onSelect(days) })
                        Spacer(Modifier.width(8.dp))
                        Text("$days ${if (days == 1) "Tag" else "Tage"} vorher")
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Abbrechen") }
        },
    )
}

@Composable
private fun DietaryPreferencePickerDialog(
    current: DietaryPreference,
    onSelect: (DietaryPreference) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ernährungspräferenz") },
        text = {
            Column {
                DietaryPreference.entries.forEach { pref ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(pref) }
                            .padding(vertical = 4.dp),
                    ) {
                        RadioButton(selected = pref == current, onClick = { onSelect(pref) })
                        Spacer(Modifier.width(8.dp))
                        Text(pref.displayName)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Abbrechen") }
        },
    )
}

@Composable
private fun PremiumGateDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Premium erforderlich") },
        text = { Text("Tägliche Makroziele sind ein Premium-Feature. Upgrade auf Premium, um dieses Feature freizuschalten.") },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("OK") }
        },
    )
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 4.dp),
    )
}
