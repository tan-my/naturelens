package com.example.a209895_tanzubin_drnazatul_lab05.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun CommunityScreen(
    viewModel: NatureLensViewModel,
    onNavigateHome: () -> Unit
) {
    val communityPlants by viewModel.communityPlants.collectAsState()
    val plantCollection by viewModel.plantCollection.collectAsState()

    // State for the share dialog
    var showShareDialog by remember { mutableStateOf(false) }
    var selectedPlantIndex by remember { mutableStateOf(0) }
    var sharedByName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Community Plants",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Plants shared by the community",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        // Share to community button
        if (plantCollection.isNotEmpty()) {
            Button(
                onClick = { showShareDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Share a Plant to Community")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Community plants list
        if (communityPlants.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No plants shared yet.\nBe the first to share!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) { //[place rendered the info]
                communityPlants.forEach { plant ->
                    CommunityPlantCard(
                        name = plant.name,
                        description = plant.description,
                        sharedBy = plant.sharedBy,
                        onDelete = {
                            viewModel.deleteCommunityPlant(plant.id)
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onNavigateHome,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back to Dashboard")
        }
    }

    // Share Dialog
    if (showShareDialog) {
        AlertDialog(
            onDismissRequest = { showShareDialog = false },
            title = { Text("Share to Community") },
            text = {
                Column {
                    Text(
                        text = "Select a plant from your collection:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Dropdown to pick which plant to share
                    plantCollection.forEachIndexed { index, plant ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RadioButton(
                                selected = selectedPlantIndex == index,
                                onClick = { selectedPlantIndex = index }
                            )
                            Text(plant.name)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = sharedByName,
                        onValueChange = { sharedByName = it },
                        label = { Text("Your name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (sharedByName.isNotBlank() && selectedPlantIndex < plantCollection.size) {
                            viewModel.sharePlantToCommunity(
                                plantCollection[selectedPlantIndex],
                                sharedByName
                            )
                            showShareDialog = false
                            sharedByName = ""
                        }
                    }
                ) {
                    Text("Share")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showShareDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun CommunityPlantCard(
    name: String,
    description: String,
    sharedBy: String,
    onDelete: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onDelete) {
                    Text(
                        text = "Remove",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Shared by: $sharedBy",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}