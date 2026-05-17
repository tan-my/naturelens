package com.example.a209895_tanzubin_drnazatul_lab05.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a209895_tanzubin_drnazatul_lab05.R
import com.example.a209895_tanzubin_drnazatul_lab05.model.PlantData

@Composable
fun ScannerScreen(
    viewModel: NatureLensViewModel,
    onScanComplete: () -> Unit,
    onCancelScan: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(id = R.drawable.hibiscus),
                contentDescription = "Camera View",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(300.dp)
                    .clip(RoundedCornerShape(16.dp))
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    val foundPlant = PlantData(
                        name = "Hibiscus Rosa-Sinensis",
                        description = "Detected with 98% accuracy. The national flower of Malaysia.",
                        history = "Introduced to the Malay Peninsula in the 12th century. It was officially declared the national flower (Bunga Raya) in 1960 by Tunku Abdul Rahman.",
                        appearance = "Features large, trumpet-shaped red flowers with five distinct petals and a prominent long red stamen.",
                        biology = "A bushy, evergreen shrub belonging to the Malvaceae family. It thrives in tropical and subtropical regions and prefers slightly acidic soil.",
                        imageResId = R.drawable.hibiscus
                    )
                    viewModel.setScannedPlant(foundPlant)
                    onScanComplete()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("SCAN COMPLETE: VIEW DETAILS", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onCancelScan,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = BorderStroke(1.dp, Color.White)
            ) {
                Text("Cancel & Return")
            }
        }
    }
}