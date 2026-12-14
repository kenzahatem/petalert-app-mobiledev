package com.devmobile.example.petalert.presentation.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import com.devmobile.example.petalert.presentation.components.ReportCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onReportClick: (String) -> Unit,
    onAddReportClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "PetAlert",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Retrouvons nos compagnons",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.loadReports() }) {
                        Text("↻", style = MaterialTheme.typography.titleLarge)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddReportClick
            ) {
                Text("+", style = MaterialTheme.typography.headlineMedium)
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {

            OutlinedTextField(
                value = (state as? HomeUiState.Success)?.searchQuery ?: "",
                onValueChange = viewModel::onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Rechercher un animal, un lieu...") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(Modifier.height(12.dp))

            val currentFilter =
                (state as? HomeUiState.Success)?.filter ?: ReportFilter.ALL

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = currentFilter == ReportFilter.ALL,
                    onClick = { viewModel.onFilterChange(ReportFilter.ALL) },
                    label = { Text("Tous") }
                )

                FilterChip(
                    selected = currentFilter == ReportFilter.LOST,
                    onClick = { viewModel.onFilterChange(ReportFilter.LOST) },
                    label = { Text("Perdus") }
                )

                FilterChip(
                    selected = currentFilter == ReportFilter.FOUND,
                    onClick = { viewModel.onFilterChange(ReportFilter.FOUND) },
                    label = { Text("Trouvés") }
                )
            }

            Spacer(Modifier.height(8.dp))

            when (state) {

                is HomeUiState.Loading -> {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is HomeUiState.Empty -> {
                    EmptyReportsMessage()
                }

                is HomeUiState.Error -> {
                    val error = state as HomeUiState.Error

                    Column(
                        Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(error.message)
                        Button(onClick = { viewModel.loadReports() }) {
                            Text("Réessayer")
                        }
                    }
                }

                is HomeUiState.Success -> {
                    val success = state as HomeUiState.Success

                    Text(
                        "${success.reports.size} résultat(s)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(8.dp))

                    if (success.reports.isEmpty()) {
                        EmptyReportsMessage(
                            "Aucun résultat pour cette recherche."
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 90.dp)
                        ) {
                            items(
                                items = success.reports,
                                key = { it.id }
                            ) { report ->
                                ReportCard(
                                    report = report,
                                    onClick = { onReportClick(report.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyReportsMessage(
    message: String = "Aucun signalement pour le moment."
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🐾", style = MaterialTheme.typography.displayMedium)
            Spacer(Modifier.height(12.dp))
            Text(message)
        }
    }
}