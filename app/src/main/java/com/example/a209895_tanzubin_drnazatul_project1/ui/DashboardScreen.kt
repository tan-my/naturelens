package com.example.a209895_tanzubin_drnazatul_lab05.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.a209895_tanzubin_drnazatul_lab05.R
import com.example.a209895_tanzubin_drnazatul_lab05.datasource.DataSource

@Composable
fun DashboardScreen(
    onNavigateToScanner: () -> Unit,
    onNavigateToCollection: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToCommunity: () -> Unit = {},   // ← add this
    onNavigateToEdit: () -> Unit = {}
) {
    var plantName by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("Search for a plant to see details.") }
    // NEW: State to track if we should show the demo result card
    var showDemoResult by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            BottomNavigationBar(
                onCameraClick = onNavigateToScanner,
                onCollectionClick = onNavigateToCollection,
                onProfileClick = onNavigateToProfile,
                onCommunityClick = onNavigateToCommunity,   // ← add this
                onEditClick = onNavigateToEdit
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            ExpandableLocationSection()

            // UPDATED: SearchBarCard now takes the new state variables
            SearchBarCard(
                query = plantName,
                onQueryChange = {
                    plantName = it
                    showDemoResult = false // Hide result if they start typing something else
                },
                onSearchClick = {
                    // The Demo Logic! Checks if they typed 'hibiscus' (ignores uppercase/lowercase)
                    if (plantName.equals("hibiscus", ignoreCase = true)) {
                        statusMessage = "Match found in local database!"
                        showDemoResult = true
                    } else {
                        statusMessage = "No match found for '$plantName'."
                        showDemoResult = false
                    }
                },
                status = statusMessage,
                showResult = showDemoResult // Pass the flag to the card
            )

            LatestReleaseCard()
            ChallengesCard()
            AboutAppCard()
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun LocationHeader(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 8.dp)) {
        Text("PLANTS NEAR:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
            Image(imageVector = Icons.Default.LocationOn, contentDescription = "Location Pin", colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary), modifier = Modifier.size(28.dp))
            Text("MELAKA", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold, textDecoration = TextDecoration.Underline, modifier = Modifier.padding(start = 8.dp))
        }
    }
}

@Composable
fun ExpandableLocationSection() {
    var isCarouselVisible by remember { mutableStateOf(true) }
    Column(modifier = Modifier.fillMaxWidth().animateContentSize(animationSpec = tween(durationMillis = 500))) {
        LocationHeader(modifier = Modifier.clickable { isCarouselVisible = !isCarouselVisible })
        if (isCarouselVisible) { PlantCarousel() }
    }
}

@Composable
fun SearchBarCard(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    status: String,
    showResult: Boolean // NEW PARAMETER
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .animateContentSize(), // Adds a smooth expanding animation!
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Plant Identifier", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

            TextField(
                value = query,
                onValueChange = onQueryChange,
                label = { Text("Enter plant name") },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.outline
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onSearchClick,
                modifier = Modifier.align(Alignment.End),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Identify")
            }

            Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))

            // NEW: The Hidden Result Card that pops up when 'showResult' is true
            if (showResult) {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.hibiscus),
                            contentDescription = "Hibiscus Thumbnail",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(60.dp).clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "Hibiscus Rosa-Sinensis",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "The national flower of Malaysia. Known locally as Bunga Raya.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlantCard(plantName: String, description: String, imageResId: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(150.dp)) {
        Image(painter = painterResource(id = imageResId), contentDescription = plantName, contentScale = ContentScale.Crop, modifier = Modifier.size(130.dp).clip(CircleShape))
        Text(plantName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 12.dp))
        Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
fun PlantCarousel(modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Spacer(modifier = Modifier.width(8.dp))
        DataSource.featuredPlants.forEach { plant ->
            PlantCard(plantName = plant.name, description = plant.description, imageResId = plant.imageResId)
        }
        Spacer(modifier = Modifier.width(8.dp))
    }
}

@Composable
fun LatestReleaseCard(modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp), colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("LATEST RELEASE:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 16.dp)) {
                Image(painter = painterResource(id = R.drawable.ai), contentDescription = "AI Logo", modifier = Modifier.size(80.dp).clip(CircleShape))
                Text("SPECIFIC AI CHATBOT SOLVES EVERY PLANT QUESTIONS", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.padding(start = 16.dp))
            }
        }
    }
}

@Composable
fun ChallengesCard(modifier: Modifier = Modifier) {
    OutlinedCard(modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp), colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Challenges", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.Center) {
                Image(painter = painterResource(id = R.drawable.ic_challenge), contentDescription = "Challenge Icon", modifier = Modifier.size(80.dp), colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.tertiary))
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(start = 16.dp)) {
                    Text("Find 10 species a day!", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text("Get points and claim\nexclusive gifts", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp))
                }
            }
        }
    }
}

@Composable
fun AboutAppCard(modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp), colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("About NatureLens", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onTertiaryContainer)
            Text(text = buildAnnotatedString {
                append("NatureLens serves to help user identify, collect, and learn about ")
                withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)) { append("PLANTS") }
            }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onTertiaryContainer, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 16.dp, bottom = 24.dp))
            Text("Developer: Tan Zu Bin", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onTertiaryContainer)
            Text("Matric Number: A209895", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onTertiaryContainer)
        }
    }
}