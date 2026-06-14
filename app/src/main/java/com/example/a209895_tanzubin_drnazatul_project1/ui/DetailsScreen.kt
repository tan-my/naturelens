package com.example.a209895_tanzubin_drnazatul_lab05.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun DetailsScreen(
    viewModel: NatureLensViewModel,
    onNavigateHome: () -> Unit,
    onNavigateToAskAi: () -> Unit = {}
) {
    val uiState by viewModel.scannedPlant.collectAsState()
    val hasPhoto = !uiState.imagePath.isNullOrBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Collection Updated!", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
        Spacer(modifier = Modifier.height(16.dp))

        // Show the CameraX-captured photo if available, otherwise fall back to drawable
        if (hasPhoto) {
            val bitmap = remember(uiState.imagePath) {
                BitmapFactory.decodeFile(uiState.imagePath)
            }
            bitmap?.let {
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = uiState.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(16.dp))
                )
            }
        } else {
            Image(painter = painterResource(id = uiState.imageResId), contentDescription = uiState.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(16.dp)))
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(uiState.name, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
        Text(uiState.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp, bottom = 24.dp))

        // NEW: Ask AI button — only meaningful when there's a captured photo to analyze
        if (hasPhoto) {
            Button(
                onClick = onNavigateToAskAi,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
            ) {
                Text("Ask AI to Identify", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Info sections — will be empty for a freshly-captured, not-yet-identified plant
        if (uiState.history.isNotBlank()) InfoSectionCard(title = "History", content = uiState.history)
        if (uiState.appearance.isNotBlank()) InfoSectionCard(title = "Appearance", content = uiState.appearance)
        if (uiState.biology.isNotBlank()) InfoSectionCard(title = "Biology", content = uiState.biology)

        Spacer(modifier = Modifier.height(16.dp))

        // Save to collection — only needed for camera-captured plants (others are
        // already auto-saved by setScannedPlant in the old flow; camera flow saves
        // only after the user is happy with the identification too).
        if (hasPhoto) {
            Button(
                onClick = {
                    viewModel.savePlantToCollection(uiState)
                    onNavigateHome()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Save to Collection")
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(onClick = onNavigateHome, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Text("Return to Dashboard")
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

// Reusable card used in both DetailsScreen and CollectionScreen
@Composable
fun InfoSectionCard(title: String, content: String) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(content, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
