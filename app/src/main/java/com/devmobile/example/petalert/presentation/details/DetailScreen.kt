package com.devmobile.example.petalert.presentation.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.devmobile.example.petalert.domain.models.ReportStatus

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    viewModel: DetailViewModel,
    reportId: String,
    onBack: () -> Unit
) {

    val state by viewModel.uiState.collectAsState()

    androidx.compose.runtime.LaunchedEffect(reportId) {
        viewModel.loadReport(reportId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Détails du signalement") },
                navigationIcon = {
                    OutlinedButton(onClick = onBack) {
                        Text("Retour")
                    }
                }
            )
        }
    ) { paddingValues ->

        when (val currentState = state) {

            is DetailUiState.Loading -> {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                    Text("Chargement du signalement...")
                }
            }

            is DetailUiState.NotFound -> {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Ce signalement n'existe pas.")
                    Button(onClick = onBack) {
                        Text("Retour")
                    }
                }
            }

            is DetailUiState.Error -> {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = currentState.message,
                        color = MaterialTheme.colorScheme.error
                    )
                    Button(onClick = {
                        viewModel.loadReport(reportId)
                    }) {
                        Text("Réessayer")
                    }
                }
            }

            is DetailUiState.Success -> {

                val report = currentState.report

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    // Photo de l'animal
                    if (report.photoUrl != null) {
                        AsyncImage(
                            model = report.photoUrl,
                            contentDescription = "Photo de ${report.animalType}",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                        )
                    }

                    // Statut
                    Text(
                        text = if (report.status == ReportStatus.LOST) {
                            "ANIMAL PERDU"
                        } else {
                            "ANIMAL TROUVÉ"
                        },
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleMedium
                    )

                    // Type
                    Text(
                        text = report.animalType,
                        style = MaterialTheme.typography.headlineMedium
                    )

                    // Description
                    Text(
                        text = "Description",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(report.description)

                    // Localisation
                    Text(
                        text = "Localisation",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text("📍 ${report.location}")

                    if (report.latitude != null && report.longitude != null) {
                        Text(
                            text = "Coordonnées : ${report.latitude}, ${report.longitude}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    // Date
                    Text(
                        text = "Date du signalement",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(report.reportDate)

                    // Contact
                    Text(
                        text = "Contacter la personne",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(report.contact)

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Retour aux signalements")
                    }
                }
            }
        }
    }
}