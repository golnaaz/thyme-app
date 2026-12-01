package com.golnaz.fridgelist.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.golnaz.fridgelist.Res
import com.golnaz.fridgelist.cancel
import com.golnaz.fridgelist.diet_gluten_free
import com.golnaz.fridgelist.diet_none
import com.golnaz.fridgelist.diet_vegan
import com.golnaz.fridgelist.diet_vegetarian
import com.golnaz.fridgelist.domain.model.AppSettings
import com.golnaz.fridgelist.domain.model.DietaryPreference
import com.golnaz.fridgelist.expiry_days
import com.golnaz.fridgelist.expiry_days_before
import com.golnaz.fridgelist.locked
import com.golnaz.fridgelist.ok
import com.golnaz.fridgelist.premium_required_macro_msg
import com.golnaz.fridgelist.premium_required_title
import com.golnaz.fridgelist.save
import com.golnaz.fridgelist.settings_dietary_pref
import com.golnaz.fridgelist.settings_dietary_pref_desc
import com.golnaz.fridgelist.settings_expiry_reminder
import com.golnaz.fridgelist.settings_expiry_reminder_desc
import com.golnaz.fridgelist.settings_goal_calories
import com.golnaz.fridgelist.settings_goal_carbs
import com.golnaz.fridgelist.settings_goal_fat
import com.golnaz.fridgelist.settings_goal_protein
import com.golnaz.fridgelist.settings_macro_goals
import com.golnaz.fridgelist.settings_plan
import com.golnaz.fridgelist.settings_plan_free_desc
import com.golnaz.fridgelist.settings_plan_premium_desc
import com.golnaz.fridgelist.settings_requires_premium
import com.golnaz.fridgelist.settings_section_account
import com.golnaz.fridgelist.settings_section_goals
import com.golnaz.fridgelist.settings_section_notifications
import com.golnaz.fridgelist.settings_section_nutrition
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun SettingsScreen() {
    val viewModel: SettingsViewModel = viewModel { SettingsViewModel() }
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
        item { SettingsSectionHeader(stringResource(Res.string.settings_section_account)) }
        item {
            ListItem(
                headlineContent = { Text(stringResource(Res.string.settings_plan)) },
                supportingContent = {
                    if (settings.isPremium) Text(stringResource(Res.string.settings_plan_premium_desc))
                    else Text(stringResource(Res.string.settings_plan_free_desc))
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
        item { SettingsSectionHeader(stringResource(Res.string.settings_section_notifications)) }
        item {
            ListItem(
                headlineContent = { Text(stringResource(Res.string.settings_expiry_reminder)) },
                supportingContent = { Text(stringResource(Res.string.settings_expiry_reminder_desc)) },
                trailingContent = {
                    Text(
                        pluralStringResource(Res.plurals.expiry_days, settings.expiryNotificationDays, settings.expiryNotificationDays),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                },
                modifier = Modifier.clickable { showExpiryPicker = true },
            )
        }

        item { HorizontalDivider() }
        item { SettingsSectionHeader(stringResource(Res.string.settings_section_nutrition)) }
        item {
            ListItem(
                headlineContent = { Text(stringResource(Res.string.settings_dietary_pref)) },
                supportingContent = { Text(stringResource(Res.string.settings_dietary_pref_desc)) },
                trailingContent = {
                    Text(
                        settings.dietaryPreference.localizedName(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                },
                modifier = Modifier.clickable { showDietaryPicker = true },
            )
        }

        item { HorizontalDivider() }
        item { SettingsSectionHeader(stringResource(Res.string.settings_section_goals)) }

        if (!settings.isPremium) {
            item {
                ListItem(
                    headlineContent = { Text(stringResource(Res.string.settings_macro_goals)) },
                    supportingContent = { Text(stringResource(Res.string.settings_requires_premium)) },
                    leadingContent = {
                        Icon(
                            Icons.Filled.Lock,
                            contentDescription = stringResource(Res.string.locked),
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
            MacroGoalField(value = calories, onValueChange = { calories = it }, label = stringResource(Res.string.settings_goal_calories), modifier = Modifier.weight(1f))
            MacroGoalField(value = protein, onValueChange = { protein = it }, label = stringResource(Res.string.settings_goal_protein), modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            MacroGoalField(value = carbs, onValueChange = { carbs = it }, label = stringResource(Res.string.settings_goal_carbs), modifier = Modifier.weight(1f))
            MacroGoalField(value = fat, onValueChange = { fat = it }, label = stringResource(Res.string.settings_goal_fat), modifier = Modifier.weight(1f))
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
            Text(stringResource(Res.string.save))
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
        title = { Text(stringResource(Res.string.settings_expiry_reminder)) },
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
                        Text(pluralStringResource(Res.plurals.expiry_days_before, days, days))
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) }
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
        title = { Text(stringResource(Res.string.settings_dietary_pref)) },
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
                        Text(pref.localizedName())
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) }
        },
    )
}

@Composable
private fun PremiumGateDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.premium_required_title)) },
        text = { Text(stringResource(Res.string.premium_required_macro_msg)) },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.ok)) }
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

@Composable
private fun DietaryPreference.localizedName(): String = when (this) {
    DietaryPreference.None -> stringResource(Res.string.diet_none)
    DietaryPreference.Vegetarian -> stringResource(Res.string.diet_vegetarian)
    DietaryPreference.Vegan -> stringResource(Res.string.diet_vegan)
    DietaryPreference.GlutenFree -> stringResource(Res.string.diet_gluten_free)
}
