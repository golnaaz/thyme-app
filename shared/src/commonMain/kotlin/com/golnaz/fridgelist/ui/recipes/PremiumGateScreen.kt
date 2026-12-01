package com.golnaz.fridgelist.ui.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.golnaz.fridgelist.Res
import com.golnaz.fridgelist.error
import com.golnaz.fridgelist.loading
import com.golnaz.fridgelist.ok
import com.golnaz.fridgelist.premium_feature_macros
import com.golnaz.fridgelist.premium_feature_macros_desc
import com.golnaz.fridgelist.premium_feature_recipes_desc
import com.golnaz.fridgelist.premium_feature_shopping_desc
import com.golnaz.fridgelist.premium_restore
import com.golnaz.fridgelist.premium_subtitle
import com.golnaz.fridgelist.premium_unlock_price
import com.golnaz.fridgelist.recipes_title
import com.golnaz.fridgelist.shopping_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun PremiumGateScreen() {
    val viewModel: PremiumGateViewModel = viewModel { PremiumGateViewModel() }
    val uiState by viewModel.uiState.collectAsState()

    if (uiState is PremiumGateUiState.Error) {
        AlertDialog(
            onDismissRequest = viewModel::dismissError,
            title = { Text(stringResource(Res.string.error)) },
            text = { Text((uiState as PremiumGateUiState.Error).message) },
            confirmButton = {
                TextButton(onClick = viewModel::dismissError) { Text(stringResource(Res.string.ok)) }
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
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(88.dp),
        ) {
            Icon(
                Icons.Filled.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .padding(22.dp)
                    .size(44.dp),
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "Premium",
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(Res.string.premium_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(32.dp))

        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                PremiumFeatureRow(
                    icon = "🍽",
                    title = stringResource(Res.string.recipes_title),
                    description = stringResource(Res.string.premium_feature_recipes_desc),
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                PremiumFeatureRow(
                    icon = "📊",
                    title = stringResource(Res.string.premium_feature_macros),
                    description = stringResource(Res.string.premium_feature_macros_desc),
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                PremiumFeatureRow(
                    icon = "🛒",
                    title = stringResource(Res.string.shopping_title),
                    description = stringResource(Res.string.premium_feature_shopping_desc),
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        val price = (uiState as? PremiumGateUiState.Ready)?.formattedPrice ?: "3.99 €"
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
                    if (uiState is PremiumGateUiState.Loading) stringResource(Res.string.loading)
                    else stringResource(Res.string.premium_unlock_price, price),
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
            Text(stringResource(Res.string.premium_restore))
        }
    }
}

@Composable
private fun PremiumFeatureRow(icon: String, title: String, description: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp),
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
