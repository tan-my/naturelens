package com.example.a209895_tanzubin_drnazatul_lab05.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a209895_tanzubin_drnazatul_lab05.model.PlantData

@Composable
fun EditPlantScreen(
    viewModel: NatureLensViewModel,
    onNavigateBack: () -> Unit
) {
    val plantCollection by viewModel.plantCollection.collectAsState()

    // Track which plant is selected for editing
    var selectedPlant by remember { mutableStateOf<PlantData?>(null) }

    // Editable fields
    var editedName by remember { mutableStateOf("") }
    var editedDescription by remember { mutableStateOf("") }
    var editedHistory by remember { mutableStateOf("") }

    // Show delete confirmation dialog
    var showDeleteDialog by remember { mutableStateOf(false) }
    var plantToDelete by remember { mutableStateOf<PlantData?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Edit Collection",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (plantCollection.isEmpty()) {
            Text(
                text = "No plants to edit yet.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            // List of plants with Edit and Delete buttons
            Text(
                text = "Your Collection",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(bottom = 8.dp)
            )

            plantCollection.forEach { plant ->
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = if (selectedPlant == plant)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = plant.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Row {
                            // Edit button
                            TextButton(
                                onClick = {
                                    selectedPlant = plant
                                    editedName = plant.name
                                    editedDescription = plant.description
                                    editedHistory = plant.history
                                }
                            ) {
                                Text("Edit")
                            }
                            // Delete button
                            TextButton(
                                onClick = {
                                    plantToDelete = plant
                                    showDeleteDialog = true
                                }
                            ) {
                                Text(
                                    "Delete",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            // Edit form — only shows when a plant is selected
            if (selectedPlant != null) {
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Editing: ${selectedPlant!!.name}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = editedName,
                    onValueChange = { editedName = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = editedDescription,
                    onValueChange = { editedDescription = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = editedHistory,
                    onValueChange = { editedHistory = it },
                    label = { Text("History") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 3
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        selectedPlant?.let { original ->
                            val updated = original.copy(
                                name        = editedName,
                                description = editedDescription,
                                history     = editedHistory
                            )
                            viewModel.updatePlant(original, updated)  // ← original carries the id
                            selectedPlant = null
                        }
                    }
                ) {
                    Text("Save Changes")
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { selectedPlant = null },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancel Edit")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onNavigateBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back")
        }
    }

    // Delete confirmation dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Plant") },
            text = {
                Text("Are you sure you want to delete \"${plantToDelete?.name}\" from your collection?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        plantToDelete?.let {
                            viewModel.deletePlant(it)
                            // Clear selection if we just deleted the plant being edited
                            if (selectedPlant == it) {
                                selectedPlant = null
                            }
                        }
                        showDeleteDialog = false
                        plantToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}