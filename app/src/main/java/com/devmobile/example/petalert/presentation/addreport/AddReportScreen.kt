package com.devmobile.example.petalert.presentation.addreport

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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.devmobile.example.petalert.domain.models.ReportStatus

import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale

import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController


@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AddReportScreen(
    viewModel: AddReportViewModel,
    onBack: () -> Unit
) {

    val state by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var showCamera by remember {
        mutableStateOf(false)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nouveau signalement") },
                navigationIcon = {
                    OutlinedButton(onClick = onBack) {
                        Text("Retour")
                    }
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Text(
                text = "Quel est le type de signalement ?",
                style = MaterialTheme.typography.titleMedium
            )

            // Choix du statut
            Column {

                RowWithRadio(
                    label = "Animal perdu",
                    selected = state.status == ReportStatus.LOST,
                    onClick = {
                        viewModel.onStatusChange(ReportStatus.LOST)
                    }
                )

                RowWithRadio(
                    label = "Animal trouvé",
                    selected = state.status == ReportStatus.FOUND,
                    onClick = {
                        viewModel.onStatusChange(ReportStatus.FOUND)
                    }
                )
            }

            // Type d'animal
            OutlinedTextField(
                value = state.animalType,
                onValueChange = viewModel::onAnimalTypeChange,
                label = { Text("Type d'animal (chat, chien...)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Description
            OutlinedTextField(
                value = state.description,
                onValueChange = viewModel::onDescriptionChange,
                label = { Text("Description de l'animal") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            // Lieu
            OutlinedTextField(
                value = state.location,
                onValueChange = viewModel::onLocationChange,
                label = { Text("Lieu du signalement") },
                modifier = Modifier.fillMaxWidth()
            )

            // Contact
            OutlinedTextField(
                value = state.contact,
                onValueChange = viewModel::onContactChange,
                label = { Text("Téléphone ou e-mail") },
                modifier = Modifier.fillMaxWidth()
            )

            // Géolocalisation (connexion GPS à venir)

            LocationCapture(
                onLocationReceived = { latitude, longitude, address ->
                    viewModel.onLocationReceived(
                        latitude,
                        longitude,
                        address
                    )
                },
                onError = viewModel::onLocationError,
                onLoading = viewModel::onLocationLoading
            )

            if (state.latitude != null && state.longitude != null) {

                Text(
                    text = "Position récupérée :",
                    style = MaterialTheme.typography.titleSmall
                )

                Text("Latitude : ${state.latitude}")
                Text("Longitude : ${state.longitude}")
            }


            // Photo (Camera à intégrer ensuite)
            Text(
                text = "Photo de l'animal",
                style = MaterialTheme.typography.titleMedium
            )

            if (showCamera) {

                CameraCapture(
                    onPhotoCaptured = { uri ->
                        viewModel.onPhotoSelected(uri)
                        showCamera = false
                    }
                )

            } else {

                OutlinedButton(
                    onClick = {
                        keyboardController?.hide()
                        focusManager.clearFocus(force = true)
                        showCamera = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ouvrir la caméra")
                }
            }


            state.photoUri?.let { uri ->

                AsyncImage(
                    model = uri,
                    contentDescription = "Photo de l'animal",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp),
                    contentScale = ContentScale.Crop
                )

                OutlinedButton(
                    onClick = {
                        viewModel.onPhotoSelected("")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Supprimer la photo")
                }
            }


            // Erreur
            state.errorMessage?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // Publication

            Button(
                onClick = {
                    viewModel.publishReport()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isSubmitting && !state.isPublished
            ) {
                if (state.isSubmitting) {
                    CircularProgressIndicator()
                } else {
                    Text("Publier le signalement")
                }
            }
            state.errorMessage?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (state.isPublished) {
                Text(
                    text = "Votre signalement a été publié avec succès !",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium
                )

                Button(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Retour à l'accueil")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun RowWithRadio(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    androidx.compose.foundation.layout.Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick
        )
        Text(label)
    }
}