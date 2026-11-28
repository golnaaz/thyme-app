package com.golnaz.fridgelist.ui.recipes

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun PremiumGateScreen() {
    val viewModel: PremiumGateViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    if (uiState is PremiumGateUiState.Error) {
        AlertDialog(
            onDismissRequest = viewModel::dismissError,
            title = { Text("Fehler") },
            text = { Text((uiState as PremiumGateUiState.Error).message) },
            confirmButton = {
                TextButton(onClick = viewModel::dismissError) { Text("OK") }
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            Icons.Filled.Star,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(56.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Premium",
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Schalte alle Funktionen dauerhaft frei",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(32.dp))

        PremiumFeatureRow(
            icon = "🍽",
            title = "Rezeptvorschläge",
            description = "Passende Rezepte direkt aus deinen Kühlschrankinhalten",
        )
        PremiumFeatureRow(
            icon = "📊",
            title = "Makro-Tracking",
            description = "Kalorien, Protein, Kohlenhydrate und Fett im Überblick",
        )
        PremiumFeatureRow(
            icon = "🛒",
            title = "Einkaufsliste",
            description = "Fehlende Zutaten automatisch zum Einkaufen planen",
        )

        Spacer(Modifier.height(32.dp))

        val price = (uiState as? PremiumGateUiState.Ready)?.formattedPrice ?: "3,99 €"
        val isBusy = uiState is PremiumGateUiState.Purchasing || uiState is PremiumGateUiState.Restoring

        Button(
            onClick = viewModel::purchase,
            enabled = uiState is PremiumGateUiState.Ready,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            if (uiState is PremiumGateUiState.Purchasing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                Icon(Icons.Filled.ShoppingCart, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (uiState is PremiumGateUiState.Loading) "Laden…"
                    else "Jetzt freischalten — $price",
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        TextButton(
            onClick = viewModel::restorePurchases,
            enabled = !isBusy,
        ) {
            if (uiState is PremiumGateUiState.Restoring) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                )
                Spacer(Modifier.width(8.dp))
            }
            Text("Kauf wiederherstellen")
        }
    }
}

@Composable
private fun PremiumFeatureRow(icon: String, title: String, description: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(icon, style = MaterialTheme.typography.titleLarge, modifier = Modifier.width(40.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
