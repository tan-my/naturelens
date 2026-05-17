package com.example.a209895_tanzubin_drnazatul_lab05.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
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

enum class NatureLensScreen {
    Dashboard, Scanner, Details, Collection, Profile
}

@Composable
fun NatureLensApp(viewModel: NatureLensViewModel = viewModel()) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = NatureLensScreen.Dashboard.name
    ) {
        composable(route = NatureLensScreen.Dashboard.name) {
            DashboardScreen(
                onNavigateToScanner = { navController.navigate(NatureLensScreen.Scanner.name) },
                onNavigateToCollection = { navController.navigate(NatureLensScreen.Collection.name) },
                onNavigateToProfile = { navController.navigate(NatureLensScreen.Profile.name) }
            )
        }
        composable(route = NatureLensScreen.Scanner.name) {
            ScannerScreen(
                viewModel = viewModel,
                onScanComplete = { navController.navigate(NatureLensScreen.Details.name) },
                onCancelScan = { navController.popBackStack() }
            )
        }
        composable(route = NatureLensScreen.Details.name) {
            DetailsScreen(
                viewModel = viewModel,
                onNavigateHome = { navController.popBackStack(route = NatureLensScreen.Dashboard.name, inclusive = false) }
            )
        }
        composable(route = NatureLensScreen.Collection.name) {
            CollectionScreen(
                viewModel = viewModel,
                onNavigateHome = { navController.popBackStack(NatureLensScreen.Dashboard.name, inclusive = false) }
            )
        }
        composable(route = NatureLensScreen.Profile.name) {
            ProfileScreen(
                viewModel = viewModel,
                onNavigateHome = { navController.popBackStack(NatureLensScreen.Dashboard.name, inclusive = false) }
            )
        }
    }
}

@Composable
fun BottomNavigationBar(
    modifier: Modifier = Modifier,
    onCameraClick: () -> Unit = {},
    onCollectionClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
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
            Image(
                imageVector = Icons.Default.List,
                contentDescription = "Collection",
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
                modifier = Modifier.padding(start = 32.dp).size(28.dp).clickable { onCollectionClick() }
            )
            Image(
                imageVector = Icons.Default.Person,
                contentDescription = "Profile",
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
                modifier = Modifier.padding(end = 32.dp).size(28.dp).clickable { onProfileClick() }
            )
        }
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