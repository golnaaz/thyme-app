package com.golnaz.fridgelist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import com.golnaz.fridgelist.ui.theme.ThymeTheme
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.golnaz.fridgelist.ui.additem.AddItemConfirmScreen
import com.golnaz.fridgelist.ui.additem.BarcodeScanScreen
import com.golnaz.fridgelist.ui.additem.NameSearchScreen
import com.golnaz.fridgelist.ui.fridge.detail.FridgeItemDetailScreen
import com.golnaz.fridgelist.ui.fridge.FridgeScreen
import com.golnaz.fridgelist.ui.recipes.PremiumGateScreen
import com.golnaz.fridgelist.ui.recipes.RecipesScreen
import com.golnaz.fridgelist.ui.settings.SettingsScreen
import com.golnaz.fridgelist.ui.settings.SettingsViewModel
import com.golnaz.fridgelist.ui.shopping.ShoppingListScreen
import org.jetbrains.compose.resources.stringResource

private sealed class AppScreen {
    object Main : AppScreen()
    object BarcodeScanner : AppScreen()
    object NameSearch : AppScreen()
    data class AddItemConfirm(val barcode: String, val backTo: BackTarget, val sessionId: Int = 0) : AppScreen()
    data class FridgeItemDetail(val itemId: Long) : AppScreen()

    enum class BackTarget { BarcodeScanner, NameSearch, Main }
}

@Composable
fun App() {
    ThymeTheme {
        var screen by remember { mutableStateOf<AppScreen>(AppScreen.Main) }
        var addSessionCounter by remember { mutableIntStateOf(0) }

        fun navigateToAdd(barcode: String, backTo: AppScreen.BackTarget) {
            addSessionCounter++
            screen = AppScreen.AddItemConfirm(barcode, backTo, addSessionCounter)
        }

        when (val current = screen) {
            is AppScreen.BarcodeScanner -> BarcodeScanScreen(
                onBarcodeScanned = { barcode ->
                    navigateToAdd(barcode, AppScreen.BackTarget.BarcodeScanner)
                },
                onBack = { screen = AppScreen.Main },
            )

            is AppScreen.NameSearch -> NameSearchScreen(
                onProductSelected = { barcode ->
                    navigateToAdd(barcode, AppScreen.BackTarget.NameSearch)
                },
                onManualEntry = {
                    navigateToAdd("", AppScreen.BackTarget.NameSearch)
                },
                onBack = { screen = AppScreen.Main },
            )

            is AppScreen.AddItemConfirm -> AddItemConfirmScreen(
                barcode = current.barcode,
                sessionId = current.sessionId,
                onSaved = { screen = AppScreen.Main },
                onBack = {
                    screen = when (current.backTo) {
                        AppScreen.BackTarget.BarcodeScanner -> AppScreen.BarcodeScanner
                        AppScreen.BackTarget.NameSearch -> AppScreen.NameSearch
                        AppScreen.BackTarget.Main -> AppScreen.Main
                    }
                },
            )

            is AppScreen.FridgeItemDetail -> FridgeItemDetailScreen(
                itemId = current.itemId,
                onBack = { screen = AppScreen.Main },
            )

            is AppScreen.Main -> MainTabs(
                onAddByBarcode = { screen = AppScreen.BarcodeScanner },
                onAddByName = { screen = AppScreen.NameSearch },
                onAddManually = {
                    navigateToAdd("", AppScreen.BackTarget.Main)
                },
                onItemClick = { itemId -> screen = AppScreen.FridgeItemDetail(itemId) },
            )
        }
    }
}

@Composable
private fun MainTabs(
    onAddByBarcode: () -> Unit,
    onAddByName: () -> Unit,
    onAddManually: () -> Unit,
    onItemClick: (Long) -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val settingsViewModel: SettingsViewModel = androidx.lifecycle.viewmodel.compose.viewModel { SettingsViewModel() }
    val isPremium by settingsViewModel.settings.collectAsState()

    val pendingTab by AppNavigationBus.pendingTab.collectAsState()
    LaunchedEffect(pendingTab) {
        pendingTab?.let { tab ->
            selectedTab = tab
            AppNavigationBus.consume()
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    label = { Text(stringResource(Res.string.tab_fridge)) },
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Star, contentDescription = null) },
                    label = { Text(stringResource(Res.string.tab_recipes)) },
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Done, contentDescription = null) },
                    label = { Text(stringResource(Res.string.tab_shopping)) },
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                    label = { Text(stringResource(Res.string.tab_settings)) },
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> FridgeScreen(
                    onAddByBarcode = onAddByBarcode,
                    onAddByName = onAddByName,
                    onAddManually = onAddManually,
                    onItemClick = onItemClick,
                )
                1 -> /*if (isPremium.isPremium)*/ RecipesScreen() /*else PremiumGateScreen()*/
                2 -> ShoppingListScreen()
                3 -> SettingsScreen()
            }
        }
    }
}
