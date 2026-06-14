package com.example.a209895_tanzubin_drnazatul_lab05.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.a209895_tanzubin_drnazatul_lab05.R

// Only ONE enum declaration
enum class NatureLensScreen {
    Dashboard, Scanner, Details, Collection, Profile, Community, EditPlant, AskAi
}

@Composable
fun NatureLensApp(viewModel: NatureLensViewModel = viewModel()) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = NatureLensScreen.Dashboard.name
    ) {
        // --- Existing screens ---
        composable(route = NatureLensScreen.Dashboard.name) {
            DashboardScreen(
                onNavigateToScanner = {
                    navController.navigate(NatureLensScreen.Scanner.name)
                },
                onNavigateToCollection = {
                    navController.navigate(NatureLensScreen.Collection.name)
                },
                onNavigateToProfile = {
                    navController.navigate(NatureLensScreen.Profile.name)
                },
                onNavigateToCommunity = {
                    navController.navigate(NatureLensScreen.Community.name)
                },
                onNavigateToEdit = {
                    navController.navigate(NatureLensScreen.EditPlant.name)
                }
            )
        }

        composable(route = NatureLensScreen.Scanner.name) {
            ScannerScreen(
                viewModel = viewModel,
                onScanComplete = {
                    navController.navigate(NatureLensScreen.Details.name)
                },
                onCancelScan = { navController.popBackStack() }
            )
        }

        composable(route = NatureLensScreen.Details.name) {
            DetailsScreen(
                viewModel = viewModel,
                onNavigateHome = {
                    navController.popBackStack(
                        route = NatureLensScreen.Dashboard.name,
                        inclusive = false
                    )
                },
                onNavigateToAskAi = {
                    navController.navigate(NatureLensScreen.AskAi.name)
                }
            )
        }

        composable(route = NatureLensScreen.Collection.name) {
            CollectionScreen(
                viewModel = viewModel,
                onNavigateHome = {
                    navController.popBackStack(
                        NatureLensScreen.Dashboard.name,
                        inclusive = false
                    )
                }
            )
        }

        composable(route = NatureLensScreen.Profile.name) {
            ProfileScreen(
                viewModel = viewModel,
                onNavigateHome = {
                    navController.popBackStack(
                        NatureLensScreen.Dashboard.name,
                        inclusive = false
                    )
                }
            )
        }

        // --- New screens ---
        composable(route = NatureLensScreen.Community.name) {
            CommunityScreen(
                viewModel = viewModel,
                onNavigateHome = {
                    navController.popBackStack(
                        NatureLensScreen.Dashboard.name,
                        inclusive = false
                    )
                }
            )
        }

        composable(route = NatureLensScreen.EditPlant.name) {
            EditPlantScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // --- Screen #8: AI Identification (Web API / Gemini) ---
        composable(route = NatureLensScreen.AskAi.name) {
            AskAiScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun BottomNavigationBar(
    modifier: Modifier = Modifier,
    onCameraClick: () -> Unit = {},
    onCollectionClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onCommunityClick: () -> Unit = {},
    onEditClick: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .height(100.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(65.dp)
                .background(MaterialTheme.colorScheme.surface),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Collection icon
            Image(
                imageVector = Icons.Default.List,
                contentDescription = "Collection",
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
                modifier = Modifier
                    .padding(start = 16.dp)
                    .size(28.dp)
                    .clickable { onCollectionClick() }
            )

            // Community icon
            Image(
                imageVector = Icons.Default.Share,
                contentDescription = "Community",
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
                modifier = Modifier
                    .size(28.dp)
                    .clickable { onCommunityClick() }
            )

            // Spacer for center FAB
            Spacer(modifier = Modifier.size(75.dp))

            // Edit icon
            Image(
                imageVector = Icons.Default.Edit,
                contentDescription = "Edit",
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
                modifier = Modifier
                    .size(28.dp)
                    .clickable { onEditClick() }
            )

            // Profile icon
            Image(
                imageVector = Icons.Default.Person,
                contentDescription = "Profile",
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
                modifier = Modifier
                    .padding(end = 16.dp)
                    .size(28.dp)
                    .clickable { onProfileClick() }
            )
        }

        // Camera FAB
        Box(
            modifier = Modifier
                .size(75.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable { onCameraClick() }
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_camera),
                contentDescription = "Open Scanner",
                modifier = Modifier.size(36.dp),
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onPrimary)
            )
        }
    }
}
