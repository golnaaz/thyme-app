package com.golnaz.fridgelist.ui.additem

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.golnaz.fridgelist.domain.model.SearchResultItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NameSearchScreen(
    onProductSelected: (barcode: String) -> Unit,
    onManualEntry: () -> Unit,
    onBack: () -> Unit,
) {
    val viewModel: NameSearchViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val query by viewModel.query.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Produkt suchen") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Zurück")
                    }
                },
                actions = {
                    TextButton(onClick = onManualEntry) {
                        Text("Manuell")
                    }
                },
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = viewModel::onQueryChange,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("z. B. Bio-Vollmilch") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { viewModel.search() }),
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                )
                Button(
                    onClick = viewModel::search,
                    enabled = query.isNotBlank(),
                ) {
                    Text("Suchen")
                }
            }

            when (val state = uiState) {
                is NameSearchUiState.Idle -> Unit

                is NameSearchUiState.Searching -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                is NameSearchUiState.Empty -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "Kein Produkt gefunden",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Versuche einen anderen Begriff oder gib die Daten manuell ein.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(16.dp))
                            OutlinedButton(onClick = onManualEntry) {
                                Text("Manuell eingeben")
                            }
                        }
                    }
                }

                is NameSearchUiState.Results -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(state.items, key = { it.barcode }) { item ->
                            SearchResultRow(item = item, onClick = { onProductSelected(item.barcode) })
                            HorizontalDivider()
                        }
                        item {
                            ListItem(
                                headlineContent = {
                                    Text(
                                        "Nichts passendes dabei? Manuell eingeben",
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                },
                                modifier = Modifier.clickable(onClick = onManualEntry),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(item: SearchResultItem, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(item.name) },
        supportingContent = item.categoryLabel?.let { { Text(it) } },
        modifier = Modifier.clickable(onClick = onClick),
    )
}
