package com.golnaz.fridgelist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.golnaz.fridgelist.ui.additem.AddItemConfirmScreen
import com.golnaz.fridgelist.ui.additem.BarcodeScanScreen
import com.golnaz.fridgelist.ui.fridge.FridgeScreen
import com.golnaz.fridgelist.ui.recipes.RecipesScreen
import com.golnaz.fridgelist.ui.settings.SettingsScreen
import com.golnaz.fridgelist.ui.shopping.ShoppingListScreen

private sealed class AppScreen {
    object Main : AppScreen()
    object BarcodeScanner : AppScreen()
    data class AddItemConfirm(val barcode: String) : AppScreen()
}

@Composable
fun App() {
    MaterialTheme {
        var screen by remember { mutableStateOf<AppScreen>(AppScreen.Main) }

        when (val current = screen) {
            is AppScreen.BarcodeScanner -> BarcodeScanScreen(
                onBarcodeScanned = { barcode -> screen = AppScreen.AddItemConfirm(barcode) },
                onBack = { screen = AppScreen.Main },
            )
            is AppScreen.AddItemConfirm -> AddItemConfirmScreen(
                barcode = current.barcode,
                onSaved = { screen = AppScreen.Main },
                onBack = { screen = AppScreen.BarcodeScanner },
            )
            is AppScreen.Main -> MainTabs(
                onAddItem = { screen = AppScreen.BarcodeScanner },
            )
        }
    }
}

@Composable
private fun MainTabs(onAddItem: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    label = { Text("Kühlschrank") },
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Star, contentDescription = null) },
                    label = { Text("Rezepte") },
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Done, contentDescription = null) },
                    label = { Text("Einkaufsliste") },
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                    label = { Text("Einstellungen") },
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> FridgeScreen(onAddItem = onAddItem)
                1 -> RecipesScreen()
                2 -> ShoppingListScreen()
                3 -> SettingsScreen()
            }
        }
    }
}