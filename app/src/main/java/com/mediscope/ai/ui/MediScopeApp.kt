package com.mediscope.ai.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mediscope.ai.ui.details.DetailsScreen
import com.mediscope.ai.ui.favorites.FavoritesScreen
import com.mediscope.ai.ui.home.HomeScreen
import com.mediscope.ai.ui.navigation.Destination
import com.mediscope.ai.ui.navigation.TopLevelDestination
import com.mediscope.ai.ui.search.SearchScreen

@Composable
fun MediScopeApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val showBottomBar = TopLevelDestination.entries.any { top ->
        currentDestination?.hierarchy?.any { it.route == top.destination.route } == true
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    TopLevelDestination.entries.forEach { top ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == top.destination.route
                        } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navController.navigateToTopLevel(top.destination.route) },
                            icon = { Icon(top.icon, contentDescription = top.label) },
                            label = { Text(top.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Destination.Home.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Destination.Home.route) {
                HomeScreen(
                    onDiseaseClick = { id -> navController.navigate(Destination.Details.createRoute(id)) },
                    // Route through the same tab logic so the back stack stays consistent.
                    onSearchClick = { navController.navigateToTopLevel(Destination.Search.route) },
                )
            }
            composable(Destination.Search.route) {
                SearchScreen(
                    onDiseaseClick = { id -> navController.navigate(Destination.Details.createRoute(id)) },
                )
            }
            composable(Destination.Favorites.route) {
                FavoritesScreen(
                    onDiseaseClick = { id -> navController.navigate(Destination.Details.createRoute(id)) },
                )
            }
            composable(Destination.Details.route) {
                DetailsScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}

/**
 * Single, consistent way to switch top-level tabs. Every navigation to a
 * top-level destination (bottom bar *and* the Home search shortcut) must go
 * through this, otherwise a plain `navigate()` corrupts the back stack and
 * re-selecting the start destination (Home) silently becomes a no-op.
 */
private fun NavHostController.navigateToTopLevel(route: String) {
    navigate(route) {
        // Pop back to the start destination, saving each tab's state…
        popUpTo(graph.findStartDestination().id) { saveState = true }
        // …avoid stacking duplicate copies of the same tab…
        launchSingleTop = true
        // …and restore state when returning to a previously visited tab.
        restoreState = true
    }
}
